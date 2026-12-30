package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.mcreator.er.init.ErModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class AdeptusTemptation extends MobEffect {
    private static final ResourceLocation ADEPTUS = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "adeptus_temptation");
    public AdeptusTemptation() {
        super(MobEffectCategory.BENEFICIAL, 0xffffbb88);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, ADEPTUS, AttributeModifier.Operation.ADD_VALUE, a -> 37 + a * 8);
        this.addAttributeModifier(ErModAttributes.CRIT_RATE, ADEPTUS, AttributeModifier.Operation.ADD_VALUE, a -> 0.09 + a * 0.01);
    }
}
