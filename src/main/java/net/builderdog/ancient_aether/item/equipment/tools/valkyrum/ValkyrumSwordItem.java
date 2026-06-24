package net.builderdog.ancient_aether.item.equipment.tools.valkyrum;

import net.builderdog.ancient_aether.item.equipment.AncientAetherItemTiers;
import net.builderdog.ancient_aether.item.equipment.tools.abilities.ValkyrumSwordRange;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.SwordItem;

public class ValkyrumSwordItem extends SwordItem implements ValkyrumSwordRange {
    public ValkyrumSwordItem() {
        super(AncientAetherItemTiers.VALKYRUM, new Properties().attributes(
            SwordItem.createAttributes(AncientAetherItemTiers.VALKYRUM, 3, -2.4F)
                .withModifierAdded(Attributes.BLOCK_INTERACTION_RANGE, new AttributeModifier(BLOCK_RANGE_MODIFIER_ID, RANGE_MODIFIER, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE, new AttributeModifier(ENTITY_RANGE_MODIFIER_ID, RANGE_MODIFIER, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
        ));
    }
}
