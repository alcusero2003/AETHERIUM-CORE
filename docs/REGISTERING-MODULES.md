# Registro de módulos externos

## Principios
- Cada módulo conserva su repositorio, funciones y ciclo de versión.
- La integración con CORE es opcional: el módulo debe arrancar y conservar sus funciones esenciales sin CORE.
- Cada módulo declara un ID namespaced estable, versión SemVer, plataforma y rango de Core API.
- Paper conserva la autoridad de juego; Fabric presenta información y envía solicitudes; los packs son datos pasivos.

## Paper: plugin opcional
El `plugin.yml` declara CORE como dependencia blanda para que, si está instalado, cargue antes que el módulo:

```yaml
softdepend:
  - AetheriumCore
```

El plugin detecta `AetheriumCore` mediante PluginManager. Si está disponible, accede al `ModuleRegistry` publicado por Bukkit ServicesManager y registra un descriptor con plataforma PAPER. Si no está instalado o la API es incompatible, omite el registro y continúa funcionando de forma independiente.

Los adaptadores de esta generación pueden usar reflexión contra el classloader de CORE, evitando empaquetar clases duplicadas o requerir un artefacto API separado. La conexión se desregistra en `onDisable`.

## Fabric: mod cliente opcional
El `fabric.mod.json` recomienda CORE sin convertirlo en dependencia obligatoria:

```json
{
  "recommends": {
    "aetherium": ">=0.4.0"
  }
}
```

El mod comprueba `FabricLoader.isModLoaded("aetherium")`. Si está instalado, obtiene el entrypoint de CORE y registra un módulo FABRIC mediante `AetheriumFabricClient.registerModule(...)`. Si CORE no está presente, inicializa sus pantallas, HUD, renderizadores y efectos con normalidad.

El registro se retira al cerrar el cliente. Los mods cliente no deciden dinero, daño, inventarios, permisos, recompensas ni progresión.

## Descriptor
Cada módulo se identifica con un ID único:
- `aetherium:worlds`
- `aetherium:motd`
- `aetherium:characters`
- `aetherium:npc-life`
- `aetherium:entities`
- `aetherium:visuals`
- `aetherium:threed`
- `aetherium:ai`

El descriptor declara versión del módulo, plataforma, rango de Core API y dependencias reales. No declarar dependencias ficticias entre proyectos.

## Orden, errores y apagado
- CORE valida IDs, versiones, plataforma, dependencias y ciclos.
- Las dependencias presentes se activan antes que sus consumidores.
- Una activación fallida revierte los módulos activados en esa operación.
- Cada adaptador llama a `unregister` al apagarse.
- No hay carga dinámica de JAR, hot reload ni escaneo de carpetas.

## Resource packs
Los packs se identifican mediante manifiestos y versiones/hash. No implementan `AetheriumModule`, no reciben permisos y nunca ejecutan código.

## Estado
CORE 0.4.0 incorpora snapshots inmutables del registro y el comando `/aetherium modules`. Cada proyecto externo debe tener su adaptador probado antes de considerarse conectado en runtime.
