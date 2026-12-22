# Cuentas Claras — Documentación del proyecto

App Android para llevar el presupuesto del mes: ingreso, gastos fijos y en cuotas, pagos
marcados, distribución Ahorro/Recreación/Imprevistos, metas de ahorro y préstamos que le haces
a otras personas.

- **Lenguaje / UI:** Kotlin + Jetpack Compose, estilo *glassmorphism* claro/oscuro.
- **Arquitectura:** MVVM. Un solo `CuentasViewModel` → `CuentasRepository` → almacenamiento local cifrado.
- **Sin internet:** la app no pide el permiso `INTERNET`. Los datos nunca salen del teléfono
  (salvo que tú exportes un CSV o una copia).
- **minSdk 26 (Android 8)**, targetSdk 37. No se añadieron librerías nuevas al `build.gradle`.

---

## 1. Cómo probarla

### Instalar en el celular
1. Conecta el celular por USB (depuración USB activa) y espera a que aparezca en la lista de
   dispositivos de Android Studio (arriba, donde ahora dice *No Devices*).
2. Elige la configuración **app** y pulsa ▶ **Run**.
3. La primera vez muestra una guía de bienvenida de 6 pasos (se puede saltar) y luego abre vacía
   (solo con el reparto 60/25/15), con una tarjeta que lleva a Ajustes para poner el ingreso.
   Cada pestaña muestra un consejo la primera vez, hasta que tocas "Entendido". Si la app ya tenía datos guardados, se conservan.
   Todo lo que cambies queda guardado y cifrado.

### Pruebas unitarias
En el panel **Gradle** (elefante a la derecha) → `app › Tasks › other › testDebugUnitTest`
(doble clic). Hoy pasan **58 de 58**:
`CalculadoraPresupuestoTest`, `FormatoTest`, `GestorMesesTest`, `RepartoAhorroTest`, `PrestamosTest`,
`SeguridadTest` y `ExampleUnitTest`. Las pruebas usan `org.json` real (solo en pruebas; no va dentro de la app).

### Lista de cosas para probar a mano
| Qué | Dónde | Qué deberías ver |
|---|---|---|
| Marcar un pago | Inicio → lista "Pagos del mes" | Sube la barra "pagado" y baja lo pendiente |
| Crear gasto | Botón **+** (en Inicio o Gastos) | Formulario con "Así queda tu mes" (impacto en el disponible) |
| Editar / eliminar gasto | Gastos → tocar un gasto | Hoja con Editar, Marcar pagado, Eliminar (pide confirmación) |
| Última cuota | Editar un gasto en cuotas | "Pagué la última cuota" → desaparece al cerrar el mes |
| Aportar a meta | Metas → botón de aporte | El anillo avanza con la parte del ahorro que le toca |
| Una sola meta | Metas → editar la meta | No hay nada que elegir: recibe todo el ahorro del mes |
| Varias metas | Metas → botón **+** (o "Repartir ahorro entre metas") | Una barra por meta (de 1 % en 1 %) y un campo para escribir el valor; el valor se convierte a % |
| El aporte se ajusta solo | Marca el aporte y luego agrega o elimina un gasto | El aporte del mes cambia con el ahorro real |
| Ver otro mes | Inicio → ícono calendario | Cuadrícula de 12 meses con puntos de estado; los meses cerrados se ven en solo lectura |
| Cerrar mes | Calendario → Cerrar mes | Guarda la "foto" del mes, descuenta cuotas, borra los gastos ocasionales y abre el siguiente |
| Nuevo préstamo | Préstamos → botón **+** | Nombre, monto, interés % (opcional, admite decimales) y cuotas (opcional); muestra cuánto deben devolver (100.000 al 10 % → 110.000) y el valor de cada cuota |
| Registrar abono | Préstamos → "Abonar" o el detalle → "Registrar abono" | Propone una cuota o todo el saldo; no deja abonar más de lo que falta |
| Historial de abonos | Préstamos → tocar un préstamo | Condiciones, saldo, cuotas cubiertas y abonos (se pueden eliminar) |
| Préstamos pagados | Préstamos → "Pagados" | Los préstamos saldados pasan a esta lista |
| Guía de bienvenida | Primera vez, o Ajustes → "Cómo funciona la app" | 6 páginas deslizables (bienvenida, privacidad, el mes, metas, préstamos, cómo moverte) con Saltar / Atrás / Siguiente / ¡Empezar! |
| Consejos por pestaña | Inicio, Gastos, Metas, Préstamos y Ajustes | Tarjeta con bombillo que desaparece con "Entendido"; Ajustes → "Volver a mostrar los consejos" los reactiva |
| Abrir Ajustes | Engranaje arriba (izquierda en Inicio, derecha en las demás pestañas) | Pantalla de Ajustes con flecha para volver |
| Cambiar ingreso / porcentajes | Ajustes | Los sliders deben sumar 100 para poder guardar |
| Tema | Ajustes → Sistema / Claro / Oscuro | Cambia al instante |
| Bloqueo con huella | Ajustes → Bloqueo | Pide la huella para activarlo o quitarlo; luego la pide al abrir la app y cada vez que vuelves a ella; bloquea capturas de pantalla |
| Recordatorios | Ajustes → Recordatorios | Pide permiso de notificaciones; avisa cerca de las 9:00 los días con pagos pendientes |
| Exportar CSV | Ajustes → Exportar | Tú eliges dónde guardar el `.csv` (se abre en Excel) |
| Copia cifrada | Ajustes → Crear copia / Restaurar | Archivo `.ccbk` protegido con contraseña (mínimo 8 caracteres) |

