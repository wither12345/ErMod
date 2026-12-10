package net.wither.er.entity.mitachul;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Unit;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.behavior.Behavior;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.ElementSource;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.init.ElementRegistry;
import net.wither.er.item.data.ItemAuraContainer;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.Optional;

/**
 * 获取史莱姆：手伸向身下抓出一只火史莱姆，随后：
 * <ul>
 *   <li>若大斧已带火元素（已附魔）——直接把史莱姆掷向敌人；</li>
 * </ul>
 *
 * {@code GRAB_SLIME → ENCHANT → THROW_AXE} 状态机逐帧驱动，本行为只负责启动技能、期间面向目标，
 * 并在整套动作结束后收尾。大斧始终握在手上，被掷出的是火史莱姆。
 */
public class MitachurlGetSlimeBehavior extends Behavior<BlazingAxeMitachurl> {
    private int slimeCastTicks;
    public MitachurlGetSlimeBehavior() {
        super(Map.of(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT),
            BlazingAxeMitachurl.GET_SLIME_DURATION + BlazingAxeMitachurl.ENCHANT_DURATION + BlazingAxeMitachurl.THROW_DURATION,
            BlazingAxeMitachurl.GET_SLIME_DURATION + BlazingAxeMitachurl.ENCHANT_DURATION + BlazingAxeMitachurl.THROW_DURATION);
    }

    @Override
    protected boolean checkExtraStartConditions(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob) {
        // 站桩且冷却就绪，目标在抓取范围内
        if (PyroAxeMitachurlAi.isBusy(mob) || mob.getBrain().hasMemoryValue(PyroAxeMitachurlAi.SLIME_COOLDOWN))
            return false;
        Optional<LivingEntity> target = mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET);
        return target.filter(t -> t.isAlive()
                && mob.distanceToSqr(t) <= PyroAxeMitachurlAi.GRAB_SLIME_RANGE * PyroAxeMitachurlAi.GRAB_SLIME_RANGE)
            .isPresent();
    }

    @Override
    protected boolean canStillUse(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl mob, long gameTime) {
        if(mob.getAction() != AbstractMitachurl.Action.THROW_SLIME) return true;

        return this.slimeCastTicks <= BlazingAxeMitachurl.THROW_DURATION;
    }

    @Override
    protected void start(@NotNull ServerLevel level, @NotNull BlazingAxeMitachurl body, long gameTime) {
        body.setAction(AbstractMitachurl.Action.GRAB_SLIME);
        body.getNavigation().stop();
        this.slimeCastTicks = 0;
    }

    @Override
    protected void tick(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET)
            .filter(LivingEntity::isAlive)
            .ifPresent(mob::lookAtTarget);
        this.slimeCastTicks++;
        switch (mob.getAction()) {
            case GRAB_SLIME -> {
                // 抓取阶段：持物姿势举至出手位，附魔就绪后掷出
                if (this.slimeCastTicks >= BlazingAxeMitachurl.GET_SLIME_DURATION) {
                    this.slimeCastTicks = 0;
                    if (mob.axeHasPyroAura()) {
                        this.throwSlime(mob, false);
                    } else {
                        this.enchantAxe(mob);
                    }
                }
            }
            case ENCHANT -> {
                // 附魔阶段：大斧注入火元素，史莱姆耗尽火变熄灭，随后掷出
                if (this.slimeCastTicks >= BlazingAxeMitachurl.ENCHANT_DURATION) {
                    this.slimeCastTicks = 0;
                    this.throwSlime(mob, true);
                }
            }
            case THROW_SLIME -> {}
            default -> throwSlime(mob, true);
        }
    }

    @Override
    protected void stop(@NotNull ServerLevel level, BlazingAxeMitachurl mob, long gameTime) {
        mob.setAction(AbstractMitachurl.Action.NORMAL);
        mob.getBrain().setMemoryWithExpiry(PyroAxeMitachurlAi.SLIME_COOLDOWN, Unit.INSTANCE, 100);
    }

    private void enchantAxe(BlazingAxeMitachurl body) {
        body.setAction(AbstractMitachurl.Action.ENCHANT);
        body.getNavigation().stop();
        ItemStack axe = body.getItemInHand(InteractionHand.MAIN_HAND);
        if (body.axeHasPyroAura()) return;

        axe.update(DataComponentsRegister.AURA_CONTAINER.get(), new AuraContainer(), container -> {
            container.addAura(new ItemAuraContainer(body, container),
                    new ElementSource(ElementRegistry.PYRO.get(), null, 1.2F, true));
            return container;
        });
        AuraContainer container = axe.get(DataComponentsRegister.AURA_CONTAINER.get());
        if(container != null)
            axe.set(DataComponentsRegister.AURA_ELEMENTS.get(), container.toInt());
    }

    private void throwSlime(BlazingAxeMitachurl body, boolean extinguished) {
        body.setAction(AbstractMitachurl.Action.THROW_SLIME);
        body.getNavigation().stop();
        Level level = body.level();
        if (level instanceof ServerLevel serverlevel) {
            MitachurlThrownSlime slime = new MitachurlThrownSlime(body, extinguished);
            serverlevel.addFreshEntity(slime);
            body.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.8F);
        }
    }
}