# AETHERIUM-CORE

Base modular para la plataforma AETHERIUM.

## Plataforma objetivo
- Minecraft Java 1.21.4
- Java 21
- Plugin Paper para el servidor
- Mod puente Fabric exclusivo del cliente
- Sin dependencia obligatoria de GeckoLib ni bibliotecas visuales

## Módulos
| Módulo | Función |
| --- | --- |
| `aetherium-api` | Contratos neutrales, registro y ciclo de vida de módulos |
| `aetherium-protocol` | Versión, envoltura y validación de paquetes compartidos |
| `aetherium-core-paper` | Plugin Paper y extremo de transporte del servidor |
| `aetherium-fabric` | Mod Fabric y extremo de transporte del cliente |

## Compilación
Requiere JDK 21 y Gradle 8.12.1.

```bash
gradle build
```

GitHub Actions ejecuta compilación y pruebas automatizadas en cada push y pull request hacia `main`.

## Estado de implementación
- Implementados: estructura multi-módulo, handshake inicial Paper-Fabric, codec binario acotado, gestor API de módulos y pruebas unitarias para codec y ciclo de vida.
- Pendiente: integración del gestor con el arranque real de Paper/Fabric, negociación ampliada de capacidades, pruebas de conexión en servidor real y publicación Maven pública.
- Las pruebas de CI no sustituyen una prueba dentro de un servidor Minecraft real.

Consulta [arquitectura](docs/ARCHITECTURE.md), [contratos API](docs/API-CONTRACTS.md), [protocolo](docs/NETWORK-PROTOCOL.md), [dependencias](docs/MODULE-DEPENDENCIES.md) y [compatibilidad](docs/COMPATIBILITY.md).
