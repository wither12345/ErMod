package net.wither.er.entity;

import net.mcreator.er.init.ErModEntities;
import net.mcreator.er.init.ErModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class ThrownKnife extends AbstractArrow implements ItemSupplier {
	private static final EntityDataAccessor<ItemStack> KNIFE_STACK = SynchedEntityData.defineId(ThrownKnife.class, EntityDataSerializers.ITEM_STACK);


	public ThrownKnife(EntityType<? extends ThrownKnife> type, Level level) {
		super(type, level);
	}

	public ThrownKnife(Level level, LivingEntity owner, ItemStack stack) {
		super(ErModEntities.THROWN_KNIFE.get(), owner, level);
		this.entityData.set(KNIFE_STACK, stack.copy());
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(KNIFE_STACK, ItemStack.EMPTY);
	}

	@Override
	protected @NotNull ItemStack getPickupItem() {
		return this.getItem();
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.entityData.set(KNIFE_STACK, new ItemStack(ErModItems.KNIFE.get()));
	}

	@Override
	public @NotNull ItemStack getItem() {
		return this.entityData.get(KNIFE_STACK);
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		Entity entity = result.getEntity();
		float velocity = (float) this.getDeltaMovement().length();
		float damage = (float) (this.getBaseDamage() * velocity);
		if (entity instanceof LivingEntity livingentity) {
			damage += EnchantmentHelper.getDamageBonus(this.getItem(), livingentity.getMobType());
		}

		Entity entity1 = this.getOwner();
		DamageSource damagesource = this.damageSources().trident(this, entity1 == null ? this : entity1);
		SoundEvent soundevent = SoundEvents.TRIDENT_HIT;
		if (entity.hurt(damagesource, damage)) {
			if (entity.getType() == EntityType.ENDERMAN) {
				return;
			}

			if (entity instanceof LivingEntity livingEntity) {
                if (entity1 instanceof LivingEntity) {
					EnchantmentHelper.doPostHurtEffects(livingEntity, entity1);
					EnchantmentHelper.doPostDamageEffects((LivingEntity)entity1, livingEntity);
				}

				this.doPostHurtEffects(livingEntity);
			}
		}

		this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
		float f1 = 1.0F;

		this.playSound(soundevent, f1, 1.0F);
	}

	@Override
	protected @NotNull SoundEvent getDefaultHitGroundSoundEvent() {
		return SoundEvents.TRIDENT_HIT_GROUND;
	}

	@Override
	public void playerTouch(@NotNull Player player) {
		if (this.ownedBy(player) || this.getOwner() == null) {
			super.playerTouch(player);
		}
	}
}