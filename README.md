# Ventilador

App Android que reemplaza al control remoto Lumenac del ventilador de techo. Cada botón manda una
orden a un ESP32, y el ESP32 emite la señal que hoy manda el control.

**Estado:** la interfaz y las actualizaciones están listas. Todavía no se conecta al ESP32: la app
arranca en "Modo de prueba" y los botones no envían nada.

## Publicar una versión

Cada `push` a `main` compila la APK y la publica en *Releases* con un número nuevo. La app consulta
esa página al abrirse y, si hay una versión más nueva, ofrece descargarla e instalarla.

Se configura una sola vez:

1. El repositorio tiene que ser **público**; si no, la app no puede leer las versiones.
2. En *Settings → Secrets and variables → Actions* hay que crear dos secretos:
   - `KEYSTORE_BASE64`: el contenido de la clave de firma en base64.
   - `KEYSTORE_PASSWORD`: su contraseña.

Guardá una copia de la clave de firma. Android solo actualiza una app si la versión nueva tiene la
misma firma: si la clave se pierde, hay que desinstalar e instalar de nuevo.

## Compilar en tu PC

    ./gradlew testDebugUnitTest assembleDebug

Para una versión firmada, creá `keystore.properties` (git lo ignora):

    KEYSTORE_FILE=release.jks
    KEYSTORE_PASSWORD=...

y ejecutá `./gradlew assembleRelease -PbuildNumber=N -PgithubRepo=usuario/repo`.

## Dónde está cada cosa

- `Command.kt`: las funciones del control y el texto que recibe el ESP32 por cada una.
- `CommandSender.kt`: el punto donde se conecta Bluetooth o Firebase.
- `ui/`: la pantalla.
- `update/`: búsqueda, descarga e instalación de versiones nuevas.
