# AETHERIUM-CORE 0.3.0

Base modular universal para todo el ecosistema AETHERIUM: plugins Paper, mods Fabric, herramientas de cliente y manifiestos de recursos (resource packs, modelos, texturas, sonidos e idiomas).

## Plataforma objetivo
- Minecraft Java 1.21.4
- Java 21
- Plugin Paper para el servidor
- Mod puente Fabric exclusivo del cliente
- Contratos compartidos independientes del código específico de cada plataforma

## Módulos internos del Core
| Módulo | Función |
| --- | --- |
| `aetherium-api` | Contratos neutrales, registro y ciclo de vida de módulos |
| `aetherium-protocol` | Versión, envoltura y validación de paquetes compartidos |
| `aetherium-core-paper` | Plugin Paper y extremo de transporte del servidor |
| `aetherium-fabric` | Mod Fabric y extremo de transporte del cliente |

Estos cuatro proyectos son piezas internas del Core. Los plugins y mods de juego se mantienen como repositorios independientes y se integran mediante APIs y contratos versionados.

## Registro universal de proyectos
Cada proyecto AETHERIUM debe declarar un manifiesto `aetherium-project.yml` con su identificador, tipo, versión, plataformas, versión mínima de Core, dependencias, capacidades y recursos. El esquema normativo está en `schemas/aetherium-project.schema.json`; la guía está en `docs/UNIVERSAL-PROJECTS.md` y `docs/MODULE-INTEGRATION-CONTRACTS.md`.

El registro de metadatos no ejecuta código ni instala módulos automáticamente. Las dependencias de código deben declararse en el sistema de paquetes/loader correspondiente. Los resource packs son recursos declarativos y nunca se tratan como código ejecutable.

## Compilación y verificación
Requiere JDK 21 y Gradle 8.12.1.

\`\`\`bash
gradle clean build verifyDistributables --no-daemon
\`\`\`

GitHub Actions compila, ejecuta pruebas y comprueba el contenido de los JAR Paper y Fabric. Una compilación de CI no sustituye una prueba en un servidor y cliente Minecraft reales.

## Estado de implementación
- Implementados: estructura multi-módulo, handshake inicial Paper-Fabric, codec binario acotado, gestor API con compatibilidad SemVer, registro incremental, rollback y desregistro seguro.
- Mejorado en 0.3.0: Paper y Fabric obtienen la versión del API desde sus metadatos reales; se elimina la versión Fabric hardcodeada.
- Añadido en 0.2.0: contrato y esquema de manifiesto universal para plugins, mods y paquetes de recursos.
- Añadido en 0.3.0: contratos de integración entre dominios AETHERIUM, autoridad Paper, cliente Fabric pasivo y límites de seguridad para IA.
- Pendiente: registro runtime de manifiestos, negociación ampliada de capacidades, publicación Maven pública y pruebas de conexión reales.
- No se habilita carga arbitraria de JARs ni ejecución de código desde resource packs.

Consulta `docs/MULTI-ACCOUNT-SETUP.md` para conectar repositorios alojados en varias cuentas GitHub. También consulta `docs/ARCHITECTURE.md`, `docs/API-CONTRACTS.md`, `docs/REGISTERING-MODULES.md`, `docs/NETWORK-PROTOCOL.md`, `docs/MODULE-DEPENDENCIES.md`, `docs/COMPATIBILITY.md` y `docs/UNIVERSAL-PROJECTS.md`.
