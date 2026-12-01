package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.text.DecimalFormat;

public class AttributeGiver extends GlobalModifier{
    private final Holder<Attribute> attribute;
    private final AttributeModifier modifier;
    private static final DecimalFormat FORMAT = new DecimalFormat("##.#");
    private static final DecimalFormat FORMAT_PERCENT = new DecimalFormat("##.#%");

    public static final MapCodec<AttributeGiver> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Attribute.CODEC.fieldOf("attribute").forGetter(AttributeGiver::getAttribute),
                    AttributeModifier.CODEC.fieldOf("modifier").forGetter(AttributeGiver::getModifier),
                    Codec.INT.fieldOf("quality").forGetter(AttributeGiver::getQuality),
                    Codec.STRING.optionalFieldOf("flag", "").forGetter(AttributeGiver::getFlag),
                    Category.CODEC.fieldOf("category").forGetter(AttributeGiver::getCategory),
                    ResourceLocation.CODEC.fieldOf("location").forGetter(AttributeGiver::getLocation)
        ).apply(instance, AttributeGiver::new)
    );

    public AttributeGiver(Holder<Attribute> attribute, AttributeModifier modifier, int quality, String flag, Category category, ResourceLocation location) {
        super(quality, flag, category, location);
        this.attribute = attribute;
        this.modifier = modifier;
    }

    @Override
    public void applyTo(LivingEntity livingEntity) {
        AttributeInstance instance = livingEntity.getAttribute(attribute);
        if(instance == null) return;
        instance.addOrReplacePermanentModifier(modifier);
    }

    @Override
    public Component getComponent() {
        return Component.literal("  ")
                .append(Component.translatable("er.lore.outcrop.attribute",
                        Component.translatable(this.attribute.value().getDescriptionId()),
                        this.byModifier())
                );
    }

    private String byModifier(){
        return (modifier.operation() == AttributeModifier.Operation.ADD_VALUE ? FORMAT : FORMAT_PERCENT).format(modifier.amount());
    }

    public Holder<Attribute> getAttribute() {
        return attribute;
    }

    public AttributeModifier getModifier() {
        return modifier;
    }

    @Override
    public MapCodec<? extends GlobalModifier> codec() {
        return GlobalModifiers.ATTRIBUTE_GIVER.get();
    }
}
