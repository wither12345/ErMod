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
 * 获取史莱姆：手伸向身下抓出一只火史莱姆，随后：
 * <ul>
 *   <li>若大斧已带火元素（已附魔）——直接把史莱姆掷向敌人；</li>
 *   <li>否则——先为大斧附魔（{@link BlazingAxeMitachurl#enchantAxe()} 向元素容器注入火元素），再掷出史莱姆。</li>
 * </ul>
 *
 * <p>抓取、附魔与投掷三个阶段的推进由 {@link BlazingAxeMitachurl#tickSlimeCast()} 的
 * {@code GRAB_SLIME → ENCHANT → THROW_AXE} 状态机逐帧驱动，本行为只负责启动技能、期间面向目标，
 * 并在整套动作结束后收尾。大斧始终握在手上，被掷出的是火史莱姆。
 */
public class MitachurlGetSlimeBehavior extends Behavior<BlazingAxeMitachurl> {

    public MitachurlGetSlimeBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
            BlazingAxeMitachurl.GET_SLIME_DURATION + BlazingAxeMitachurl.ENCHANT_DURATION + BlazingAxeMitachurl.THROW_DURATION,
            BlazingAxeMitachurl.GET_SLIME_DURATION + BlazingAxeMitachurl.ENCHANT_DURATION + BlazingAxeMitachurl.THROW_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, BlazingAxeMitachurl mob) {
        // 站桩且冷却就绪，目标在抓取范围内
        if (PyroAxeMitachurlAi.isBusy(mob) || mob.grabSlimeCooldown > 0) {
            return false;
        }
        Optional<LivingEntity> target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return target.filter(t -> t.isAlive()
                && mob.distanceToSqr(t) <= PyroAxeMitachurlAi.GRAB_SLIME_RANGE * PyroAxeMitachurlAi.GRAB_SLIME_RANGE)
            .isPresent();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        AbstractMitachurl.Action action = mob.getAction();
        return action == AbstractMitachurl.Action.GRAB_SLIME
            || action == AbstractMitachurl.Action.ENCHANT
            || action == AbstractMitachurl.Action.THROW_AXE;
    }

    @Override
    protected void start(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.grabSlime();
    }

    @Override
    protected void tick(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
            .filter(LivingEntity::isAlive)
            .ifPresent(mob::lookAtTarget);
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        AbstractMitachurl.Action action = mob.getAction();
        if (action == AbstractMitachurl.Action.GRAB_SLIME
            || action == AbstractMitachurl.Action.ENCHANT
            || action == AbstractMitachurl.Action.THROW_AXE) {
            mob.setAction(AbstractMitachurl.Action.NORMAL);
        }
    }
}