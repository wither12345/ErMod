package net.wither.er.entity.outcrop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.function.Function;

public class OutcropModifierDataListener extends SimpleJsonResourceReloadListener{
    private static final Gson GSON = (new GsonBuilder()).create();
    private static final EnumMap<GlobalModifier.Category, ArrayList<GlobalModifier>> MODIFIERS = new EnumMap<>(GlobalModifier.Category.class);
    private static final Map<ResourceLocation, GlobalModifier> MODIFIER_MAP = new HashMap<>();

    public static final Codec<GlobalModifier> CODEC = GlobalModifiers.MODIFIER_REGISTRY.getCodec().dispatch(
            GlobalModifier::codec, Function.identity());

    public OutcropModifierDataListener() {
        super(GSON, "outcrop_modifier");
    }

    protected void apply(Map<ResourceLocation, JsonElement> map, @NotNull ResourceManager manager, @NotNull ProfilerFiller filler) {
        MODIFIERS.clear();
        MODIFIER_MAP.clear();
        map.forEach((location, element) -> {
            element.getAsJsonObject().addProperty("location", location.toString());
            CODEC.parse(JsonOps.INSTANCE, element).result().ifPresent(modifier -> {
                MODIFIERS.computeIfAbsent(modifier.getCategory(), k -> new ArrayList<>()).add(modifier);
                MODIFIER_MAP.put(location, modifier);
            });
        });
    }


    public static ArrayList<GlobalModifier> getAllModifiers(EnumSet<GlobalModifier.Category> categories, int maxQuality) {
        ArrayList<GlobalModifier> modifiers = new ArrayList<>();
        categories.forEach(category -> modifiers.addAll(MODIFIERS.get(category)));
        modifiers.removeIf(modifier -> modifier.getQuality() > maxQuality);
        return modifiers;
    }

    public static GlobalModifier getByLocation(ResourceLocation location){
        return MODIFIER_MAP.get(location);
    }
}