> Para probar los recordatorios sin esperar al día siguiente: pon un gasto con "día de pago" = hoy,
> déjalo sin marcar y activa los recordatorios (el aviso llega en la siguiente ventana de ~9:00).

---

## 2. Cómo fluye la información

```
Pantalla (Compose) ──acción──▶ CuentasViewModel ──▶ GestorMeses (reglas puras)
        ▲                            │
        │ StateFlow<DatosApp>        ▼
        └──────────────── CuentasRepositoryLocal ──▶ JSON ──▶ AES-256-GCM (Keystore) ──▶ cuentas.dat
```

1. La pantalla llama una función del ViewModel (ej. `alternarPago(id)`).
2. El ViewModel le pide al repositorio aplicar un cambio usando una función pura de `GestorMeses`.
3. El repositorio guarda el resultado cifrado en disco y publica el nuevo `DatosApp`.
4. Las pantallas observan ese flujo y se redibujan solas.

**Ahorro y metas:** el ahorro del mes es el % de "Ahorro" (60 %) del disponible. Cada meta guarda
una **parte** de ese ahorro (no un valor fijo), así el aporte en pesos se recalcula cada mes:
sube cuando terminan las cuotas y baja si entra un gasto. Con una sola meta activa, recibe el 100 %.
Con varias, la suma de partes no pasa de 100 %; lo que sobra queda como ahorro libre. Una meta
nunca recibe más de lo que le falta.

**Préstamos:** son solo un registro, no cambian el disponible ni el ahorro. El interés se cobra una sola
vez sobre lo prestado (no por mes). Los pagos que te hacen se registran como abonos libres; el saldo
es lo que deben devolver menos lo abonado.

**Modelo de meses:** siempre hay **un mes abierto** (el que editas) y una lista de **meses cerrados**
(fotos de solo lectura con lo que pasó). Al cerrar un mes se guarda la foto y se abre el siguiente.

---

## 3. Archivo por archivo

Ruta base del código: `app/src/main/java/com/cuentasclaras/app/`

### Raíz
| Archivo | Qué hace |
|---|---|
| `CuentasClarasApp.kt` | Clase `Application`. Crea el `AppContainer` (dependencias) una sola vez y registra el canal de notificaciones "pagos". |
| `MainActivity.kt` | Única Activity. Crea el ViewModel, aplica el tema (sistema/claro/oscuro), barras transparentes (edge-to-edge), `FLAG_SECURE` si el bloqueo está activo, y decide qué mostrar: carga → bloqueo → app. Pide la huella solo cuando la app está al frente (`repeatOnLifecycle(RESUMED)`, porque Android rechaza la ventana si la app no está visible), una vez por bloqueo, y ofrece `verificarHuella` para activar/quitar el bloqueo desde Ajustes. Avisa al ViewModel cuando la app sale o vuelve. |

