package net.wither.er.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import net.wither.er.client.gui.PreviewBlossomMenuScreen;
import net.wither.er.entity.outcrop.OutcropWave;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public record PreviewBlossomData(List<OutcropWave> waves, int entityId, int triggerPlayerId) {

	public PreviewBlossomData(FriendlyByteBuf buf){
		this(readWaves(buf), buf.readInt(), buf.readInt());
	}

	public static void buffer(PreviewBlossomData message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.waves().size());
		for (OutcropWave wave : message.waves()) {
			wave.encode(buffer);
		}
		buffer.writeInt(message.entityId());
		buffer.writeInt(message.triggerPlayerId());
	}

	private static List<OutcropWave> readWaves(FriendlyByteBuf buf) {
		int size = buf.readInt();
		List<OutcropWave> waves = new ArrayList<>();
		for (int i = 0; i < size; i++) {
			waves.add(OutcropWave.decode(buf));
		}
		return waves;
	}

	public static void handle(final PreviewBlossomData data, final Supplier<NetworkEvent.Context> contextSupplier) {
		contextSupplier.get().enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> PreviewBlossomMenuScreen.handlePreviewPacket(data)));
		contextSupplier.get().setPacketHandled(true);
	}
}