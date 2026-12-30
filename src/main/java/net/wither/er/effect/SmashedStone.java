package net.wither.er.effect;

import net.mcreator.er.ErMod;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class SmashedStone extends MobEffect {
    private static final ResourceLocation SMASHED_STONE = ResourceLocation.fromNamespaceAndPath(ErMod.MODID, "smashed_stone");
    public SmashedStone() {
        super(MobEffectCategory.BENEFICIAL, 0xbbbb44);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, SMASHED_STONE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> 0.04 + 0.01 * a);
        this.addAttributeModifier(Attributes.ARMOR, SMASHED_STONE, AttributeModifier.Operation.ADD_MULTIPLIED_BASE, a -> 0.04 + 0.01 * a);
    }
}
