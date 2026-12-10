# AETHERIUM-CORE

Núcleo modular para AETHERIUM sobre Minecraft 1.21.4.

## Objetivo

Proporcionar contratos estables y servicios compartidos para módulos Paper independientes y un cliente Fabric. Los módulos pueden vivir en repositorios y cuentas GitHub diferentes: la integración se realiza mediante artefactos versionados y contratos, nunca mediante rutas o propietarios de repositorios.

## Arquitectura

- `aetherium-api`: contratos Java públicos, sin dependencias de Paper ni Fabric.
- `aetherium-protocol`: identificadores y modelos de mensajes compartidos.
- `aetherium-core-paper`: implementación del núcleo como plugin Paper.
- `aetherium-fabric`: puente y presentación del lado cliente Fabric.
- `docs/`: arquitectura, contratos, protocolo, dependencias y compatibilidad.

## Plataforma objetivo

- Minecraft: 1.21.4
- Java: 21
- Servidor: Paper 1.21.4
- Cliente: Fabric para Minecraft 1.21.4

Las versiones exactas de Gradle, Paper API, Fabric Loader, Fabric API y mappings se fijarán en los archivos de compilación y se verificarán en CI antes de publicar una versión.

## Principios

1. El servidor es la autoridad sobre el estado del juego.
2. El cliente presenta información y envía solicitudes; no concede recompensas ni modifica datos oficiales.
3. La API pública no expone clases internas de Paper ni de Fabric.
4. Los módulos declaran dependencias por identificador y rango de versiones.
5. Las integraciones opcionales no deben impedir que el Core arranque.
6. Ningún módulo requiere conocer la cuenta o URL GitHub de otro módulo.
7. El resource pack es un artefacto independiente y no contiene lógica del servidor.

## Estado

Etapa de diseño de contratos. No hay todavía una versión compilada ni publicada.

Consulta `docs/` antes de integrar módulos externos.
