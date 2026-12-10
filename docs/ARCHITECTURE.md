# Arquitectura de AETHERIUM-CORE

## 1. Capas

### API común
Contiene interfaces, identificadores, eventos y DTOs Java neutrales. No importa Bukkit, Paper, Fabric Loader ni Minecraft internals.

### Implementación Paper
Plugin que implementa el transporte y crea el gestor de módulos para el runtime PAPER. Los plugins de módulos que declaren una dependencia dura de `AetheriumCore` pueden acceder a `AetheriumCorePlugin#getModuleManager()`, registrar su instancia `AetheriumModule` y solicitar la activación. El servidor conserva la autoridad del estado del juego.

### Protocolo
Define identificadores de mensajes, versión del protocolo, límites y modelos de intercambio. No contiene lógica de juego.

### Cliente Fabric
Gestiona el handshake, decodifica snapshots autorizados y presenta HUD/pantallas. Los mods cliente que dependan de `aetherium` pueden usar `AetheriumFabricClient.registerModule(...)` para registrar su módulo. Toda acción sensible vuelve al servidor para validación.

### Resource pack
Proyecto separado. Contiene texturas, modelos, sonidos y recursos; no implementa reglas ni autoridad de juego. Todavía no forma parte de los repositorios creados en esta etapa.

## 2. Dependencias permitidas

- `aetherium-api` no depende de plataformas.
- `aetherium-protocol` depende de API, no de Paper ni Fabric.
- `aetherium-core-paper` depende de API y protocolo, además de Paper API.
- `aetherium-fabric` depende de API/protocolo y de Fabric Loader/Fabric API.
- Los futuros módulos externos dependerán de la API publicada, no de clases internas del Core.

## 3. Ciclo de vida de módulos

Estados: DISCOVERED, VALIDATED, ENABLED, DISABLED y FAILED.

Secuencia actual del coordinador API:
1. El adaptador registra los módulos disponibles.
2. Validar ID, SemVer, plataforma y rango de Core API.
3. Comprobar dependencias obligatorias y rangos de versión.
4. Resolver orden topológico y rechazar ciclos.
5. Habilitar dependencias antes que los módulos que las consumen.
6. Permitir el registro incremental de un nuevo módulo sin volver a habilitar módulos activos.
7. Si falla un `onEnable`, marcar el módulo que falló como FAILED y deshabilitar en orden inverso los módulos que se habilitaron en esa operación.
8. Al desregistrar un módulo activo, deshabilitarlo primero; no permitir quitarlo mientras otro módulo registrado dependa de él.
9. Al apagar normalmente, deshabilitar en orden inverso.

No se promete hot-reload de JAR. El gestor no escanea directorios ni carga código externo dinámicamente. El registro se hace explícitamente desde plugins Paper dependientes o mods Fabric cliente dependientes.

## 4. Límites de responsabilidad

El Core no incluirá economía, razas, clases, inventarios personalizados, NPCs, misiones ni forja como sistemas completos. Esos serán módulos independientes.

El Core sí ofrece contratos comunes, registro de módulos, protocolo de transporte y servicios compartidos que se incorporarán de forma gradual y explícita.
