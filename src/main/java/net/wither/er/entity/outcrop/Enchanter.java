package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

public class Enchanter extends GlobalModifier{
    private final Holder<Enchantment> enchantmentHolder;
    private final int level;

    public static final MapCodec<Enchanter> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Enchantment.CODEC.fieldOf("enchantment").forGetter(Enchanter::getEnchantmentHolder),
                    Codec.INT.fieldOf("level").forGetter(Enchanter::getLevel),
                    Codec.INT.fieldOf("quality").forGetter(Enchanter::getQuality),
                    Codec.STRING.optionalFieldOf("flag", "").forGetter(Enchanter::getFlag),
                    Category.CODEC.fieldOf("category").forGetter(Enchanter::getCategory),
                    ResourceLocation.CODEC.fieldOf("location").forGetter(Enchanter::getLocation)
        ).apply(instance, Enchanter::new)
    );

    public Enchanter(Holder<Enchantment> enchantmentHolder, int level, int quality, String flag, Category category, ResourceLocation location) {
        super(quality, flag, category, location);
        this.enchantmentHolder = enchantmentHolder;
        this.level = level;
    }

    @Override
    public void applyTo(LivingEntity livingEntity) {
        for(EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack itemStack = livingEntity.getItemBySlot(slot);
            if(itemStack.supportsEnchantment(this.enchantmentHolder))
                itemStack.enchant(this.enchantmentHolder, this.level);
        }
    }

    @Override
    public Component getComponent() {
        return Component.literal("  ").append(Component.translatable("er.lore.outcrop.enchanter", Enchantment.getFullname(enchantmentHolder, this.level)));
    }

    public Holder<Enchantment> getEnchantmentHolder() {
        return enchantmentHolder;
    }

    public int getLevel() {
        return level;
    }

    @Override
    public MapCodec<? extends GlobalModifier> codec() {
        return GlobalModifiers.ENCHANTER.get();
    }
}
