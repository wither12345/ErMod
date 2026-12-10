package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * 二连劈：下蹲蓄力后高高跃起，第一段在空中横向横扫，下落时收斧高举，
 * 落地前顺势一记下劈重击。
 *
 * <p>前摇、起跳、判定与收招都在 {@link BlazingAxeMitachurl#tickSlash()} 与行为自身内完成，
 * 本行为负责在满足施放条件时启动技能、在恰当时机起跳、期间面向目标，
 * 并在动作结束后顺带收尾。
 */
public class MitachurlDoubleSlashBehavior extends Behavior<BlazingAxeMitachurl> {

    /** 起跳时机：行为启动后第 6 刻（距横扫判定约 1-2 刻），保证第一段在空中挥出。 */
    private static final int JUMP_TICK = 6;

    /** 起跳纵向速度倍率：高于默认跳跃，使滞空时间延长以容纳"举斧→下劈"两拍。 */
    private static final double JUMP_BOOST = 1.5D;

    private long startGameTime = -1L;

    public MitachurlDoubleSlashBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
            BlazingAxeMitachurl.SLASH_DURATION, BlazingAxeMitachurl.SLASH_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, BlazingAxeMitachurl mob) {
        // 必须站桩（未处于其他技能），且目标进入近战范围
        if (PyroAxeMitachurlAi.isBusy(mob)) {
            return false;
        }
        Optional<LivingEntity> target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return target.filter(t -> t.isAlive()
                && mob.distanceToSqr(t) <= PyroAxeMitachurlAi.SLASH_RANGE * PyroAxeMitachurlAi.SLASH_RANGE)
            .isPresent();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        return mob.getAction() == AbstractMitachurl.Action.DOUBLE_SLASH;
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        this.startGameTime = gameTime;
        mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(mob::doubleSlash);
    }

    @Override
    protected void tick(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
            .filter(LivingEntity::isAlive)
            .ifPresent(mob::lookAtTarget);
        // 前摇蓄势完成后高高跃起：第一段横砍腾空挥出，下落时收斧高举再顺势下劈
        if (gameTime - this.startGameTime == JUMP_TICK && mob.onGround()) {
            mob.getJumpControl().jump();
            Vec3 motion = mob.getDeltaMovement();
            mob.setDeltaMovement(motion.x(), motion.y() * JUMP_BOOST, motion.z());
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        if (mob.getAction() == AbstractMitachurl.Action.DOUBLE_SLASH) {
            mob.setAction(AbstractMitachurl.Action.NORMAL);
        }
    }
}