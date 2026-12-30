package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.wither.er.init.ErAttributeRegister;

public class Energetic extends MobEffect {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "food_effect.energetic");
    public Energetic() {
        super(MobEffectCategory.BENEFICIAL, 0xdddd88);
        this.addAttributeModifier(ErAttributeRegister.STAMINA_COST, LOCATION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> -0.15 - 0.05 * a);
    }
}
