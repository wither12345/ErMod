package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class OverloadEffect extends MobEffect {
    private static final ResourceLocation OVERLOAD = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "ability.overloaded");
    public OverloadEffect() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, OVERLOAD, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> 0.2 + a * 0.05);
    }
}
