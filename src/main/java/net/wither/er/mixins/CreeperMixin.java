package net.wither.er.mixins;

import net.mcreator.er.procedures.EntityDeathProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Creeper.class)
public abstract class CreeperMixin extends Monster {
    @Shadow public abstract boolean isPowered();
    @Shadow private int explosionRadius;
    @Shadow public abstract void setSwellDir(int p_32284_);
    @Shadow private int swell;
    @Shadow @Final private static EntityDataAccessor<Boolean> DATA_IS_IGNITED;

    @Shadow
    public abstract void setTarget(@Nullable LivingEntity p_149691_);

    @Unique private int er$explosionCount = 1;

    protected CreeperMixin(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    public void readAdditionalSaveData(CompoundTag tag, CallbackInfo ci){
        if(tag.contains("explosionCount"))
            this.er$explosionCount = tag.getInt("explosionCount");
    }

    @Inject(method = "addAdditionalSaveData", at = @At("HEAD"))
    public void addAdditionalSaveData(CompoundTag tag, CallbackInfo ci){
        tag.putInt("explosionCount", this.er$explosionCount);
    }

    @Inject(method = "explodeCreeper", at = @At("HEAD"), cancellable = true)
    private void explodeCreeper(CallbackInfo ci){
        if(this.er$explosionCount > 1){
            this.er$explosionCount--;
            ci.cancel();
            this.swell = 0;
            this.setSwellDir(-10);
            this.goalSelector.getAvailableGoals().forEach(WrappedGoal::stop);
            this.setTarget(null);
            this.entityData.set(DATA_IS_IGNITED, false);
            float f = this.isPowered() ? 2.0F : 1.0F;
            this.level().explode(this, this.getX(), this.getY(), this.getZ(), (float)this.explosionRadius * f, Level.ExplosionInteraction.MOB);

        }
    }

    @Inject(method = "explodeCreeper", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/monster/Creeper;discard()V"))
    private void discardCreeper(CallbackInfo ci){
        EntityDeathProcedure.testOutCrop(this);
    }
}
