package net.wither.er.item.data.weapon;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public record ForgeBlueprintData(@NotNull Input billet, @NotNull Input ore1, @NotNull Input ore2, int moraCost, Holder<Item> result) implements TooltipProvider {

    public static final Codec<ForgeBlueprintData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Input.CODEC.fieldOf("billet").forGetter(ForgeBlueprintData::billet),
            Input.CODEC.fieldOf("ore1").forGetter(ForgeBlueprintData::ore1),
            Input.CODEC.fieldOf("ore2").forGetter(ForgeBlueprintData::ore2),
            Codec.INT.fieldOf("mora_cost").forGetter(ForgeBlueprintData::moraCost),
            ItemStack.ITEM_NON_AIR_CODEC.fieldOf("result").forGetter(ForgeBlueprintData::result)
    ).apply(instance, ForgeBlueprintData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, ForgeBlueprintData> STREAM_CODEC = StreamCodec.composite(
            Input.STREAM_CODEC, ForgeBlueprintData::billet,
            Input.STREAM_CODEC, ForgeBlueprintData::ore1,
            Input.STREAM_CODEC, ForgeBlueprintData::ore2,
            ByteBufCodecs.INT, ForgeBlueprintData::moraCost,
            ByteBufCodecs.holderRegistry(Registries.ITEM), ForgeBlueprintData::result,
            ForgeBlueprintData::new
    );

    public ForgeBlueprintData(Holder<Item> billet, Holder<Item> ore1, Holder<Item> ore2, Holder<Item> result){
        this(new Input(billet, 1), new Input(ore1, 50), new Input(ore2, 50), 500, result);
    }

    @NotNull
    public Input getInput(int index){
        return switch (index) {
            case 1 -> this.ore1;
            case 2 -> this.ore2;
            default -> this.billet;
        };
    }

    @Override
    public void addToTooltip(Item.@NotNull TooltipContext tooltipContext, @NotNull Consumer<Component> consumer, @NotNull TooltipFlag tooltipFlag) {
        consumer.accept(Component.translatable("er.lore.forge_blueprint"));
        consumer.accept(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.billet.item().value().getDescriptionId()), this.billet.count()));
        consumer.accept(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.ore1.item().value().getDescriptionId()), this.ore1.count()));
        consumer.accept(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.ore2.item().value().getDescriptionId()), this.ore2.count()));
        consumer.accept(Component.translatable("er.lore.forge_blueprint.mora", this.moraCost));
    }

    public record Input(@NotNull Holder<Item> item, int count){
        public static final Codec<Input> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                ItemStack.ITEM_NON_AIR_CODEC.fieldOf("item").forGetter(Input::item),
                Codec.INT.fieldOf("count").forGetter(Input::count)
        ).apply(instance, Input::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, Input> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.holderRegistry(Registries.ITEM), Input::item,
                ByteBufCodecs.INT, Input::count,
                Input::new
        );

        public boolean match(ItemStack stack){
            return stack.is(this.item) && stack.getCount() >= this.count ;
        }
    }
}