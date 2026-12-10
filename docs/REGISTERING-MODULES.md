# Registro de módulos externos

Este documento define cómo se conectarán los futuros repositorios de módulos. No crea ni publica ningún módulo de juego.

## Reglas comunes

- Cada módulo implementa `AetheriumModule`.
- El ID debe ser único y puede usar namespace, por ejemplo `aetherium:economy`.
- La versión debe ser SemVer estricto `MAJOR.MINOR.PATCH`.
- El descriptor declara plataforma, rango de Core API y dependencias.
- Las reglas de dinero, permisos, progreso, inventario y recompensas siguen siendo autoritativas en Paper.
- Un módulo Fabric cliente se limita a interfaz, presentación y solicitudes al servidor. Nunca decide el resultado de una operación sensible.

## Paper: plugin independiente

El `plugin.yml` del futuro módulo debe declarar una dependencia dura del Core:

```yaml
name: AetheriumEconomy
main: io.aetherium.economy.EconomyPlugin
version: 0.1.0
api-version: '1.21'
depend:
  - AetheriumCore
```

Ejemplo de integración:

```java
public final class EconomyPlugin extends JavaPlugin implements AetheriumModule {
    private ModuleRegistry manager;

    @Override
    public void onEnable() {
        manager = getServer().getServicesManager().load(ModuleRegistry.class);
        if (manager == null) {
            throw new IllegalStateException("AetheriumCore module service is unavailable");
        }
        manager.register(this);
        manager.enableAll();
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.unregister(this);
        }
    }

    @Override
    public ModuleDescriptor descriptor() {
        return new ModuleDescriptor(
            "aetherium:economy",
            "0.1.0",
            ModulePlatform.PAPER,
            "^0.1.0",
            List.of()
        );
    }
}
```

Si un módulo depende de otro plugin-módulo, su `plugin.yml` también debe declarar la dependencia Paper correspondiente. El descriptor AETHERIUM sigue siendo obligatorio: el gestor comprueba la versión y el orden lógico.

## Fabric: mod cliente independiente

El `fabric.mod.json` debe declarar dependencia del Core:

```json
{
  "schemaVersion": 1,
  "id": "aetherium_economy_client",
  "version": "0.1.0",
  "environment": "client",
  "entrypoints": {
    "client": ["io.aetherium.economy.EconomyClient"]
  },
  "depends": {
    "aetherium": "*",
    "fabricloader": ">=0.16.10",
    "minecraft": "~1.21.4",
    "java": ">=21"
  }
}
```

Ejemplo de entrypoint:

```java
public final class EconomyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        AetheriumFabricClient.registerModule(new EconomyClientModule());
    }
}
```

El módulo cliente declara `ModulePlatform.FABRIC`. Su `onEnable` registra pantallas, HUD o renderizado. La lógica sensible y los datos definitivos llegan desde Paper mediante contratos de protocolo que se definirán para cada sistema.

## Orden, errores y apagado

- El Core valida IDs, versiones, plataforma, dependencias y ciclos antes de activar.
- Las dependencias se activan antes que sus consumidores.
- Una activación fallida revierte los módulos activados en esa operación.
- En Paper, el plugin propietario debe llamar `unregister(this)` en `onDisable`; esto desactiva el módulo y evita dejar referencias registradas.
- En Fabric, el Core desactiva los módulos registrados al cerrar el cliente.
- No hay carga dinámica de JAR, hot reload ni descubrimiento automático por carpetas.

## Estado

Estos son contratos de integración preparados en AETHERIUM-CORE. Antes de crear el primer módulo real todavía hay que publicar los artefactos Maven API/protocolo para que sus repositorios puedan compilar contra una dependencia estable y reproducible.
