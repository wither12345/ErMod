package net.wither.er.entity.mitachul;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * 闲置游荡行为：随机挑选方向前进，施放技能期间停止游荡。
 */
public class MitachurlWander extends Behavior<BlazingAxeMitachurl> {

    private static final int RANGE = 6;
    private static final int MIN_DURATION = 40;
    private static final int MAX_DURATION = 100;

    public MitachurlWander() {
        super(Map.of(), MIN_DURATION, MAX_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob) {
        return !PyroAxeMitachurlAi.isBusy(mob);
    }

    @Override
    protected boolean canStillUse(ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        // 游荡途中若开始技能动作，立即停下
        return !PyroAxeMitachurlAi.isBusy(mob);
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        int range = mob.getRandom().nextInt(RANGE * 2) - RANGE;
        int range1 = mob.getRandom().nextInt(RANGE * 2) - RANGE;
        BlockPos target = new BlockPos(mob.blockPosition().getX() + range, mob.blockPosition().getY(), mob.blockPosition().getZ() + range1);
        mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(target, 0.6F, 2));

        Vec3 vec3 = DefaultRandomPos.getPosAway(mob, 16, 7, target.getCenter());
        if (vec3 != null) {
            Path path = mob.getNavigation().createPath(vec3.x, vec3.y, vec3.z, 0);
            if (path != null) {
                mob.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(vec3, 1.0F, 2));
                mob.getNavigation().moveTo(path, 0.3);
            }
        }
    }
}