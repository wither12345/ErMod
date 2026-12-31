package net.wither.er.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.wither.er.item.data.weapon.ForgeBlueprintData;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ForgeBlueprintItem extends Item {
    private final ForgeBlueprintData data;

    public ForgeBlueprintItem(ForgeBlueprintData data) {
        super(new Properties().stacksTo(1));
        this.data = data;
    }

    @Override
    public void appendHoverText(@NotNull ItemStack itemStack, Level level, @NotNull List<Component> list, @NotNull TooltipFlag flag) {
        super.appendHoverText(itemStack, level, list, flag);
        list.add(Component.translatable("er.lore.forge_blueprint"));
        list.add(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.data.billet().item().get().getDescriptionId()), this.data.billet().count()));
        list.add(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.data.ore1().item().get().getDescriptionId()), this.data.ore1().count()));
        list.add(Component.translatable("er.lore.forge_blueprint.input", Component.translatable(this.data.ore2().item().get().getDescriptionId()), this.data.ore2().count()));
        list.add(Component.translatable("er.lore.forge_blueprint.mora", this.data.moraCost()));
    }

    public ForgeBlueprintData getData() {
        return data;
    }
}
