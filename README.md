# Cuentas Claras

App Android gratuita para llevar tu presupuesto del mes: ingreso, gastos fijos y en cuotas,
metas de ahorro y préstamos que le haces a otras personas. Diseño *glass* claro y oscuro.

**Tus datos nunca salen del teléfono:** la app no usa internet, guarda todo cifrado
(AES-256 con la llave del Android Keystore) y no hace copias en la nube.

## Descargar

1. Entra a [Releases](../../releases) y descarga el APK de la versión más reciente (`CuentasClaras-vX.Y.Z.apk`).
2. Ábrelo en tu celular. Si Android lo pide, permite "Instalar apps de fuentes desconocidas"
   para tu navegador o administrador de archivos.
3. Requiere **Android 8.0 o superior**.

> Android puede mostrar un aviso porque la app no viene de Play Store. Es normal en apps
> que se instalan desde GitHub.

**¿El instalador se queda cargando?** Es Google Play Protect revisando la app la primera vez
(pasa con cualquier app que no viene de Play Store). Espera uno o dos minutos. Si no avanza,
cancela y busca "Cuentas Claras" en tus apps: normalmente ya quedó instalada. Si al abrir el
APK otra vez dice "Actualizar", también significa que ya está instalada.

## Qué hace

- **Inicio:** disponible del mes, cuánto llevas pagado, tu meta principal y el reparto del disponible
  (por defecto 60 % ahorro, 25 % recreación, 15 % imprevistos).
- **Gastos:** fijos, en cuotas o solo de este mes, con día de pago. Marca cada pago cuando lo hagas.
- **Metas:** cada meta recibe una parte del ahorro del mes (con una sola meta, recibe todo).
  Reparte entre varias metas con barras o escribiendo el valor; el aporte se ajusta solo cuando
  terminan cuotas o agregas gastos.
- **Préstamos:** registra lo que prestas, con interés opcional (100.000 al 10 % → devuelven 110.000),
  cuotas opcionales y abonos libres. Es solo un registro: no cambia tus cuentas del mes.
- **Meses:** cierra el mes para guardar su historial; las cuotas se descuentan solas.
- **Guía de bienvenida** la primera vez y consejos en cada pestaña (se pueden repetir desde Ajustes).
- **Extras:** bloqueo con huella o PIN, recordatorios de pago, exportar a CSV (Excel) y copias de
  seguridad cifradas con contraseña.

## Para desarrolladores

- Kotlin + Jetpack Compose, arquitectura MVVM, sin librerías extra fuera de AndroidX.
- Abre el proyecto en Android Studio y ejecuta la configuración `app`.
- Pruebas unitarias: tarea Gradle `testDebugUnitTest`.
- Qué hace cada archivo: [DOCUMENTACION.md](DOCUMENTACION.md).

## Licencia

[MIT](LICENSE): puedes usar, modificar y compartir el código, manteniendo el aviso de licencia.
