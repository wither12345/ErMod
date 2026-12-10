package net.wither.er.elements;

import net.mcreator.er.EntityHurtEvent;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import javax.annotation.Nullable;
import java.util.Map;

public class Burning extends Element{
    public Burning() {
        super(Map.of());
    }

    @Override
    public Category getCategory() {
        return Category.PYRO;
    }

    @Override
    public float getReduceRate(float gauge) {
        return 0;
    }

    @Override
    public void start(IAuraContainerOwner container){
        super.start(container);
        SingleElementalContainer dendroContainer = container.er$getAuraContainer().getSingleContainer(Category.DENDRO);
        dendroContainer.disableNaturalReduction();
    }

    @Override
    public void end(IAuraContainerOwner container) {
        super.end(container);
        SingleElementalContainer dendroContainer = container.er$getAuraContainer().getSingleContainer(Category.DENDRO);
        dendroContainer.enableNaturalReduction();
    }

    @Override
    public void tick(IAuraContainerOwner owner, ElementalAura aura, boolean naturalReduction) {
        super.tick(owner, aura, naturalReduction);
        SingleElementalContainer dendroContainer = owner.er$getAuraContainer().getSingleContainer(Category.DENDRO);
        if(dendroContainer.isEmpty()){
            aura.setGauge(-1);
        }
        else {
            if(dendroContainer.reduceAll(0.02f))
                owner.er$update();
            if(aura.tick % 5 == 0){
                Entity applier = aura.getApplier() ;
                burn(owner, applier);
            }
        }
    }

    @Override
    public RenderId getRenderId() {
        return RenderId.BURNING ;
    }

    public static void burn(IAuraContainerOwner container, @Nullable Entity applier){
        LevelAccessor accessor = container.er$getLevel();

        final Vec3 _center = container.er$getPosition();
        int level = EntityHurtEvent.getEntityLevel(applier) ;
        if (accessor instanceof ServerLevel _level)
            _level.sendParticles(ParticleTypes.FLAME, _center.x - 0.5, _center.y, _center.z - 0.5, 10, 1, 1, 1, 0);

        accessor.getEntitiesOfClass(LivingEntity.class, new AABB(_center, _center).inflate(1), LivingEntity::isAlive).forEach(e -> {
            int level_ = level;
            if(applier == null)
                level_ = EntityHurtEvent.getEntityLevel(e) ;
            e.hurt(new DamageSource(
                    accessor.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BURNING),
                    applier), EntityHurtEvent.getLevelMultiply(level_)
            );
        });
    }
}