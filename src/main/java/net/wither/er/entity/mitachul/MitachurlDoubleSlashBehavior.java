package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

public class MitachurlDoubleSlashBehavior extends Behavior<BlazingAxeMitachurl> {
    /** 起跳时机：行为启动后第 6 刻（距横扫判定约 1-2 刻），保证第一段在空中挥出。 */
    private static final int JUMP_TICK = 6;

    /** 起跳纵向速度倍率：高于默认跳跃，使滞空时间延长以容纳"举斧→下劈"两拍。 */
    private static final double JUMP_BOOST = 1.5D;

    private int tick;
    private @Nullable LivingEntity target;

    public MitachurlDoubleSlashBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
                BlazingAxeMitachurl.SLASH_DURATION, BlazingAxeMitachurl.SLASH_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, BlazingAxeMitachurl mob) {
        if (PyroAxeMitachurlAi.isBusy(mob) || mob.getBrain().hasMemoryValue(PyroAxeMitachurlAi.SLASH_COOLDOWN))
            return false;
        LivingEntity target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
        if(target == null || !target.isAlive() || target.distanceToSqr(mob) > PyroAxeMitachurlAi.SLASH_RANGE_SQRT)
            return false;
        this.target = target;
        return true;
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl body, long gameTime) {
        return true;
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        this.tick = 0;
        mob.setAction(AbstractMitachurl.Action.DOUBLE_SLASH);
        mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(t -> this.target = t);
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob, long gameTime) {
        this.tick ++ ;
        if (tick == JUMP_TICK && mob.onGround()) {
            mob.getJumpControl().jump();
            Vec3 motion = mob.getDeltaMovement();
            mob.setDeltaMovement(motion.x(), motion.y() * JUMP_BOOST, motion.z());
        }
        mob.lookAtTarget(target);
        // 第一段：横扫判定
        if (this.tick == 8) {
            mob.doHurtTarget(target);
            mob.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
        }
        // 第二段：下劈判定（前摇高举后手臂挥落至低位才命中）
        if (this.tick == 26) {
            mob.doHurtTarget(target);
            mob.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.8F);
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.setAction(AbstractMitachurl.Action.NORMAL);
        mob.getBrain().setMemoryWithExpiry(PyroAxeMitachurlAi.SLASH_COOLDOWN, Unit.INSTANCE, 100);
    }
}