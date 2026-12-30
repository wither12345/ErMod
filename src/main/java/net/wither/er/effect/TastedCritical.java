package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.mcreator.er.init.ErModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class TastedCritical extends MobEffect {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "food_effect.critical");
    public TastedCritical() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier(ErModAttributes.CRIT_RATE, LOCATION, AttributeModifier.Operation.ADD_VALUE, TastedCritical::getRateAmount);
        this.addAttributeModifier(ErModAttributes.CRIT_DAMAGE, LOCATION, AttributeModifier.Operation.ADD_VALUE, a -> a >= 6 ? 0.2 : 0);
    }

    public static double getRateAmount(int amp) {
        return switch (amp){
            case 0 -> 0.06;
            case 1 -> 0.09;
            case 2 -> 0.12;
            case 3 -> 0.15;
            case 4 -> 0.16;
            case 5 -> 0.18;
            case 6 -> 0.2;
            default -> 0.03 * amp + 0.03;
        };
    }
}
