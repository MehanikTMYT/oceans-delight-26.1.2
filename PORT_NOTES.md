# Ocean's Delight 1.0.4 → Minecraft 26.1.2 / NeoForge 26.1.2.122 port map

Plan: MERGE (roadmap `data/mods.yaml` id `ocean-s-delight`, approved 2026-10-03),
target Compendium: **Food Compendium** (`forks/Food-Compendium`, the existing
Farmer's Delight compendium — roadmap notes call the food section "Culinary Compendium",
KubeJS Delight is routed to "Food Compendium по решению владельца").

## Source classes → target components

| Upstream (1.21.1) | 26.1.2 port | Change |
|---|---|---|
| `OceansDelight` (main) | same | `ResourceLocation`→`Identifier`; registration takes the injected `IEventBus` instead of `ModLoadingContext`; dropped unused `NeoForge.EVENT_BUS`/client-dist listener |
| `setup/Registration` | same | `init(IEventBus)` |
| `blocks/GuardianSoupBlock` | same | unchanged: FD `FeastBlock(Properties, Supplier<Item>, boolean)` and `SERVINGS`/`FACING` survive in FD 1.3.3-fix7 |
| `blocks/ODBlocks` | same | unchanged (`ofFullCopy`, `DeferredRegister.createBlocks`) |
| `creativetabs/ODTabs` | same | unchanged (`withTabsBefore(ResourceKey...)` overload still exists) |
| `items/ODFoods` | rewritten | `FoodProperties.Builder` lost `.effect()`/`.fast()`; each food is now an `ODFood(FoodProperties, Consumable)` record. Values preserved 1:1. `fast()` → `consumeSeconds(0.8F)`; effects → `ApplyStatusEffectsConsumeEffect`. `DIG_SLOWDOWN` → `MINING_FATIGUE` (renamed) |
| `items/ODItems` | same shape | `props(ODFood)` helper calls `food(food, consumable)`; duplicated `craftRemainder(BOWL)` collapsed |
| `setup/ClientSetup` | **deleted** | only called the render-layer hook |
| `client/renderer/RenderLayerRegistration` | **deleted** | `ItemBlockRenderTypes` was removed in 26.1.2; chunk layer is derived from sprite transparency (`SpriteContents.computeTransparency`), and `guardian_soup.png` has partial alpha → translucent automatically, preserving the old explicit `setRenderLayer(translucent)` |
| `datagen/*` (7 classes) | **deleted** | NeoForge 26.1 removed the model-generator/`ExistingFileHelper` stack (same reason FD 1.3.3-fix7 disabled its own datagen). Checked-in `src/generated/resources` is packaged instead, adapted below |

## Resources

- `assets/oceansdelight/items/*.json` — **added** (25): 26.1.2 resolves item models through
  `items/<id>.json` definitions pointing at the retained `models/item/<id>.json`.
- Recipes (`data/oceansdelight/recipe/**`, 31 files) — ingredient JSON converted from the
  1.21.1 object form `{"item":…}`/`{"tag":…}` to the 26.1.2 string form `"id"`/`"#tag"`
  (shapeless, cooking, cutting `ingredients`+`tool`, smelting `ingredient`).
  Result/container/recipe_book_tab shapes already matched FD 1.3.3-fix7.
- `data/neoforge/loot_modifiers/global_loot_modifiers.json` — **deleted**: 26.1.2 loads every
  file under `data/*/loot_modifiers/*.json` directly (no global list); the four
  `data/farmersdelight/loot_modifiers/*.json` files were already single-modifier format and stay.
- `data/diet/tags/items/*.json` — `"replace": "false"` (string) → `false` (bool, `TagFile` codec).
- Advancements, blockstate, block models, lang, `mineable/pickaxe` tag: unchanged, format
  verified against FD 1.3.3-fix7 for 26.1.2.
- `src/generated/resources/.cache/*` — deleted (stale datagen hashes).

## Dependencies

- Farmer's Delight **1.3.3-fix7 (26.1.2)** — present at `pack-libs/fd/`, SHA256
  `6510766997e871852eb1aaffdd665577b7797fe1fdd73995fd1a082b7ef76142`, the same build used by
  Food Compendium 0.1.0. Now declared as a **required** dependency in mods.toml (upstream forgot
  it although `GuardianSoupBlock extends FeastBlock`).
- No JEI/EMI/CraftTweaker code existed in the upstream sources; nothing to port.

## Build / QA

```sh
JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 ./gradlew build --no-daemon \
  -PplatformClasspath=$PWD/qa/classpath.txt
```

`qa/classpath.txt` = proven fleet classpath (compat-emi-fluid-fd) with the neoforge artifacts
swapped to the checked-in 26.1.2.122 pair (`port-libs/`) and FD pointed at `pack-libs/fd/`.

## Registration fix found by server QA

First dedicated-server run crashed with `NullPointerException: Block id not set` /
`Item id not set`: since 26.1 `BlockBehaviour.Properties.id` and `Item.Properties.id`
must be set before the constructor runs (`effectiveDrops`/`effectiveDescriptionId`/
`itemIdOrThrow` require it), and only `DeferredRegister.Blocks.registerBlock(...)` /
`DeferredRegister.Items.registerItem(...)` do that. The plain `register(Supplier)`
overloads do not. Both ODBlocks and ODItems were moved to the Function forms
(properties arrive with the id already applied).

## Visual fix found by client QA

`farmersdelight:block/tray_pie_leftover` (tray top of all 7 guardian_soup models)
existed in Farmer's Delight 1.2.11 (the build OD was developed against, Curse file
7801529) and was removed in FD 1.3.0 ("All Feast models received a visual update").
The texture was copied unmodified from FD 1.2.11 (MIT) into
`assets/oceansdelight/textures/block/tray_pie_leftover.png` and the 7 models now
reference `oceansdelight:block/tray_pie_leftover`. This removes all 5 client-side
"Missing textures" warnings without touching the farmersdelight namespace.

## QA results (2026-11-05, NL)

- BUILD: `./gradlew build` OK (Java 25, compile against exact 26.1.2.122 classpath),
  `oceansdelight-1.0.4-26.1.2-port.1.jar`, 8 classes, 25 item definitions, 37 recipes.
- SERVER (standalone FD + OD): `Done (8.798s)`, 0 ERROR/FATAL lines; all 25 items
  resolve by id with correct display names; guardian_soup places with
  `facing=`/`servings=` blockstate; no recipe/loot-modifier parse errors.
- SERVER (Food Compendium 0.1.1 merged jar, FD+Fruits+OD): `Done (3.304s)`,
  0 errors; OD/Fruits/FD items resolve; blocks place with states; clean save.
- CLIENT (Xvfb, quickPlay into the QA world): mods load, resources reload
  (`mod/oceansdelight`), 1850 recipes + 1862 advancements loaded with zero parse
  errors, player joins the world, **0 "Missing textures"** (5 before the tray fix),
  no oceansdelight-related errors. Content screenshot of the placed block was not
  captured (headless input to the chat is unreliable); rendering is covered by the
  model/texture load checks above.

## Integration into Food Compendium

`Food-Compendium/modules/0.1.1.list` = FD + Fruits + Ocean's Delight, built with
`build.sh 0.1.1` → `food_compendium-0.1.1+26.1.2.jar` (4998 files, 3 jars,
mod ids kept: farmersdelight, fruitsdelight, oceansdelight), NOTICE and
`LICENSES/oceansdelight.txt` added. Path clash audit OD↔FD / OD↔Fruits: 0 conflicts.
