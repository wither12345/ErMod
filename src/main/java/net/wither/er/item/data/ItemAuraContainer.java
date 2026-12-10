package net.wither.er.item.data;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.Element;
import net.wither.er.elements.IAuraContainerOwner;
import net.wither.er.init.DataComponentsRegister;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemAuraContainer implements IAuraContainerOwner {
    public static final TagKey<Item> TEMPORARY_AURA = TagKey.create(Registries.ITEM, ResourceLocation.parse("er:temporary_aura")) ;
    @NotNull private final Entity handling;
    private final AuraContainer container;

    public ItemAuraContainer(@NotNull Entity handling, AuraContainer container){
        this.handling = handling;
        this.container = container;
    }

    @Override
    public AuraContainer er$getAuraContainer() {
        return container;
    }

    @Override
    public int er$getElements() {
        return 0;
    }

    @Override
    public void er$updateElements(int elements) {
    }

    public static void tick(ItemStack itemStack, Entity living){
        AuraContainer aura = itemStack.getComponents().get(DataComponentsRegister.AURA_CONTAINER.get());
        if (aura != null && living.level() instanceof ServerLevel) {
            if (!aura.tick(new ItemAuraContainer(living, aura)) && itemStack.is(ItemAuraContainer.TEMPORARY_AURA)) {
                itemStack.remove(DataComponentsRegister.AURA_CONTAINER.get());
                itemStack.remove(DataComponentsRegister.AURA_ELEMENTS.get());
            } else if (itemStack.getComponents().getOrDefault(DataComponentsRegister.AURA_ELEMENTS.get(), 0) != aura.toInt()) {
                itemStack.set(DataComponentsRegister.AURA_ELEMENTS.get(), aura.toInt());
            }
        }
    }

    @Override
    public Vec3 er$getPosition() {
        return handling.position().add(handling.getLookAngle().scale(0.4));
    }

    @Override
    public @NotNull Level er$getLevel() {
        return handling.level();
    }

    public static int checkItem(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int entityId){
        int elements = itemStack.getOrDefault(DataComponentsRegister.AURA_ELEMENTS, 0);

        for(Element.RenderId renderId : Element.RenderId.values()){
            int index = renderId.ordinal();
            int value = (elements & (3 << (index << 1))) >> (index << 1);
            if(value == 1 || value == 2){
                return index + 1;
            }
        }
        return 0;
    }
}