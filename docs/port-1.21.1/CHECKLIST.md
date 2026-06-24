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

- [ ] All 118 sites migrated (mechanical sweep; verify each compiles).

---

## 2. Equipment — ArmorMaterial / Tier / tool attributes  — **M4 / M8**
- [ ] `item/equipment/AncientAetherArmorTiers.java:17` — `enum … implements ArmorMaterial`. ArmorMaterial is
  now a **registered record** + `Holder<ArmorMaterial>`; layers are data. Full rewrite + datagen.
- [ ] `item/equipment/armor/AncientAetherArmorItem.java:14` — ctor takes `ArmorMaterial material` → `Holder<ArmorMaterial>`.
- [ ] `item/equipment/armor/ValkyrumArmor.java` — armor subclass (verify ctor/attributes).
- [ ] `item/equipment/AncientAetherItemTiers.java:10` — `enum … implements Tier`; **`getLevel()` removed**
  (1.21 `Tier` uses `getIncorrectBlocksForDrops()` TagKey + `createToolProperties`/`enchantmentValue`).
- [ ] `block/blocktype/ValkyrumBlock.java:20` — `tieredItem.getTier().getLevel() >= 5` (no `getLevel()` in 1.21).
- [ ] Valkyrum tools override `getAttributeModifiers(EquipmentSlot, ItemStack)` — **method removed in 1.20.5**
  (attributes are components): `ValkyrumSwordItem.java:18`, `ValkyrumPickaxeItem.java:19`, `ValkyrumHoeItem.java:19`,
  `ValkyrumAxeItem.java:19`, `ValkyrumLanceItem.java:22`, `ValkyrumShovelItem.java:19`.
- [ ] `item/equipment/tools/abilities/ValkyrumSwordRange.java:17-22` — `extendReachModifier` builds a
  `Multimap<Attribute,AttributeModifier>` with `NeoForgeMod.BLOCK_REACH/ENTITY_REACH` + `Operation.ADDITION` +
  UUID modifiers. Rework to component-based `ItemAttributeModifiers` + vanilla interaction-range attributes.
- [ ] `item/equipment/weapons/AncientSwordItem.java`, `tools/divine/*`, `tools/abilities/DivineTool.java`
  — verify tool ctors (attack damage/speed now via `Item.Properties.attributes(...)`).

---

## 3. Attribute modifiers (UUID→ResourceLocation, Operation rename, Holder keys)  — **M4**
Pattern: `new AttributeModifier\(` / `Operation\.(ADDITION|MULTIPLY_BASE|MULTIPLY_TOTAL)` / `Multimap<Attribute`.
`Operation.ADDITION`→`ADD_VALUE`, `MULTIPLY_BASE`→`ADD_MULTIPLIED_BASE`, `MULTIPLY_TOTAL`→`ADD_MULTIPLIED_TOTAL`.
`Multimap<Attribute,…>`→`Multimap<Holder<Attribute>,…>`. Curios signature change (see §4).
- [ ] `accessories/pendants/HermesPendantItem.java:26` (MOVEMENT_SPEED, MULTIPLY_TOTAL)
- [ ] `accessories/pendants/WarriorPendantItem.java:26` (ARMOR_TOUGHNESS, ADDITION)
- [ ] `accessories/pendants/ValkyrumPendantItem.java:26-27` (BLOCK_REACH/ENTITY_REACH, ADDITION)
- [ ] `accessories/pendants/AncientPendantItem.java:26` (ATTACK_SPEED, ADDITION)
- [ ] `accessories/pendants/GrowthPendantItem.java:26` (MAX_HEALTH, ADDITION)
- [ ] `accessories/rings/GrowthRingItem.java:24` (MAX_HEALTH, ADDITION)
- [ ] `accessories/rings/AncientRingItem.java:24` (ATTACK_SPEED, ADDITION)
- [ ] `accessories/rings/ValkyrumRingItem.java:23-24` (BLOCK_REACH/ENTITY_REACH, ADDITION)
- [ ] `accessories/rings/WarriorRingItem.java:24` (ARMOR_TOUGHNESS, ADDITION)
- [ ] `accessories/rings/HermesRingItem.java:24` (MOVEMENT_SPEED, MULTIPLY_TOTAL)
- [ ] `accessories/miscellaneous/StrengthStoneItem.java:22` (ATTACK_DAMAGE, MULTIPLY_TOTAL)
- [ ] `tools/abilities/ValkyrumSwordRange.java:21-22` (see §2)
- [ ] `effect/AncientAetherEffects.java:14` — `DivineProtectionEffect().addAttributeModifier(Attributes.ARMOR_TOUGHNESS, "C…E", 3, Operation.ADDITION)` — `MobEffect.addAttributeModifier` signature changed (ResourceLocation id).
- [ ] `event/hooks/AbilityHooks.java:95-96,119-120` — `stack.getAttributeModifiers(EquipmentSlot)` (removed; now
  `stack.getAttributeModifiers()` → `ItemAttributeModifiers`), `.get(Attributes.ATTACK_DAMAGE/ARMOR)`,
  `AttributeModifier::getAmount` (→ `amount()`).

