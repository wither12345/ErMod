package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * 旋转攻击：持斧原地旋转，周期性挥砍周身敌人。
 *
 * <p>范围判定和伤害在 {@link BlazingAxeMitachurl#tickSpin()} 内完成。
 */
public class MitachurlSpinBehavior extends Behavior<BlazingAxeMitachurl> {

    public MitachurlSpinBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
            BlazingAxeMitachurl.SPIN_DURATION, BlazingAxeMitachurl.SPIN_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, BlazingAxeMitachurl mob) {
        if (PyroAxeMitachurlAi.isBusy(mob)) {
            return false;
        }
        Optional<LivingEntity> target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return target.filter(t -> t.isAlive()
                && mob.distanceToSqr(t) <= PyroAxeMitachurlAi.SPIN_RANGE * PyroAxeMitachurlAi.SPIN_RANGE)
            .isPresent();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        return mob.getAction() == AbstractMitachurl.Action.SPIN;
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.spinAttack();
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        if (mob.getAction() == AbstractMitachurl.Action.SPIN) {
            mob.setAction(AbstractMitachurl.Action.NORMAL);
        }
    }
}