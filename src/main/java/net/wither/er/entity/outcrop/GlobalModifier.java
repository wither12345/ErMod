package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.wither.er.init.AdditionalRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;
import java.util.function.IntFunction;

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

    public abstract MapCodec<? extends GlobalModifier> codec();

    public static final Codec<GlobalModifier> CODEC = AdditionalRegistries.MODIFIER_REGISTRY.byNameCodec()
            .dispatch(GlobalModifier::codec, Function.identity());

    public abstract Component getComponent();

    public enum Category implements StringRepresentable {
        GLOBAL("global"),
        ARMOR("armor");

        public static final IntFunction<Category> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), ByIdMap.OutOfBoundsStrategy.ZERO);
        public static final Codec<Category> CODEC = StringRepresentable.fromEnum(Category::values);
        public static final StreamCodec<ByteBuf, Category> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);

        private final String key;

        Category(String key) {
            this.key = key;
        }

        public static Category byString(String asString) {
            for(Category category : values())
                if(category.key.equals(asString))
                    return category;
            return GLOBAL;
        }

        @Override
        public @NotNull String getSerializedName() {
            return key;
        }
    }
}
