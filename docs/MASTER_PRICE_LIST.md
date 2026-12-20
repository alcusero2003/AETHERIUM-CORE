# AETHERIUM — Lista maestra de precios 0.1.0

**Estado:** propuesta inicial para revisión; no activar automáticamente.  
**Moneda:** AC (Aetherium Coins).  
**Ámbito:** tienda general del servidor y reglas de valoración iniciales.  
**Compatibilidad objetivo:** Paper 1.21.4; integración futura con AETHERIUM-ECONOMY-AC y las interfaces de AETHERIUM-VISUALS.

## 1. Reglas obligatorias

1. Esta lista es una configuración comercial, no un registro de todos los objetos existentes.
2. **Quedan excluidos de la tienda general todos los materiales, bloques, minerales, herramientas y objetos propios de AETHERIUM-WORLDS.** Se reservarán para la estructura/tienda física dedicada que el Arquitecto colocará en el mundo.
3. Que un objeto exista en el inventario o en un módulo no significa que esté autorizado para venderse.
4. Los objetos vanilla se mantienen sin modificar. La tienda vende referencias vanilla mediante el identificador oficial de Minecraft.
5. La economía ejecuta y registra las transacciones. La IA económica analiza datos y puede recomendar ajustes; no puede inventar productos, cambiar precios fuera de límites ni activar artículos sin autorización.
6. Mercado entre jugadores, subastas, comerciantes visitantes/NPC y tiendas especiales son canales separados de la tienda general.
7. Todos los precios de este documento son **valores propuestos**, sujetos a aprobación y pruebas de balance. No representan precios ya cargados en el servidor.

## 2. Catálogo inicial propuesto — tienda general

Los valores son por unidad, salvo que se indique un lote. Se prioriza una economía inicial sencilla; los precios deben probarse con el ritmo real de obtención de recursos.

| Categoría | Producto de referencia | Precio de venta al jugador |
|---|---|---:|
| Materiales básicos | Tierra, arena, grava | 1 AC |
| Materiales básicos | Piedra, adoquín, ladrillos de piedra | 2 AC |
| Madera vanilla | Tronco o bloque de madera | 3 AC |
| Madera vanilla | Tablones (lote de 4) | 3 AC |
| Construcción | Vidrio | 3 AC |
| Construcción | Ladrillos, bloque de cuarzo | 6 AC |
| Iluminación | Antorcha (lote de 4) | 3 AC |
| Iluminación | Linterna | 8 AC |
| Agricultura | Semillas comunes | 1 AC |
| Agricultura | Trigo, zanahoria o patata | 2 AC |
| Agricultura | Caña de azúcar | 2 AC |
| Comida | Pan | 4 AC |
| Comida | Manzana | 3 AC |
| Comida | Carne cocinada común | 5 AC |
| Alquimia vanilla | Botella de agua | 2 AC |
| Alquimia vanilla | Polvo de blaze | 12 AC |
| Minerales vanilla | Carbón | 4 AC |
| Minerales vanilla | Cobre en bruto | 4 AC |
| Minerales vanilla | Hierro en bruto | 7 AC |
| Minerales vanilla | Oro en bruto | 10 AC |
| Minerales vanilla | Diamante | 45 AC |
| Transporte | Riel normal | 4 AC |
| Transporte | Riel propulsor | 12 AC |
| Utilidad | Cofre | 8 AC |
| Utilidad | Yunque | 45 AC |

### Observaciones de catálogo

- La tabla es una primera selección para probar la tienda, no una lista exhaustiva de todos los ítems vanilla.
- Los lotes deben mostrarse explícitamente en la interfaz; el precio de lote no debe confundirse con el precio unitario.
- Los objetos de alto valor, progresión o combate requieren revisión antes de habilitarse.
- No incluir objetos de jefes, recompensas exclusivas, objetos de misión, objetos vinculados ni objetos de evento en la tienda general por defecto.

## 3. Compra y recompra

- **Compra:** usar el precio de la tabla como precio de referencia.
- **Recompra por la tienda:** desactivada en la primera etapa hasta definir qué objetos puede absorber el servidor y con qué límites.
- Si se habilita recompra, su precio inicial recomendado será el 35% del precio de compra, redondeado hacia abajo, únicamente para productos autorizados.
- No recomprar objetos generados por la propia tienda de forma ilimitada si eso permite ciclos de beneficio o duplicación.
- Toda transacción debe validar saldo, cantidad, stock cuando aplique, identificador del producto y resultado de entrega. Debe ser idempotente frente a reintentos.

