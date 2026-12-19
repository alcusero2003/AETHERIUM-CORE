# Matriz de compatibilidad

## Objetivo de CORE 0.4.0

| Elemento | Objetivo |
|---|---|
| Minecraft servidor | 1.21.4 |
| Paper | Línea compatible con 1.21.4 |
| Minecraft cliente | 1.21.4 |
| Loader cliente | Fabric |
| Java | 21 |
| Core API | 0.4.x |
| Protocolo Paper–Fabric | 1.x |

## Política
- Fijar versiones exactas de dependencias y plugins de Gradle.
- No declarar compatibilidad con versiones no probadas.
- CI compila API, protocolo, Paper y Fabric por separado.
- Las pruebas de integración verifican handshake, payloads inválidos y desconexiones.
- Los módulos externos registran su rango de Core API y se mantienen independientes si CORE falta.
- Cada publicación debe indicar versiones de módulos probadas en CI y, cuando existan, pruebas en servidor/cliente reales.

## Estado
La matriz describe los objetivos de esta release, no certifica por sí sola el runtime de todos los módulos. Un módulo solo se declara conectado después de compilar su adaptador y verificar su registro en Paper o Fabric.
