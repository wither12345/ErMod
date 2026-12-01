package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.text.DecimalFormat;
import java.util.UUID;

public class AttributeGiver extends GlobalModifier {
    private final Attribute attribute;
    private final AttributeModifier modifier;
    private static final DecimalFormat FORMAT = new DecimalFormat("##.#");
    private static final DecimalFormat FORMAT_PERCENT = new DecimalFormat("##.#%");

    private static final Codec<AttributeModifier.Operation> OPERATION_CODEC = Codec.INT.xmap(
            AttributeModifier.Operation::fromValue, AttributeModifier.Operation::toValue);

    private static final Codec<UUID> UUID_CODEC = RecordCodecBuilder.create(instance ->
        instance.group(
                Codec.LONG.fieldOf("most").forGetter(UUID::getMostSignificantBits),
                Codec.LONG.fieldOf("least").forGetter(UUID::getLeastSignificantBits)
        ).apply(instance, UUID::new)
    );

    public static final Codec<AttributeModifier> MODIFIER_CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUID_CODEC.fieldOf("id").forGetter(AttributeModifier::getId),
                    Codec.STRING.fieldOf("name").forGetter(AttributeModifier::getName),
                    Codec.DOUBLE.fieldOf("amount").forGetter(AttributeModifier::getAmount),
                    OPERATION_CODEC.fieldOf("operation").forGetter(AttributeModifier::getOperation)
            ).apply(instance, AttributeModifier::new)
    );

    public AttributeGiver(Attribute attribute, AttributeModifier modifier, int quality, String flag, Category category, ResourceLocation location) {
        super(quality, flag, category, location);
        this.attribute = attribute;
        this.modifier = modifier;
    }

    @Override
    public void applyTo(LivingEntity livingEntity) {
        AttributeInstance instance = livingEntity.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(modifier);
        instance.addPermanentModifier(modifier);
    }

    @Override
    public Component getComponent() {
        return Component.literal("  ")
                .append(Component.translatable("er.lore.outcrop.attribute",
                        Component.translatable(this.attribute.getDescriptionId()),
                        this.byModifier())
                );
    }

    private String byModifier(){
        return (modifier.getOperation() == AttributeModifier.Operation.ADDITION ? FORMAT : FORMAT_PERCENT).format(modifier.getAmount());
    }

    public Attribute getAttribute() {
        return attribute;
    }

    public AttributeModifier getModifier() {
        return modifier;
    }

    @Override
    public Codec<? extends GlobalModifier> codec() {
        return GlobalModifiers.ATTRIBUTE_GIVER.get();
    }
}