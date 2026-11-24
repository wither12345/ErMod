package net.wither.er.entity.treasurehoarders;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.wither.er.init.ErAttributeRegister;

public abstract class TreasureHoarder extends PathfinderMob implements Enemy, RangedAttackMob {
    protected TreasureHoarder(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1 , false));

        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, false));
        this.targetSelector.addGoal(2, new HurtByTargetGoal(this).setAlertOthers());
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, IronGolem.class, true));
    }

    public static AttributeSupplier.Builder createAttributes() {
        AttributeSupplier.Builder builder = Mob.createMobAttributes();
        builder.add(Attributes.MAX_HEALTH, 20.0D);
        builder = builder.add(Attributes.ATTACK_DAMAGE, 4);
        builder = builder.add(ErAttributeRegister.ANEMO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.CRYO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.GEO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.DENDRO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.PYRO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.HYDRO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.ELECTRO_RES.get(), 10);
        builder = builder.add(ErAttributeRegister.PHYSICAL_RES.get(), 10);
        builder = builder.add(Attributes.MOVEMENT_SPEED, 0.25);
        return builder;
    }
}
