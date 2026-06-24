# Ancient Aether — Port Analysis: 1.20.4 → 1.21.1 (NeoForge 20.4.200 → 21.1.233)

> Status: **Investigation complete (Phases 1–5). No code changed.** Implementation is blocked
> pending the answers in [Information Required From User](#phase-5--information-required-from-user).
> Authored 2026-06-24.

## IMPORTANT correction to the stated source version
The port brief said source = **MC 1.20.3**. The repo actually targets **MC 1.20.4 / NeoForge 20.4.200**
(`gradle.properties`: `minecraft_version = 1.20.4`). Only the **Parchment mappings** are pinned to
1.20.3 (`neogradle.subsystems.parchment.minecraftVersion = 1.20.3`), which is the likely source of the
confusion. **All analysis uses the real source: 1.20.4.** Crossing to 1.21.1 means crossing the
**1.20.5 break** (data components, attribute-modifier UUID→ResourceLocation, ArmorMaterial/Tier rework,
payload networking) in one jump.

---

# PHASE 1 — Repository Reconstruction

## Overview
- **Mod:** `ancient_aether` v0.10.2, group `net.builderdog.ancient_aether`, author Builderdog.
- **Type:** Content + worldgen **add-on for The Aether** (NOT standalone).
- **Build:** single Gradle module, single `main` source set, NeoGradle userdev `7.0.97`, Java 17,
  Parchment `2023.12.31` (mc 1.20.3). `src/generated/resources` is committed and re-added as a resource dir.
- **212 Java files**, 5 mixins, 1 access transformer, full datagen, 3 runtime built-in packs.

## Parent / dependency stack
| Dependency | Source version | Role |
|---|---|---|
| NeoForge | 20.4.200 | loader/API |
| The Aether (`com.aetherteam.aether`) | `1.20.4-1.5.0-neoforge` | primary parent |
| Nitrogen (`com.aetherteam.nitrogen`) | `1.20.4-1.1.9-neoforge` | sync (`INBTSynchable`), net (`PacketRelay`/`BasePacket`), datagen builders, `BossRoomTracker`, `BlockStateIngredient` |
| Cumulus (`com.aetherteam.cumulus`) | `1.20.4-1.0.2-neoforge` | menu/title-screen framework |
| AeroBlender (`teamrazor.aeroblender`) | **local jar** `1.20.4-1.0.1-neoforge` (`libs/`) | Aether↔TerraBlender bridge |
| TerraBlender (`terrablender.api`) | `1.20.4-3.3.0.12` (cursemaven) | biome region/surface injection |
| Curios (`top.theillusivec4.curios`) | `7.3.4+1.20.4` | accessory slots + renderers |
| Caelus | `5.0.1+1.20.4` (in props, not direct dep) | flight (transitive via Aether) |

Maven for Aether stack: `https://packages.aether-mod.net/The-Aether`.

## Confirmed target-version availability (checked 2026-06-24)
- **Aether:** `1.21.1-1.5.x-neoforge` EXISTS (latest ≥ 1.5.9 / 1.5.10).
- **Nitrogen:** `1.21.1-1.1.15 … 1.1.25-neoforge` EXISTS.
- **Cumulus:** `1.21.1-1.0.4`, `1.21.1-1.1.x`, and `1.21.1-2.0.x-neoforge` EXIST (2.0.x is a rewrite).
- **AeroBlender:** RESOLVED via CurseMaven `curse.maven:aeroblender-879879:5911923`
  (`aeroblender-1.21.1-1.0.0-neoforge.jar`; projectId 879879, fileId 5911923). Replaces the local
  flatDir jar. (1.21.1 build is 1.0.0 vs 1.0.1 on 1.20.4.)
- **TerraBlender:** 1.21.1 builds exist publicly (direct addon dep via AeroBlender; Aether itself no longer
  depends on TerraBlender). Exact coordinate/repo pinned at M2 sync time.

> ### ⚠️ M2 DISCOVERY (2026-06-24): Curios → Accessories
> Aether 1.21.1 **dropped Curios and Caelus** and moved its accessory system to the **Accessories** mod
> (`io.wispforest:accessories-neoforge`). Verified: Aether 1.21.1-develop `build.gradle` has no
> `top.theillusivec4` dep, and `RingItem extends AccessoryItem`. Because Ancient Aether's accessories extend
> Aether's base classes and call the Curios API directly (~13 sites), the addon **must** migrate
> Curios → Accessories (expanded M9). **Confirmed compatible dep set** (Aether 1.21.1-develop gradle.properties,
> mod 1.5.10): Aether `1.21.1-1.5.9-neoforge` (published), Nitrogen `1.21.1-1.1.25-neoforge`,
> Cumulus `1.21.1-2.0.8-neoforge`, Accessories prod `1.1.0-beta.48+1.21.1` (repo `https://maven.wispforest.io/releases`).
> **Drop:** Curios, Caelus. Section §4 of the API matrix (Curios) is superseded by an Accessories migration.

## System inventory (high level)
- **15 DeferredRegisters** registered in `AncientAether` ctor (blocks, items, BE types, entity types,
  effects, features, foliage placers, tree decorators, structure types, structure processor types,
  density function types, advancement triggers, sounds, particles, attachments).
- **Attachments:** one type `ancient_aether:aether_player` (`AncientAetherPlayerAttachment`,
  implements Nitrogen `INBTSynchable`; `getSyncPacket` returns null; syncs `aeronauticDartCount`).
- **Networking:** owns NO packets. Sends parent packets via `PacketRelay.sendToPlayer(BossInfoPacket.Display/Remove)`;
  references `ToolDebuffPacket`, `ZephyrSnowballHitPacket`.
- **Entities:** 5 mobs (Mutated Aechor Plant = boss using `BossRoomTracker`/`BossInfoPacket`), 5 projectiles,
  boat + chest boat. Attributes via `EntityAttributeCreationEvent`; spawn via `SpawnPlacementRegisterEvent`.
- **Block entities:** Campfire, Sign, HangingSign subclasses.
- **Client:** 11 entity renderers, 3 BE renderers, player layers (reuses Aether `DartLayer`, custom
  `ValkyrumWingsLayer`), Curios renderers, custom title screen via Cumulus `Menu`.
- **Worldgen:** custom features (Cloudbed/Coast/CrystalIsland/NoiseLake/DungeonEntrance/SkyGrass + ore/veg),
  placements, carvers, density function (Perlin) + `PerlinNoiseAccessor` invoker mixin, surface rules
  (into `AetherRuleCategory.THE_AETHER` via AeroBlender), TerraBlender region, jigsaw structures
  (Skylands/Buried) + processors, trees (foliage placers, decorators, grape vine), trim materials/patterns,
  MoaTypes. Datapack registries via `RegistrySetBuilder` + `DatapackBuiltinEntriesProvider`.
- **Datagen:** block/item-model, lang, sound, advancement, datamap, loot, recipe, registry-sets, 5 tag
  providers. Several extend Nitrogen/Aether base providers.
- **Config:** server/common/client `ModConfigSpec`.
- **Mixins (5):** `AetherGrassBlockMixin`, `BlockMixin`, `SliderMixin`, `SnowyDirtMixin`,
  `accessor/PerlinNoiseAccessor`. Vanilla targets: `Block`, `SnowyDirtBlock#getStateForPlacement`,
  `PerlinNoise#maxValue`. Parent targets: `Slider#convertBlock`, `AetherGrassBlock` ctor/`createBlockStateDefinition`/`randomTick`,
  `SpreadingSnowyDirtBlockAccessor`.
- **Access transformer:** mixes official class names with **SRG member names** (`f_194676_`, `m_194697_`…).

---

# PHASE 2 — API Usage Matrix (primary migration checklist)

(Exhaustive per-line enumeration — e.g. all 52 `new ResourceLocation(...)` sites — is mechanical and will
be completed/checked off in Milestone 0. Every category present in the repo is represented here.)

| # | API | Source usage | Target equivalent | Difficulty | Risk |
|---|---|---|---|---|---|
| 1 | `ResourceLocation` | `new ResourceLocation(ns,path)` ×52 | `ResourceLocation.fromNamespaceAndPath` / `.parse` | Easy | Med (volume) |
| 2 | `ArmorMaterial` | enum implements interface | registered **record** + `Holder<ArmorMaterial>`, layers as data | Hard | High |
| 3 | `Tier`/tool ctors | attack dmg/speed in ctor | attributes via `Item.Properties.attributes(...createAttributes)` | Hard | High |
| 4 | `AttributeModifier` | `(UUID,name,amt,Operation.ADDITION)` | `(ResourceLocation,amt,Operation.ADD_VALUE)`; enum renamed | Moderate | High |
| 5 | `Multimap<Attribute,…>` | raw Attribute keys | `Multimap<Holder<Attribute>,…>` | Moderate | High |
| 6 | Curios accessory API | `getAttributeModifiers(SlotContext,UUID,ItemStack)` ×13 | `…(SlotContext,ResourceLocation,ItemStack)` | Moderate | High |
| 7 | `NeoForgeMod.BLOCK_REACH/ENTITY_REACH` | `.value()` | vanilla `Attributes.BLOCK/ENTITY_INTERACTION_RANGE` | Easy | Med |
| 8 | `FoodProperties.Builder` | `saturationMod`, supplier `effect` | `saturationModifier`, `effect(MobEffectInstance,chance)` | Easy/Mod | Med |
| 9 | `MobEffectInstance` | `(MobEffect,…)` | `(Holder<MobEffect>,…)` | Moderate | Med/High |
| 10 | `DeferredSpawnEggItem` | spawn eggs | removed → vanilla `SpawnEggItem` (deferred-capable) | Moderate | Med |
| 11 | Nitrogen `INBTSynchable` | sync contract, `getSyncPacket:BasePacket` | Nitrogen 1.21 payload-based net; contract may differ | Hard | High |
| 12 | `PacketRelay`/`BossInfoPacket` | `sendToPlayer(Display/Remove)` | new payload packets/ctors | Moderate | High |
| 13 | NeoForge net (self-owned) | none | `RegisterPayloadHandlersEvent` if added | — | Low |
| 14 | `ToolAction(s)` | `ToolActions.AXE_STRIP` | `ItemAbility`/`ItemAbilities` | Easy | Med |
| 15 | `EntityType.Builder.build("name")` | string id | verify still `build(String)` on 21.1.1 | Easy | Med |
| 16 | `EntityAttributeCreationEvent`/`SpawnPlacementRegisterEvent` | registration | stable | Easy | Low |
| 17 | `BuildCreativeModeTabContentsEvent` | `getTab()`, insert ops | verify getTab vs key | Easy | Low |
| 18 | `AddPackFindersEvent`/`Pack.readMetaAndCreate`/`PathResourcesSupplier` | runtime packs | signatures changed in 1.21 | Moderate | Med/High |
| 19 | `RegistrySetBuilder`/`DatapackBuiltinEntriesProvider` | bootstrap | `Bootstrap`→`BootstrapContext` | Moderate | High |
| 20 | `TrimMaterial`/`TrimPattern` | 1.20.4 codecs | reworked factories/overrides | Hard | High |
| 21 | Feature codecs | custom `Feature<Config>` | codec API stable; helpers shift | Moderate | High |
| 22 | Placement modifiers | Aether/Nitrogen builders | verify parent 1.21 API | Moderate | High |
| 23 | Density function + `PerlinNoiseAccessor` | `callMaxValue` | verify `PerlinNoise.maxValue` mapping | Moderate | High |
| 24 | Structures/jigsaw/processors | codecs | stable-ish, verify | Moderate | High |
| 25 | Surface rules | `makeRules()`, `SequenceRuleSource` (AT) | stable; needs AeroBlender bridge | Moderate | High |
| 26 | TerraBlender `Regions`/`Region`/`SurfaceRuleManager` | inject | verify 1.21.1 API | Moderate | Med |
| 27 | AeroBlender `AetherRuleCategory`/`AetherRegionType` | bridge | **needs 1.21.1 jar** | — | Blocker |
| 28 | Mixins (vanilla) | `Block`,`SnowyDirtBlock`,`PerlinNoise` | verify mojmap names/desc | Moderate | High |
| 29 | Mixins (parent) | `Slider`,`AetherGrassBlock`,`SpreadingSnowyDirtBlockAccessor` | verify vs new Aether source | Hard | High |
| 30 | Access transformer | SRG member names | **rewrite to Mojang official names** | Moderate | High |
| 31 | `MoaType` (Aether) | bootstrap | verify codec/builder | Moderate | Med/High |
| 32 | Nitrogen `BlockStateIngredient` | recipe | verify 1.21 API | Easy/Mod | Med |
| 33 | Renderers/models | `renderToBuffer`, parent renderer/model ctors | 1.21 render signature changes | Moderate | High |
| 34 | Curios renderers | `ICurioRenderer`/`CuriosRendererRegistry` | Curios 1.21 renderer API | Moderate | High |
| 35 | Cumulus menus | `Menu`/`MenuHelper`/`CumulusClient`/`CumulusConfig`/`SplashRendererAccessor` | Cumulus 1.21 API (2.0.x rewrite) | Moderate/Hard | High |
| 36 | `ModConfigSpec` | server/common/client | stable | Easy | Low |
| 37 | `CriterionTrigger` (`ObeliskTrigger`) | + Codec | 1.21 codec-based trigger | Moderate | Med |
| 38 | Datagen base providers | loot/tag/recipe/etc. | signatures changed in 1.21 | Moderate | High |
| 39 | `META-INF/mods.toml` | metadata | rename → `META-INF/neoforge.mods.toml` | Easy | Med |
| 40 | Build | NeoGradle 7.0.97/Java17/Parchment 1.20.3 | NeoGradle 7.0.x/**Java 21**/Parchment 1.21.1/neo 21.1.233 | Easy | Med |

---

# PHASE 3 — Migration Impact (summary)
Crossing 1.20.5 in one jump means simultaneously absorbing: **data components** (no raw item NBT — repo has
**0** NBT sites, good), **attribute-modifier UUID→ResourceLocation**, **registered ArmorMaterial + Tier
attribute-component rework**, and **payload-based networking** (Nitrogen rewrote its net layer). Plus:
metadata file rename, runtime-pack signature changes, datapack-registry `BootstrapContext`, trim rework,
datagen base-class changes, Curios accessory/renderer API change, `ToolAction`→`ItemAbility`, AT SRG→official
names, and per-parent mixin-target re-verification.

# PHASE 4 — Risk buckets
- **Easy:** ResourceLocation sweep, reach attributes, ToolAbilities, FoodProperties rename, config, metadata
  rename, toolchain bump.
- **Moderate:** attribute rework, mob effects, spawn-egg, runtime packs, creative tabs/events, criterion
  trigger, TerraBlender region, particles.
- **High:** equipment (ArmorMaterial/Tier/attributes), Curios API, networking/sync, datapack registries +
  trims + datagen bases, worldgen codecs, rendering, parent-target mixins, AT rewrite.
- **Unknown (need inputs):** exact Nitrogen `INBTSynchable`/`PacketRelay` contract, Cumulus target line,
  Curios 1.21.1 signatures, AeroBlender 1.21.1 jar, parent mixin-target stability, exact Aether patch.

---

# PHASE 5 — Information Required From User (RESOLVED 2026-06-24)
| # | Item | Resolution |
|---|---|---|
| Cumulus line | 1.1.x vs 2.0.x | **2.0.x (latest rewrite)** — verify Aether 1.5.x's required Cumulus (conflict risk) |
| Versions | how to pin Aether/Nitrogen/Cumulus/TerraBlender/Curios | **Latest stable** — I pick & pin, verify exact coords in M2 |
| AeroBlender | source for 1.21.1 | **CurseMaven** `curse.maven:aeroblender-879879:5911923` (1.21.1-1.0.0-neoforge) |
| Validation | scope | **I attempt local runtime** (client + dedicated server; Gradle can auto-provision JDK 21) |
| Experimental | disabled code | **Port as-is** — keep `experimental_features`, keep commented `AetherGrassBlockMixin` TODO |

Tentative pins to confirm in M2 (latest non-beta 1.21.1): neo `21.1.233` (given); Aether `1.21.1-1.5.10-neoforge`
(or `1.5.9` — verify `<release>`); Nitrogen `1.21.1-1.1.25-neoforge`; Cumulus `1.21.1-2.0.8-neoforge`;
AeroBlender curse `879879:5911923`; TerraBlender 1.21.1 latest (**likely needs GlitchFiend maven repo added**);
Curios 1.21.1 latest (`top.theillusivec4.curios:curios-neoforge`); Java **21**; Parchment **1.21.1**;
NeoGradle 7.0.x latest. Defaults assumed: NeoForge-only; exact MC 1.21.1; branch `feature/port-1.21.1`;
committed `src/generated/resources` = datagen regression baseline.

---

# PHASE 6 — Milestone Roadmap (FINALIZED)

Each milestone keeps the repo buildable (or explicitly red only within that milestone), is independently
verifiable, and has a rollback. Branch: `feature/port-1.21.1`; one commit per milestone (or sub-step).

### M0 — Repository Stabilization
- **Goal:** Clean baseline. Confirm 1.20.4 builds today; commit a known-good baseline; complete the
  exhaustive API-usage sweep (all 52 `ResourceLocation` sites, every `AttributeModifier`/effect/Curios site)
  into a checklist; remove stray `build_output.txt`.
- **Affected:** repo root, working tree (no source logic).
- **Systems:** none functional.
- **Deps:** none.
- **Risks:** baseline may not build if env already partially changed.
- **Validation:** `gradlew build` on 1.20.4 = PASS; tag baseline.
- **Rollback:** git reset to baseline tag.
- **Success:** green 1.20.4 build + committed checklist.

### M1 — Build System Migration
- **Goal:** Move toolchain to 1.21.1: Java 21, neo `21.1.233`, Parchment 1.21.1, NeoGradle 7.0.x latest;
  rename `META-INF/mods.toml` → `META-INF/neoforge.mods.toml`; mixin `compatibilityLevel` → `JAVA_21`.
- **Affected:** `build.gradle`, `gradle.properties`, `settings.gradle`, gradle wrapper, `neoforge.mods.toml`,
  `ancient_aether.mixins.json`.
- **Systems:** build only.
- **Deps:** M0.
- **Risks:** plugin/repo resolution; expected mass compile errors after neo bump (acceptable, isolated here).
- **Validation:** Gradle sync resolves neo 21.1.233 + JDK 21 provisioned; `gradlew dependencies` PASS.
- **Rollback:** revert build files.
- **Success:** dependency graph resolves on 1.21.1 (compilation not yet expected).

### M2 — Dependency Migration
- **Goal:** Repoint all parent/libs to 1.21.1 latest-stable; AeroBlender→CurseMaven; remove local jar; add
  GlitchFiend maven if needed for TerraBlender; **verify Aether↔Cumulus 2.0.x compatibility**.
- **Affected:** `build.gradle` (repos+deps), `gradle.properties`, `libs/`, `neoforge.mods.toml` version ranges.
- **Systems:** dependency resolution.
- **Deps:** M1.
- **Risks:** **Cumulus 2.0.x may conflict** with Aether's required Cumulus; TerraBlender repo/coord; transitive Caelus.
- **Validation:** all artifacts resolve; decompiled parent sources readable in IDE.
- **Rollback:** revert dep coords (AeroBlender local jar still available as fallback).
- **Success:** clean resolution; confirmed parent API jars available for inspection.

### M3 — NeoForge API Migration
- **Goal:** Fix NeoForge renames/moves: `ToolAction(s)`→`ItemAbility/ItemAbilities`; `DeferredSpawnEggItem`→
  vanilla `SpawnEggItem`; `NeoForgeMod.BLOCK_REACH/ENTITY_REACH`→vanilla interaction-range attributes;
  event/registration signature deltas; runtime packs (`Pack.readMetaAndCreate`/`PathResourcesSupplier`).
- **Affected:** `AbilityHooks`, `AncientAetherItems`, ring/pendant attribute code, `AncientAether.packSetup`,
  listeners.
- **Systems:** events, registration, items.
- **Deps:** M2.
- **Risks:** pack API signature drift; reach-attribute Holder semantics.
- **Validation:** these files compile; targeted unit-ish check of strip map + pack registration.
- **Rollback:** per-file revert.
- **Success:** NeoForge-surface files compile.

### M4 — Minecraft API + Equipment Migration
- **Goal:** `ResourceLocation` ctor sweep; `FoodProperties` rename; `MobEffectInstance`→`Holder<MobEffect>`;
  **equipment rework** — `ArmorMaterial` registered record + `Holder`, `Tier`/tool attack values → data
  components (`createAttributes`).
- **Affected:** `AncientAetherArmorTiers`, `AncientAetherItemTiers`, `ValkyrumArmor`, `AncientAetherArmorItem`,
  all Valkyrum/Divine tools, `AncientSwordItem`, `ValkyrumSwordRange`, `DivineTool`, `AncientAetherItems`,
  `AncientAetherEffects`, ~52 RL sites.
- **Systems:** items, equipment, effects.
- **Deps:** M3.
- **Risks:** highest single surface; armor layer datagen; tool attribute components.
- **Validation:** compile; in-game equip/attack/repair/enchant/trim once runtime is up (M12).
- **Rollback:** per-class revert.
- **Success:** equipment + item files compile with attributes as components.

### M5 — Networking Migration
- **Goal:** Conform to Nitrogen 1.21 payload-based net: `INBTSynchable` contract, `PacketRelay.sendToPlayer`,
  `BasePacket`, and Aether `BossInfoPacket.Display/Remove` usage.
- **Affected:** `AncientAetherPlayerAttachment`, `MutatedAechorPlant`, `AbilityHooks` (`ToolDebuffPacket`).
- **Systems:** attachment sync, boss bar.
- **Deps:** M2 (read Nitrogen source), M4.
- **Risks:** parent-coupled API; sync direction/serialization semantics.
- **Validation:** compile; runtime boss-bar add/remove + dart-count sync (M12).
- **Rollback:** per-file revert.
- **Success:** sync + boss packets compile against Nitrogen 1.21.

### M6 — Rendering Migration
- **Goal:** Fix `renderToBuffer`/`RenderType`/pose API, parent renderer/model ctors, Curios renderer API.
- **Affected:** `client/renderer/**`, `AncientAetherModelLayers`, `AncientAetherRenderers`, Curios renderers.
- **Systems:** client rendering.
- **Deps:** M2, M4.
- **Risks:** parent renderer/model ctor drift (`CrystalModel`, `ValkyrieWingsModel`, `DartLayer`).
- **Validation:** client launch; visual check of entities/BE/accessories (M12).
- **Rollback:** per-file revert.
- **Success:** client renderers compile.

### M7 — Registry + Worldgen Migration
- **Goal:** Migrate feature/placement/carver/density/structure/processor codecs; surface rules; TerraBlender
  region; trim materials/patterns; MoaTypes; density `PerlinNoiseAccessor`.
- **Affected:** `world/**`, `data/resources/registries/**`, `AncientAetherDensityFunctionTypes`,
  `AncientAetherStructure*`, `AncientAetherRegion`, `AncientAetherSurfaceRules`.
- **Systems:** worldgen, datapack registries.
- **Deps:** M2 (AeroBlender/TerraBlender), M3.
- **Risks:** codec churn; `Bootstrap`→`BootstrapContext`; trim factory rework; AeroBlender 1.0.0 API.
- **Validation:** datapack registries bootstrap without error; world loads (M12).
- **Rollback:** per-file revert.
- **Success:** worldgen + registry-set code compiles and bootstraps.

### M8 — Data Component Migration
- **Goal:** Sweep any remaining component-affected APIs not handled in M4 (item attribute components, food
  component, trims). (Repo has 0 raw item-NBT sites — mostly indirect.)
- **Affected:** items/equipment touched in M4; trim datagen.
- **Systems:** items, data components.
- **Deps:** M4.
- **Risks:** subtle attribute/food component wiring.
- **Validation:** compile; runtime tooltips/attributes (M12).
- **Rollback:** per-file revert.
- **Success:** no deprecated NBT/attribute APIs remain.

### M9 — Parent Mod Integration Migration
- **Goal:** Reconcile all Aether/Nitrogen/Cumulus base-class usages: creative tabs, accessory bases (Curios
  signature → `ResourceLocation`), entity/renderer/model bases, `AetherFeatureStates`/`AetherTags`/`AetherConfig`,
  Cumulus **2.0.x** menu/title-screen rewrite, `SplashRendererAccessor`.
- **Affected:** `item/equipment/accessories/**`, `AncientAetherCreativeModeTabs`, `client/gui/**`,
  `AncientAetherMenus`, entity/renderer subclasses.
- **Systems:** parent integration, accessories, GUI.
- **Deps:** M2, M4, M5, M6.
- **Risks:** Cumulus 2.0.x is a rewrite; Curios attribute signature; parent renderer ctors.
- **Validation:** compile; title screen + accessories runtime (M12).
- **Rollback:** per-file revert.
- **Success:** full integration surface compiles.

### M10 — Datagen Migration
- **Goal:** Update datagen base providers (loot/tag/recipe/model/lang/sound/advancement/datamap/registry-sets)
  to 1.21 + Nitrogen/Aether base changes; criterion trigger codec; access transformer rewrite (SRG→official).
- **Affected:** `data/**`, `META-INF/accesstransformer.cfg`, `advancement/**`.
- **Systems:** datagen, ATs.
- **Deps:** M7, M9.
- **Risks:** AT silent failures; provider signature changes; trim datagen.
- **Validation:** `gradlew runData`; diff output vs committed `src/generated/resources` (regression baseline).
- **Rollback:** per-file revert; restore prior generated output.
- **Success:** datagen runs; diff explained (only intended deltas).

### M11 — Mixin Migration
- **Goal:** Re-verify/repair all 5 mixins against 1.21 mojmap + new Aether source (`Slider#convertBlock`,
  `AetherGrassBlock` ctor/`createBlockStateDefinition`/`randomTick`, `SpreadingSnowyDirtBlockAccessor`,
  `SnowyDirtBlock#getStateForPlacement`, `Block`, `PerlinNoise#maxValue`). Keep commented placement TODO as-is.
- **Affected:** `mixin/**`, `ancient_aether.mixins.json`.
- **Systems:** mixins.
- **Deps:** M2, M7.
- **Risks:** parent refactors may rename/remove targets → silent inject failures.
- **Validation:** mixin apply logs clean (`defaultRequire: 1`); grass/slider behavior at runtime (M12).
- **Rollback:** per-mixin revert.
- **Success:** all mixins apply; no `@Inject`/`@Shadow` failures.

### M12 — Feature Validation (local runtime)
- **Goal:** Launch client + dedicated server; validate registries load, content loads, integrations work.
- **Affected:** none (verification).
- **Systems:** all.
- **Deps:** M1–M11.
- **Risks:** runtime-only failures (registration order, classloading, missing assets).
- **Validation:** client + `gameTestServer`/server launch PASS; spawn entities, open title screen, equip
  accessories, summon boss (bar), generate Ancient Aether biomes/structures.
- **Rollback:** triage to owning milestone.
- **Success:** documented PASS per feature with evidence.

### M13 — Regression Testing
- **Goal:** Confirm parity with 0.10.2 feature set; datagen diff clean; no removed/stubbed features.
- **Affected:** none.
- **Systems:** all.
- **Deps:** M12.
- **Risks:** subtle behavior drift (attribute values, surface rules, loot).
- **Validation:** feature-inventory walkthrough vs Phase 1 list; datagen diff; logs clean.
- **Rollback:** fix forward to owning milestone.
- **Success:** all Phase-1 features present and behaving; no known regressions.

### M14 — Release Candidate
- **Goal:** Final cleanup, version bump (e.g. `1.21.1-0.11.0`), metadata ranges, changelog; green CI build.
- **Affected:** `gradle.properties`, `neoforge.mods.toml`, `.github/workflows/build.yml` (Java 21), README.
- **Systems:** build/release.
- **Deps:** M13.
- **Risks:** CI still on JDK 17.
- **Validation:** CI `build` PASS on JDK 21; artifact produced.
- **Rollback:** revert version/CI commit.
- **Success:** buildable, launchable (client+server), all deps resolve, all integrations/networking/rendering/
  registries/content/datagen/mixins function, no known regressions.
</content>
</invoke>
<invoke name="Read">
<parameter name="file_path">C:\Users\Ty\.claude\projects\C--Users-Ty-IdeaProjects-Ancient-Aether-1211\memory\MEMORY.md