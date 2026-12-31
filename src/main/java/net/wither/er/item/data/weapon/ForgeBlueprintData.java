package net.wither.er.item.data.weapon;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public record ForgeBlueprintData(@NotNull Input billet, @NotNull Input ore1, @NotNull Input ore2, int moraCost, Item result) {

    public ForgeBlueprintData(Supplier<Item> billet, Supplier<Item> ore1, Supplier<Item> ore2, Supplier<Item> result){
        this(new Input(billet, 1), new Input(ore1, 50), new Input(ore2, 50), 500, result.get());
    }

    @NotNull
    public Input getInput(int index){
        return switch (index) {
            case 1 -> this.ore1;
            case 2 -> this.ore2;
            default -> this.billet;
        };
    }

    public record Input(@NotNull Supplier<Item> item, int count){
        public boolean match(ItemStack stack){
            return stack.is(this.item.get()) && stack.getCount() >= this.count ;
        }
    }
}
