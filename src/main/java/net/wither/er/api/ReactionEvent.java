package net.wither.er.api;

import net.mcreator.er.EntityHurtEvent;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.ElementSource;
import net.wither.er.elements.IAuraContainerOwner;
import net.wither.er.elements.SingleElementalContainer;

import javax.annotation.Nullable;

public abstract class ReactionEvent extends Event {
    private final IAuraContainerOwner owner;
    private final ElementSource elementToAdd;
    private final SingleElementalContainer singleElementalContainer ;
    private final EntityHurtEvent.DamageModifier damageModifier ;
    private final @Nullable Entity applier;

    protected ReactionEvent(IAuraContainerOwner owner, ElementSource elementToAdd, SingleElementalContainer singleElementalContainer, EntityHurtEvent.DamageModifier damageModifier, @Nullable Entity applier) {
        this.owner = owner;
        this.elementToAdd = elementToAdd;
        this.singleElementalContainer = singleElementalContainer;
        this.damageModifier = damageModifier;
        this.applier = applier;
    }


    public ElementSource getElementToAdd() {
        return elementToAdd;
    }

    public EntityHurtEvent.DamageModifier getDamageModifier() {
        return damageModifier;
    }

    public AuraContainer getOwner() {
        return owner.er$getAuraContainer();
    }

    public @Nullable Entity getApplier() {
        return applier;
    }

    public SingleElementalContainer getSingleElementalContainer() {
        return singleElementalContainer;
    }

    public static class Pre extends ReactionEvent {
        public Pre(IAuraContainerOwner owner, ElementSource elementToAdd, SingleElementalContainer singleElementalContainer, EntityHurtEvent.DamageModifier damageModifier, @Nullable Entity applier) {
            super(owner, elementToAdd, singleElementalContainer, damageModifier, applier);
        }

        @Override
        public boolean isCancelable() {
            return true;
        }
    }

    public static class Post extends ReactionEvent{
        public Post(IAuraContainerOwner owner, ElementSource elementToAdd, SingleElementalContainer singleElementalContainer, EntityHurtEvent.DamageModifier damageModifier, @Nullable Entity applier) {
            super(owner, elementToAdd, singleElementalContainer, damageModifier, applier);
        }
    }
}