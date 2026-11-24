package net.wither.er.item;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.wither.er.entity.ThrownKnife;
import org.jetbrains.annotations.NotNull;

public class KnifeItem extends SwordItem {
	public static final int THROW_THRESHOLD_TIME = 3;
	public static final int MAX_USE_DURATION = 72000;
	public static final float MAX_THROW_SPEED = 3.0F;


	public KnifeItem() {
		super(Tiers.STONE, new Properties()
				.durability(Tiers.IRON.getUses()).attributes(SwordItem.createAttributes(Tiers.IRON, 2, -2.4F)));
	}

	@Override
	public @NotNull UseAnim getUseAnimation(@NotNull ItemStack stack) {
		return UseAnim.SPEAR;
	}

	@Override
	public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
		return MAX_USE_DURATION;
	}

	@Override
	public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getDamageValue() >= stack.getMaxDamage() - 1) {
			return InteractionResultHolder.fail(stack);
		}
		player.startUsingItem(hand);
		return InteractionResultHolder.consume(stack);
	}

	@Override
	public void releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity entity, int timeLeft) {
		if (entity instanceof Player player) {
			int used = this.getUseDuration(stack, entity) - timeLeft;
			if (used >= THROW_THRESHOLD_TIME) {
				float charge = getPowerForTime(used);
				float speed = MAX_THROW_SPEED * charge;
				if (!level.isClientSide) {
					stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(player.getUsedItemHand()));
					ThrownKnife knife = new ThrownKnife(level, player, stack);
					knife.pickup = player.getAbilities().instabuild ? AbstractArrow.Pickup.CREATIVE_ONLY : AbstractArrow.Pickup.ALLOWED;
					knife.setBaseDamage(player.getAttributeValue(Attributes.ATTACK_DAMAGE) / 3.0D);
					knife.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, speed, 1.0F);
					level.addFreshEntity(knife);
					level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
					if (!player.getAbilities().instabuild) {
						stack.shrink(1);
					}
				}
				player.awardStat(Stats.ITEM_USED.get(this));
			}
		}
	}

	public static float getPowerForTime(int charge) {
		float f = (float) charge / 20.0F;
		f = (f * f + f * 2.0F) / 3.0F;
		if (f > 1.0F) {
			f = 1.0F;
		}
		return f;
	}
}