## 4. Curios accessory/renderer API  — **M9**
Pattern: `SlotContext` / `getAttributeModifiers(SlotContext` / `ICurioRenderer` / `CuriosRendererRegistry` / `CuriosApi`.
1.21 Curios: `getAttributeModifiers(SlotContext, ResourceLocation, ItemStack)` (was UUID); renderer + inventory APIs changed.
- [ ] All 11 accessory `getAttributeModifiers(SlotContext, UUID, ItemStack)` overrides (rings ×5, pendants ×5, StrengthStone) — change UUID→ResourceLocation.
- [ ] `accessories/shields/ShieldOfRemediationItem.java:17` — `curioTick(SlotContext, ItemStack)` (verify).
- [ ] `client/renderer/accessory/ShieldRenderer.java:29,45,60-61` — `implements ICurioRenderer`, `render(...)`, `followHeadRotations/followBodyRotations`.
- [ ] `client/renderer/AncientAetherRenderers.java:83-92` — `CuriosRendererRegistry.register(...)` ×8.
- [ ] `client/event/hooks/HandRenderHooks.java:35,37,…` — `CuriosApi.getCuriosInventory(...)`, `CuriosRendererRegistry.getRenderer(...)`, `ICurioRenderer` (verify inventory API).

## 5. NeoForge reach attributes → vanilla  — **M3**
Pattern: `NeoForgeMod\.(BLOCK_REACH|ENTITY_REACH)`. → `Attributes.BLOCK_INTERACTION_RANGE` / `ENTITY_INTERACTION_RANGE`.
- [ ] `ValkyrumPendantItem.java:26-27` · `ValkyrumRingItem.java:23-24` · `tools/abilities/ValkyrumSwordRange.java:21-22`.

## 6. ToolAction(s) → ItemAbility/ItemAbilities  — **M3**
Pattern: `ToolActions?\.` / `ToolAction `.
- [ ] `event/hooks/AbilityHooks.java:52,54` — `ToolAction action`, `ToolActions.AXE_STRIP`.
- [ ] `event/listeners/ability/ToolAbilityListener.java:24` — `event.getToolAction()`.
- [ ] `block/blocktype/GrapeVineBlock.java:136,148` — `ToolActions.SHEARS_CARVE`, `canPerformAction`.
- [ ] `item/equipment/tools/valkyrum/ValkyrumLanceItem.java:30-31` — `canPerformAction(ItemStack, ToolAction)`, `ToolActions.DEFAULT_SWORD_ACTIONS`, `SWORD_SWEEP`.

## 7. Spawn eggs — DeferredSpawnEggItem removed  — **M3**
- [ ] `item/AncientAetherItems.java:130-134` — 5× `new DeferredSpawnEggItem(...)` → vanilla `SpawnEggItem` (NeoForge deferred-capable).

## 8. Food / effects (Holder<MobEffect>, builder rename)  — **M4**
- [ ] `item/AncientAetherItems.java:56` — `FoodProperties.Builder().saturationMod(0.6F)` → `saturationModifier`.
- [ ] `item/AncientAetherItems.java:57` — `.effect(() -> new MobEffectInstance(...), 1.0F)` (supplier form) → `effect(MobEffectInstance, prob)`.
- [ ] `new MobEffectInstance(...)` sites (MobEffect→Holder): `tools/abilities/DivineTool.java:19,22`,
  `event/hooks/EntityHooks.java:36`, `entity/projectile/MutatedAechorNeedle.java:26`,
  `entity/projectile/SporeBomb.java:38-39`, `entity/projectile/RemedyCrystal.java:57`.
- [ ] `effect/AncientAetherEffects.java` — `DeferredHolder<MobEffect, MobEffect>` usable as Holder (verify).

## 9. Networking (Nitrogen payload rewrite + Aether packets)  — **M5**
Pattern: `PacketRelay\.|BasePacket|BossInfoPacket|INBTSynchable|ToolDebuffPacket|ZephyrSnowballHitPacket|setSynched`.
- [ ] `attachments/AncientAetherPlayerAttachment.java:3,4,13,31,49` — `implements INBTSynchable`, `BasePacket getSyncPacket(...)`, `setSynched(...)`.
- [ ] `entity/monster/boss/MutatedAechorPlant.java:370,380` — `PacketRelay.sendToPlayer(new BossInfoPacket.Display/Remove(...))`.
- [ ] `entity/projectile/WindBlow.java:93` — `PacketRelay.sendToPlayer(new ZephyrSnowballHitPacket(...))`.
- [ ] `event/hooks/AbilityHooks.java:74` — `PacketRelay.sendToNear(new ToolDebuffPacket(true), ...)`.

