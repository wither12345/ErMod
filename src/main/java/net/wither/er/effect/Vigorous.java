package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.mcreator.er.init.ErModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class Vigorous extends MobEffect {
    private static final ResourceLocation VIGOROUS = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "ability.vigorous");
    public Vigorous() {
        super(MobEffectCategory.BENEFICIAL, 0xbbbb88);
        this.addAttributeModifier(ErModAttributes.CRIT_RATE, VIGOROUS, AttributeModifier.Operation.ADD_VALUE, a -> 0.035 * a + 0.14);
    }
}