### `domain/` — reglas del negocio (Kotlin puro, sin Android, fácil de testear)
| Archivo | Qué hace |
|---|---|
| `model/Modelos.kt` | Todas las clases de datos: `Gasto` (FIJO, CUOTAS, OCASIONAL; cuotas restantes; día de pago), `Destino` (Ahorro/Recreación/Imprevistos con %), `MetaAhorro` (objetivo, `parteAhorro` en centésimas de % —10000 = 100 %—, acumulado, ícono, color), `PARTE_TOTAL`, `Presupuesto` (vista de un mes), `RegistroMes` (foto de un mes cerrado), `Prestamo` (nombre, monto, `interes` en centésimas de %, cuotas opcionales, fecha y abonos) y `Abono` (fecha y monto), `Ajustes` (tema, bloqueo, recordatorios, `bienvenidaVista`, `tipsVistos`), `DatosApp` (todo lo que se guarda) y `EstadoMes` (CERRADO, ABIERTO, FUTURO, SIN_DATOS). |
| `CalculadoraPresupuesto.kt` | Cálculos: total de gastos, disponible, pagado, pendiente, % pagado, monto de cada destino y del ahorro. Metas: `metasActivas`, `parteDeMeta` (100 % si es la única), `aporteDelMes` (su parte del ahorro sin pasarse de lo que falta), `parteDeMonto` (valor en pesos → %), `mesesRestantes`, `parteSinAsignar` y `ahorroLibre`. |
| `ValidadorDatos.kt` | Revisa que unos datos tengan sentido antes de aceptarlos al restaurar: montos entre 0 y un billón, textos de hasta 100 caracteres, porcentajes que suman 100, días 1–31, cuotas e interés en rango, ids sin repetir dentro de cada lista y límite de registros. |
| `CalculadoraPrestamos.kt` | Cálculos de préstamos: interés en pesos, total a devolver, abonado, saldo, si está pagado, % pagado, valor de cuota (redondeado hacia arriba), cuotas cubiertas y totales (prestado activo, por cobrar, cobrado). |
| `GestorPrestamos.kt` | Operaciones puras sobre préstamos: guardar (al editar conserva los abonos), eliminar, registrar abono (nunca más que el saldo) y eliminar abono. |
| `RepartoAhorro.kt` | Reglas para repartir el ahorro entre metas: `ajustar` (pone el % de una meta y, si el total pasa de 100 %, baja las demás en proporción) y `conNuevaMeta` (sugiere partes iguales al crear una meta). |
| `GestorMeses.kt` | Todas las operaciones que cambian los datos, como funciones puras `DatosApp → DatosApp`: marcar pago/aporte (el aporte marcado se recalcula en vivo con el ahorro real), guardar/eliminar gasto y meta, `repartirAhorro`, marcar última cuota, cambiar ingreso/porcentajes/ajustes, **cerrar mes**, armar el `Presupuesto` de cualquier mes y calcular qué pagos vencen hoy (si el día es 31 y el mes tiene 30, usa el último día). |

### `data/` — de dónde salen y dónde se guardan los datos
| Archivo | Qué hace |
|---|---|
| `DatosEjemplo.kt` | `DatosIniciales.nuevos()`: datos vacíos con los que arranca la app la primera vez (reparto 60/25/15). `DatosEjemplo`: datos inventados (ingreso 3.000.000, 8 gastos, meta Viaje) solo para pruebas y la vista previa. `DistribucionPorDefecto`. |
| `local/SerializadorDatos.kt` | Convierte `DatosApp` ⇄ JSON (con `org.json`, que ya viene en Android). Lleva versión (`"v":2`). Los datos de la versión 1 (con aporte fijo) se migran solos: el ahorro se reparte por igual entre las metas. La versión 3 agrega `prestamos` (opcional: datos viejos quedan sin préstamos). |
| `local/CifradorKeystore.kt` | Cifra/descifra con AES-256-GCM usando una llave guardada en el **Android Keystore** (la llave nunca sale del hardware seguro del teléfono). |
| `local/AlmacenLocal.kt` | Lee y escribe `cuentas.dat` de forma atómica (`AtomicFile`: si el teléfono se apaga a mitad, no se corrompe). Si el archivo no se puede leer, lo aparta como `cuentas.dat.danado-<fecha>` en lugar de borrarlo. |
| `repository/CuentasRepository.kt` | Interfaz: `datos` (flujo observable), `cargar()`, `actualizar(cambio)`, `reemplazar(datos)`. |
| `repository/CuentasRepositoryLocal.kt` | Implementación: usa un `Mutex` para que dos cambios no se pisen, trabaja en hilo de IO y siembra los datos iniciales si no hay archivo. |
| `exportar/ExportadorCsv.kt` | Genera el CSV (separador `;` y BOM UTF-8 para que Excel en español lo abra bien): por cada mes, sus gastos con estado y el resumen (pagado, pendiente, disponible, destinos, aportes), al final la tabla de metas y, si hay, la de préstamos. |
| `exportar/CopiaSeguridad.kt` | Crea y abre copias `.ccbk`: la contraseña se convierte en llave con PBKDF2-HMAC-SHA256 (600.000 iteraciones, formato `CCBK2`; sigue abriendo las `CCBK1` de la 1.0.0 con 120.000) y el contenido se cifra con AES-256-GCM (la cabecera va autenticada). Rechaza archivos de más de 5 MB y datos que no pasen `ValidadorDatos`. Distingue contraseña incorrecta de archivo inválido. |

