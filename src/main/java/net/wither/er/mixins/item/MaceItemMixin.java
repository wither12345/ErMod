package net.wither.er.mixins.item;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.item.data.weapon.WeaponLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MaceItem.class)
public class MaceItemMixin {
    @Inject(method = "getAttackDamageBonus", at = @At("RETURN"), cancellable = true)
    private void getAttackDamageBonus(Entity entity, float v, DamageSource source, CallbackInfoReturnable<Float> cir) {
        Entity attacker = source.getDirectEntity();

        if (attacker instanceof LivingEntity livingentity) {
            ItemStack itemStack = livingentity.getWeaponItem();
            WeaponLevelData weaponLevelData = itemStack.get(DataComponentsRegister.WEAPON_LEVEL);
            if(weaponLevelData != null)
                cir.setReturnValue(cir.getReturnValueF() * (1 + weaponLevelData.level() / 6f));
        }
    }
}
