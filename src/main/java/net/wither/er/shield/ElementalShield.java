package net.wither.er.shield;

import net.minecraft.world.entity.Entity;
import net.wither.er.elements.IAuraContainerOwner;
import net.wither.er.elements.Element;
import net.wither.er.elements.ElementSource;

public abstract class ElementalShield extends ErShield{
    abstract Element getElement() ;

    abstract float getGauge() ;

    protected boolean permanent(){
        return true;
    }

    @Override
    public void start(Entity owner) {
        super.start(owner);
        if(owner instanceof IAuraContainerOwner containerOwner){
            containerOwner.er$getAuraContainer().addAura(containerOwner, new ElementSource(getElement(),null,getGauge(),true, this.permanent()));
        }
    }

    @Override
    public void end(Entity owner) {
        super.end(owner);
        if(owner instanceof IAuraContainerOwner containerOwner)
            containerOwner.er$getAuraContainer().remove(containerOwner, this.getElement());
    }

    @Override
    public boolean tick(ShieldStack stack, Entity owner) {
        return owner instanceof IAuraContainerOwner containerInterface && containerInterface.er$getAuraContainer().getSingleContainer(getElement().getCategory()).hasElement(getElement()) ;
    }
}