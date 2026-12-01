package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public abstract class GlobalModifier {
    private final int quality;
    private final String flag;
    private final Category category;
    private final ResourceLocation location;

    protected GlobalModifier(int quality, String flag, Category category, ResourceLocation location) {
        this.quality = quality;
        this.flag = flag;
        this.category = category;
        this.location = location;
    }

    public abstract void applyTo(LivingEntity livingEntity);

    public int getQuality() {
        return quality;
    }
    
    public Category getCategory() {
        return category;
    }

    public ResourceLocation getLocation() {
        return location;
    }

    public String getFlag() {
        return flag;
    }

    public abstract Codec<? extends GlobalModifier> codec();

    public abstract Component getComponent();

    public enum Category implements StringRepresentable {
        GLOBAL("global"),
        ARMOR("armor");

        public static final Codec<Category> CODEC = StringRepresentable.fromEnum(Category::values);
        private final String key;

        Category(String key) {
            this.key = key;
        }

        @Override
        public @NotNull String getSerializedName() {
            return key;
        }

        public static Category byString(String key) {
            for(Category category : values())
                if(category.getSerializedName().equals(key))
                    return category;
            return GLOBAL;
        }
    }
}