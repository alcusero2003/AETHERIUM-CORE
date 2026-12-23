# AETHERIUM-CORE 0.4.0

Centro de conexión modular del ecosistema AETHERIUM para Minecraft Java 1.21.4, Paper, Fabric y Java 21.

## Responsabilidades
- Registro y ciclo de vida de módulos Paper y Fabric.
- Validación de IDs, versiones SemVer, plataformas y dependencias.
- Descubrimiento de módulos registrados y diagnóstico con `/aetherium modules`.
- Protocolo común Paper–Fabric con handshake y negociación de módulos (1.1).
- Integración opcional con AETHERIUM-AI.
- Contratos y manifiesto del ecosistema para plugins, mods cliente y resource packs.

CORE coordina los módulos; no absorbe sus sistemas de juego. Cada proyecto conserva sus propias funciones y su autoridad.

## Proyectos conectables

| Proyecto | Plataforma | ID de módulo |
|---|---|---|
| AETHERIUM-WORLDS | Paper + Fabric | `aetherium:worlds` |
| AETHERIUM-MOTD | Paper | `aetherium:motd` |
| AETHERIUM-CHARACTERS | Paper | `aetherium:characters` |
| AETHERIUM NPC LIFE | Paper | `aetherium:npc-life` |
| AETHERIUM-ENTIDADES | Paper + Fabric | `aetherium:entities` |
| AETHERIUM-VISUAL (nuevo) | Fabric client | `aetherium:visuals` |
| AETHERIUM-3D | Fabric client | `aetherium:threed` |
| AETHERIUM-AI | Paper service | `aetherium:ai` |
| AETHERIUM-ECONOMY-AC | Paper | `aetherium:economy` |
| AETHERIUM-DIVINIDADES | Paper | `aetherium:divinities` |
| AETHERIUM-GRIETAS | Paper | `aetherium:rifts` |
| AETHERIUM-PORTALES-DEL-MUNDO | Paper | `aetherium:portals` |
| AETHERIUM-CIVILIZATIONS | Paper | `aetherium:civilizations` |
| AETHERIUM-solo-leveling | Paper | `aetherium:solo-leveling` |
| Skill-Forge (Yuri; único repositorio autorizado) | Paper | `aetherium:skill-forge` |

El catálogo completo está en `aetherium-ecosystem.yml`. La presencia en el catálogo identifica un módulo objetivo; solo se considera conectado en runtime cuando su adaptador se registra correctamente. Los repositorios vacíos o con plataforma no verificada permanecen marcados como pendientes.

## Integración Paper
Los plugins de módulo detectan CORE de forma opcional, obtienen `ModuleRegistry` desde Bukkit ServicesManager, registran un `AetheriumModule` y lo desregistran al apagarse. CORE expone el registro a través de `ModuleRegistry`; el ciclo de vida valida dependencias y evita ciclos. Los módulos siguen funcionando en modo independiente si CORE no está instalado.

## Integración Fabric
Los mods cliente detectan el mod `aetherium` de forma opcional y registran su módulo mediante `AetheriumFabricClient.registerModule(...)`. Se limitan a presentación y solicitudes; Paper conserva autoridad sobre el estado del juego. El cliente sigue funcionando sin CORE.

## Protocolo
- Canal común: `aetherium:main`.
- Handshake Paper–Fabric versionado.
- Sobre binario acotado, validación de cabecera y payload.
- Los mensajes de aplicación requieren tipos y DTOs versionados; no se aceptan acciones sensibles sin validación Paper.

## Comandos
- `/aetherium status`: estado de CORE, AI y cantidad de módulos Paper registrados.
- `/aetherium modules`: lista módulos Paper registrados y su estado.
- `/aetherium ai analyze <consulta>`: análisis local opcional de solo lectura.

## Seguridad y autoridad
- Paper es la autoridad de dinero, inventarios, daño, combate, progresión, permisos, NPC y persistencia.
- Fabric presenta HUD, menús, modelos, animaciones y efectos.
- Resource packs son datos pasivos y nunca ejecutan código.
- Módulos opcionales ausentes o incompatibles no deben impedir el arranque del resto.
- No se escanean carpetas ni se cargan JAR arbitrarios; el registro es explícito.
- IA analiza y recomienda; no ejecuta acciones sensibles sin autorización independiente.

## Compilación
Requiere JDK 21 y Gradle 8.12.1:

```bash
gradle clean build verifyDistributables --no-daemon
```

GitHub Actions compila y prueba los módulos Paper/Fabric y verifica los JAR. La CI no sustituye una prueba en un servidor y cliente Minecraft reales.
