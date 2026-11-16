# PORT_REPORT — Ocean's Delight 1.0.4 → Minecraft 26.1.2 / NeoForge 26.1.2.122 (Java 25)

Дата: 2026-11-16 · Машина: NL · Дерево: `/root/home/forks/worktrees/oceans-delight-26.1.2`
Ветка: `port/26.1.2` · Коммит этой сессии: «Ocean's Delight 26.1.2 fleet port.2: ModDevGradle 2.x + NL verified rebuild + PORT_REPORT»
JAR: `build/libs/oceansdelight-1.0.4-26.1.2-port.2.jar` (214 записей, 8 классов)

## 1. Итог

Полный самостоятельный порт Ocean's Delight (NeoForge 1.21.1, mod_version 1.0.4) на
Minecraft 26.1.2 / NeoForge 26.1.2.122, Java 25, для последующего объединения в
Culinary/Food Compendium. Сборка: ноль ошибок компиляции, JAR собран.

Порт продолжает проверенную линию порта (не клон с нуля):

| Коммит | Что это |
|---|---|
| `70fe769a71b0…` | База порта — HEAD upstream-ветки `oceans_delight_1.21_neoforge` (2026-05-03, mod_version 1.0.4) |
| `f69291f` | fleet port.1 (2026-11-05, DE): полный перенос на 26.1.2 + QA (сервер/клиент/FC-merge) |
| `21f5157` | fleet snapshot 2026-11-08 (DE): FD-путь `../../pack-libs/fd`, neo_version 26.1.2.126 |
| коммит этой сессии | port.2 (NL): ModDevGradle 2.x, verified rebuild, PORT_REPORT |

Upstream не двигался: `origin/oceans_delight_1.21_neoforge` по-прежнему `70fe769a…`
(проверено свежим fetch 2026-11-16), опубликованных 26.x-сборок нет (Modrinth/CurseForge
— только 1.0.4 для NeoForge 1.21.1). Git-история upstream сохранена полностью (клон из
`MehanikTMYT/oceans-delight-26.1.2`, включающего upstream-историю).

## 2. Лицензия: самостоятельная перепроверка (roadmap говорит «MIT»)

Доказано независимо (свежая проверка upstream-метаданных + аудит-линия 2026-11-05):

- **MIT объявлен автором**: `mod_license=MIT` в upstream `gradle.properties` и в
  `neoforge.mods.toml`; в порту то же самое (развернуто в JAR). Автор сохранён:
  `mod_authors=Scouter456`.
- **Но проектного файла LICENSE в текущем upstream-репозитории нет**: там лежит
  `TEMPLATE_LICENSE.txt` (NeoForged MDK, «Copyright (c) 2023 NeoForged project»), который
  сам declares, что распространяется только на шаблонные файлы MDK. Поэтому GitHub
  показывает NOASSERTION.
- **Исторический CC0**: `LICENSE` (CC0 1.0 Universal) существовал с 2023-05-05
  (`c153834`) и был удалён 2026-05-03 (`86369d8`) одновременно с переносом на
  NeoForge-линию. Последняя CC0-ревизия `faa196a` — прямой предок базы порта, т.е.
  весь материал, совпадающий с `faa196a` (93 файла побайтово + 41 с машинными правками
  формата), выпущен под CC0 и свободен для портирования (детально:
  `/root/home/forks/OCEANS-DELIGHT-LICENSE-AUDIT-2026-11-05.md` на DE,
  `/root/home/forks/PORT-LICENSE-AUDIT-2026-11-05.md` на NL).
- **Оставшаяся неопределённость**: Java-функциональная часть, перенесённая Fabric→NeoForge
  в `86369d8`/`70fe769` (7 классов, mods.toml, 1 рецепт, 2 текстуры), покрыта только
  MIT-декларацией в метаданных — отдельного подтверждающего текста нет. Для
  порта/объединения в наш Compendium это соответствует решению roadmap (утверждён
  2026-10-03, MERGE → Culinary Compendium); для **публичной публикации** отдельных
  производных JAR до подтверждения прав автором — удержать (см. аудиты).
- **Включённые сторонние ресурсы**: `assets/oceansdelight/textures/block/tray_pie_leftover.png`
  — неизменённая копия текстуры Farmer's Delight 1.2.11 (MIT; FD 1.2.11, Curse-файл 7801529),
  так как ссылка на `farmersdelight:block/tray_pie_leftover` исчезла из FD 1.3.x вместе
  с обновлением feast-моделей. Остальные текстуры/звуки/переводы — материал OD
  (группа CC0-ревизии либо авторские правки после неё).

## 3. Что пришлось адаптировать

### Java (7 классов, все в `src/main/java/com/scouter/oceansdelight/`)

