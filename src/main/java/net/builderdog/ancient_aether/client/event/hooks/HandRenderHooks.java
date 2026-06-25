package net.builderdog.ancient_aether.client.event.hooks;

import com.aetherteam.aether.attachment.AetherDataAttachments;
import com.aetherteam.aether.item.EquipmentUtil;
import com.aetherteam.aether.item.accessories.AccessoryItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.AccessoryRenderer;
import net.builderdog.ancient_aether.client.renderer.accessory.ShieldRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.joml.Matrix4f;

import javax.annotation.Nullable;
import java.util.Objects;

public class HandRenderHooks {
    private static final RenderType MAP_BACKGROUND = RenderType.text(ResourceLocation.withDefaultNamespace("textures/map/map_background.png"));
    private static final RenderType MAP_BACKGROUND_CHECKERBOARD = RenderType.text(ResourceLocation.withDefaultNamespace("textures/map/map_background_checkerboard.png"));

    public static void renderShieldHandOverlay(ItemInHandRenderer itemInHandRenderer, @Nullable AbstractClientPlayer player, InteractionHand hand, float pitch, float swingProgress, float equippedProgress, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        if (player != null) {
            if (!player.getData(AetherDataAttachments.AETHER_PLAYER).isWearingInvisibilityCloak()) {
                EquipmentUtil.findFirstAccessory(player, (item) -> item.getItem() instanceof AccessoryItem).ifPresent((slotResult) -> {
                    String slotName = slotResult.reference().slotName();
                    int id = slotResult.reference().slot();
                    ItemStack itemStack = slotResult.stack();
                    AccessoriesCapability.getOptionally(player).ifPresent(cap -> {
                        AccessoriesContainer container = cap.getContainers().get(slotName);
                        if (container != null && container.shouldRender(id)) {
                            AccessoryRenderer renderer = AccessoriesRendererRegistry.getRenderer(itemStack.getItem());
                            if (renderer instanceof ShieldRenderer shieldRenderer) {
                                ItemStack heldItem = hand == InteractionHand.MAIN_HAND ? player.getMainHandItem() : player.getOffhandItem();
                                renderArmWithItem(itemInHandRenderer, shieldRenderer, itemStack, player, heldItem, hand, pitch, swingProgress, equippedProgress, poseStack, buffer, packedLight, HandRenderType.SHIELD);
                            }
                        }
                    });
                });
            }
        }
    }

    public static void renderArmWithItem(ItemInHandRenderer itemInHandRenderer, AccessoryRenderer renderer, ItemStack glovesStack, AbstractClientPlayer player, ItemStack heldItem, InteractionHand hand, float pitch, float swingProgress, float equippedProgress, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, HandRenderType handRenderType) {
        if (!player.isScoping()) {
            boolean isMainHand = hand == InteractionHand.MAIN_HAND;
            HumanoidArm humanoidarm = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();
            poseStack.pushPose();
            if (heldItem.isEmpty()) {
                if (isMainHand) {
                    renderPlayerArm(renderer, glovesStack, player, poseStack, buffer, combinedLight, swingProgress, equippedProgress, humanoidarm, handRenderType);
                }
            } else if (heldItem.is(Items.FILLED_MAP)) {
                if (isMainHand && player.getOffhandItem().isEmpty()) {
                    renderTwoHandedMap(itemInHandRenderer, renderer, glovesStack, player, heldItem, poseStack, buffer, combinedLight, swingProgress, equippedProgress, pitch, handRenderType);
                } else {
                    renderOneHandedMap(itemInHandRenderer, renderer, glovesStack, player, heldItem, poseStack, buffer, combinedLight, swingProgress, equippedProgress, humanoidarm, handRenderType);
                }
            }
            poseStack.popPose();
        }
    }

    public static void renderPlayerArm(AccessoryRenderer renderer, ItemStack glovesStack, AbstractClientPlayer player, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, float swingProgress, float equippedProgress, HumanoidArm arm, HandRenderType handRenderType) {
        boolean isSlim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        boolean flag = arm != HumanoidArm.LEFT;
        float f = flag ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swingProgress);
        float f2 = -0.3F * Mth.sin(f1 * Mth.PI);
        float f3 = 0.4F * Mth.sin(f1 * Mth.TWO_PI);
        float f4 = -0.4F * Mth.sin(swingProgress * Mth.PI);
        poseStack.translate(f * (f2 + 0.64F), f3 - 0.6F + equippedProgress * -0.6F, f4 - 0.72F);
        poseStack.mulPose(Axis.YP.rotationDegrees(f * 45.0F));
        float f5 = Mth.sin(swingProgress * swingProgress * Mth.PI);
        float f6 = Mth.sin(f1 * Mth.PI);
        poseStack.mulPose(Axis.YP.rotationDegrees(f * f6 * 70.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * f5 * -20.0F));
        poseStack.translate(f * -1.0F, 3.6F, 3.5F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * 120.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(200.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(f * -135.0F));
        float offset = 5.6F;
        if (isSlim) {
            offset = 5.65F;
        }
        poseStack.translate(f * offset, 0.0F, 0.0F);
        if (Objects.requireNonNull(handRenderType) == HandRenderType.SHIELD) {
            ((ShieldRenderer) renderer).renderFirstPerson(glovesStack, poseStack, buffer, combinedLight, player, arm);
        }
    }

