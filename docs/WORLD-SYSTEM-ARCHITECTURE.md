# AETHERIUM — Biomas, bloques y objetos (arquitectura híbrida)

Estado: fase 0.1 — contrato de datos y bootstrap Paper inicial.
Objetivo: Minecraft Java 1.21.4, Java 21, servidor Paper + mod Fabric cliente obligatorio + resource pack AETHERIUM.

## 1. Decisión de plataforma y límite real

Paper seguirá siendo la autoridad del mundo y del inventario. El plugin no puede registrar nuevos IDs nativos de bloque o biome en los registries vanilla de Minecraft. Por eso esta arquitectura define:

- **Biomas virtuales AETHERIUM**: regiones identificadas por mundo/chunk/posición, con perfil de clima, terreno, superficie, estructuras, ambiente y reglas de aparición. Se asignan biomas vanilla como carriers compatibles. No se anuncian como IDs nativos nuevos.
- **Bloques virtuales AETHERIUM**: estados de bloque vanilla reservados como carriers. La identidad `aetherium:<id>` se resuelve mediante una paleta determinista de estados y un registro del servidor. El resource pack y el mod Fabric cliente presentan los modelos/texturas propios.
- **Ítems y drops**: cada bloque tiene un drop explícito `aetherium:<item_id>`. Nunca se usa el material vanilla del carrier como drop automático. Los drops se cancelan y se emiten desde la definición registrada.
- **Interacciones**: los objetos interactivos ejecutan acciones del servidor, con permisos, cooldowns y validación de estado. El cliente solo solicita; nunca decide recompensas ni teletransportes.

## 2. Paleta de bloques

Primera estrategia: `NOTE_BLOCK` como carrier. En 1.21.4 sus propiedades instrument (16), note (25) y powered (2) ofrecen hasta 800 combinaciones; se reservan 400 combinaciones para bloques AETHERIUM y se dejan las restantes libres. El plugin debe mantener una tabla bijectiva `custom_id <-> BlockData state`; nunca identificar un bloque solo por `Material.NOTE_BLOCK`.

El listener de colocación/tuneo debe impedir que un jugador convierta un note block vanilla a un estado reservado. El listener de rotura solo cancela y reemplaza drops cuando el estado exacto está en la paleta AETHERIUM. Los estados no reservados conservan comportamiento vanilla.

La paleta es un recurso limitado y versionado. Si se agota, se amplía mediante una segunda familia de carriers y migración explícita; no se reasignan índices existentes en mundos guardados.

## 3. Datos persistentes

- `BiomeKey`: namespace + ID lógico, por ejemplo `aetherium:dragon_wastes`.
- `BlockKey`: namespace + ID lógico, por ejemplo `aetherium:dragon_log`.
- `ItemKey`: namespace + ID lógico, por ejemplo `aetherium:dragon_log`.
- `InteractionKey`: namespace + ID lógico.
- Cada chunk almacena el perfil virtual de bioma y versión de datos; las coordenadas de bloques custom se recuperan del estado-carrier y de la paleta, no de comparar nombres visibles.
- Cambios de schema requieren migrador; nunca borrar datos desconocidos al cargar una versión nueva.

## 4. Separación de subsistemas

| Subsistema | Responsabilidad |
|---|---|
| World Profiles | regiones virtuales, clima, superficies y reglas ambientales |
| World Generation | terreno, árboles, vetas, estructuras y colocación por semilla |
| Block Registry | IDs, carriers, estados, dureza, herramientas y tags |
| Item Registry | ítems personalizados, modelos, stack size y metadatos |
| Drop Engine | drops deterministas, fortuna/silk touch configurables y prevención de duplicados |
| Interaction Engine | altares, forjas, portales, cofres, estaciones y cooldowns |
| Client Presentation | modelos, texturas, partículas, sonidos, HUD de región y animaciones |

Los módulos no deben depender entre sí en círculo. World Generation consume Block Registry; Drop Engine consume Block/Item Registry; Interaction Engine consume Item/Block Registry; Client Presentation consume el protocolo y el resource pack.

## 5. Protección contra drops cruzados

Ejemplo obligatorio:
- `aetherium:dragon_log` rompe y entrega únicamente `aetherium:dragon_log` (o su tabla de loot explícita).
- `minecraft:oak_log` conserva `minecraft:oak_log`.
- `aetherium:jade_soil` no entrega `minecraft:dirt`.
- Un carrier no registrado nunca produce un drop AETHERIUM.

El evento de rotura custom debe cancelar el drop vanilla antes de emitir el drop custom. Debe contemplar explosiones, pistones, fuego, caída de bloques, herramientas, Silk Touch, Fortune y protección de regiones para que no haya duplicados ni pérdida silenciosa.

## 6. Generación y rendimiento

- Generar solo durante creación de chunks; no recalcular terreno cada tick.
- Usar semilla + coordenadas para decisiones deterministas.
- No escanear todos los bloques del mundo en cada tick.
- Procesar estructuras en lotes y respetar límites por chunk.
- Cachear definiciones inmutables; IO de archivos/DB fuera del hilo principal.
- Persistir perfiles virtuales por chunk y versionar los datos.
- Mantener una cuota configurable de estructuras por región y distancia mínima entre estructuras.

## 7. Resource pack y mod Fabric

El resource pack contiene blockstates/modelos/texturas/sonidos y los assets de los ítems. El mod Fabric 1.21.4 sincroniza la tabla de paleta desde Paper, valida versión y presenta nombres/efectos visuales. El mod no registra bloques de juego que Paper desconozca ni toma decisiones de drops.

El mod cliente puede ofrecer efectos visuales locales de clima/ambiente y renderizar perfiles de bioma; los efectos que alteran gameplay se aplican en Paper.

## 8. Primera vertical de contenido

Biomas virtuales iniciales:
- `aetherium:dragon_wastes` — Yermos Dracónicos.
- `aetherium:jade_forest` — Bosque de Jade Susurrante.
- `aetherium:celestial_garden` — Jardines Celestiales.

Bloques iniciales: tronco/tablas/hojas/polvo/piedra dracónicos, musgo/tierra de jade y piedra nubosa.

Interacciones iniciales: Altar del Susurro, Forja Dracónica, Umbral Celestial y Cofre de Reliquias.

## 9. Fases de implementación

1. 0.1: contrato de datos, bootstrap y validación de referencias (en curso).
2. 0.2: paleta NOTE_BLOCK, ítems con identidad persistente, colocación/rotura y drops seguros.
3. 0.3: perfiles virtuales por chunk, generación de superficies/árboles y estructuras.
4. 0.4: interacciones, permisos, cooldowns y menús.
5. 0.5: sincronización Fabric + resource pack, modelos y texturas.
6. 0.6: pruebas de integración en Paper 1.21.4, cliente Fabric 1.21.4 y migración de datos.

La fase 0.1 no se considera un sistema jugable completo. Antes de producción deben pasar pruebas de duplicación de drops, explosiones, Silk Touch/Fortune, chunks, reinicios, sincronización y compatibilidad de pack.
