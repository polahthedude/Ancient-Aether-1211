# Ancient Aether 1.21.1 Port — Exhaustive API-Usage Checklist (Milestone 0)

> Generated 2026-06-24 from the 1.20.4 source tree. Every migration-sensitive call site is enumerated
> here and mapped to its milestone. Check off `[x]` as each is migrated. Companion to `ANALYSIS.md`.
> Reproduce any list with the noted grep pattern over `src/main/java`.

Legend: file references are `path:line`. **M#** = owning milestone.

---

## 1. `new ResourceLocation(...)` → `ResourceLocation.fromNamespaceAndPath(...)` / `.parse(...)`  — **M4**
Pattern: `new ResourceLocation\(`. **118 occurrences across 52 files.** Per-file counts:

- AncientAether.java:1 · AncientAetherTags.java:5 · client/AncientAetherSoundEvents.java:1
- advancement/data `AncientAetherAdvancementData.java`:17 · `AncientAetherBlockStateData.java`:8
- client/gui `AncientAetherMenus.java`:9 · `AncientAetherTitleScreen.java`:4 · `AncientAetherMenuButton.java`:1 · `AncientAetherModUpdateIndicator.java`:1
- data/providers `AncientAetherItemModelProvider.java`:9 · `AncientAetherBlockStateProvider.java`:3 · `AncientAetherRecipeProvider.java`:1
- data/resources/registries: `AncientAetherMoaTypes.java`:8 · `AncientAetherBiomes.java`:1 · `AncientAetherBiomeModifiers.java`:1 · `AncientAetherCarvers.java`:1 · `AncientAetherStructures.java`:1 · `AncientAetherNoises.java`:1 · `AncientAetherProcessorLists.java`:1 · `AncientAetherTrimMaterials.java`:1 · `AncientAetherTrimPatterns.java`:1 · `placement/AncientAetherPlacementUtils.java`:1 · `features/AncientAetherFeatureUtils.java`:1 · `features/AncientAetherMiscFeatures.java`:2
- data/resources `AncientAetherLoot.java`:1
- world: `tree/AncientAetherTreeGrowers.java`:1 · `feature/DungeonEntranceFeature.java`:2 · `structure/jigsaw/BuriedJigsawStructure.java`:1
- entity: `miscellaneous/AncientAetherBoat.java`:2 · `monster/boss/MutatedAechorPlant.java`:2
- block `blocktype/ObeliskBlock.java`:1
- item `AncientAetherItems.java`:4
- item/equipment/accessories: `pendants/HermesPendantItem.java`:1 · `pendants/GrowthPendantItem.java`:1 · `pendants/ValkyrumPendantItem.java`:1 · `pendants/WarriorPendantItem.java`:1 · `pendants/AncientPendantItem.java`:1 · `shields/ShieldAccessoryItem.java`:2
- client/renderer: `AncientAetherRenderers.java`:2 · `AncientAetherModelLayers.java`:1 · `player/layer/ValkyrumWingsLayer.java`:1 · entity/`FluffaloRenderer.java`:2 · `FestiveSwetRenderer.java`:1 · `AeronauticLeaperRenderer.java`:1 · `AncientAetherBoatRenderer.java`:2 · `AeronauticDartRenderer.java`:1 · `RemedyCrystalRenderer.java`:1 · `MutatedAechorPlantRenderer.java`:1 · `MutatedAechorNeedleRenderer.java`:1 · `SporeBombRenderer.java`:1 · `SlammrootRenderer.java`:1 · `layers/MutatedAechorPlantEmissiveLayer.java`:1

- [x] All 118 sites migrated (mechanical sweep; verify each compiles). **Done M4.**

---

