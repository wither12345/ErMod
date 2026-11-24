package net.wither.er.entity;

import net.mcreator.er.init.ErModEntities;
import net.mcreator.er.init.ErModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(value = Dist.CLIENT, _interface = ItemSupplier.class)
public class ThrownKnife extends AbstractArrow implements ItemSupplier {
	private static final EntityDataAccessor<ItemStack> KNIFE_STACK = SynchedEntityData.defineId(ThrownKnife.class, EntityDataSerializers.ITEM_STACK);

	public ThrownKnife(EntityType<? extends ThrownKnife> type, Level level) {
		super(type, level);
	}

	public ThrownKnife(Level level, LivingEntity owner, ItemStack stack) {
		super(ErModEntities.THROWN_KNIFE.get(), owner, level, stack, null);
		this.entityData.set(KNIFE_STACK, stack.copy());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
		super.defineSynchedData(builder);
		builder.define(KNIFE_STACK, ItemStack.EMPTY);
	}

	@Override
	protected @NotNull ItemStack getDefaultPickupItem() {
		return new ItemStack(ErModItems.KNIFE.get());
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.entityData.set(KNIFE_STACK, this.getPickupItemStackOrigin().copy());
	}

	@Override
	public @NotNull ItemStack getItem() {
		return this.entityData.get(KNIFE_STACK);
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		Entity target = result.getEntity();
		float velocity = (float) this.getDeltaMovement().length();
		float damage = (float) (this.getBaseDamage() * velocity);
		Entity source = this.getOwner() != null ? this.getOwner() : this;
		DamageSource damagesource;
		if(source instanceof Player player)
			damagesource = player.damageSources().playerAttack(player);
		else if(source instanceof LivingEntity living)
			damagesource = living.damageSources().mobAttack(living);
		else
			damagesource = this.damageSources().trident(this, source);

		if(this.level() instanceof ServerLevel serverlevel) {
			damage = EnchantmentHelper.modifyDamage(serverlevel, this.getItem(), target, damagesource, damage);
			if (target.hurt(damagesource, damage)) {
				if (target instanceof LivingEntity living) {
					this.doKnockback(living, damagesource);
				}
				EnchantmentHelper.doPostAttackEffectsWithItemSource(serverlevel, target, damagesource, this.getItem());
				this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
			} else {
				this.setDeltaMovement(this.getDeltaMovement().multiply(-0.1, -0.1, -0.1));
			}
		}
		this.playSound(SoundEvents.TRIDENT_HIT, 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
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