package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mcreator.er.ErMod;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.*;

import java.util.function.Supplier;

import static net.mcreator.er.ErMod.MODID;
import static net.wither.er.entity.outcrop.AttributeGiver.MODIFIER_CODEC;

public class GlobalModifiers {
    public static final ResourceKey<Registry<Codec<? extends GlobalModifier>>> MODIFIER = ResourceKey.createRegistryKey(new ResourceLocation(MODID, "modifier"));

    public static final DeferredRegister<Codec<? extends GlobalModifier>> MODIFIERS = DeferredRegister.create(MODIFIER, ErMod.MODID);

    public static Supplier<IForgeRegistry<Codec<? extends GlobalModifier>>> MODIFIER_SUPP;

    public static IForgeRegistry<Codec<? extends GlobalModifier>> MODIFIER_REGISTRY;

    static {
        MODIFIER_SUPP = MODIFIERS.makeRegistry(
                () -> new RegistryBuilder<Codec<? extends GlobalModifier>>()
                        .setName(MODIFIER.location())
        );
    }

    public static final RegistryObject<Codec<AttributeGiver>> ATTRIBUTE_GIVER =
            MODIFIERS.register("attribute_giver", () -> RecordCodecBuilder.create(instance ->
                    instance.group(
                            ForgeRegistries.ATTRIBUTES.getCodec().fieldOf("attribute").forGetter(AttributeGiver::getAttribute),
                            MODIFIER_CODEC.fieldOf("modifier").forGetter(AttributeGiver::getModifier),
                            Codec.INT.fieldOf("quality").forGetter(AttributeGiver::getQuality),
                            Codec.STRING.optionalFieldOf("flag", "").forGetter(AttributeGiver::getFlag),
                            GlobalModifier.Category.CODEC.fieldOf("category").forGetter(AttributeGiver::getCategory),
                            ResourceLocation.CODEC.fieldOf("location").forGetter(AttributeGiver::getLocation)
                    ).apply(instance, AttributeGiver::new))
            );

    public static final RegistryObject<Codec<Enchanter>> ENCHANTER =
            MODIFIERS.register("enchanter", () -> RecordCodecBuilder.create(instance ->
                    instance.group(
                            ForgeRegistries.ENCHANTMENTS.getCodec().fieldOf("enchantment").forGetter(Enchanter::getEnchantment),
                            Codec.INT.fieldOf("level").forGetter(Enchanter::getLevel),
                            Codec.INT.fieldOf("quality").forGetter(Enchanter::getQuality),
                            Codec.STRING.optionalFieldOf("flag", "").forGetter(Enchanter::getFlag),
                            GlobalModifier.Category.CODEC.fieldOf("category").forGetter(Enchanter::getCategory),
                            ResourceLocation.CODEC.fieldOf("location").forGetter(Enchanter::getLocation)
                    ).apply(instance, Enchanter::new))
            );
}