## 2. Equipment — ArmorMaterial / Tier / tool attributes  — **M4 / M8**
- [x] `item/equipment/AncientAetherArmorTiers.java:17` — rewritten as class with `DeferredRegister<ArmorMaterial>`. **Done M4.**
- [x] `item/equipment/armor/AncientAetherArmorItem.java:14` — ctor updated to `Holder<ArmorMaterial>`; getArmorTexture removed. **Done M4.**
- [x] `item/equipment/armor/ValkyrumArmor.java` — interface with static methods, no ctor changes needed. **Done M4.**
- [x] `item/equipment/AncientAetherItemTiers.java:10` — `getLevel()` removed; added `getIncorrectBlocksForDrops()` with two new tags. **Done M4.**
- [x] `block/blocktype/ValkyrumBlock.java:20` — now compares `tier == DIVINE || tier == VALKYRUM`. **Done M4.**
- [x] Valkyrum tools — all 6 rewritten with new 2-arg ctor + `.attributes(createAttributes(...).withModifierAdded(...))`. **Done M4.**
- [x] `item/equipment/tools/abilities/ValkyrumSwordRange.java` — rewritten to constants-only (RL + value). **Done M4.**
- [x] `item/equipment/weapons/AncientSwordItem.java`, `tools/divine/*`, `tools/abilities/DivineTool.java`
  — tool ctors updated to 2-arg form with `.attributes(...)`. **Done M4.**

---

## 3. Attribute modifiers (UUID→ResourceLocation, Operation rename, Holder keys)  — **M4**
Pattern: `new AttributeModifier\(` / `Operation\.(ADDITION|MULTIPLY_BASE|MULTIPLY_TOTAL)` / `Multimap<Attribute`.
- [x] All 5 pendant accessory items — converted to Accessories `getDynamicModifiers` with RL-based `AttributeModifier`. **Done M4.**
- [x] All 5 ring accessory items — same. **Done M4.**
- [x] `accessories/miscellaneous/StrengthStoneItem.java` — same. **Done M4.**
- [x] `tools/abilities/ValkyrumSwordRange.java` — see §2. **Done M4.**
- [x] `effect/AncientAetherEffects.java:14` — UUID string → RL, ADDITION → ADD_VALUE. **Done M4.**
- [x] `event/hooks/AbilityHooks.java:95-96,119-120` — replaced `getAttributeModifiers(EquipmentSlot)` with `forEachModifier`; `getAmount()` → `amount()`. **Done M4.**

## 4. Curios accessory/renderer API  — **M9**
Pattern: `SlotContext` / `getAttributeModifiers(SlotContext` / `ICurioRenderer` / `CuriosRendererRegistry` / `CuriosApi`.
- [x] All 11 accessory `getAttributeModifiers(SlotContext, UUID, ItemStack)` overrides (rings ×5, pendants ×5, StrengthStone) — migrated to Accessories `getDynamicModifiers` early in M4 (forced: Curios not in classpath). **Done M4.**
- [x] `accessories/shields/ShieldOfRemediationItem.java:17` — `curioTick` → Accessories `tick(ItemStack, SlotReference)`. **Done M4.**
- [x] `client/renderer/accessory/ShieldRenderer.java` — `implements AccessoryRenderer`; render sig → `<M extends LivingEntity>(ItemStack, SlotReference, PoseStack, EntityModel<M>, ...)`;
  `followHeadRotations` removed (no Accessories equivalent); `followBodyRotations` → `AccessoryRenderer.followBodyRotations`. **Done M9.**
- [x] `client/renderer/AncientAetherRenderers.java` — `CuriosRendererRegistry.register` → `AccessoriesRendererRegistry.registerRenderer` ×8; method renamed `registerAccessoryRenderers`. **Done M9.**
- [x] `client/event/hooks/HandRenderHooks.java` — `findFirstCurio` → `findFirstAccessory`; `getCuriosInventory`/`getStacksHandler`/`getRenders` → `AccessoriesCapability.getOptionally`/`getContainers`/`shouldRender`; `ICurioRenderer` → `AccessoryRenderer`; `CuriosRendererRegistry.getRenderer` → `AccessoriesRendererRegistry.getRenderer`. **Done M9.**

## 5. NeoForge reach attributes → vanilla  — **M3**
Pattern: `NeoForgeMod\.(BLOCK_REACH|ENTITY_REACH)`. → `Attributes.BLOCK_INTERACTION_RANGE` / `ENTITY_INTERACTION_RANGE`.
- [x] `ValkyrumPendantItem.java` · `ValkyrumRingItem.java` · `tools/abilities/ValkyrumSwordRange.java` · Valkyrum tool ctors · `AbilityHooks.java` — all done as part of M4 equipment/accessory migration. **Done M4.**