### `di/`
| Archivo | Qué hace |
|---|---|
| `AppContainer.kt` | Inyección de dependencias manual: crea el repositorio (una sola instancia, perezosa). |

### `seguridad/`
| Archivo | Qué hace |
|---|---|
| `Biometria.kt` | Pide huella/rostro o PIN del teléfono. Android 11+: biometría o credencial; Android 10: `setDeviceCredentialAllowed`; Android 8–9: pantalla de credencial del sistema. `dispositivoProtegido()` dice si el teléfono tiene bloqueo configurado (si no, no deja activar el bloqueo). |

### `recordatorios/`
| Archivo | Qué hace |
|---|---|
| `Recordatorios.kt` | Crea el canal de notificaciones, revisa el permiso (Android 13+), programa/cancela la alarma diaria (~9:00, inexacta para ahorrar batería) y muestra la notificación. |
| `RecordatorioReceiver.kt` | `RecordatorioReceiver`: se despierta con la alarma, lee los datos y avisa si hay pagos que vencen hoy y no están marcados. `ArranqueReceiver`: vuelve a programar la alarma cuando el teléfono se reinicia. |

### `util/`
| Archivo | Qué hace |
|---|---|
| `Formato.kt` | Formatos en español de Colombia: `moneda` ($1.500.000), `miles`, `porcentaje`, `parte` (3650 → "36,5%"), `aCentesimas` ("2,5" → 250), `soloPorcentaje`, `textoCentesimas`, `fecha` ("21 dic 2026"), `tituloMes` ("diciembre 2026"), `nombreMes`, `mesCorto`, `soloDigitos`, `aNumero`. |

