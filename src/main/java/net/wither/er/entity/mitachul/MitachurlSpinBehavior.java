package net.wither.er.entity.mitachul;

import net.mcreator.er.EntityHurtEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * 旋转攻击：持斧原地旋转，周期性挥砍周身敌人。
 */
public class MitachurlSpinBehavior extends Behavior<BlazingAxeMitachurl> {
    private int spinTick;

    public MitachurlSpinBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                BlazingAxeMitachurl.SPIN_DURATION, BlazingAxeMitachurl.SPIN_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob) {
        if (PyroAxeMitachurlAi.isBusy(mob))
            return false;
        Optional<LivingEntity> target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return !mob.getBrain().hasMemoryValue(PyroAxeMitachurlAi.SPIN_COOLDOWN) &&
                target.filter(t -> t.isAlive()
                                && mob.distanceToSqr(t) <= PyroAxeMitachurlAi.SPIN_RANGE * PyroAxeMitachurlAi.SPIN_RANGE)
                        .isPresent();
    }

    @Override
    protected void tick(@NotNull ServerLevel serverLevel, @NotNull BlazingAxeMitachurl body, long gameTime) {
        super.tick(serverLevel, body, gameTime);
        this.spinTick ++ ;
        // 旋转期间持续朝攻击目标移动（目标不在范围内也追）
        body.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(target -> {
            if (target.isAlive()) {
                body.lookAtTarget(target);
                body.getNavigation().moveTo(target, 1.0D);
            }
        });
        // 每 0.5s 判定一次，周身 3 格半径横扫
        if (this.spinTick >= 6 && (this.spinTick - 6) % 10 == 0) {
            Level level = body.level();
            level.getEntitiesOfClass(LivingEntity.class, body.getBoundingBox().inflate(2.5, 0, 2.5), e -> EntityHurtEvent.shouldHurt(e, body))
                    .forEach(e -> e.hurt(body.damageSources().mobAttack(body), 0.8F * (float) body.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        }
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob, long gameTime) {
        return true;
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        if (mob.getAction() != AbstractMitachurl.Action.NORMAL) return;
        mob.setAction(AbstractMitachurl.Action.SPIN);
        mob.getNavigation().stop();
        this.spinTick = 0;
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.getBrain().setMemoryWithExpiry(PyroAxeMitachurlAi.SPIN_COOLDOWN, Unit.INSTANCE, 40);
        mob.setAction(AbstractMitachurl.Action.NORMAL);
    }
}