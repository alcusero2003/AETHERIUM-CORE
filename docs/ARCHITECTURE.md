# Arquitectura de AETHERIUM-CORE

## 1. Capas

### API común
Contiene interfaces, identificadores, eventos y DTOs Java neutrales. No importa Bukkit, Paper, Fabric Loader ni Minecraft internals.

### Implementación Paper
Plugin que implementa los servicios, gestiona el ciclo de vida de módulos, valida operaciones y mantiene la autoridad del estado del juego.

### Protocolo
Define identificadores de mensajes, versión del protocolo, límites y modelos de intercambio. No contiene lógica de juego.

### Cliente Fabric
Gestiona el handshake, decodifica snapshots autorizados y presenta HUD/pantallas. Toda acción sensible vuelve al servidor para validación.

### Resource pack
Proyecto separado. Contiene texturas, modelos, sonidos y recursos; no implementa reglas ni autoridad de juego.

## 2. Dependencias permitidas

- `aetherium-api` no depende de plataformas.
- `aetherium-protocol` no depende de Paper ni Fabric.
- `aetherium-core-paper` depende de API y protocolo, además de Paper API.
- `aetherium-fabric` depende de protocolo, Fabric Loader y Fabric API.
- Los módulos externos dependen de la API publicada, no de clases internas del Core.

## 3. Ciclo de vida de módulos

Estados previstos: DISCOVERED, VALIDATED, ENABLED, DISABLED y FAILED.

Secuencia:
1. Descubrir descriptor.
2. Validar identificador, versión y plataforma.
3. Comprobar dependencias obligatorias y rangos compatibles.
4. Resolver orden de inicialización.
5. Inicializar y habilitar.
6. Si falla un módulo opcional, aislarlo y registrar el error.
7. Al apagar, deshabilitar en orden inverso.

No se promete hot-reload en la primera versión. El ciclo inicial será carga y descarga controlada durante el ciclo de vida del servidor.

## 4. Límites de responsabilidad

El Core no incluirá economía, razas, clases, inventarios personalizados, NPCs, misiones ni forja como sistemas completos. Esos serán módulos independientes.

El Core sí ofrece servicios comunes: registro de módulos, eventos, identidad de jugador, configuración, diagnóstico y transporte de mensajes.
