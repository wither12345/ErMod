package net.wither.er.item.data;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;
import net.minecraftforge.common.util.LazyOptional;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.Element;
import net.wither.er.elements.IAuraContainerOwner;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class ItemAuraContainer implements IAuraContainerOwner {
    public static final Capability<ItemAuraContainer> AURA_CONTAINER = CapabilityManager.get(new CapabilityToken<>() {
    });
    public static final TagKey<Item> TEMPORARY_AURA = TagKey.create(Registries.ITEM, new ResourceLocation("er", "temporary_aura"));

    @Nullable private Entity handling;
    private AuraContainer container;
    private int elements;

    public ItemAuraContainer() {
        this(null, new AuraContainer());
    }

    public ItemAuraContainer(@Nullable Entity handling, AuraContainer container) {
        this.handling = handling;
        this.container = container;
    }

    public void setHandling(@Nullable Entity handling) {
        this.handling = handling;
    }

    @Override
    public AuraContainer er$getAuraContainer() {
        return container;
    }

    @Override
    public int er$getElements() {
        return elements;
    }

    @Override
    public void er$updateElements(int elements) {
        this.elements = elements;
    }

    @Override
    public Vec3 er$getPosition() {
        return handling != null ? handling.position().add(handling.getLookAngle().scale(0.4)) : Vec3.ZERO;
    }

    @Override
    public @NotNull Level er$getLevel() {
        return handling != null ? handling.level() : null;
    }

    public static void tick(ItemStack itemStack, Entity living) {
        if (!(living.level() instanceof ServerLevel))
            return;
        itemStack.getCapability(AURA_CONTAINER).ifPresent(data -> {
            data.handling = living;
            AuraContainer aura = data.container;
            if (!aura.tick(data) && itemStack.is(ItemAuraContainer.TEMPORARY_AURA)) {
                data.container = new AuraContainer();
                data.elements = 0;
            } else if (data.elements != aura.toInt()) {
                data.elements = aura.toInt();
            }
        });
    }

    public static int checkItem(ItemStack itemStack, @Nullable ClientLevel clientLevel, @Nullable LivingEntity livingEntity, int entityId) {
        int elements = itemStack.getCapability(AURA_CONTAINER).map(data -> data.elements).orElse(0);

        for (Element.RenderId renderId : Element.RenderId.values()) {
            int index = renderId.ordinal();
            int value = (elements & (3 << (index << 1))) >> (index << 1);
            if (value == 1 || value == 2) {
                return index + 1;
            }
        }
        return 0;
    }

    public static class CapabilityProvider implements ICapabilitySerializable<CompoundTag> {
        private final ItemAuraContainer data;
        private final LazyOptional<ItemAuraContainer> instance;

        public CapabilityProvider() {
            this(new ItemAuraContainer());
        }

        public CapabilityProvider(ItemAuraContainer data) {
            this.data = data;
            this.instance = LazyOptional.of(() -> this.data);
        }

        @Override
        public <T> @NotNull LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            return cap == AURA_CONTAINER ? instance.cast() : LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            CompoundTag tag = new CompoundTag();
            tag.put("container", data.container.serializeNBT());
            tag.putInt("elements", data.elements);
            return tag;
        }

        @Override
        public void deserializeNBT(CompoundTag tag) {
            data.container.deserializeNBT(tag.getCompound("container"));
            data.elements = tag.getInt("elements");
        }
    }
}