package net.wither.er.world.inventory;

import com.mojang.datafixers.util.Either;
import net.mcreator.er.ERConfig;
import net.mcreator.er.init.ErModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.SlotItemHandler;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.init.ErMenus;
import net.wither.er.item.ForgeBlueprintItem;
import net.wither.er.item.data.weapon.ForgeBlueprintData;
import net.wither.er.item.data.weapon.WeaponAbilityData;
import net.wither.er.item.data.weapon.WeaponLevelData;
import net.wither.er.recipe.ascension.AscensionRecipe;
import net.wither.er.recipe.ascension.AscensionRecipeListener;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import static net.wither.er.init.DataComponentsRegister.WEAPON_LEVEL;
import static net.wither.er.item.data.weapon.WeaponLevelData.*;
import static net.wither.er.recipe.ascension.AscensionRecipeListener.getWeapon;

public class WeaponEnhanceGuiMenu extends AbstractContainerMenu {
    public final Level world;
    public final Player entity;
    private final Container container = new TransientCraftingContainer(this,5,1);
    @Nullable
    private Either<AscensionRecipe.@NotNull Single, @NotNull ForgeBlueprintData> recipe;
    private int mora_use ;
    private final int[] shrink = {0, 0, 0};

    public WeaponEnhanceGuiMenu(int id, Inventory inv) {
        super(ErMenus.WEAPON_ENHANCE_GUI.get(), id);
        this.entity = inv.player;
        this.world = inv.player.level();

        IItemHandler internal = new ItemStackHandler(1);
        this.addSlot(new MoraSlot(container, 0, 79, 17));
        this.addSlot(new Slot(container, 1, 25, 35));
        this.addSlot(new Slot(container, 2, 61, 53));
        this.addSlot(new Slot(container, 3, 79, 53));
        this.addSlot(new Slot(container, 4, 97, 53));
        this.addSlot(new SlotItemHandler(internal, 0, 133, 35) {
            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                super.onTake(player, stack);
                if (player.containerMenu instanceof WeaponEnhanceGuiMenu menu) {
                    Either<AscensionRecipe.@NotNull Single, @NotNull ForgeBlueprintData> recipe = menu.recipe;
                    if(recipe == null || recipe.left().isPresent())
                        menu.getSlot(1).set(ItemStack.EMPTY);
                    ItemStack mora_bag = WeaponEnhanceGuiMenu.this.getSlot(0).getItem();

                    if(recipe == null) {
                        for (int index0 = 2; index0 < 5; index0++) {
                            menu.getSlot(index0).set(ItemStack.EMPTY);
                        }
                    }
                    else {
                        for (int index0 = 0; index0 < 3; index0++) {
                            if(WeaponEnhanceGuiMenu.this.shrink[index0] > 0)
                                menu.getSlot(index0 + 2).getItem().shrink(WeaponEnhanceGuiMenu.this.shrink[index0]);
                        }
                    }

                    if (mora_bag.getOrCreateTag().contains("moras")) {
                        final int mora = mora_bag.getOrCreateTag().getInt("moras") - mora_use;
                        mora_bag.getOrCreateTag().putInt("moras", mora);
                    }

                    player.containerMenu.broadcastChanges();
                }
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }
        });
        for (int si = 0; si < 3; ++si)
            for (int sj = 0; sj < 9; ++sj)
                this.addSlot(new Slot(inv, sj + (si + 1) * 9, 8 + sj * 18, 84 + si * 18));
        for (int si = 0; si < 9; ++si)
            this.addSlot(new Slot(inv, si, 8 + si * 18, 142));
    }



    @Override
    public void slotsChanged(@NotNull Container container) {
        this.setChanged() ;
        super.slotsChanged(container);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player playerIn, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            itemstack = itemstack1.copy();
            if (index < 6) {
                if (!this.moveItemStackTo(itemstack1, 6, this.slots.size(), true))
                    return ItemStack.EMPTY;
                slot.onQuickCraft(itemstack1, itemstack);
            } else if (!this.moveItemStackTo(itemstack1, 0, 6, false)) {
                if (index < 6 + 27) {
                    if (!this.moveItemStackTo(itemstack1, 6 + 27, this.slots.size(), true))
                        return ItemStack.EMPTY;
                } else {
                    if (!this.moveItemStackTo(itemstack1, 6, 6 + 27, false))
                        return ItemStack.EMPTY;
                }
                return ItemStack.EMPTY;
            }
            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
                this.setChanged();
            } else {
                slot.setChanged();
            }
            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }
            slot.onTake(playerIn, itemstack1);
        }
        return itemstack;
    }

    @Override
    public void removed(@NotNull Player playerIn) {
        super.removed(playerIn);
        if (playerIn instanceof ServerPlayer serverPlayer) {
            if (!serverPlayer.isAlive() || serverPlayer.hasDisconnected()) {
                for (int j = 0; j < 5; ++j) {
                    playerIn.drop(container.getItem(j), false);
                }
            } else {
                for (int i = 0; i < 5; ++i) {
                    playerIn.getInventory().placeItemBackInInventory(container.getItem(i));
                }
            }
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return true;
    }


    public void setChanged() {
        ItemStack item_0 = this.getSlot(1).getItem();
        ItemStack output = ItemStack.EMPTY ;
        WeaponLevelData data = DataComponentsRegister.WEAPON_LEVEL.getData(item_0);
        int refine = 0;
        if (data != null && !item_0.is(NOT_ENHANCEABLE)) {
            int level = data.level();
            int experience = data.experience();
            int total_experience = data.total_experience();
            int ascension = data.ascension();
            int star = WeaponLevelData.getItemWeaponStar(item_0) ;
            LazyOptional<WeaponAbilityData> dataOptional = item_0.getCapability(WeaponAbilityData.WEAPON_ABILITY);
            if(dataOptional.isPresent() && dataOptional.resolve().isPresent()){
                WeaponAbilityData abilityData = dataOptional.resolve().get();
                for (int index2 = 2; index2 <= 4; index2++) {
                    ItemStack slotItem = this.getSlot(index2).getItem() ;
                    if(abilityData.ascension().get() != Items.AIR && abilityData.ascension().get() == slotItem.getItem()){
                        CompoundTag tag = slotItem.getOrCreateTag();
                        refine += (tag.contains("refinement") ? tag.getInt("refinement") : 1) ;
                    }
                }
            }
            if(this.getSlot(2).getItem().getItem() == ErModItems.ENCHANTED_MYSTIC_ENHANCEMENT_ORE.get()) {
                mora_use = 0;
                recipe = null;

                if (getWeapon(item_0.getItem()) != null)
                    while (getWeapon(item_0.getItem()).getRecipe(ascension) != null) ascension++;
                output = item_0.copy();

                final int final_level = getMaxLevel(ascension);
                final int final_experience = 0;
                final int final_total_experience = 0;
                final int final_ascension = ascension;
                WEAPON_LEVEL.update(output, (d) -> d.update(final_level, final_ascension, final_experience, final_total_experience));
            }
            else if(level < getMaxLevel(ascension)) {
                mora_use = 0 ;
                recipe = null ;
                for (int index2 = 2; index2 <= 4; index2++) {
                    ItemStack slotItem = this.getSlot(index2).getItem() ;
                    int exp = WeaponLevelData.getBasicExperience(slotItem) * this.getSlot(index2).getItem().getCount();
                    experience += exp ;
                    total_experience += exp ;
                    mora_use += exp / 10;
                    experience += (int) (slotItem.getCapability(WeaponLevelData.WEAPON_LEVEL).map(WeaponLevelData::total_experience).orElse(0) * 0.8);
                    total_experience += exp;
                }
                ItemStack mora_bag = this.getSlot(0).getItem();
                if (mora_bag.getOrCreateTag().contains("moras") && mora_use <= mora_bag.getOrCreateTag().getInt("moras")) {
                    output = item_0.copy();
                    while (experience >= getMaxExp(level, star) && level < getMaxLevel(ascension)) {
                        experience -= getMaxExp(level, star);
                        level += 1;
                    }
                    final int final_level = level;
                    final int final_experience = experience;
                    final int final_total_experience = total_experience;
                    final int final_ascension = ascension;
                    WEAPON_LEVEL.update(output, (d) -> d.update(final_level, final_ascension, final_experience, final_total_experience));
                }
            }
            else {
                if(AscensionRecipeListener.getWeapon(item_0.getItem()) != null) {
                    AscensionRecipe.Single ascensionRecipe = AscensionRecipeListener.getWeapon(item_0.getItem()).getRecipe(ascension);
                    recipe = Either.left(ascensionRecipe);
                    if(ascensionRecipe != null && this.testAscension(ascensionRecipe)){
                        ascension++;
                        output = item_0.copy();
                        final int final_level = level;
                        final int final_experience = experience;
                        final int final_total_experience = total_experience;
                        final int final_ascension = ascension;
                        output.getCapability(WeaponLevelData.WEAPON_LEVEL).ifPresent(d -> d.update(final_level, final_ascension, final_experience, final_total_experience));
                    }
                }
                else
                    recipe = null;
            }
        }
        else {
            if (item_0.getItem() instanceof ForgeBlueprintItem item) {
                ForgeBlueprintData blueprint = item.getData();
                recipe = Either.right(blueprint);
                if (this.testForgeBlueprint(blueprint)) {
                    output = blueprint.result().getDefaultInstance();
                    mora_use = blueprint.moraCost();
                }
            }
            else recipe = null;
        }
        if(refine > 0){
            if(output == ItemStack.EMPTY)
                output = item_0.copy();
            CompoundTag tag = output.getOrCreateTag();
            tag.putInt(
                    "refinement",
                    Math.min((tag.contains("refinement") ? tag.getInt("refinement") : 1) + refine, ERConfig.MAX_REFINEMENT.get()));
        }
        this.getSlot(5).set(output);
        this.broadcastChanges();
    }

    private boolean testAscension(@NotNull AscensionRecipe.Single ascension){
        ItemStack mora_bag = this.getSlot(0).getItem();
        if (!mora_bag.getOrCreateTag().contains("moras") || ascension.getMora() > mora_bag.getOrCreateTag().getInt("moras"))
            return false ;
        int test = 0;
        for (int j = 0; j < 3; j++) {//slot
            shrink[j] = 0;
            for(int i = 0; i < 3; i ++){//recipe$input id=
                AscensionRecipe.Input input = ascension.getInput(i);
                if(input == null)
                    test |= 1 << i;
                else if(ascension.getInput(i).match(this.getSlot(j + 2).getItem())) {
                    shrink[j] = ascension.getInput(i).getCount();
                    test |= 1 << i;
                    break;
                }
            }
        }
        return test == 7 ;
    }

    private boolean testForgeBlueprint(ForgeBlueprintData blueprint){
        ItemStack mora_bag = this.getSlot(0).getItem();
        if (!mora_bag.getOrCreateTag().contains("moras") || blueprint.moraCost() > mora_bag.getOrCreateTag().getInt("moras"))
            return false ;

        int test = 0;
        for (int j = 0; j < 3; j++) {//slot
            shrink[j] = 0;
            for(int i = 0; i < 3; i ++){//recipe$input id
                ForgeBlueprintData.Input input = blueprint.getInput(i);
                if(input.match(this.getSlot(j + 2).getItem())) {
                    shrink[j] = input.count();
                    test |= 1 << i;
                }
            }
        }
        return test == 7 ;
    }
}