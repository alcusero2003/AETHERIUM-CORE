# Dependencias y distribución de módulos

## 1. Regla de independencia

Los módulos pueden residir en cualquier repositorio o cuenta GitHub. La dependencia técnica se resuelve por coordenadas Maven y versión, no por clonar otro repositorio ni por incluir rutas Git.

Coordenadas propuestas:
`io.aetherium:aetherium-api:<version>`
`io.aetherium:aetherium-protocol:<version>`

## 2. Publicación

Primero se compilarán los módulos en el mismo build para validar contratos. Después se publicarán API y protocolo como artefactos Maven versionados en un repositorio accesible para CI y desarrolladores.

No se selecciona todavía un proveedor definitivo. La elección debe permitir consumo público gratuito y no exigir credenciales personales para descargar dependencias públicas.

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

Las versiones exactas deben quedar fijadas en Gradle y verificadas por CI; no usar rangos flotantes ni versiones SNAPSHOT para una release.

## 4. Dependencias opcionales

GeckoLib, Sodium, librerías de modelos, renderizado o UI no forman parte del Core. Un módulo que las necesite debe declararlas y comprobar su presencia de forma aislada.

## 5. Versionado

SemVer:
- MAJOR: cambios incompatibles en contratos/protocolo.
- MINOR: capacidades compatibles nuevas.
- PATCH: correcciones compatibles.

La versión de protocolo se gestiona explícitamente y no se infiere únicamente de la versión del plugin.
