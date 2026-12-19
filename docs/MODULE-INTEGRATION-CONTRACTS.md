# Contratos de integración de módulos AETHERIUM

Estado: contrato de arquitectura 0.3.0, actualizado para la conexión Paper entre CORE y AI.

## Autoridad y límites
- Paper 1.21.4 es la autoridad de dinero, inventarios, daño, combate, progresión, permisos, diplomacia, NPC y persistencia.
- Fabric 1.21.4 presenta UI, modelos, animaciones, partículas y efectos; nunca decide recompensas, saldos, daño o resultados.
- Los módulos se integran mediante contratos versionados y adaptadores opcionales, no por clases internas.
- AETHERIUM-AI aporta análisis y planificación; no recibe autoridad implícita para ejecutar cambios.
- El adaptador Paper de AI publica `io.aetherium.ai.api.AiService` en Bukkit ServicesManager. CORE lo descubre usando el classloader del plugin, sin enlazar ni duplicar clases AI.
- La ausencia, desactivación o incompatibilidad de AI nunca impide el arranque de CORE.
- Los resource packs son datos pasivos; nunca ejecutan código.
- UUID identifica jugadores; IDs namespaced identifican entidades, civilizaciones, portales y Grietas.

## Módulos propietarios
| Dominio | Repositorio propietario |
|---|---|
| Cuentas AC, transacciones, bancos y mercado | AETHERIUM-ECONOMY-AC |
| Portales permanentes y ciclo de vida de conexiones | AETHERIUM-PORTALES-DEL-MUNDO- |
| Grietas, tiempo, encuentros, puntuación y botín | AETHERIUM-GRIETAS |
| Entidades divinas, Caída Divina, memoria y pactos | AETHERIUM-DIVINIDADES- |
| Población, asentamientos, diplomacia y guerras | AETHERIUM-CIVILIZATIONS |
| Entidades NPC materializadas, combate y formaciones | Aetherium-NPC-LIFE |
| Razas, clases, habilidades y perfiles | AETHERIUM-CHARACTERS |
| UI, chat, HUD, notificaciones y efectos de mundo | AETHERIUM-VISUALS |
| Motor de IA, planificación, memoria, proveedores y seguridad de IA | AETHERIUM-AI |
| Modelos 3D, animación y FX avanzados | Aetherium-3D |

## Flujo de consulta Paper
1. Un jugador con permiso `aetherium.ai.use` ejecuta `/aetherium ai analyze <consulta>`.
2. CORE construye una solicitud con UUID del actor, alcance `server:<nombre>` y contexto limitado a nombre/versión del servidor y cantidad de jugadores conectados.
3. CORE resuelve el servicio AI opcional sin dependencia estática entre classloaders.
4. AI procesa de forma local y asíncrona; el adaptador actual permite solo `ANALYZE` y el motor solo ejecuta herramientas de lectura.
5. CORE entrega el resultado al emisor en el hilo principal de Paper.
6. Si AI falta o devuelve error, CORE informa fallo controlado y continúa funcionando.

## Contratos de eventos objetivo
- `aetherium:economy/balance_changed`: UUID, saldo anterior/nuevo y motivo auditado; nunca aceptar saldo propuesto por cliente.
- `aetherium:portal/created`, `portal/expired`, `portal/traversed`: ID, origen, destino, lifecycle y timestamp.
- `aetherium:rift/opened`, `rift/score_changed`, `rift/completed`, `rift/expired`: ID de Grieta y estado de encuentro.
- `aetherium:divinity/observed`, `divinity/fallen`, `divinity/recovery_updated`, `divinity/restored`: ID de entidad y estado. No existe evento `divinity/permadeath`.
- `aetherium:divinity/private_invitation` y `private_invitation_accepted`: la pestaña privada solo se habilita tras aceptación del jugador.
- `aetherium:civilization/snapshot`, `civilization/migration`, `civilization/diplomacy_changed`, `civilization/war_changed`, `civilization/territory_changed`: snapshots autorizados, no objetos mutables.
- `aetherium:npc/state_changed`: identidad, profesión, ubicación lógica y disponibilidad de entidad cargada.

## Reglas de seguridad
- El cliente Fabric nunca puede fijar dinero, población, favor divino, puntos de Grieta, autoridad o resultado de guerra.
- El servidor valida permisos y pertenencia a cada conversación.
- Chat universal de divinidades: solo entidades pueden publicar; jugadores reciben únicamente mensajes públicos autorizados.
- Chat privado de entidad: exige invitación y aceptación explícita.
- Cambios económicos y ofrendas deben ser transaccionales; un objeto se consume una sola vez.
- La caída divina preserva identidad y memoria; el estado solo puede ser activo, caída o recuperación.
- Los ciclos de civilizaciones y NPC lejanos son agregados/event-driven; no ejecutar IA completa por NPC cada tick.
- El adaptador AI usa auditoría en memoria en esta etapa; antes de producción debe sustituirse por almacenamiento duradero protegido.
- Ninguna consulta AI de esta fase modifica mundo, inventarios, dinero, permisos, archivos o estados de módulos.

## Versionado
- API neutral: SemVer independiente de los plugins.
- Payloads de red: incluir versión de protocolo y rechazar payloads incompatibles.
- Cambios incompatibles requieren versión mayor y adaptador temporal cuando sea posible.
