package net.builderdog.ancient_aether.network.packet;

import com.aetherteam.nitrogen.attachment.INBTSynchable;
import com.aetherteam.nitrogen.network.packet.SyncEntityPacket;
import net.builderdog.ancient_aether.AncientAether;
import net.builderdog.ancient_aether.attachments.AncientAetherDataAttachments;
import net.builderdog.ancient_aether.attachments.AncientAetherPlayerAttachment;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import oshi.util.tuples.Quartet;

import java.util.function.Supplier;

public class AncientAetherPlayerSyncPacket extends SyncEntityPacket<AncientAetherPlayerAttachment> {
    public static final CustomPacketPayload.Type<AncientAetherPlayerSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(AncientAether.MODID, "sync_ancient_aether_player_attachment"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AncientAetherPlayerSyncPacket> STREAM_CODEC =
            StreamCodec.of((buf, packet) -> packet.write(buf), AncientAetherPlayerSyncPacket::decode);

    public AncientAetherPlayerSyncPacket(Quartet<Integer, String, INBTSynchable.Type, Object> quartet) {
        super(quartet);
    }

    public AncientAetherPlayerSyncPacket(int entityID, String key, INBTSynchable.Type type, Object value) {
        super(entityID, key, type, value);
    }

    @Override
    public CustomPacketPayload.Type<AncientAetherPlayerSyncPacket> type() {
        return TYPE;
    }

    public static AncientAetherPlayerSyncPacket decode(RegistryFriendlyByteBuf buf) {
        return new AncientAetherPlayerSyncPacket(SyncEntityPacket.decodeEntityValues(buf));
    }

    @Override
    public Supplier<AttachmentType<AncientAetherPlayerAttachment>> getAttachment() {
        return AncientAetherDataAttachments.ANCIENT_AETHER_PLAYER;
    }

    public static void execute(AncientAetherPlayerSyncPacket packet, IPayloadContext context) {
        SyncEntityPacket.execute(packet, context.player());
    }
}