## 6. ToolAction(s) → ItemAbility/ItemAbilities  — **M3**
Pattern: `ToolActions?\.` / `ToolAction `.
- [x] `AbilityHooks.java` — already uses `ItemAbility action`, `ItemAbilities.AXE_STRIP`. **Was done in M3.**
- [x] `ToolAbilityListener.java` — already uses `ItemAbility itemAbility = event.getItemAbility()`. **Was done in M3.**
- [x] `GrapeVineBlock.java:136,148` — already uses `ItemAbilities.SHEARS_CARVE`. **Was done in M3.**
- [x] `ValkyrumLanceItem.java:32-34` — already uses `ItemAbilities.DEFAULT_SWORD_ACTIONS`, `ItemAbilities.SWORD_SWEEP`. **Was done in M3.**
  All `ToolActions.*` import/usage confirmed gone (grep verified M8). **Done M8.**

## 7. Spawn eggs — DeferredSpawnEggItem removed  — **M3**
- [x] `item/AncientAetherItems.java:130-134` — `DeferredSpawnEggItem` still present in NeoForge 21.1.233
  (verified via javap); no change needed. Existing 5× usages are correct for 1.21.1. **Done M8.**

## 8. Food / effects (Holder<MobEffect>, builder rename)  — **M4**
- [x] `item/AncientAetherItems.java` — `saturationMod` → `saturationModifier`; `NATURES_BOOST.get()` → `NATURES_BOOST`. **Done M4.**
- [x] `new MobEffectInstance(...)` sites — all `.get()` removed from DeferredHolder refs: `DivineTool`, `EntityHooks`, `MutatedAechorNeedle`, `SporeBomb`, `RemedyCrystal`. **Done M4.**
- [x] `effect/AncientAetherEffects.java` — `DeferredHolder` implements `Holder<MobEffect>`; confirmed no `.get()` needed. **Done M4.**

## 9. Networking (Nitrogen payload rewrite + Aether packets)  — **M5**
- [x] `attachments/AncientAetherPlayerAttachment.java` — `BasePacket getSyncPacket` → `SyncPacket getSyncPacket` returning new `AncientAetherPlayerSyncPacket`. **Done M5.**
- [x] `network/packet/AncientAetherPlayerSyncPacket.java` — NEW: extends `SyncEntityPacket<AncientAetherPlayerAttachment>`, registered in `AncientAether.java` as `playToClient`. **Done M5.**
- [x] `entity/monster/boss/MutatedAechorPlant.java` — `PacketRelay.sendToPlayer(pkt, player)` → `PacketDistributor.sendToPlayer(player, pkt)`. **Done M5.**
- [x] `entity/projectile/WindBlow.java` — same. **Done M5.**
- [x] `event/hooks/AbilityHooks.java` — `PacketRelay.sendToNear(pkt, x, y, z, 10, dim)` → `PacketDistributor.sendToPlayersNear((ServerLevel) level, null, x, y, z, 10, pkt)`. **Done M5.**

## 10. Datapack registries / trims (`BootstapContext`→`BootstrapContext`, trim factories)  — **M7 / M10**
**Note: 1.20.x spelled it `BootstapContext` (vanilla typo); 1.21 fixes it to `BootstrapContext`** — affects ALL bootstrap methods.
- [x] All 17 files with `BootstapContext` — mechanical rename to `BootstrapContext` (import + usage).
  Carvers, BiomeModifiers, MoaTypes, Noises, ProcessorLists, Structures, TrimMaterials, TrimPatterns,
  FeatureUtils, MiscFeatures, OreFeatures, TreeFeatures, VegetationFeatures, MiscPlacements,
  OrePlacements, PlacementUtils, VegetationPlacements. **Done M7.**
