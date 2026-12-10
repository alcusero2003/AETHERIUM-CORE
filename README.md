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
| `aetherium-api` | Contratos neutrales a la plataforma |
| `aetherium-protocol` | Versión y envoltura de paquetes compartida |
| `aetherium-core-paper` | Plugin Paper y extremo de transporte del servidor |
| `aetherium-fabric` | Mod Fabric y extremo de transporte del cliente |

## Compilación
Requiere JDK 21 y Gradle 8.12.1.

```bash
gradle build
```

Los JAR se generan en `build/libs/` dentro de cada módulo:
- `aetherium-core-paper/build/libs/`: plugin para Paper.
- `aetherium-fabric/build/libs/`: mod cliente Fabric.
- `aetherium-api/build/libs/`: biblioteca API.
- `aetherium-protocol/build/libs/`: biblioteca de protocolo.

GitHub Actions ejecuta la misma compilación en cada push y pull request hacia `main`.

## Estado de implementación
Esta es la primera estructura compilable. El plugin Paper registra un canal de mensajes con control de tamaño y el mod Fabric se inicializa en el cliente. El handshake, los codificadores de paquetes, el registro de módulos y la publicación Maven todavía no están implementados.

Consulta [arquitectura](docs/ARCHITECTURE.md), [contratos API](docs/API-CONTRACTS.md), [protocolo](docs/NETWORK-PROTOCOL.md), [dependencias](docs/MODULE-DEPENDENCIES.md) y [compatibilidad](docs/COMPATIBILITY.md).
