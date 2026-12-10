# Matriz de compatibilidad

## Objetivo inicial

| Elemento | Objetivo |
|---|---|
| Minecraft servidor | 1.21.4 |
| Paper | Línea compatible con 1.21.4 |
| Minecraft cliente | 1.21.4 |
| Loader cliente | Fabric |
| Java | 21 |
| Core API | 0.1.x |
| Protocolo | 1 |

## Política

- Fijar versiones exactas de dependencias y plugins de Gradle.
- No declarar compatibilidad con versiones no probadas.
- CI compila API, protocolo, Paper y Fabric por separado.
- Las pruebas de integración verifican handshake, payloads inválidos y desconexiones.
- Toda publicación incluye matriz de versiones probadas.

## Estado

La matriz es el objetivo de diseño, no una certificación de compatibilidad. La primera release solo se marcará compatible cuando CI y las pruebas en servidor/cliente reales pasen.
