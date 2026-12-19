# Integración universal del ecosistema — CORE 0.4.0

## Objetivo
CORE ofrece un punto común de registro para plugins Paper y mods cliente Fabric. Los módulos conservan sus repositorios, ciclos de versión, comandos, pantallas y mecánicas. El catálogo `aetherium-ecosystem.yml` identifica los proyectos que deben conectarse.

## Identidad y plataformas
Cada módulo usa un ID namespaced estable:
- `aetherium:worlds` — Paper.
- `aetherium:motd` — Paper.
- `aetherium:characters` — Paper.
- `aetherium:npc-life` — Paper.
- `aetherium:entities` — Paper y Fabric.
- `aetherium:visuals` — Fabric cliente.
- `aetherium:threed` — Fabric cliente.
- `aetherium:ai` — servicio Paper opcional.

Los resource packs se registran como recursos pasivos mediante manifiestos; nunca como módulos ejecutables.

## Registro Paper
1. Declarar `AetheriumCore` como `softdepend` si el plugin debe funcionar sin CORE.
2. Si CORE está disponible, obtener `ModuleRegistry` desde Bukkit ServicesManager.
3. Registrar un `AetheriumModule` con ID, versión, plataforma, rango de Core API y dependencias.
4. Invocar `enableAll()` después del registro incremental.
5. En `onDisable`, invocar `unregister(module)`.
6. Si CORE no existe, conservar el comportamiento independiente del plugin.

El módulo no debe declararse dependiente de otro módulo si no necesita realmente su servicio. Las dependencias opcionales ausentes se ignoran; una dependencia presente pero incompatible se rechaza.

## Registro Fabric
1. Declarar `aetherium` como dependencia sugerida, no obligatoria, si el mod cliente puede funcionar solo.
2. Si CORE está instalado, registrar un módulo Fabric desde el entrypoint del cliente mediante `AetheriumFabricClient.registerModule(...)`.
3. Al cerrar el mod/cliente, desregistrar el módulo cuando corresponda.
4. Si CORE no existe, inicializar las pantallas, HUD, renderizadores y efectos propios con normalidad.

Los módulos Fabric solo presentan información y envían solicitudes. Paper valida cualquier acción que modifique estado del juego.

## Protocolo y canales
- `aetherium:main`: handshake y negociación de módulos Paper–Fabric (protocolo 1.1).
- `aetherium:world_theme`: canal legado de tema visual de WORLDS, que se mantiene durante la migración.
- `aetherium:open_menu`: canal legado de apertura de menú; debe migrarse al protocolo común en una revisión posterior, sin romper clientes existentes.

No se deben cambiar o reutilizar IDs de mensajes existentes. Los mensajes `MODULES_ANNOUNCE` y `MODULES_ACK` intercambian IDs/versiones de módulos tras el handshake. Los nuevos payloads deben tener versión, límites, validación y rate limit.

## Compatibilidad
- Minecraft 1.21.4 y Java 21.
- CORE API 0.4.x para adaptadores de esta generación.
- Protocolo Paper–Fabric 1.x.
- Integración opcional: ausencia de CORE no debe impedir el arranque de un módulo.
- Los packs se describen con metadatos, nunca cargan clases ni ejecutan código.

## Estado de implementación
CORE 0.4.0 añade consulta de descriptores registrados y diagnóstico `/aetherium modules`. Cada repositorio externo aún debe añadir su adaptador y manifest correspondiente antes de poder considerarse conectado en runtime. El catálogo por sí solo no activa ni carga plugins/mods.
