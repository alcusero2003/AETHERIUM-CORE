# Dependencias y distribución de módulos

## 1. Regla de independencia

Los módulos pueden residir en cualquier repositorio o cuenta GitHub. La dependencia técnica se resolverá por coordenadas Maven y versión, no por clonar otro repositorio ni por incluir rutas Git.

Coordenadas propuestas:
`io.aetherium:aetherium-api:<version>`
`io.aetherium:aetherium-protocol:<version>`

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

La compilación CI verifica la construcción. Antes de publicar una release también se inspeccionará el contenido de ambos JAR y se probarán en un servidor/cliente limpio.

## 5. Dependencias opcionales

GeckoLib, Sodium, librerías de modelos, renderizado o UI no forman parte del Core. Un módulo que las necesite debe declararlas y comprobar su presencia de forma aislada.

## 6. Versionado

SemVer:
- MAJOR: cambios incompatibles en contratos/protocolo.
- MINOR: capacidades compatibles nuevas.
- PATCH: correcciones compatibles.

La versión de protocolo se gestiona explícitamente y no se infiere únicamente de la versión del plugin.

## 7. Registro y ciclo de vida

`aetherium-api` proporciona `ModuleManager`, un coordinador determinista que:
- registra módulos por ID único;
- comprueba compatibilidad básica con el runtime PAPER o FABRIC;
- verifica dependencias obligatorias y permite dependencias opcionales ausentes;
- calcula un orden topológico para habilitar dependencias antes que sus consumidores;
- rechaza dependencias circulares;
- deshabilita en orden inverso y revierte los módulos ya habilitados si falla el arranque.

En esta primera versión, `versionRange` se conserva como metadato pero todavía no se interpreta. Tampoco se cargan JAR externos dinámicamente. La integración del gestor con los puntos de entrada Paper y Fabric se hará después de validar el contrato en pruebas.