    public static void renderTwoHandedMap(ItemInHandRenderer itemInHandRenderer, AccessoryRenderer renderer, ItemStack glovesStack, AbstractClientPlayer player, ItemStack heldItem, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, float swingProgress, float equippedProgress, float pitch, HandRenderType handRenderType) {
        float f = Mth.sqrt(swingProgress);
        float f1 = -0.2F * Mth.sin(swingProgress * Mth.PI);
        float f2 = -0.4F * Mth.sin(f * Mth.PI);
        poseStack.translate(0.0F, -f1 / 2.0F, f2);
        float f3 = calculateMapTilt(pitch);
        poseStack.translate(0.0F, 0.04F + equippedProgress * -1.2F + f3 * -0.5F, -0.72F);
        poseStack.mulPose(Axis.XP.rotationDegrees(f3 * -85.0F));

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        renderMapHand(renderer, glovesStack, player, poseStack, buffer, combinedLight, HumanoidArm.RIGHT, handRenderType);
        renderMapHand(renderer, glovesStack, player, poseStack, buffer, combinedLight, HumanoidArm.LEFT, handRenderType);
        poseStack.popPose();

        float f4 = Mth.sin(f * Mth.PI);
        poseStack.mulPose(Axis.XP.rotationDegrees(f4 * 20.0F));
        poseStack.scale(2.0F, 2.0F, 2.0F);
        renderMap(poseStack, buffer, combinedLight, heldItem);
    }

    public static void renderOneHandedMap(ItemInHandRenderer itemInHandRenderer, AccessoryRenderer renderer, ItemStack glovesStack, AbstractClientPlayer player, ItemStack heldItem, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, float swingProgress, float equippedProgress, HumanoidArm arm, HandRenderType handRenderType) {
        float f = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.translate(f * 0.125F, -0.125F, 0.0F);

        poseStack.pushPose();
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * 10.0F));
        renderPlayerArm(renderer, glovesStack, player, poseStack, buffer, combinedLight, swingProgress, equippedProgress, arm, handRenderType);
        poseStack.popPose();

        poseStack.pushPose();
        poseStack.translate(f * 0.51F, -0.08F + equippedProgress * -1.2F, -0.75F);
        float f1 = Mth.sqrt(swingProgress);
        float f2 = Mth.sin(f1 * Mth.PI);
        float f3 = -0.5F * f2;
        float f4 = 0.4F * Mth.sin(f1 * Mth.TWO_PI);
        float f5 = -0.3F * Mth.sin(swingProgress * Mth.PI);
        poseStack.translate(f * f3, f4 - 0.3F * f2, f5);
        poseStack.mulPose(Axis.XP.rotationDegrees(f2 * -45.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(f * f2 * -30.0F));
        renderMap(poseStack, buffer, combinedLight, heldItem);
        poseStack.popPose();
    }

    private static float calculateMapTilt(float pitch) {
        float value = 1.0F - pitch / 45.0F + 0.1F;
        value = Mth.clamp(value, 0.0F, 1.0F);
        return -Mth.cos(value * (float) Math.PI) * 0.5F + 0.5F;
    }

    private static void renderMap(PoseStack poseStack, MultiBufferSource buffer, int packedLight, ItemStack stack) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }

        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.38F, 0.38F, 0.38F);
        poseStack.translate(-0.5F, -0.5F, 0.0F);
        poseStack.scale(0.0078125F, 0.0078125F, 0.0078125F);

        MapId mapId = stack.get(DataComponents.MAP_ID);
        MapItemSavedData mapData = MapItem.getSavedData(stack, minecraft.level);
        VertexConsumer vertexConsumer = buffer.getBuffer(mapData == null ? MAP_BACKGROUND : MAP_BACKGROUND_CHECKERBOARD);
        Matrix4f matrix4f = poseStack.last().pose();
        vertexConsumer.addVertex(matrix4f, -7.0F, 135.0F, 0.0F).setColor(-1).setUv(0.0F, 1.0F).setLight(packedLight);
        vertexConsumer.addVertex(matrix4f, 135.0F, 135.0F, 0.0F).setColor(-1).setUv(1.0F, 1.0F).setLight(packedLight);
        vertexConsumer.addVertex(matrix4f, 135.0F, -7.0F, 0.0F).setColor(-1).setUv(1.0F, 0.0F).setLight(packedLight);
        vertexConsumer.addVertex(matrix4f, -7.0F, -7.0F, 0.0F).setColor(-1).setUv(0.0F, 0.0F).setLight(packedLight);

        if (mapData != null) {
            minecraft.gameRenderer.getMapRenderer().render(poseStack, buffer, mapId, mapData, false, packedLight);
        }
    }

    public static void renderMapHand(AccessoryRenderer renderer, ItemStack glovesStack, AbstractClientPlayer player, PoseStack poseStack, MultiBufferSource buffer, int combinedLight, HumanoidArm arm, HandRenderType handRenderType) {
        poseStack.pushPose();
        float f = arm == HumanoidArm.RIGHT ? 1.0F : -1.0F;
        poseStack.mulPose(Axis.YP.rotationDegrees(92.0F));
        poseStack.mulPose(Axis.XP.rotationDegrees(45.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(f * -41.0F));
        poseStack.translate(f * 0.3F, -1.1F, 0.45F);
        if (Objects.requireNonNull(handRenderType) == HandRenderType.SHIELD) {
            ((ShieldRenderer) renderer).renderFirstPerson(glovesStack, poseStack, buffer, combinedLight, player, arm);
        }
        poseStack.popPose();
    }

    public enum HandRenderType {
        SHIELD
    }
}
