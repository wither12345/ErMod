package net.wither.er.entity.outcrop;

import com.mojang.serialization.MapCodec;
import net.mcreator.er.ErMod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.wither.er.init.AdditionalRegistries;

public class GlobalModifiers {
    public static final DeferredRegister<MapCodec<? extends GlobalModifier>> MODIFIERS = DeferredRegister.create(AdditionalRegistries.MODIFIER_REGISTRY, ErMod.MODID);

    public static final DeferredHolder<MapCodec<? extends GlobalModifier>, MapCodec<? extends GlobalModifier>> ATTRIBUTE_GIVER =
            MODIFIERS.register("attribute_giver", () -> AttributeGiver.CODEC);
    public static final DeferredHolder<MapCodec<? extends GlobalModifier>, MapCodec<? extends GlobalModifier>> ENCHANTER =
            MODIFIERS.register("enchanter", () -> Enchanter.CODEC);

}
