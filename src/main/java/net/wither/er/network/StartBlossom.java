package net.wither.er.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.wither.er.entity.outcrop.Blossom;
import org.jetbrains.annotations.NotNull;

public record StartBlossom(int entityId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<StartBlossom> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("er", "start_blossom"));
    public static final StreamCodec<ByteBuf, StartBlossom> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, StartBlossom::entityId,
            StartBlossom::new);

    @Override
    public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final StartBlossom data, final IPayloadContext context) {
        if(context.player() instanceof ServerPlayer serverPlayer && serverPlayer.level().getEntity(data.entityId) instanceof Blossom blossom){
            blossom.start();
        }
    }
}