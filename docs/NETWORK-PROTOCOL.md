# Protocolo de red Paper–Fabric

Estado: diseño inicial; los payload IDs y esquemas se congelarán antes de la primera versión interoperable.

## 1. Transporte

Para Paper se utilizarán los mecanismos de plugin messaging compatibles con la versión objetivo. El transporte de Paper viaja asociado a la conexión de un jugador; no es un bus entre servidores.

En Fabric se utilizará el sistema de Custom Payloads de la versión objetivo.

El módulo de protocolo define los identificadores y esquemas sin depender de las APIs de transporte.

## 2. Handshake

Flujo:
1. Cliente anuncia protocolo y versión del mod.
2. Servidor responde con versión de protocolo admitida, capacidades y versión del Core.
3. Si hay incompatibilidad obligatoria, el servidor rechaza las funciones AETHERIUM incompatibles y devuelve un motivo legible.
4. Solo después se habilitan los mensajes de aplicación.

## 3. Mensajes iniciales propuestos

- `aetherium:hello`: anuncio inicial del cliente.
- `aetherium:handshake`: negociación de versión/capacidades.
- `aetherium:player_snapshot`: estado visible autorizado para el jugador.
- `aetherium:ui_action`: solicitud de acción de interfaz.
- `aetherium:sync_response`: respuesta del servidor.

Los nombres son provisionales hasta que se fijen los codecs y registros exactos para Fabric 1.21.4.

## 4. Reglas obligatorias

- Cada mensaje lleva versión de protocolo.
- Validar tamaño máximo, campos obligatorios y valores permitidos.
- Rechazar mensajes desconocidos o malformados de forma segura.
- Aplicar límites de frecuencia a solicitudes del cliente.
- El servidor comprueba permisos, estado, distancia y requisitos de cada acción.
- El cliente no puede declarar como verdadero dinero, inventario, progreso o recompensas.
- No enviar secretos ni datos de otros jugadores que el destinatario no deba conocer.

## 5. Compatibilidad

La compatibilidad se negocia explícitamente. No asumir que una versión del mod funciona solo porque Minecraft coincide.
