package net.wither.er.elements;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.Map;

public class Frozen extends Cryo{
    private static final ResourceLocation frozenSpeed = ResourceLocation.withDefaultNamespace("er.frozen.speed") ;
    private static final ResourceLocation frozenJUMP = ResourceLocation.withDefaultNamespace("er.frozen.jump") ;

    public Frozen() {
        super(Map.of(
                Category.PYRO, Element::amplifying2,
                Category.ELECTRO, Element::superconduct,
                Category.GEO, Geo::cryo,
                Category.ANEMO, Anemo::swirl
        ));
    }

    @Override
    public void start(IAuraContainerOwner container){
        if(container instanceof LivingEntity living) {
            living.getAttribute(Attributes.MOVEMENT_SPEED).addOrUpdateTransientModifier(new AttributeModifier(frozenSpeed, -100, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            if(living.getAttribute(Attributes.JUMP_STRENGTH) != null)
                living.getAttribute(Attributes.JUMP_STRENGTH).addOrUpdateTransientModifier(new AttributeModifier(frozenJUMP, -100, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }

    @Override
    public void end(IAuraContainerOwner container){
        if(container instanceof LivingEntity living) {
            living.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(frozenSpeed);
            if(living.getAttribute(Attributes.JUMP_STRENGTH) != null)
                living.getAttribute(Attributes.JUMP_STRENGTH).removeModifier(frozenJUMP);
        }
    }

    @Override
    public void tick(IAuraContainerOwner owner, ElementalAura aura, boolean naturalReduction) {
        super.tick(owner, aura, naturalReduction);
        aura.addReduceRate(0.05f);
    }

    @Override
    public boolean independent() {
        return true;
    }

    @Override
    public RenderId getRenderId() {
        return RenderId.FROZEN ;
    }
}