package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * 战斗行为：贴近目标进入缠斗圈。技能由高优先级的技能行为负责，本行为只负责站位与追击。
 *
 * <ol>
 *   <li>正在放技能时：原地站桩（不写入移动目标）；</li>
 *   <li>距离较近时：不再移动（等待技能行为出手）；</li>
 *   <li>距离较远时：朝目标设置 {code WALK_TARGET} 追击。</li>
 * </ol>
 */
public class MitachurlFightBehavior extends Behavior<BlazingAxeMitachurl> {

    private static final int STAY_DURATION = 1_000_000;
    /** 追击停止距离（格），少于该距离就停下等待技能出手。 */
    public static final double CLOSE_RANGE = 3.2D;

    public MitachurlFightBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT), STAY_DURATION, STAY_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, BlazingAxeMitachurl mob) {
        return !PyroAxeMitachurlAi.isBusy(mob);
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        return mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
            .filter(LivingEntity::isAlive)
            .isPresent();
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob, long gameTime) {
        tickCombat(level, mob);
    }

    @Override
    protected void tick(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob, long gameTime) {
        tickCombat(level, mob);
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
    }

    private void tickCombat(ServerLevel level, BlazingAxeMitachurl mob) {
        if (PyroAxeMitachurlAi.isBusy(mob)) {
            mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            return;
        }
        Optional<LivingEntity> oTarget = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        if (oTarget.isEmpty() || !oTarget.get().isAlive()) {
            return;
        }
        LivingEntity target = oTarget.get();
        double dist = mob.distanceToSqr(target);
        // 追击停止范围（平方）
        double closeRangeSq = CLOSE_RANGE * CLOSE_RANGE;
        if (dist > closeRangeSq) {
            mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target.blockPosition(), 1.0F, 2));
            mob.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(target.blockPosition()));
        } else {
            mob.getBrain().eraseMemory(MemoryModuleType.WALK_TARGET);
            mob.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(target.blockPosition()));
        }
    }
}