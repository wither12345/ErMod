package net.wither.er.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.wither.er.compat.xaero.XaeroWaypointBridge;

public record LeyLineWaypointActivated(BlockPos pos, int kind) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<LeyLineWaypointActivated> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("er", "ley_line_waypoint_activated"));

	public static final StreamCodec<ByteBuf, LeyLineWaypointActivated> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, LeyLineWaypointActivated::pos,
			ByteBufCodecs.VAR_INT, LeyLineWaypointActivated::kind,
			LeyLineWaypointActivated::new);

	@Override
	public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	public static void handle(final LeyLineWaypointActivated data, final IPayloadContext context) {
		context.enqueueWork(() -> {
			if (!ModList.get().isLoaded("xaerominimap"))
				return;
			try {
				XaeroWaypointBridge.addWaypoint(data.pos(), data.kind());
			} catch (LinkageError e) {
				XaeroWaypointBridge.logLinkError(e);
			}
		});
	}
}