| Upstream 1.21.1 | Порт 26.1.2 | Адаптация |
|---|---|---|
| `OceansDelight.java` | тот же | `ResourceLocation`→`Identifier` (`Identifier.fromNamespaceAndPath`); конструктор принимает инжектированный `IEventBus`+`ModContainer` вместо `ModLoadingContext`; убран неиспользуемый `NeoForge.EVENT_BUS`-листенер |
| `setup/Registration.java` | тот же | `init(IEventBus)`; регистры из мод-конструктора, без `ModLoadingContext` |
| `blocks/GuardianSoupBlock.java` | без изменений | FD `FeastBlock(Properties, Supplier<Item>, boolean)` + `SERVINGS`/`FACING` живы в FD 1.3.3-fix7 |
| `blocks/ODBlocks.java` | правка регистрации | **NPE-fix 26.1**: `BlockBehaviour.Properties.id` обязан быть выставлен до конструктора блока (`effectiveDrops`/`effectiveDescriptionId` читают его) — только `DeferredRegister.Blocks.registerBlock(name, Function, Supplier)` это делает; plain `register(Supplier)` даёт `Block id not set`. Переведён на Function-форму |
| `items/ODFoods.java` | переписан | `FoodProperties.Builder` в 26.1 потерял `.effect()`/`.fast()` — еда теперь пара «FoodProperties + **Consumable** (data component)»: record `ODFood(FoodProperties, Consumable)`; эффекты → `ApplyStatusEffectsConsumeEffect` (вероятность сохранена), `fast()` → `consumeSeconds(0.8F)`, `DIG_SLOWDOWN` → `MINING_FATIGUE` (переименование). Значения nutrition/saturation/эффектов сохранены 1:1 |
| `items/ODItems.java` | правка регистрации | **NPE-fix 26.1**: `Item`-конструктор резолвит descriptionId/model из `Item.Properties.id` — выставляется только `registerItem(name, Function, Supplier)`; Function-форма получает Properties с уже применённым id. Дубли `craftRemainder(BOWL)` схлопнуты |
| `creativetabs/ODTabs.java` | без изменений | `withTabsBefore(ResourceKey...)` жив; вкладка `oceansdelight` после SPAWN_EGGS |

### Удалённые классы (не переносились — см. §4)

`setup/ClientSetup`, `client/renderer/RenderLayerRegistration`, 7 классов `datagen/*`.

### Ресурсы

- `assets/oceansdelight/items/*.json` — **добавлено 25**: в 26.1.2 модель предмета
  резолвится через определение `items/<id>.json`, указывающее на сохранённый
  `models/item/<id>.json`.
- Рецепты (`data/oceansdelight/recipe/**`, 31 файл) — ингредиенты переведены из
  объектной формы 1.21.1 `{"item":…}`/`{"tag":…}` в строковую 26.1.2 `"id"`/`"#tag"`
  (shapeless, cooking, cutting `ingredients`+`tool`, smelting `ingredient`).
- `data/neoforge/loot_modifiers/global_loot_modifiers.json` — **удалён**: 26.1.2 грузит
  каждый файл `data/*/loot_modifiers/*.json` напрямую; 4 модификатора
  `data/farmersdelight/loot_modifiers/*` уже в одиночном формате (строковые
  `items: '#farmersdelight:tools/knives'` предикаты — валидны в 26.1.2).
- `data/diet/tags/items/*.json` — `"replace": "false"` (строка) → `false` (bool,
  `TagFile`-кодек).
- 7 моделей `guardian_soup_stage0…5/leftover` — ссылка текстуры
  `farmersdelight:block/tray_pie_leftover` (существовала в FD 1.2.11, удалена в FD 1.3.0)
  заменена на собственную копию текстуры `oceansdelight:block/tray_pie_leftover`
  (MIT FD 1.2.11); блок-состояние, апгрейдменты, `mineable/pickaxe`, lang — формат
  26.1.2 сверен с FD 1.3.3-fix7.
- `src/generated/resources/.cache/*` — удалён (stale datagen-хэши).

### Сборка

- **ModDevGradle 2.x** (`net.neoforged.moddev` `2.0.148`) — конвенция Fleet (как у FD
  26.1.2); в этой сессии fallback-ветка build.gradle переведена с NeoGradle userdev
  7.1.38 на moddev (`neoForge { version; runs { client; server } }`).
- Основной режим Fleet: `-PplatformClasspath=qa/classpath.txt` — точный proven-classpath
  26.1.2.122 (mc + neoforge universal, `port-libs/`) + FD `pack-libs/fd/`; плагин при
  этом не применяется.
- Farmer's Delight — **обязательная** зависимость: `compileOnly pack-libs/fd/farmersdelight-1.3.3-fix7-26.1.2.jar`
  + `[[dependencies]] farmersdelight type=required AFTER` (upstream объявлять забыл,
  хотя `GuardianSoupBlock extends FeastBlock` и рецепты/лут ссылаются на FD-registry).
- Java toolchain 25; ProcessResources разворачивает `neoforge.mods.toml` из
  `gradle.properties`.

## 4. Что НЕ перенесено (намеренно)

- **`datagen/*` (7 классов)** — NeoForge 26.1 убрал стек model-generator/
  `ExistingFileHelper`; чек-иннутые `src/generated/resources` упаковываются напрямую
  (тот же подход, что FD 1.3.3-fix7).
