package net.builderdog.ancient_aether.item.equipment.tools.abilities;

import net.builderdog.ancient_aether.AncientAether;
import net.minecraft.resources.ResourceLocation;

public interface ValkyrumSwordRange {
    ResourceLocation BLOCK_RANGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AncientAether.MODID, "valkyrum_sword_block_interaction_range");
    ResourceLocation ENTITY_RANGE_MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(AncientAether.MODID, "valkyrum_sword_entity_interaction_range");
    double RANGE_MODIFIER = 1.0;
}
