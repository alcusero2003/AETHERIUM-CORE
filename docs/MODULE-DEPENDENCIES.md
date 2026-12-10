# Dependencias y distribución de módulos

## 1. Regla de independencia

Los módulos pueden residir en repositorios o cuentas GitHub independientes. La dependencia técnica se resolverá por coordenadas Maven y versión, no por clonar otro repositorio ni por incluir rutas Git.

Coordenadas propuestas:
- `io.aetherium:aetherium-api:<version>`
- `io.aetherium:aetherium-protocol:<version>`

## 2. Publicación

Primero se compilan los módulos en el mismo build para validar contratos. Después se publicarán API y protocolo como artefactos Maven versionados en un repositorio accesible para CI y desarrolladores.

No se seleccionó todavía un proveedor definitivo. La elección debe permitir consumo público gratuito y no exigir credenciales personales para descargar dependencias públicas.

## 3. Dependencias de plataforma

### Paper
- Paper API 1.21.4, como dependencia de compilación proporcionada por el servidor.
- Java 21.
- API y protocolo AETHERIUM.
- Un plugin de módulo debe declarar `depend: [AetheriumCore]` en su `plugin.yml`, compilar contra el contrato publicado y obtener `ModuleRegistry` desde `ServicesManager` (o desde `AetheriumCorePlugin#getModuleRegistry()`).

### Fabric
- Fabric Loader compatible con Minecraft 1.21.4.
- Fabric API compatible con Minecraft 1.21.4.
- Yarn mappings fijados a una build concreta.
- Java 21.
- Un mod de módulo debe declarar dependencia de `aetherium` en `fabric.mod.json` y registrarse desde su entrypoint cliente mediante `AetheriumFabricClient.registerModule(...)`.

Las versiones exactas quedan fijadas en Gradle y deben verificarse por CI; no usar rangos flotantes ni versiones SNAPSHOT para una release.

## 4. Empaquetado de distribución

Los JAR de Paper y Fabric deben poder instalarse sin copiar manualmente las bibliotecas internas del Core:
- Paper incorpora las dependencias de ejecución AETHERIUM dentro del JAR del plugin.
- Fabric incorpora API y protocolo como JARs anidados mediante el mecanismo `include` de Loom.
- Paper API, Minecraft, Fabric Loader y Fabric API no se duplican dentro de los artefactos AETHERIUM.

La tarea raíz `verifyDistributables` inspecciona los archivos generados:
- Paper debe contener las clases compartidas API y protocolo directamente.
- Fabric debe contener ambas bibliotecas como JARs anidados en `META-INF/jars`.
- CI ejecuta `gradle build verifyDistributables --no-daemon`.

Esta verificación de archivos ya pasó en GitHub Actions. Todavía falta probar los artefactos en un servidor Paper y un cliente Fabric limpios.

## 5. Dependencias opcionales

GeckoLib, Sodium, librerías de modelos, renderizado o UI no forman parte del Core. Un módulo que las necesite debe declararlas y comprobar su presencia de forma aislada.

## 6. Versionado

SemVer estricto `MAJOR.MINOR.PATCH`, sin prerelease/build metadata en esta primera implementación:
- MAJOR: cambios incompatibles en contratos/protocolo.
- MINOR: capacidades compatibles nuevas.
- PATCH: correcciones compatibles.

La versión de protocolo se gestiona explícitamente y no se infiere únicamente de la versión del plugin.

## 7. Rangos de compatibilidad

El API evalúa rangos de versiones de forma determinista:
- `*`: cualquier versión.
- `1.2.3`: versión exacta.
- `>=1.2.0 <2.0.0`: intersección de comparadores.
- `^1.2.3`: compatible dentro de la versión mayor.
- `~1.2.3`: compatible dentro de la versión menor.

Los rangos usan versiones numéricas estrictas `major.minor.patch`. No se admiten versiones parciales, ceros iniciales, prereleases ni expresiones OR en esta primera versión.

Al validar un módulo, el gestor comprueba plataforma, Core API, versiones de dependencias, dependencias obligatorias y ciclos. Una dependencia opcional ausente se ignora; si está presente pero es incompatible, la validación falla.

## 8. Registro y ciclo de vida

`aetherium-api` proporciona `ModuleRegistry`, que:
- registra módulos por ID único, incluidos IDs con namespace como `aetherium:economy`;
- permite registro incremental sin volver a activar módulos que ya están activos;
- calcula orden topológico, rechaza ciclos y deshabilita en orden inverso;
- revierte los módulos activados en una operación si falla un `onEnable`;
- permite desregistrar un módulo activo, deshabilitándolo primero y bloqueando la operación si otro módulo todavía depende de él.

Los adaptadores iniciales están conectados:
- Paper crea el gestor y lo expone mediante `AetheriumCorePlugin#getModuleRegistry()`.
- Fabric cliente crea el gestor y lo expone mediante `AetheriumFabricClient#getModuleRegistry()` y `registerModule(...)`; al cerrar el cliente, deshabilita los módulos activos.

El registro es explícito y requiere dependencia dura del Core. No se escanean directorios ni se cargan JAR externos dinámicamente. La publicación Maven de la API/protocolo y las pruebas con módulos externos se harán en una etapa posterior.