### `ui/` — todo lo visual
| Archivo | Qué hace |
|---|---|
| `CuentasViewModel.kt` | El cerebro de la UI (incluye `repartirAhorro` y el control de re-bloqueo: `abrirPantallaExterna` para que elegir un archivo o dar un permiso no bloquee la app). Expone `datos`, `mesVisto`, `pila` (navegación), `hoja` (ventana abierta) y `desbloqueado`. Tiene una función por cada acción del usuario (pagos, gastos, metas, cerrar mes, ajustes, bloqueo, exportar, copias). Muestra avisos con Toast. |
| `CuentasClarasRaiz.kt` | Arma la app: fondo, pantalla actual según la pila, barra inferior, la hoja/diálogo abierto, botón Atrás, y los lanzadores del sistema (guardar/abrir archivos, pedir permiso de notificaciones). También `PantallaCarga` y `PantallaBloqueo`. |
| `Textos.kt` | Textos y recursos derivados de los modelos: nombre del tipo de gasto, detalle ("Cuotas · 3 restantes · día 15"), ícono y nombre de cada tipo de meta, "faltan X meses". |
| `navegacion/Rutas.kt` | `Seccion` (las 4 pestañas), `Ruta` (pestaña, ajustes, formulario de gasto, formulario de meta, repartir ahorro, formulario y detalle de préstamo) y `Hoja` (todas las ventanas emergentes). La navegación es una pila propia, sin librería extra. |
| `navegacion/BarraNavegacion.kt` | Barra inferior glass simétrica: Inicio, Gastos, **+**, Metas, Préstamos. El "+" cambia según la pestaña: en Inicio y Gastos agrega un gasto, en Metas crea una meta y en Préstamos registra un préstamo. Ajustes ya no está en la barra: se abre con el engranaje de arriba. |
| `inicio/InicioUiState.kt` | Convierte un `Presupuesto` en datos listos para pintar (`InicioUiState`, `MetaUi`, `DestinoUi`, `PagoUi`). |
| `inicio/InicioScreen.kt` | Pantalla principal: tarjeta de bienvenida si aún no hay ingreso, tarjeta héroe (disponible, pagado/pendiente), meta principal, distribución 60/25/15, lista de pagos tocables, aviso de mes cerrado (solo lectura) y aviso "ya empezó otro mes, cierra este". |
| `gastos/GastosScreen.kt` | Lista de gastos con filtros (Todos, Fijos, Cuotas, Este mes) y totales. Tocar un gasto abre sus opciones. |
| `gastos/FormularioGastoScreen.kt` | Crear/editar gasto: nombre, valor, tipo, cuotas, día de pago, validaciones y la comparación "Así queda tu mes" (disponible, ahorro y aporte a cada meta antes/después). Al editar: última cuota y eliminar. |
| `metas/MetasScreen.kt` | Resumen del ahorro del mes (para ahorrar, en metas, libre), aviso de % sin asignar, botón "Repartir ahorro entre metas" (con 2+ metas), cada meta con anillo, su % y aporte del mes, y botón de nueva meta. |
| `metas/FormularioMetaScreen.kt` | Crear/editar meta: nombre, objetivo, lo ya ahorrado (al crear; al editar se muestra el "Ahorro acumulado" sin poder cambiarlo), "Aporte de cada mes" (única meta → todo el ahorro, sin elegir; varias → editor de reparto), ícono y color, vista previa con plazo, eliminar. |
| `metas/EditorReparto.kt` | Editor reutilizable: por cada meta una barra de % y un campo de valor en pesos que se convierte a %; muestra cuánto queda sin asignar. |
| `prestamos/PrestamosScreen.kt` | Pestaña Préstamos: cuánto te deben, prestado activo, lo ya cobrado, filtro Por cobrar / Pagados y una tarjeta por préstamo con barra de progreso y botón "Abonar". |
| `prestamos/FormularioPrestamoScreen.kt` | Crear/editar préstamo: a quién, monto, interés %, cuotas; muestra lo que deben devolver, el interés en pesos y el valor de la cuota; eliminar. |
| `prestamos/DetallePrestamoScreen.kt` | Detalle: saldo, condiciones, cuotas cubiertas, historial de abonos (con eliminar) y botón "Registrar abono". |
| `prestamos/HojasPrestamo.kt` | Hoja para registrar un abono (botones "Una cuota" y "Todo el saldo") y diálogos para eliminar préstamo o abono. |
| `metas/RepartirAhorroScreen.kt` | Pantalla para repartir el ahorro entre todas las metas activas a la vez. |
| `bienvenida/BienvenidaScreen.kt` | Guía de bienvenida: 6 páginas en un `HorizontalPager` con indicador de paso, puntos animados, Saltar, Atrás/Siguiente y "¡Empezar!". Sale la primera vez y desde Ajustes. |
| `components/TarjetaTip.kt` | `TarjetaTip` (consejo con bombillo y botón "Entendido") y `Tips` (ids de cada pestaña). |
| `ajustes/AjustesScreen.kt` | (Se abre con el engranaje: a la izquierda en Inicio, a la derecha en Gastos, Metas y Préstamos; tiene flecha para volver. Incluye la sección Ayuda: "Cómo funciona la app" y "Volver a mostrar los consejos".) Ingreso mensual, porcentajes (sliders de 5 en 5, deben sumar 100), tema, bloqueo, recordatorios, exportar CSV, crear/restaurar copia y la versión. |
| `hojas/Hojas.kt` | Todas las ventanas emergentes: opciones de gasto, confirmar eliminar gasto/meta, confirmar cerrar mes, selector de mes (año + 12 meses con estado), explicación del permiso de notificaciones, crear copia (con medidor de contraseña) y restaurar copia. |
| `components/Encabezado.kt`, `Botones.kt`, `Campos.kt`, `Basicos.kt`, `Dialogos.kt` | Piezas reutilizables, separadas por tema (antes todo estaba en `Componentes.kt`). `Basicos.kt` incluye `DatoResumen` y `FilaValor`, compartidos por varias pantallas. `Encabezado` (título, subtítulo, botón volver o `accionIzquierda`, y `accion` a la derecha), `BotonIcono`, `BotonPrincipal`, `BotonSecundario`, `FilaAccion`, `CampoTexto`, `CampoDinero` (pone los puntos de miles mientras escribes; ambos admiten `soloLectura`), `SelectorSegmentado`, `FilaInterruptor`, `Chip`, `PuntoCheck`, `LogoApp`, `EstadoVacio`, `Aviso`, `HojaInferior`, `DialogoConfirmacion`. |
| `components/Glass.kt` | *(tuyo, de las lecciones)* `FondoGlass`, `TarjetaGlass`, `BarraProgreso`. |
| `components/DemoGlass.kt` | *(tuyo)* Demo/preview de las lecciones. No se usa en la app; puedes borrarlo. |
| `theme/Color.kt` | Paleta glass clara y oscura (`ColoresGlass`): fondos, tarjetas, textos, acento, alertas, peligro, colores de metas… |
| `theme/Theme.kt` | *(tuyo)* `CuentasClarasTheme` y acceso a los colores con `CuentasClarasTema.colores`. |
| `theme/Type.kt` | Tipografía de la app y estilo de números tabulares (para que las cifras queden alineadas). |
| `theme/MuestraColores.kt` | *(tuyo)* Preview de la paleta. Solo para ver en Android Studio. |

