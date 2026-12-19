package net.wither.er.network;

import net.mcreator.er.ErMod;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;
import net.wither.er.init.ErGameRules;

import java.util.function.Supplier;

@Mod.EventBusSubscriber
public record ErSyncGameRule(int values) {
	private static boolean runningStamina = true;
	private static boolean staminaConsumable = true;

	public ErSyncGameRule(FriendlyByteBuf buffer) {
		this(buffer.readInt());
	}

	public static void buffer(ErSyncGameRule message, FriendlyByteBuf buffer) {
		buffer.writeInt(message.values());
	}


	public static void handle(final ErSyncGameRule data, final Supplier<NetworkEvent.Context> contextSupplier) {
		if (Minecraft.getInstance().level == null)
			return;
		if (!Minecraft.getInstance().level.isClientSide())
			return;
		contextSupplier.get().enqueueWork(() -> {
			if((data.values & 0b0001) != 0)
				runningStamina = (data.values & 0b0010) != 0;
			if((data.values & 0b0100) != 0)
				staminaConsumable = (data.values & 0b1000) != 0;
			contextSupplier.get().setPacketHandled(true);
		});
	}

	public static void update(int value) {
		if((value & 0b0001) != 0)
			runningStamina = (value & 0b0010) != 0;
		if((value & 0b0100) != 0)
			staminaConsumable = (value & 0b1000) != 0;
	}

	public static boolean getRunningStamina() {
		return runningStamina;
	}

	public static boolean getStaminaConsumable() {
		return staminaConsumable;
	}

	@SubscribeEvent
	public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
		if (event.getEntity().level() instanceof ServerLevel level) {
			runningStamina = level.getLevelData().getGameRules().getBoolean(ErGameRules.RUNNING_STAMINA_CONSUMABLE);
			staminaConsumable = level.getLevelData().getGameRules().getBoolean(ErGameRules.STAMINA_CONSUMABLE);
			int value = 0b0101;
			value |= runningStamina ? 0b0010 : 0;
			value |= staminaConsumable ? 0b1000 : 0;
			ErMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new ErSyncGameRule(value));
		}
	}
}