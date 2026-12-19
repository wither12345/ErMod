package net.wither.er.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkEvent;
import net.wither.er.compat.xaero.XaeroWaypointBridge;

import java.util.function.Supplier;

public record LeyLineWaypointActivated(int x, int y, int z, int kind) {
	public LeyLineWaypointActivated(FriendlyByteBuf buf) {
		this(buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt());
	}

	public static void buffer(LeyLineWaypointActivated message, FriendlyByteBuf buffer) {
		buffer.writeVarInt(message.x());
		buffer.writeVarInt(message.y());
		buffer.writeVarInt(message.z());
		buffer.writeVarInt(message.kind());
	}

	public static void handle(final LeyLineWaypointActivated data, final Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		if (context.getDirection().getReceptionSide() != LogicalSide.CLIENT)
			return;
		context.enqueueWork(() -> {
			if (!ModList.get().isLoaded("xaerominimap"))
				return;
			try {
				XaeroWaypointBridge.addWaypoint(data.x(), data.y(), data.z(), data.kind());
			} catch (LinkageError e) {
				XaeroWaypointBridge.logLinkError(e);
			}
		});
		context.setPacketHandled(true);
	}
}