- [x] `AncientAetherRegistrySets.java` — `RegistrySetBuilder` chain verified; no `BootstapContext` import needed. **Done M7.**
- [x] `AncientAetherTrimMaterials.java` — `ArmorMaterials` (old enum) removed; `Map<ArmorMaterials,String>`
  → `Map<Holder<ArmorMaterial>,String>`; imports updated to `Holder` + `ArmorMaterial`. `TrimMaterial.create`
  signature unchanged (Component before Map in factory), factory call correct. **Done M7.**
- [x] `AncientAetherTrimPatterns.java` — `extends TrimPatterns` still valid (class not removed in 1.21.1);
  `new TrimPattern(RL, Holder<Item>, Component, boolean)` constructor unchanged. `BootstapContext` renamed. **Done M7.**
- [x] `item/AncientAetherItems.java:98-106` — `SmithingTemplateItem.createArmorTrimTemplate(ResourceKey<TrimPattern>)`
  still exists in 1.21.1; no change needed. **Done M7.**
- [x] `data/providers/AncientAetherItemModelProvider.java:38` — `NitrogenItemModelProvider.VANILLA_TRIM_MATERIALS`
  confirmed present in Nitrogen 1.21.1-1.1.25. No change needed. **Done M7.**

## 11. Runtime packs  — **M3**
- [x] `AncientAether.java` — already uses `event.addPackFinders(...)` (the 1.21.1 API); no `readMetaAndCreate` present. **Done M3.**

## 12. Cumulus menus (target 2.0.x rewrite)  — **M9**
Pattern: `Cumulus|CumulusConfig|CumulusClient|Menu`.
- [x] `client/gui/AncientAetherMenus.java` — complete rewrite: `DeferredRegister<Menu>`/`Cumulus.MENU_REGISTRY_KEY` removed; now `@CumulusEntrypoint implements MenuInitializer`; `Menu.Background`/`BooleanSupplier` condition removed; `new Menu(icon, name, screen, Properties().music().panorama(CubeMap))`. **Done M9.**
- [x] `client/AncientAetherClient.java` — removed `AncientAetherMenus.MENUS.register(bus)`; `registerCuriosRenderers` → `registerAccessoryRenderers`. `CumulusConfig.CLIENT` usage unchanged (still valid in 2.0.8). **Done M9.**
- [x] `event/listeners/MenuListener.java` — `ScreenEvent.Opening` / `CumulusClient.MENU_HELPER` removed; `listen()` now no-op (Cumulus 2.0.x registers menus automatically via scan). **Done M9.**
- [x] `event/hooks/MenuHooks.java` — `menuHelper.prepareMenu()` removed (method gone in Cumulus 2.0.x); class emptied. **Done M9.**
- [x] `client/gui/screen/AncientAetherTitleScreen.java:110` — `ClientHooks.renderMainMenu` unchanged (NeoForge 21.1.233 keeps this). **No change needed M9.**
- [x] `SplashRendererAccessor.cumulus$getSplash()` — verified present in Cumulus 2.0.8 jar. **No change needed M9.**

## 13. Rendering (renderToBuffer/RenderType/parent ctors)  — **M6**
- [x] All 5 custom `EntityModel` subclasses (`AeronauticLeaperModel`, `FluffaloModel`, `MutatedAechorPlantModel`,
  `SlammrootModel`, `SporeBombModel`) — `renderToBuffer(…,float r,g,b,a)` → `renderToBuffer(…,int color)`;
  all inner `ModelPart.render` calls updated to 5-param `(poseStack, vc, light, overlay, color)`. **Done M6.**
- [x] `FestiveSwetOuterLayer`, `ValkyrumWingsLayer`, `AncientAetherBoatRenderer`, `SporeBombRenderer` —
  caller-side `renderToBuffer(…,1f,1f,1f,1f)` → 4-param convenience `renderToBuffer(…)`. **Done M6.**
- [x] `ShieldRenderer` — `renderToBuffer` → 4-param; `ModelPart.render` → 4-param; `ItemRenderer.getArmorFoilBuffer`
  4-arg → 3-arg (removed one boolean). Curios-specific parts (ICurioRenderer, SlotContext) deferred to §4/M9. **Done M6.**
