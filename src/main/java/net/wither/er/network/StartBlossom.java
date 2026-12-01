package net.wither.er.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.wither.er.entity.outcrop.Blossom;

import java.util.function.Supplier;

public record StartBlossom(int entityId) {

	public StartBlossom(FriendlyByteBuf buf){
		this(buf.readInt());
	}

	public static void buffer(StartBlossom message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.entityId());
	}

	public static void handle(final StartBlossom data, final Supplier<NetworkEvent.Context> contextSupplier) {
		NetworkEvent.Context context = contextSupplier.get();
		context.enqueueWork(() -> {
			if(context.getSender() == null) return;
			if (context.getSender().level().getEntity(data.entityId) instanceof Blossom blossom) {
				blossom.start();
			}
		});
		context.setPacketHandled(true);
	}
}