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

### Fabric
- Fabric Loader compatible con Minecraft 1.21.4.
- Fabric API compatible con Minecraft 1.21.4.
- Yarn mappings fijados a una build concreta.
- Java 21.
- Protocolo AETHERIUM.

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

Al validar un módulo, el gestor comprueba:
- que su plataforma sea compatible con PAPER, FABRIC o SHARED;
- que su `requiredCoreApi` acepte la versión de API que ejecuta el Core;
- que cada dependencia presente satisfaga el rango declarado;
- que las dependencias obligatorias estén registradas;
- que no existan ciclos.

Una dependencia opcional ausente se ignora. Si está presente pero su versión no satisface el rango declarado, la validación falla para evitar activar una integración incompatible.

## 8. Registro y ciclo de vida

`aetherium-api` proporciona `ModuleManager`, un coordinador determinista que:
- registra módulos por ID único, incluso después de una activación previa;
- permite incorporar un módulo nuevo y activar solo los módulos pendientes sin volver a habilitar los que ya están activos;
- calcula un orden topológico para habilitar dependencias antes que sus consumidores;
- rechaza dependencias circulares;
- deshabilita en orden inverso;
- revierte los módulos ya habilitados si falla el arranque;
- conserva el estado de cada módulo.

Los IDs pueden usar namespace, por ejemplo `aetherium:economy`. Los módulos todavía deben ser registrados explícitamente por el adaptador de plataforma o por una integración confiable. No se escanean directorios ni se cargan JAR externos dinámicamente. La integración del gestor con los puntos de entrada Paper y Fabric se hará después de validar el contrato en pruebas y definir el mecanismo seguro de distribución.