- **`ClientSetup`** — содержал только вызов render-layer хука.
- **`RenderLayerRegistration`** — `ItemBlockRenderTypes` в 26.1.2 удалён; chunk-слой
  выводится из прозрачности спрайта (`SpriteContents.computeTransparency`), а
  `guardian_soup.png` имеет частичную альфу → translucent автоматически (старый явный
  `setRenderLayer(translucent)` не нужен).
- **`data/neoforge/loot_modifiers/global_loot_modifiers.json`** — не существует в 26.1.2
  (см. §3).
- **`src/generated/resources/.cache/*`** — datagen-артефакт.
- **JEI/REI/CraftTweaker-интеграции** — их не было в upstream-источниках (скан порта и
  upstream: 0 совпадений); заглушек не создавалось, ничего удалять не пришлось.

## 5. Статическая верификация (эта сессия)

- Сборка: `clean build` — **BUILD SUCCESSFUL, exit 0, 0 error-строк** (×2: до и после
  перехода на ModDevGradle 2.x); fallback-ветка (`help` без platformClasspath) тоже
  применяется успешно.
- JAR `port.2`: **214 записей, набор идентичен** QA-проверенному JAR port.1 с DE
  (побайтовый список записей `diff` = 0). Содержимое:

| Что | В JAR |
|---|---|
| Классы | 8 (7 классов + record `ODFoods$ODFood`) |
| Registry-ID (javap по константам) | **26/26**: 25 предметов + блок/вкладка `oceansdelight` |
| Определения предметов `items/*.json` | 25 |
| Модели предметов `models/item/*.json` | 25 |
| Блок-состояние / модели блока | 1 (20 вариантов facing×servings) / 7 |
| Рецепты | 31 (ссылки только на существующие `oceansdelight:*`) |
| Апгрейдменты | 27 |
| Локализация | 8 файлов × 26 ключей, 0 пропусков против `en_us` |
| Loot-модификаторы FD | 4 (условия entity_properties + knives-тег, строковая форма) |
| Diet-теги | 4 (grains/proteins/sugars/vegetables) |
| JEI/REI-классы/зависимости | 0 |

- Все текстурные ссылки моделей резолвятся; blockstate↔модели согласованы; lang-ключ
  блок-предмета `guardian_soup` — `block.oceansdelight.guardian_soup` (корректно для
  BlockItem).
- Classpath: 110/110 артефактов из `qa/classpath.txt` присутствуют на NL.

## 6. QA

Клиентский/серверный QA в этой сессии **не запускался** (по заданию его выполняет
отдельный QA-агент; smoke здесь не заявляется). Референс: port.1 (идентичный набор
записей) проходил серверный QA (`Done (8.798s)`, 0 ERROR), клиентский QA (0 Missing
textures, 1850 рецептов/1862 апгрейдмента без parse-ошибок) и merged-запуск Food
Compendium 0.1.1 — 2026-11-05, детали в `PORT_NOTES.md` §QA.

## 7. Точки объединения в Culinary Compendium (Compendium не изменялся)

- Мод-ид `oceansdelight` сохранён — merge-modjars.py собирает мульти-jar с тремя
  `[[mods]]` (farmersdelight, fruitsdelight, oceansdelight) — так уже собран FC 0.1.1 на DE.
- Строка для `Food-Compendium/modules/<ver>.list`:
  `worktrees/oceans-delight-26.1.2/build/libs/oceansdelight-1.0.4-26.1.2-port.2.jar`.
- Пересечения путей OD↔FD (недиректории): только `META-INF/MANIFEST.MF`,
  `META-INF/neoforge.mods.toml` (собирается merge-инструментом) и
  **`data/minecraft/tags/block/mineable/pickaxe.json` — требуется union-merge**; в FC 0.1.1
  объединение уже работает корректно (3 FD-блока + `oceansdelight:guardian_soup`).
  Пересечений OD↔Fruits и по `diet/`-тегам нет.
- Лицензионный комплект: `Food-Compendium/LICENSES/oceansdelight.txt` (MIT, Scouter456)
  уже подготовлен на DE (FC 0.1.1); в NL-Compendium 0.1.0 его нет — добавить при слиянии
  + строка в NOTICE.
- FD-артефакт сборки совпадает с FD в Compendium (`pack-libs/fd/farmersdelight-1.3.3-fix7-26.1.2.jar`).

## 8. Изменения этой сессии

- `build.gradle`: NeoGradle userdev 7.1.38 → **ModDevGradle 2.0.148** (fallback-ветка).
- `gradle.properties`: `mod_version` port.1 → **port.2** (метка verified rebuild).
- `PORT_REPORT.md` — этот файл.
- Локально (вне git): `port-libs/mc-26.1.2.122.jar` + `port-libs/neoforge-26.1.2.122-universal.jar`
  скопированы с DE (port-libs gitignored — путь жёстко прописан в `qa/classpath.txt`).
- Статус `git status` в дереве — чистый; чужие деревья (Food-Compendium, FD, Fruits и пр.)
  не изменялись; STATUS.md не редактировался.
