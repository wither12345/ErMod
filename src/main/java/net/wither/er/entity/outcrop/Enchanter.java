package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class Enchanter extends GlobalModifier{
    private final Enchantment enchantment;
    private final int level;

    public Enchanter(Enchantment enchantment, int level, int quality, String flag, Category category, ResourceLocation location) {
        super(quality, flag, category, location);
        this.enchantment = enchantment;
        this.level = level;
    }

    @Override
    public void applyTo(LivingEntity livingEntity) {
        for(EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack itemStack = livingEntity.getItemBySlot(slot);
            if(enchantment.canEnchant(itemStack))
                itemStack.enchant(enchantment, this.level);
        }
    }

    @Override
    public Component getComponent() {
        return Component.literal("  ").append(Component.translatable("er.lore.outcrop.enchanter", enchantment.getFullname(this.level)));
    }

    public Enchantment getEnchantment() {
        return enchantment;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public Codec<? extends GlobalModifier> codec() {
        return GlobalModifiers.ENCHANTER.get();
    }
}
