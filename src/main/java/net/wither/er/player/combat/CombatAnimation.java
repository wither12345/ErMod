package net.wither.er.player.combat;

import net.mcreator.er.ERConfig;
import net.mcreator.er.ErMod;
import net.wither.er.item.fortuna.StellaFortuna;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;
import net.wither.er.network.ErCombatVariables;
import net.wither.er.network.ErItemVariables;

import java.util.function.Supplier;

@Mod.EventBusSubscriber
public class CombatAnimation {
	private static int pressTime = -1;

	@SubscribeEvent
	public static void onAttack(AttackEntityEvent event) {
		if (canUseAnimation(event.getEntity()) && SwingAnimation(event.getEntity()))
			event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onLeftClick(PlayerInteractEvent.LeftClickEmpty event) {
		if(canUseAnimation(event.getEntity())){
			ErMod.PACKET_HANDLER.sendToServer(new AnimationMessage());
		}
	}

    @SubscribeEvent
    public static void onLeftBlock(PlayerInteractEvent.LeftClickBlock event){
        Player player = event.getEntity();
        if(canUseAnimation(player)){
            event.setCanceled(true);
            ErMod.PACKET_HANDLER.sendToServer(new AnimationMessage());
        }
    }

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (pressTime > 0) {
			pressTime--;
			if (pressTime == 0)
				ErMod.PACKET_HANDLER.sendToServer(new ChargedAttackMessage());
		}
	}

	@SubscribeEvent
	public static void onMouseButtonPressed(InputEvent.MouseButton.Post event) {
		if (Minecraft.getInstance().level != null && Minecraft.getInstance().screen == null && event.getButton() == 0) {
			if (event.getAction() == 1)
				pressTime = 10;
			if (event.getAction() == 0)
				pressTime = -1;
		}
	}

	private static boolean canUseAnimation(Player player) {
		return ERConfig.ATTACK_ANIMATION.get() &&
				player.getCapability(ErItemVariables.PLAYER_VARIABLES).map(var ->
						var.Stella_Fortuna.getItem() instanceof StellaFortuna fortuna && fortuna.hasAnimation(player)).orElse(false);
	}

	public static boolean SwingAnimation(LivingEntity entity) {
		ErItemVariables.PlayerVariables var = entity.getCapability(ErItemVariables.PLAYER_VARIABLES).orElse(new ErItemVariables.PlayerVariables());
		ItemStack stellaFortuna = var.Stella_Fortuna;

		if (stellaFortuna == null)
			return false;
		Item item = stellaFortuna.getItem();
		ErCombatVariables.PlayerVariables vars = entity.getCapability(ErCombatVariables.PLAYER_VARIABLES).orElseGet(ErCombatVariables.PlayerVariables::new);
		if (item instanceof StellaFortuna SFitem && SFitem.hasAnimation(entity)) {
			if (vars.animationTime > SFitem.getFinishTick(entity, vars.animationId) || !entity.onGround()) {
				return true;
			}
			if (vars.animationTime > 0 && vars.animationId < SFitem.getNormal(entity) - 1)
				vars.animationId += 1;
			else
				vars.animationId = 0;
			entity.setSprinting(false);
			vars.animationTime = SFitem.getAnimationTick(entity, vars.animationId);
            vars.syncWithId(entity, 0b11);
			return true;
		}
		return false;
	}

	public record AnimationMessage() {
		public AnimationMessage(FriendlyByteBuf buffer) {
			this();
		}

		public static void buffer(AnimationMessage message, FriendlyByteBuf buffer) {
		}

		public static void handleData(final AnimationMessage message, final Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			ServerPlayer player = context.getSender();
			if (player == null)
				return;
			context.enqueueWork(() -> {
				SwingAnimation(player);
			});
			context.setPacketHandled(true);

		}
	}

	@Mod.EventBusSubscriber()
	public record ChargedAttackMessage() {
		public ChargedAttackMessage(FriendlyByteBuf buffer) {
			this();
		}

		public static void buffer(ChargedAttackMessage message, FriendlyByteBuf buffer) {
		}

		public static void handleData(final ChargedAttackMessage message, final Supplier<NetworkEvent.Context> contextSupplier) {
			NetworkEvent.Context context = contextSupplier.get();
			ServerPlayer player = context.getSender();
			if (player == null)
				return;
            context.enqueueWork(() -> player.getPersistentData().putBoolean("WaitingChargeAttack", true));
			context.setPacketHandled(true);
        }
	}
}