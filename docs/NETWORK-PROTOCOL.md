# Protocolo de red Paper–Fabric

Estado: handshake y negociación de módulos implementados en protocolo 1.1.

## 1. Transporte
- Paper registra el canal de plugin messaging `aetherium:main`.
- Fabric 1.21.4 registra el Custom Payload de juego con el mismo identificador.
- El canal viaja asociado a la conexión de cada jugador; no es un bus entre servidores.
- El transporte solo envuelve bytes. El formato compartido vive en `aetherium-protocol`.

## 2. Sobre binario
| Campo | Tamaño | Descripción |
|---|---:|---|
| Magic | 4 bytes | ASCII `AETH` |
| Major | 1 byte | Versión mayor |
| Minor | 1 byte | Versión menor |
| Type | 1 byte | Identificador estable |
| Length | 4 bytes | Longitud del payload |
| Payload | variable | Datos específicos |

Límite del payload: 16 KiB. Se rechazan tamaños inconsistentes, cabeceras inválidas y tipos desconocidos.

## 3. Handshake y registro de módulos
1. Fabric envía `HELLO` (tipo 1) con protocolo 1.1.
2. Paper valida cabecera, tamaño y versión mayor; aplica límite de frecuencia por jugador.
3. Paper responde `HANDSHAKE` (tipo 2).
4. Tras recibirlo, Fabric envía `MODULES_ANNOUNCE` (tipo 6) con los IDs y versiones de los módulos cliente registrados localmente.
5. Paper valida y guarda esa lista como metadatos informativos de esa conexión.
6. Paper responde `MODULES_ACK` (tipo 7) con los módulos Paper disponibles en el servidor.
7. Fabric expone el resultado para que la UI pueda ocultar o mostrar funciones compatibles.

El registro del cliente nunca otorga permisos ni autoridad. Los IDs anunciados por Fabric son una declaración del cliente y no prueban que el servidor tenga un módulo o que el jugador pueda ejecutar acciones.

## 4. Tipos de mensaje
- `HELLO` (1): anuncio inicial del cliente.
- `HANDSHAKE` (2): respuesta del servidor.
- `PLAYER_SNAPSHOT` (3): reservado.
- `UI_ACTION` (4): reservado.
- `SYNC_RESPONSE` (5): reservado.
- `MODULES_ANNOUNCE` (6): módulos cliente presentes.
- `MODULES_ACK` (7): módulos Paper registrados en servidor.

La lista de módulos está limitada a 64 entradas; IDs y versiones se validan, los duplicados se rechazan y el payload está acotado.

## 5. Compatibilidad
- La versión mayor 1 se mantiene compatible: clientes antiguos pueden completar el handshake y simplemente no anuncian módulos.
- Un servidor antiguo puede ignorar los nuevos tipos 6 y 7; la conexión básica sigue funcionando.
- Los clientes y servidores comparan la versión mayor y no dependen de que coincida la versión menor.
- Al desconectarse, se elimina el registro de módulos del jugador.

## 6. Seguridad
- La lista de módulos cliente solo sirve para presentación y negociación de capacidades.
- Paper sigue siendo autoridad sobre dinero, inventario, progreso, daño y recompensas.
- Rechazar mensajes desconocidos, malformados, duplicados o fuera de límite.
- Aplicar límites de frecuencia a solicitudes del cliente.
- No enviar secretos ni datos de otros jugadores que el destinatario no deba conocer.
