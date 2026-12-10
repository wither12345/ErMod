package net.wither.er.item.data.ability;

import net.mcreator.er.EntityHurtEvent;
import net.minecraft.world.entity.Entity;
import net.wither.er.elements.Element;
import net.wither.er.elements.ElementSource;
import net.wither.er.elements.IAuraContainerOwner;
import org.jetbrains.annotations.NotNull;

@FunctionalInterface
public interface ReactionAbility {
    void onReaction(IAuraContainerOwner container, ElementSource elementToAdd, Element.Category elementReacted, EntityHurtEvent.DamageModifier damageModifier, @NotNull Entity applier, int level);
}