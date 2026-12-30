package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.mcreator.er.init.ErModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class TastedProtective extends MobEffect {
    private static final ResourceLocation LOCATION = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "food_effect.protective");
    public TastedProtective() {
        super(MobEffectCategory.BENEFICIAL, 0);
        this.addAttributeModifier(Attributes.ARMOR, LOCATION, AttributeModifier.Operation.ADD_VALUE, TastedProtective::getArmorAmount);
        this.addAttributeModifier(ErModAttributes.SHIELD_STRENGTH, LOCATION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, TastedProtective::getShieldStrengthAmount);
        this.addAttributeModifier(ErModAttributes.INCOMING_HEALING_BONUS, LOCATION, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, TastedProtective::getHealingAmount);
    }

    private static double getArmorAmount(int amp) {
        return switch (amp){
            case 0 -> 88;
            case 1 -> 107;
            case 2 -> 126;
            case 3 -> 151;

            case 4, 11 -> 165;
            case 5, 12 -> 200;
            case 6, 13 -> 235;
            case 7, 14 -> 282;

            case 8 -> 215;
            case 9 -> 261;
            case 10 -> 308;
            default -> 20 * amp + 200;
        };
    }

    private static double getShieldStrengthAmount(int amp){
        return switch (amp){
            case 11 -> 0.25;
            case 12 -> 0.3;
            case 13 -> 0.35;
            case 14 -> 0.4;
            default -> 0;
        };
    }

    private static double getHealingAmount(int amp) {
        return switch (amp){
            case 8 -> 0.06;
            case 9 -> 0.08;
            case 10 -> 0.1;
            default -> 0;
        };
    }
}
