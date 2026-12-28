package net.wither.er.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class EffectBeneficial extends MobEffect{
    public EffectBeneficial(int color) {
        super(MobEffectCategory.BENEFICIAL, color);
    }
}
