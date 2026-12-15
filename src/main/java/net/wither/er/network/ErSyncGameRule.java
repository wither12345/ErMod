package net.wither.er.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.wither.er.init.ErGameRules;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber

public record ErSyncGameRule(int values) implements CustomPacketPayload {
	public static final CustomPacketPayload.Type<ErSyncGameRule> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("er", "sync_game_rule"));
	public static final StreamCodec<ByteBuf, ErSyncGameRule> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ErSyncGameRule::values, ErSyncGameRule::new);
	private static boolean runningStamina = true;
	private static boolean staminaConsumable = true;

	@Override
	public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}

	/**
	 * 处理游戏规则同步
	 * 一个int代表多个规则
	 * 低2位表示running_stamina
	 * 高2位表示staminaConsumable
	 * 00/10 -> 未更改
	 * 01 -> 更改为false
	 * 11 -> 更改为true
	 **/
	public static void handle(final ErSyncGameRule data, final IPayloadContext context) {
		if (!Minecraft.getInstance().level.isClientSide())
			return;
		context.enqueueWork(() -> {
			if((data.values & 0b0001) != 0)
				runningStamina = (data.values & 0b0010) != 0;
			if((data.values & 0b0100) != 0)
				staminaConsumable = (data.values & 0b1000) != 0;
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
			PacketDistributor.sendToAllPlayers(new ErSyncGameRule(value));
		}
	}
}