### Recursos (`app/src/main/res/`)
| Archivo | Qué hace |
|---|---|
| `drawable/ic_*.xml` | Íconos vectoriales: pestañas (incluye `ic_prestamos`), `ic_idea` (consejos), acciones (agregar, editar, eliminar, check, atrás, chevrones, calendario, candado, campana, descargar, restaurar, bandera, alerta), íconos de metas (moto, viaje, casa, tecnología, estudio, regalo) y el de la notificación. |
| `drawable/ic_cc_*.xml` | Logo de Cuentas Claras: fondo, logo a color, versión monocromática (íconos temáticos de Android 13) y versión para usar dentro de la app. |
| `mipmap-anydpi/ic_launcher*.xml` | Ícono adaptable de la app (normal y redondo) con capa monocromática. |
| `values/themes.xml` | Tema base de la Activity (color de fondo mientras carga, para que no haya flash blanco). |
| `values/colores_app.xml`, `values-night/colores_app.xml` | Color de fondo inicial en claro y oscuro. |
| `values/colors.xml`, `values/strings.xml` | Plantilla original; `app_name` = "Cuentas Claras". |
| `xml/data_extraction_rules.xml` | Excluye `cuentas.dat` de copias en la nube y transferencias entre teléfonos (la llave del Keystore no viaja, así que el archivo sería ilegible). |
| `AndroidManifest.xml` | Permisos: `USE_BIOMETRIC`, `POST_NOTIFICATIONS`, `RECEIVE_BOOT_COMPLETED` (sin `INTERNET`). `allowBackup=false`. Registra la Application, la Activity y los dos receivers. |

### Pruebas (`app/src/test/java/com/cuentasclaras/app/`)
| Archivo | Qué prueba |
|---|---|
| `CalculadoraPresupuestoTest.kt` | *(tuyo)* Cálculos del presupuesto. |
| `FormatoTest.kt` | *(tuyo)* Formatos de moneda y fechas. |
| `SeguridadTest.kt` | Pruebas de vulneración: copia que se restaura igual, contraseña incorrecta, sin texto plano dentro de la copia, sal/IV aleatorios, un byte alterado, cabecera degradada a CCBK1, archivo basura/vacío/gigante, contraseña corta, copia con datos imposibles, compatibilidad con copias 1.0.0, validador y bloqueo de fórmulas en el CSV. |
| `PrestamosTest.kt` | Interés del 10 % → 110.000, interés con decimales, cuotas redondeadas, abonos y cuotas cubiertas, tope de abono, eliminar abono, editar conserva abonos, préstamos no tocan el presupuesto, totales y lectura del % escrito. |
| `RepartoAhorroTest.kt` | Única meta recibe todo, reparto 75/25, % sin asignar, aporte que sube al terminar una cuota y baja con un gasto nuevo, tope en lo que falta, ajuste proporcional, sugerencia 50/50 y valor → %. |
| `GestorMesesTest.kt` | Marcar pago, aportes que suman, ids de gastos nuevos, eliminar gasto quita su pago, cerrar mes (foto + mes siguiente), cuotas y ocasionales al cerrar, recordatorio de hoy, día 31 en mes corto. |
| `ExampleUnitTest.kt` | Plantilla de Android Studio. |

