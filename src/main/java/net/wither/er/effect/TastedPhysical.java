package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.mcreator.er.init.ErModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class TastedPhysical extends MobEffect {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "food_effect.physical");
    public TastedPhysical() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier(ErModAttributes.PHYSICAL_DMG_BONUS, LOCATION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> 0.3 + a * 0.05);
    }
}
