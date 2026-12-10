# Protocolo de red Paper–Fabric

Estado: handshake mínimo implementado; los mensajes de aplicación siguen pendientes.

## 1. Transporte

- Paper registra el canal de plugin messaging `aetherium:main`.
- Fabric 1.21.4 registra un Custom Payload de juego con el mismo identificador.
- El canal viaja asociado a la conexión de cada jugador; no es un bus entre servidores.
- El transporte solo envuelve bytes. El formato compartido vive en `aetherium-protocol`.

## 2. Sobre binario

Cada mensaje utiliza el mismo sobre binario:

| Campo | Tamaño | Descripción |
| --- | ---: | --- |
| Magic | 4 bytes | ASCII `AETH` |
| Major | 1 byte | Versión mayor del protocolo |
| Minor | 1 byte | Versión menor del protocolo |
| Type | 1 byte | Identificador estable del mensaje |
| Length | 4 bytes | Longitud del payload |
| Payload | variable | Datos específicos del mensaje |

Límite actual del payload: 16 KiB. Se rechazan tamaños inconsistentes, cabeceras inválidas y tipos desconocidos.

## 3. Handshake implementado

1. Al entrar al mundo, Fabric envía `HELLO` con protocolo 1.0.
2. Paper valida cabecera, tamaño, tipo y versión mayor.
3. Paper limita la frecuencia de HELLO por jugador y responde `HANDSHAKE`.
4. Fabric marca la conexión como compatible al recibir una respuesta válida.
5. Al desconectarse, Fabric borra el estado del handshake.

El handshake confirma compatibilidad básica del protocolo; todavía no autentica módulos externos ni negocia capacidades.

## 4. Tipos reservados

- `HELLO` (1): anuncio inicial del cliente.
- `HANDSHAKE` (2): respuesta del servidor.
- `PLAYER_SNAPSHOT` (3): reservado para estado visible autorizado.
- `UI_ACTION` (4): reservado para solicitudes de interfaz.
- `SYNC_RESPONSE` (5): reservado para respuestas de sincronización.

Los tipos 3–5 no están habilitados todavía.

## 5. Reglas de seguridad

- El servidor es la autoridad sobre dinero, inventario, progreso y recompensas.
- Rechazar mensajes desconocidos, malformados o fuera de límite.
- Aplicar límites de frecuencia a solicitudes del cliente.
- Cada acción futura debe validar permisos, estado, distancia y requisitos en Paper.
- No enviar secretos ni datos de otros jugadores que el destinatario no deba conocer.