---

## 4. Seguridad, en resumen
- Datos cifrados en reposo con llave del Keystore; sin internet; sin copia automática a la nube.
- Bloqueo opcional con huella/PIN: activarlo o quitarlo exige la huella; se vuelve a pedir al regresar a la app (salvo pantallas que abre la propia app, como elegir un archivo); bloqueo de capturas cuando está activo.
- Los receivers internos no están expuestos (`exported=false`), salvo el de arranque, que solo acepta `BOOT_COMPLETED`.
- Exportaciones solo cuando tú eliges el archivo (selector del sistema, sin permisos de almacenamiento).
- Si desinstalas la app, la llave se borra y `cuentas.dat` ya no se puede leer: usa **Crear copia** antes.

## 5. Mejoras a futuro
- Conexión con el banco (pospuesta a propósito).
- Gráficas históricas entre meses cerrados.
- Widget de pantalla de inicio con lo pendiente del mes.
- Generar el APK firmado (*Build → Generate Signed App Bundle or APK…*) para instalar sin cable.

## 6. Publicar una versión en GitHub
1. Sube `versionCode` y `versionName` en `app/build.gradle.kts`.
2. **Build → Generate Signed App Bundle or APK… → APK → release.** Usa siempre el mismo archivo de
   firma (`.jks`); guárdalo fuera del proyecto con sus contraseñas. Sin él no podrás publicar
   actualizaciones que se instalen encima de la versión anterior.
3. Haz commit y push (el `.gitignore` ya evita subir `.jks`, `.apk` y `.idea/`).
   **Antes de publicar, instala el APK release en un celular y ábrelo:** la versión release se
   compila distinto a la de Android Studio. (La 1.1.0 se cerraba al abrir porque R8 optimizaba
   solo las librerías; desde la 1.1.1 optimiza toda la app por igual, ver `app/build.gradle.kts`.)
   Prueba también una instalación desde cero (desinstalando antes, con copia de seguridad).
4. En GitHub: **Releases → Draft a new release**, etiqueta `vX.Y.Z`, adjunta el APK y publica.

## 7. Seguridad (auditoría diciembre 2026)
| Riesgo | Protección |
|---|---|
| Robar el archivo de datos | `cuentas.dat` cifrado con AES-256-GCM; la llave vive en el Android Keystore y no se puede extraer. |
| Copias en la nube / transferencia a otro teléfono | `allowBackup=false` y `data_extraction_rules` excluyen **todo** (no solo `cuentas.dat`). |
| Adivinar la contraseña de una copia | PBKDF2 600.000 vueltas + mínimo 8 caracteres y medidor de fuerza. |
| Modificar una copia o bajarle la seguridad | GCM autentica datos y cabecera: cualquier cambio se detecta. |
| Copia maliciosa (archivo enorme o datos absurdos) | Tope de 5 MB al leer y `ValidadorDatos` antes de reemplazar nada. |
| Fórmulas en el CSV ("CSV injection") | Celdas que empiezan con `= + - @` llevan un apóstrofo: Excel las trata como texto. |
| Ver montos en la pantalla bloqueada | Notificaciones `VISIBILITY_PRIVATE` con versión pública sin nombres ni montos. |
| Capturas / vista en apps recientes | `FLAG_SECURE` cuando el bloqueo está activo. |
| Apps superpuestas que engañan toques (tapjacking) | `filterTouchesWhenObscured` en la ventana. |
| Otra app haciéndose pasar por esta (task hijacking) | `taskAffinity=""` y `launchMode="singleTask"`. |
| Desbloqueo con biometría débil (foto) | `BIOMETRIC_STRONG` o PIN/patrón del teléfono. |
| Datos en los logs | Los errores solo registran el tipo de excepción, nunca el mensaje (podría traer datos). |
| Componentes expuestos | Solo la pantalla principal y el receptor de arranque (valida la acción `BOOT_COMPLETED`). Sin permiso de internet. |

Riesgos que quedan (aceptados):
- El bloqueo con huella protege la interfaz; la llave del Keystore no exige huella para que los recordatorios funcionen con el teléfono bloqueado. En un teléfono con root, un atacante con control total podría usar la llave como si fuera la app.
- El CSV exportado no va cifrado (por eso Ajustes avisa "guárdalo en un lugar seguro").
- El código de la app no se ofusca (no contiene secretos).
