package net.wither.er.entity.treasurehoarders;

import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedAttackGoal;
import net.minecraft.world.item.ItemStack;
import net.wither.er.mixins.RangedAttackGoalAccessor;

public class ThrowProjectileGoal extends RangedAttackGoal {

	private final PrepareItemRangedMob prepareMob;
	private final float attackRadius;
	private final float minDistanceSqr;
	private int prepareTicks;

	public ThrowProjectileGoal(PrepareItemRangedMob attackMob, double speedModifier, int attackInterval, float attackRadius, float minDistance) {
		super(attackMob, speedModifier, attackInterval, attackRadius);
		this.prepareMob = attackMob;
		this.attackRadius = attackRadius;
		this.minDistanceSqr = minDistance * minDistance;
	}

	@Override
	public boolean canUse() {
		return super.canUse() && this.prepareMob.getCurrentPrepareCd() <= 0
				&& ((RangedAttackGoalAccessor) this).er$getTarget().distanceToSqr(((RangedAttackGoalAccessor) this).er$getMob()) > this.minDistanceSqr;
	}

	@Override
	public boolean canContinueToUse() {
		return super.canContinueToUse()
				&& ((RangedAttackGoalAccessor) this).er$getTarget().distanceToSqr(((RangedAttackGoalAccessor) this).er$getMob()) > this.minDistanceSqr;
	}

	@Override
	public void stop() {
		super.stop();
		this.prepareTicks = 0;
	}

	@Override
	public void start() {
		super.start();
		((RangedAttackGoalAccessor) this).er$getMob().setItemInHand(InteractionHand.MAIN_HAND, this.prepareMob.getPrepareItem());
		((RangedAttackGoalAccessor) this).er$getMob().startUsingItem(InteractionHand.MAIN_HAND);
	}

	@Override
	public void tick() {
		Mob mob = ((RangedAttackGoalAccessor) this).er$getMob();
		LivingEntity target = ((RangedAttackGoalAccessor) this).er$getTarget();
		double d0 = mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
		boolean flag = mob.getSensing().hasLineOfSight(target);

		mob.getLookControl().setLookAt(target, 30.0F, 30.0F);

		if (this.prepareTicks++ < this.prepareMob.getPrepareTime()) {
			return;
		}
		this.prepareTicks = 0;
		if (!flag) {
			return;
		}
		this.prepareMob.performRangedAttack(target, Mth.clamp((float) (Math.sqrt(d0) / (double) this.attackRadius), 0.1F, 1.0F));
		((RangedAttackGoalAccessor) this).er$getMob().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
		this.prepareMob.setPrepareCd();
	}
}