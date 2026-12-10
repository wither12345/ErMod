package net.wither.er.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.wither.er.client.gui.PreviewBlossomMenuScreen;
import net.wither.er.entity.outcrop.OutcropWave;

import java.util.List;

public record PreviewBlossomData(List<OutcropWave> waves, int entityId, int triggerPlayerId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<PreviewBlossomData> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("er", "preview_blossom"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PreviewBlossomData> STREAM_CODEC = StreamCodec.composite(
            OutcropWave.STREAM_CODEC.apply(ByteBufCodecs.list()), PreviewBlossomData::waves,
            ByteBufCodecs.VAR_INT, PreviewBlossomData::entityId,
            ByteBufCodecs.VAR_INT, PreviewBlossomData::triggerPlayerId,
            PreviewBlossomData::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final PreviewBlossomData data, final IPayloadContext context) {
        context.enqueueWork(() -> PreviewBlossomMenuScreen.handlePreviewPacket(data));
    }
}