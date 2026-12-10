package net.wither.er.elements;

import net.mcreator.er.EntityHurtEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.wither.er.api.EventListener;

import javax.annotation.Nullable;
import java.util.EnumMap;
import java.util.Map;

public class AuraContainer {
    private final EnumMap<Element.Category, SingleElementalContainer> containers = new EnumMap<>(Element.Category.class);

    public AuraContainer(){
        for(Element.Category category : Element.Category.values()){
            containers.put(category, new SingleElementalContainer(category));
        }
    }

    public Map<Element.Category, SingleElementalContainer> containers(){
        return this.containers;
    }
    public void addAura(IAuraContainerOwner owner, ElementSource auraToAdd){
        addAura(owner, auraToAdd, null,null);
    }

    public void addAura(IAuraContainerOwner owner, ElementSource auraToAdd, @Nullable EntityHurtEvent.DamageModifier damageModifier, @Nullable Entity applier){
        if(auraToAdd.getGauge() == 0)
            return;

        if(auraToAdd.getElement().shouldReact(owner, applier) && containers.get(auraToAdd.getCategory()).isAvailable(auraToAdd, applier)) {
            for (SingleElementalContainer container : containers.values()) {
                if (!container.isEmpty() && auraToAdd.getGauge() > 0 &&
                        EventListener.onReactionPre(owner, auraToAdd, container, damageModifier, applier))
                    container.reactBy(owner, auraToAdd, damageModifier, applier);
                EventListener.onReactionPost(owner, auraToAdd, container, damageModifier, applier);
            }
            if (auraToAdd.isApplicable()) {
                auraToAdd.getElement().start(owner);
                containers.get(auraToAdd.getCategory()).addAura(auraToAdd, applier);
            }
            if (damageModifier != null) {
                damageModifier.locked = false;
            }
            owner.er$updateElements(this.toInt());
        }
    }

    public boolean hasElementCategory(Element.Category category){
        return !this.containers.get(category).isEmpty();
    }

    public void update(IAuraContainerOwner auraOwner){
        auraOwner.er$updateElements(this.toInt());
    }

    public EnumMap<Element.Category, SingleElementalContainer> getAura() {
        return containers;
    }

    public SingleElementalContainer getSingleContainer(Element.Category category){
        return containers.get(category);
    }

    public boolean tick(IAuraContainerOwner owner){
        boolean flag = false;
        for(SingleElementalContainer container : this.containers.values()){
            flag |= container.tick(owner);
        }
        return flag;
    }

    public int toInt(){
        int elements = 0 ;
        for(SingleElementalContainer container : this.containers.values()){
            elements = container.update(elements) ;
        }
        return elements;
    }

    public void remove(IAuraContainerOwner owner, Element element) {
        this.containers.get(element.getCategory()).remove(element);
        owner.er$updateElements(this.toInt());
    }

    public CompoundTag serializeNBT(){
        CompoundTag tag = new CompoundTag();
        for(Map.Entry<Element.Category, SingleElementalContainer> entry : containers.entrySet()){
            if(!entry.getValue().isEmpty()){
                tag.put(entry.getKey().getSerializedName(), entry.getValue().serializeNBT());
            }
        }
        return tag;
    }

    public void deserializeNBT(CompoundTag tag){
        for(Element.Category category : Element.Category.values()){
            String key = category.getSerializedName();
            if(tag.contains(key)){
                containers.get(category).deserializeNBT(tag.getCompound(key));
            }
        }
    }

    public static class AuraCooldown{
        public int time ;
        public int count ;

        public AuraCooldown(){
            this.time = 50 ;
            this.count = 2 ;
        }

        public AuraCooldown(int count , int time){
            this.count = count ;
            this.time = time ;
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AuraContainer that)) return false;
        return this.containers.equals(that.containers);
    }

    @Override
    public int hashCode() {
        return this.containers.hashCode();
    }
}