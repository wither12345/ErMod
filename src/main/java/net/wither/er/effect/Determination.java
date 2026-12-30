package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class Determination extends MobEffect {
    private static final ResourceLocation DETERMINATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "ability.determination");
    public Determination() {
        super(MobEffectCategory.BENEFICIAL, 0xbbffbb);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, DETERMINATION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> 0.12 + a * 0.03);
    }
}
