package net.wither.er.entity.mitachul;

import net.mcreator.er.EntityHurtEvent;
import net.mcreator.er.init.ErModEntities;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 火斧丘丘王掷出的史莱姆弹射物。
 *
 * <p>有两种形态，由附魔流程决定：</p>
 * <ul>
 *   <li>熄灭的史莱姆（附魔后）：命中造成物理伤害，不含元素</li>
 *   <li>爆炸史莱姆（未附魔直接掷出）：命中造成火元素伤害并伴随爆炸粒子</li>
 * </ul>
 */
public class MitachurlThrownSlime extends AbstractHurtingProjectile {

	private static final EntityDataAccessor<Boolean> DATA_EXTINGUISHED = SynchedEntityData.defineId(MitachurlThrownSlime.class, EntityDataSerializers.BOOLEAN);

	public MitachurlThrownSlime(EntityType<? extends AbstractHurtingProjectile> type, Level level) {
		super(type, level);
	}

	/** 由丘丘王掷出史莱姆弹射物。@param extinguished 是否熄灭（true=附魔后熄灭，物理伤害；false=爆炸，火元素伤害） */
	public MitachurlThrownSlime(BlazingAxeMitachurl thrower, boolean extinguished) {
		super(ErModEntities.MITACHURL_THROWN_SLIME.get(), thrower.level());
		this.setOwner(thrower);
		this.setExtinguished(extinguished);
		Vec3 pos = thrower.getEyePosition().add(thrower.getLookAngle().scale(0.6D)).subtract(0, 0.2D, 0);
		this.moveTo(pos.x, pos.y, pos.z, thrower.getYRot(), 0.0F);
		LivingEntity target = thrower.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
		Vec3 motion;
		if (target != null && target.isAlive()) {
			double gravity = this.getDefaultGravity();
			// 先用当前距离粗估飞行时间，用于目标移动提前量预测
			double estDist = this.position().distanceTo(target.getEyePosition());
			double flyTime = Math.min(6.0D + estDist * 0.2D, 12.0D);
			// 提前量：按目标当前速度预测其飞行结束时的位置，玩家冲刺也不易脱靶
			Vec3 lookAhead = target.getDeltaMovement().scale(flyTime);
			Vec3 toTarget = target.getEyePosition().add(lookAhead).subtract(this.position());
			double dist = toTarget.horizontalDistance();
			// 用精确距离重新定飞行时间（更短更快，减少移动误差与过冲）
			flyTime = Math.min(6.0D + dist * 0.2D, 12.0D);
			// 离散重力模型（先位移后减速）：落点 y 偏差为 g*T*(T-1)/2，
			// 故垂直初速 = 高度差/T + g*(T-1)/2，保证 T 刻后精确到达预测点
			double speed = dist / flyTime;
			double upSpeed = toTarget.y / flyTime + 0.5D * gravity * (flyTime - 1.0D);
			Vec3 dir = dist > 1.0E-4D
					? new Vec3(toTarget.x / dist, 0, toTarget.z / dist)
					: thrower.getLookAngle();
			motion = dir.scale(speed).add(0, upSpeed, 0);
		} else {
			motion = thrower.getLookAngle().scale(0.8D).add(0, 0.45D, 0);
		}
		this.setDeltaMovement(motion);
	}

	public boolean isExtinguished() {
		return this.entityData.get(DATA_EXTINGUISHED);
	}

	public void setExtinguished(boolean extinguished) {
		this.entityData.set(DATA_EXTINGUISHED, extinguished);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_EXTINGUISHED, false);
	}

	@Override
	public void tick() {
		super.tick();
		this.applyGravity();
	}

	@Override
	protected boolean shouldBurn() {
		return false;
	}

	@Override
	protected void onHitEntity(@NotNull EntityHitResult result) {
		super.onHitEntity(result);
		if (this.level().isClientSide) {
			return;
		}
		if (result.getEntity() instanceof LivingEntity target) {
			if (this.isExtinguished()) {
				double base = 1;
				Entity owner = this.getOwner();
				if (owner instanceof LivingEntity livingOwner) {
					AttributeInstance instance = livingOwner.getAttribute(Attributes.ATTACK_DAMAGE);
					base = instance == null ? 1 : instance.getValue();
				}
				target.hurt(this.damageSources().mobProjectile(this, owner instanceof LivingEntity livingEntity? livingEntity : null), (float) base * 0.5f);
			} else {
				this.explode();
			}
		}
		this.discard();
	}

	@Override
	protected void onHitBlock(@NotNull BlockHitResult blockHitResult) {
		super.onHitBlock(blockHitResult);
		if (!this.isExtinguished()) {
			this.explode();
		}
		this.discard();
	}

	private void explode() {
		double base ;
		Entity owner = this.getOwner();
		if (owner instanceof LivingEntity livingOwner) {
			AttributeInstance instance = livingOwner.getAttribute(Attributes.ATTACK_DAMAGE);
			base = instance == null ? 4 : instance.getValue();
		}
		else base = 4;
		if (this.level() instanceof ServerLevel serverlevel) {
			serverlevel.sendParticles(ParticleTypes.EXPLOSION, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
			serverlevel.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.NEUTRAL, 1.0F, 1.0F);
			serverlevel.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(1.5), e -> EntityHurtEvent.shouldHurt(e, owner))
					.forEach(e -> e.hurt(this.damageSources().explosion(this, owner), (float) (base * 0.75)));
		}
	}

	@Override
	protected double getDefaultGravity() {
		return 0.1;
	}

	@Override
	protected @Nullable ParticleOptions getTrailParticle() {
		return this.isExtinguished() ? ParticleTypes.SMOKE : ParticleTypes.FLAME;
	}

	@Override
	public void addAdditionalSaveData(@NotNull CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putBoolean("Extinguished", this.isExtinguished());
	}

	@Override
	public void readAdditionalSaveData(@NotNull CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		if (tag.contains("Extinguished")) {
			this.setExtinguished(tag.getBoolean("Extinguished"));
		}
	}
}