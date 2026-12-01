package net.wither.er.entity.outcrop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.mcreator.er.ErMod;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class OutcropModifierDataListener extends SimpleJsonResourceReloadListener{
    private static final Gson GSON = (new GsonBuilder()).create();
    private static final EnumMap<GlobalModifier.Category, ArrayList<GlobalModifier>> MODIFIERS = new EnumMap<>(GlobalModifier.Category.class);
    private static final Map<ResourceLocation, GlobalModifier> MODIFIER_MAP = new HashMap<>();

    public OutcropModifierDataListener() {
        super(GSON, "outcrop_modifier");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> map, @NotNull ResourceManager manager, @NotNull ProfilerFiller filler) {
        MODIFIERS.clear();
        MODIFIER_MAP.clear();
        RegistryOps<JsonElement> ops = RegistryOps.create(JsonOps.INSTANCE, this.getRegistryLookup());
        map.forEach((location, element) -> {
            element.getAsJsonObject().addProperty("location", location.toString());
            GlobalModifier.CODEC.parse(ops, element).ifSuccess(modifier -> {
                MODIFIERS.computeIfAbsent(modifier.getCategory(), k -> new ArrayList<>()).add(modifier);
                MODIFIER_MAP.put(location, modifier);
            }).error().ifPresent(error -> ErMod.LOGGER.error("Failed to parse outcrop modifier [{}]: {}", location, error.message()));
        });
    }

    public static ArrayList<GlobalModifier> getAllModifiers(EnumSet<GlobalModifier.Category> categories, int maxQuality) {
        ArrayList<GlobalModifier> modifiers = new ArrayList<>();
        categories.forEach(category -> {
            if(MODIFIERS.containsKey(category))
                modifiers.addAll(MODIFIERS.get(category));
        });
        modifiers.removeIf(modifier -> modifier.getQuality() > maxQuality);
        return modifiers;
    }

    public static GlobalModifier getByLocation(ResourceLocation location){
        return MODIFIER_MAP.get(location);
    }
}