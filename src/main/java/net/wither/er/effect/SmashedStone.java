package net.wither.er.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.jetbrains.annotations.NotNull;

public class SmashedStone extends MobEffect {
    private static final String SMASHED_STONE = "CD48162C-95DD-33DF-F446-DCE4382BD182";
    public SmashedStone() {
        super(MobEffectCategory.BENEFICIAL, 0xbbbb44);
        this.addAttributeModifier(Attributes.ATTACK_DAMAGE, SMASHED_STONE, 0.04, AttributeModifier.Operation.MULTIPLY_BASE);
        this.addAttributeModifier(Attributes.ARMOR, SMASHED_STONE, 0.04, AttributeModifier.Operation.MULTIPLY_BASE);
    }

    @Override
    public double getAttributeModifierValue(int amp, @NotNull AttributeModifier modifier) {
        return 0.04 + amp * 0.01;
    }
}
