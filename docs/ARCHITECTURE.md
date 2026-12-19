# Arquitectura de AETHERIUM-CORE

## 1. Capas

### API común
Contiene interfaces, identificadores, eventos y DTOs Java neutrales. No importa Bukkit, Paper, Fabric Loader ni internals de Minecraft.

### Implementación Paper
Plugin que implementa transporte y registro para runtime PAPER. Publica `ModuleRegistry` mediante Bukkit ServicesManager. Los plugins externos detectan CORE como dependencia opcional y registran su descriptor si está presente.

### Protocolo
Define identificadores de mensajes, versión, límites y modelos de intercambio. No contiene lógica de juego.

### Cliente Fabric
Gestiona handshake y transporte del cliente. Los mods externos recomiendan CORE de forma opcional y registran su módulo desde el entrypoint cliente cuando está instalado. Toda acción sensible vuelve al servidor para validación.

### Resource packs
Son datos pasivos: texturas, modelos, sonidos y metadatos. No implementan código, lógica ni permisos.

## 2. Dependencias permitidas
- `aetherium-api` no depende de plataformas.
- `aetherium-protocol` depende de API, no de Paper ni Fabric.
- `aetherium-core-paper` depende de API y protocolo, además de Paper API.
- `aetherium-fabric` depende de API/protocolo y Fabric Loader/Fabric API.
- Los módulos externos no empaquetan copias de las clases compartidas de CORE.
- CORE es opcional para los módulos de juego; cada proyecto conserva modo independiente.

## 3. Ciclo de vida de módulos
Estados: DISCOVERED, VALIDATED, ENABLED, DISABLED y FAILED.

1. El adaptador registra explícitamente el módulo.
2. Se valida ID, SemVer, plataforma y rango de Core API.
3. Se comprueban dependencias y rangos.
4. Se resuelve orden topológico y se rechazan ciclos.
5. Se habilitan dependencias antes que consumidores.
6. El registro incremental no vuelve a activar módulos ya activos.
7. Si falla un `onEnable`, se revierte la operación.
8. Al desregistrar, el módulo se deshabilita primero y no se elimina si otro módulo depende de él.
9. Al apagar normalmente, se deshabilita en orden inverso.

No hay hot reload de JAR ni carga dinámica de código externo. El registro es explícito.

## 4. Límites de responsabilidad
CORE no absorbe economía, razas, clases, inventarios personalizados, NPCs, misiones ni forja como sistemas completos. Esos dominios permanecen en sus repositorios propietarios.

CORE ofrece contratos comunes, registro de módulos, protocolo y diagnóstico del ecosistema.
