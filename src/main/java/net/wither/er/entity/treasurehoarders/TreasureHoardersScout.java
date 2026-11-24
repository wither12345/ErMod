package net.wither.er.entity.treasurehoarders;

import net.mcreator.er.init.ErModItems;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.wither.er.entity.ThrownKnife;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.item.data.weapon.WeaponLevelData;
import org.jetbrains.annotations.NotNull;

public class TreasureHoardersScout extends TreasureHoarder implements PrepareItemRangedMob{
    private int prepareCd = 0;

    public TreasureHoardersScout(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(1 , new ThrowProjectileGoal(this, 0.5, 20, 12, 3));
        super.registerGoals();
    }

    @Override
    public void tick() {
        super.tick();
        if (prepareCd > 0) {
            prepareCd--;
        }
    }

    @Override
    public void performRangedAttack(@NotNull LivingEntity livingEntity, float v) {
        ThrownKnife knife = new ThrownKnife(this.level(), this, this.getPrepareItem());
        knife.pickup = AbstractArrow.Pickup.CREATIVE_ONLY ;
        knife.setBaseDamage(this.getAttributeValue(Attributes.ATTACK_DAMAGE) / 3.0D);

        double d0 = livingEntity.getX() - this.getX();
        double d1 = livingEntity.getY(0.3333333333333333) - knife.getY();
        double d2 = livingEntity.getZ() - this.getZ();
        double d3 = Math.sqrt(d0 * d0 + d2 * d2);
        knife.shoot(d0, d1 + d3 * (double)0.2F, d2, 1.6F, (float)(14 - this.level().getDifficulty().getId() * 4));

        this.level().addFreshEntity(knife);

        this.playSound(SoundEvents.SKELETON_SHOOT, 1.0F, 1.0F / (this.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    @Override
    public ItemStack getPrepareItem() {
        int level = this.getPersistentData().getInt("erLevel");
        ItemStack prepare = ErModItems.KNIFE.toStack();
        prepare.set(DataComponentsRegister.WEAPON_LEVEL.get(), WeaponLevelData.create(Math.min(90,level))) ;
        return prepare;
    }


    @Override
    public void setPrepareCd() {
        prepareCd = this.getPrepareCd();
    }

    @Override
    public int getCurrentPrepareCd() {
        return prepareCd;
    }
}