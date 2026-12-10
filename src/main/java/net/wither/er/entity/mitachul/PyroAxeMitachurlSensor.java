package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 丘丘王感知器：与 {@code HydroSamachurlSensor} 相同，额外把未打友军标签的怪物也视为敌人。
 *
 * <p>逻辑：
 * <ol>
 *   <li>收集周围友军（命中 {@code #er:hilichurl} 标签）与敌人（无标签的 Player / IronGolem / Monster）。</li>
 *   <li>有敌人则记忆最近敌人；否则尝试沿袭友军目标；否则清空目标。</li>
 * </ol>
 */
public class PyroAxeMitachurlSensor extends Sensor<BlazingAxeMitachurl> {

    @Override
    protected void doTick(ServerLevel level, BlazingAxeMitachurl mob) {
        List<LivingEntity> allies = new ArrayList<>();
        List<LivingEntity> enemies = new ArrayList<>();

        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(PyroAxeMitachurlAi.SENSOR_RANGE))) {
            if (entity == mob || !entity.isAlive()) {
                continue;
            }
            if (entity.getType().is(PyroAxeMitachurlAi.HILICHURL_TAG)) {
                allies.add(entity);
            } else if (isEnemy(entity) && TargetingConditions.forCombat().test(mob, entity)) {
                enemies.add(entity);
            }
        }

        mob.getBrain().setMemory(PyroAxeMitachurlAi.NEARBY_ALLIES, allies);

        double rangeSq = PyroAxeMitachurlAi.SENSOR_RANGE * PyroAxeMitachurlAi.SENSOR_RANGE;
        LivingEntity target = findNearest(enemies, mob, rangeSq);
        if (target != null) {
            mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, target);
            return;
        }

        // 没有自己的敌人时，尝试沿用友军的攻击目标
        for (LivingEntity ally : allies) {
            if(ally instanceof Mob mob1 && mob1.getTarget() != null) {
                mob.getBrain().setMemory(MemoryModuleType.ATTACK_TARGET, mob1.getTarget());
                return;
            }
        }

        mob.getBrain().eraseMemory(MemoryModuleType.ATTACK_TARGET);
    }

    private static boolean isEnemy(LivingEntity entity) {
        return (entity instanceof Player player && !player.isCreative() && !player.isSpectator())
                || entity instanceof IronGolem || entity instanceof Villager;
    }

    private static LivingEntity findNearest(List<LivingEntity> candidates, BlazingAxeMitachurl mob, double rangeSq) {
        LivingEntity nearest = null;
        double best = rangeSq + 1;
        for (LivingEntity entity : candidates) {
            double dist = mob.distanceToSqr(entity);
            if (dist <= rangeSq && dist < best) {
                best = dist;
                nearest = entity;
            }
        }
        return nearest;
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return Set.of(PyroAxeMitachurlAi.NEARBY_ALLIES, MemoryModuleType.ATTACK_TARGET);
    }
}