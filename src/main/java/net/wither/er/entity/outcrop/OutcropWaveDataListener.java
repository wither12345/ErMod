package net.wither.er.entity.outcrop;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;

public class OutcropWaveDataListener extends SimpleJsonResourceReloadListener{
    private static final Gson GSON = (new GsonBuilder()).create();
    private static final ArrayList<OutcropWave> waves = new ArrayList<OutcropWave>();
    private static final Map<ResourceLocation, OutcropWave> waveMap = new HashMap<>();

    public OutcropWaveDataListener() {
        super(GSON, "outcrop_wave");
    }

    protected void apply(Map<ResourceLocation, JsonElement> map, @NotNull ResourceManager manager, @NotNull ProfilerFiller filler) {
        waves.clear();
        waveMap.clear();
        map.forEach((location, element) -> {
            element.getAsJsonObject().addProperty("location", location.toString());
            OutcropWave.CODEC.parse(JsonOps.INSTANCE, element).result().ifPresent(wave -> {
                waves.add(wave);
                waveMap.put(location, wave);
            });
        });
        waves.sort(Comparator.comparingInt(OutcropWave::quality));
    }

    public static ArrayList<OutcropWave> getAllWaves() {
        return waves;
    }

    public static OutcropWave getByLocation(ResourceLocation location){
        return waveMap.get(location);
    }
}