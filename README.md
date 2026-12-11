# AETHERIUM-CORE

Base modular para la plataforma AETHERIUM.

## Plataforma objetivo
- Minecraft Java 1.21.4
- Java 21
- Plugin Paper para el servidor
- Mod puente Fabric exclusivo del cliente
- Sin dependencia obligatoria de GeckoLib ni bibliotecas visuales

## Módulos internos del Core
| Módulo | Función |
| --- | --- |
| `aetherium-api` | Contratos neutrales, registro y ciclo de vida de módulos |
| `aetherium-protocol` | Versión, envoltura y validación de paquetes compartidos |
| `aetherium-core-paper` | Plugin Paper y extremo de transporte del servidor |
| `aetherium-fabric` | Mod Fabric y extremo de transporte del cliente |

Estos cuatro proyectos son las piezas internas del Core, no los futuros plugins de juego. Economía, Razas, Clases, Forja, NPCs y los demás sistemas todavía no están creados.

## Compilación y verificación
Requiere JDK 21 y Gradle 8.12.1.

```bash
gradle build verifyDistributables --no-daemon
```

GitHub Actions compila, ejecuta pruebas y comprueba que las bibliotecas compartidas estén incluidas en los JAR distribuibles de Paper y Fabric.

## Estado de implementación
- Implementados: estructura multi-módulo, handshake inicial Paper-Fabric, codec binario acotado, gestor API con compatibilidad SemVer, registro incremental, rollback y desregistro seguro.
- Integración inicial: Paper expone el gestor a plugins dependientes; Fabric expone el gestor a mods cliente dependientes.
- Verificado por CI: contenido interno de los JAR Paper y Fabric.
- Pendiente: publicación Maven pública, negociación ampliada de capacidades y pruebas de conexión en servidor/cliente reales.
- No se han creado aún módulos de juego independientes.
- Las pruebas de CI no sustituyen una prueba dentro de un servidor Minecraft real.

Consulta [arquitectura](docs/ARCHITECTURE.md), [contratos API](docs/API-CONTRACTS.md), [registro de módulos externos](docs/REGISTERING-MODULES.md), [protocolo](docs/NETWORK-PROTOCOL.md), [dependencias](docs/MODULE-DEPENDENCIES.md) y [compatibilidad](docs/COMPATIBILITY.md).

## Sistemas de mundo AETHERIUM (en desarrollo)
- `aetherium-worlds-paper`: módulo Paper independiente para biomas virtuales, bloques con identidad propia, ítems, drops e interacciones.
- Configuración inicial: 3 perfiles de bioma, 8 bloques, 8 ítems y 4 interacciones.
- Arquitectura híbrida: Paper conserva la autoridad; Fabric cliente + resource pack presentan los recursos personalizados.
- Importante: en Paper los biomas/bloques se emulan mediante perfiles y estados carrier; no son IDs nativos nuevos del registry de Minecraft.
- Estado actual: bootstrap y validación de configuración 0.1. La paleta, colocación/rotura, drops, generación y sincronización todavía deben implementarse y probarse.