## 10. Datapack registries / trims (`BootstapContext`→`BootstrapContext`, trim factories)  — **M7 / M10**
**Note: 1.20.x spelled it `BootstapContext` (vanilla typo); 1.21 fixes it to `BootstrapContext`** — affects ALL bootstrap methods.
- [ ] `data/generators/AncientAetherRegistrySets.java:20-29` — `RegistrySetBuilder` add(...) chain (verify keys).
- [ ] `AncientAetherTrimMaterials.java:27,32,36,37` — `BootstapContext<TrimMaterial>`, `TrimMaterial.create(name, ingredient, index, Component, Map<ArmorMaterials,String>)` — **`ArmorMaterials` enum removed**, factory changed.
- [ ] `AncientAetherTrimPatterns.java:16,31,43,44` — `extends TrimPatterns`, `BootstapContext<TrimPattern>`, `new TrimPattern(location, Holder<Item>, Component, boolean)` (ctor changed).
- [ ] All other `bootstrap(BootstapContext<…>)`: Carvers, Biomes, BiomeModifiers, Noises, ProcessorLists, MoaTypes, Structures, features/*, placement/* (sweep `BootstapContext`).
- [ ] `item/AncientAetherItems.java:98-106` — `SmithingTemplateItem.createArmorTrimTemplate(...)` ×9 (verify).
- [ ] `data/providers/AncientAetherItemModelProvider.java:38` — `NitrogenItemModelProvider.VANILLA_TRIM_MATERIALS` (verify Nitrogen 1.21).

## 11. Runtime packs  — **M3**
- [ ] `AncientAether.java:133-148` — `Pack.readMetaAndCreate(...)` ×3 + `PathPackResources.PathResourcesSupplier(path, true)` ×3 (signatures changed in 1.21).

## 12. Cumulus menus (target 2.0.x rewrite)  — **M9**
Pattern: `Cumulus|CumulusConfig|CumulusClient|Menu`.
- [ ] `client/gui/AncientAetherMenus.java:3-5,17,31,38,40` — `Cumulus.MENU_REGISTRY_KEY`, `Menu`, `Menu.Background`, `Menu.Properties`, `new Menu(...)`.
- [ ] `client/AncientAetherClient.java:4,35-46` — `CumulusConfig.CLIENT.enable_menu_list_button/active_menu`.
- [ ] `event/listeners/MenuListener.java:3,16` — `CumulusClient.MENU_HELPER`.
- [ ] `event/hooks/MenuHooks.java:8` — `menuHelper.prepareMenu(...)`.
- [ ] `client/gui/screen/AncientAetherTitleScreen.java:110` — `ClientHooks.renderMainMenu(...)` (Cumulus client hook).
- [ ] `mixin` reference to Cumulus `SplashRendererAccessor` (verify in 2.0.x).

## 13. Rendering (renderToBuffer/RenderType/parent ctors)  — **M6**
- [ ] `client/renderer/**` (11 entity + 3 BE renderers, models, layers) — verify `renderToBuffer` signature
  (1.21 dropped explicit overlay/packed-color args in places), parent renderer/model ctors (`CrystalModel`,
  `ValkyrieWingsModel`, `DartLayer`, `GlovesRenderer`, `PendantRenderer`), `ShieldRenderer` (§4).

## 14. Mixins  — **M11**
- [ ] `mixin/common/AetherGrassBlockMixin.java` — `<init>`, `createBlockStateDefinition`, `randomTick`;
  uses parent `SpreadingSnowyDirtBlockAccessor`; keep commented `aa$getPlacedState` TODO **as-is**.
- [ ] `mixin/common/SnowyDirtMixin.java` — `getStateForPlacement`.
- [ ] `mixin/common/BlockMixin.java` — `@Shadow defaultBlockState()`, `registerDefaultState(...)`.
- [ ] `mixin/common/SliderMixin.java` — parent `Slider#convertBlock` (remap=false).
- [ ] `mixin/common/accessor/PerlinNoiseAccessor.java` — `@Invoker callMaxValue` on `PerlinNoise#maxValue`.
- [ ] `ancient_aether.mixins.json` — `compatibilityLevel JAVA_17`→`JAVA_21`.

## 15. Access transformer (SRG→Mojang official names)  — **M10**
- [ ] `META-INF/accesstransformer.cfg` — rewrite SRG member names (`f_194676_`, `m_194697_`, `m_194683_`,
  `f_254732_`, `m_254900_`, `m_41435_`) to 1.21 Mojang official names; re-verify `WorldgenRegistryDumpReport`,
  `RegistrySetBuilder`, `TreeDecorator$Context`, `SurfaceRules$SequenceRuleSource`, `Slime$*Goal`, `Item.getPlayerPOVHitResult` still exist.

## 16. Build / metadata  — **M1 / M2**
- [ ] `gradle.properties` — minecraft_version 1.21.1, neo 21.1.233, ranges, Parchment 1.21.1, dep versions.
- [ ] `build.gradle` — Java toolchain 17→21, NeoGradle 7.0.x, AeroBlender → `curse.maven:aeroblender-879879:5911923`, add GlitchFiend maven for TerraBlender if needed.
- [ ] `META-INF/mods.toml` → `META-INF/neoforge.mods.toml` (rename + format; keep `[[mixins]]`).
- [ ] `.github/workflows/build.yml` — JDK 17→21 (M14).
- [ ] Remove `libs/aeroblender-1.20.4-1.0.1-neoforge.jar` after CurseMaven swap.
</content>