## 4. Política de precios dinámicos para la IA económica

La IA comienza en **modo observación y recomendación**. No modifica precios automáticamente en la versión 0.1.0.

Datos que puede analizar:
- unidades vendidas y compradas por periodo;
- frecuencia de compra y demanda por producto;
- entradas/salidas de moneda;
- disponibilidad/stock, si el producto tiene stock limitado;
- actividad de jugadores y estacionalidad de eventos;
- diferencias entre tienda del servidor y mercado entre jugadores.

Límites propuestos para una futura fase:
- variación máxima de ±10% por revisión;
- variación acumulada máxima de ±20% respecto del precio base aprobado;
- nunca bajar de 1 AC;
- nunca cambiar el precio de objetos especiales, de evento, de misión o de progresión protegida;
- registrar precio anterior, nuevo precio, motivo, datos usados y responsable/aprobación;
- permitir congelar un producto o toda la economía dinámica.

La activación automática requiere aprobación explícita del Arquitecto y pruebas de balance. La IA no podrá crear nuevos productos ni incorporar objetos excluidos.

## 5. Canales comerciales separados

| Canal | Función | Regla |
|---|---|---|
| Tienda general | Catálogo vanilla aprobado | Usa esta lista |
| Tienda física de AETHERIUM-WORLDS | Materiales y objetos propios de esos mundos | Catálogo dedicado; fuera de la tienda general |
| Comerciantes/NPC visitantes | Productos de otros mundos y mercancías de lore | Catálogo y precios propios |
| Mercado entre jugadores | Intercambio libre entre jugadores | No hereda automáticamente precios de tienda |
| Subastas | Artículos escasos o especiales | Sistema separado; precio según pujas |
| Eventos | Recompensas y productos temporales | Vigencia y límites explícitos |

## 6. Responsabilidades por módulo

- **AETHERIUM-CORE:** contratos comunes, identificadores y reglas compartidas; no es propietario de los catálogos comerciales de cada mundo.
- **AETHERIUM-ECONOMY-AC:** autoridad sobre saldo, transacciones, precios activos, historial y límites.
- **AETHERIUM-VISUALS:** presentación del catálogo y confirmación visual de compra; no decide precios ni entrega moneda.
- **AETHERIUM-WORLDS:** conserva la propiedad de sus materiales y de la futura tienda física dedicada.
- **IA económica:** analiza y recomienda dentro de las reglas aprobadas; no ejecuta cambios no autorizados.

## 7. Pendientes antes de activar

- [ ] Aprobar o ajustar los precios propuestos.
- [ ] Completar la selección de productos vanilla permitidos.
- [ ] Definir cantidades máximas por compra y límites diarios para productos sensibles.
- [ ] Confirmar el catálogo y ubicación de la tienda física de AETHERIUM-WORLDS por separado.
- [ ] Integrar el catálogo aprobado con AETHERIUM-ECONOMY-AC.
- [ ] Conectar la interfaz de AETHERIUM-VISUALS al flujo real de compra.
- [ ] Probar saldo insuficiente, inventario lleno, desconexión, reintentos y prevención de duplicados.
- [ ] Mantener la IA en modo recomendación hasta que el Arquitecto autorice el modo dinámico.

## Historial

- **0.1.0:** primera propuesta de precios AC y reglas comerciales. Excluye explícitamente los objetos de AETHERIUM-WORLDS de la tienda general.


## 8. Integración con AETHERIUM-ECONOMY-AC

- Preparación de importación: [PR #4 — Economy AC 0.11.0](https://github.com/darcus0esp435-sketch/AETHERIUM-ECONOMY-AC/pull/4).
- Archivo de importación propuesto: `config/catalogs/vanilla-shop-prices.draft.yml`.
- Estado: borrador desactivado; los precios de esta lista no están cargados como precios activos.
- La integración requiere precio base por SKU en Economy para que catálogo, cotización y cobro coincidan. La versión 0.10.0 usa actualmente una base uniforme de 3 AC por tienda.
- La tienda física dedicada de AETHERIUM-WORLDS queda reservada como `aetherium:worlds-special`, con catálogo separado y sin productos cargados.