- [x] Parent ctors verified: `HierarchicalModel` still has no-arg ctor (FestiveSwetModel fine); `CrystalModel(ModelPart)`,
  `AbstractCrystalRenderer(Context, CrystalModel)`, `ValkyrieWingsModel(ModelPart)` — all unchanged in Aether 1.21.1.
  `DartLayer`, `GlovesRenderer`, `PendantRenderer` — constructors unchanged. **Done M6.**

## 14. Mixins  — **M10**
- [x] `mixin/common/AetherGrassBlockMixin.java` — targets `AetherGrassBlock`; `<init>`, `createBlockStateDefinition`,
  `randomTick` all verified present in Aether 1.21.1-1.5.9. `SpreadingSnowyDirtBlockAccessor.callCanBeGrass/callCanPropagate`
  confirmed in Aether 1.21.1 (same signature: `BlockState, LevelReader, BlockPos`). No changes needed. **Done M10.**
- [x] `mixin/common/SnowyDirtMixin.java` — `getStateForPlacement(BlockPlaceContext)` verified present in vanilla
  `SnowyDirtBlock` 1.21.1. No changes needed. **Done M10.**
- [x] `mixin/common/BlockMixin.java` — `@Shadow defaultBlockState()` and `registerDefaultState(BlockState)` both
  verified present in vanilla `Block` 1.21.1 (public final / protected final). No changes needed. **Done M10.**
- [x] `mixin/common/SliderMixin.java` — `Slider#convertBlock(BlockState)` verified present in Aether 1.21.1-1.5.9
  as `public BlockState convertBlock(BlockState)`. `remap=false` correct (targets Aether class, not vanilla). No changes needed. **Done M10.**
- [x] `mixin/common/accessor/PerlinNoiseAccessor.java` — `@Invoker callMaxValue` targets `PerlinNoise#maxValue()`
  verified as `protected double maxValue()` in 1.21.1. No changes needed. **Done M10.**
- [x] `ancient_aether.mixins.json` — already `compatibilityLevel JAVA_21` (set in M1). No change needed. **Done M10.**

## 15. Access transformer (SRG→Mojang official names)  — **M10**
- [x] `META-INF/accesstransformer.cfg` — fully rewritten for 1.21.1:
  - Removed `WorldgenRegistryDumpReport` (3 entries: `f_194676_`, `m_194697_`, `m_194683_`) — class renamed to
    `RegistryDumpReport` with completely different API; no addon code references it.
  - Removed `SurfaceRules$SequenceRuleSource` (was duplicated) — no addon code uses it directly.
  - Removed `RegistrySetBuilder$BuildState`, `RegistryContents`, `RegistryStub` — no addon code uses them.
  - Removed `RegistrySetBuilder f_254732_`/`m_254900_` (`entries` field / `createState` method) — private to
    `RegistrySetBuilder`; no addon code accesses them; NeoForge `DatapackBuiltinEntriesProvider` uses public API only.
  - `Item m_41435_` → `Item getPlayerPOVHitResult(...)` (Mojang name; method is already public in 1.21.1, entry is harmless).
  - `TreeDecorator$Context` (public-f) kept — used by `GrapeVineDecorator`; already public in 1.21.1, entry is harmless.
  - 4 Slime inner goal classes kept — still package-private in 1.21.1, needed by `AeronauticLeaper` + `Slammroot`.
  **Done M10.**

## 16. Build / metadata  — **M1 / M2**
- [ ] `gradle.properties` — minecraft_version 1.21.1, neo 21.1.233, ranges, Parchment 1.21.1, dep versions.
- [ ] `build.gradle` — Java toolchain 17→21, NeoGradle 7.0.x, AeroBlender → `curse.maven:aeroblender-879879:5911923`, add GlitchFiend maven for TerraBlender if needed.
- [ ] `META-INF/mods.toml` → `META-INF/neoforge.mods.toml` (rename + format; keep `[[mixins]]`).
- [ ] `.github/workflows/build.yml` — JDK 17→21 (M14).
- [ ] Remove `libs/aeroblender-1.20.4-1.0.1-neoforge.jar` after CurseMaven swap.
</content>
