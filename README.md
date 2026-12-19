# AETHERIUM-CORE 0.3.0

Base modular universal para todo el ecosistema AETHERIUM: plugins Paper, mods Fabric, herramientas de cliente y manifiestos de recursos.

## Plataforma
- Minecraft Java 1.21.4
- Java 21
- Plugin Paper para el servidor
- Mod puente Fabric para el cliente
- Contratos compartidos independientes de las plataformas

## Módulos internos
| Módulo | Función |
| --- | --- |
| `aetherium-api` | Contratos neutrales, registro y ciclo de vida de módulos |
| `aetherium-protocol` | Versión, envoltura y validación de paquetes |
| `aetherium-core-paper` | Plugin Paper y transporte del servidor |
| `aetherium-fabric` | Mod Fabric y transporte del cliente |

Los plugins y mods de juego siguen en repositorios independientes y se integran mediante APIs y contratos versionados.

## Integración AETHERIUM-AI 0.3.0
CORE detecta opcionalmente el plugin `AetheriumAI` mediante Bukkit ServicesManager y un puente compatible con classloaders separados. No empaqueta ni duplica las clases AI.
- `/aetherium status`: muestra versión de CORE y estado de detección de AI.
- `/aetherium ai analyze <consulta>`: envía una solicitud local de solo lectura a AI.
- Permiso `aetherium.ai.use`: por defecto, operadores.
- Si AI no está instalado o falla, CORE arranca y funciona de forma independiente.

El contexto expuesto a AI se limita al nombre/versión del servidor y cantidad de jugadores conectados. La IA solo puede analizar; no modifica mundo, inventarios, economía, permisos ni archivos. La auditoría de esta fase es en memoria y deberá migrarse a almacenamiento duradero antes de producción.

## Autoridad y seguridad
- Paper es la autoridad de dinero, inventarios, daño, combate, progresión, permisos, diplomacia, NPC y persistencia.
- Fabric presenta UI, modelos, animaciones y efectos; no decide resultados del servidor.
- Los resource packs son datos pasivos y nunca ejecutan código.
- La falta de un módulo opcional no debe impedir el arranque de los demás.

## Compilación y verificación
Requiere JDK 21 y Gradle 8.12.1.

```bash
gradle clean build verifyDistributables --no-daemon
```

GitHub Actions compila, ejecuta pruebas y comprueba el contenido de los JAR Paper y Fabric. La compilación CI no sustituye una prueba en un servidor y cliente Minecraft reales.

## Estado
- Implementados: estructura multi-módulo, handshake Paper-Fabric, codec binario acotado, gestor API con compatibilidad SemVer, registro incremental, rollback y desregistro seguro.
- 0.3.0: detección del servicio AI opcional, comando de estado y análisis local de solo lectura desde Paper.
- Pendiente: prueba de integración en servidor real, registro runtime de manifiestos, negociación ampliada de capacidades y publicación Maven pública.
- No se habilita carga arbitraria de JARs ni ejecución de código desde resource packs.

Consulta `docs/MODULE-INTEGRATION-CONTRACTS.md`, `docs/ARCHITECTURE.md`, `docs/API-CONTRACTS.md`, `docs/REGISTERING-MODULES.md`, `docs/NETWORK-PROTOCOL.md`, `docs/MODULE-DEPENDENCIES.md`, `docs/COMPATIBILITY.md` y `docs/UNIVERSAL-PROJECTS.md`.
