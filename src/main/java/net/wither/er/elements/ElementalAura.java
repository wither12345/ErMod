package net.wither.er.elements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.Objects;

public class ElementalAura {
    private float reduce_rate ;
    private float gauge;
    public int tick ;
    private Entity applier ;

    public static final Codec<ElementalAura> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("gauge").forGetter(ElementalAura::getGauge),
                    Codec.FLOAT.fieldOf("reduce_rate").forGetter(ElementalAura::getReduceRate),
                    Codec.INT.fieldOf("tick").forGetter(aura -> aura.tick)
            ).apply(instance, ElementalAura::new)
    );

    private ElementalAura(float gauge, float reduceRate, int tick){
        this.gauge = gauge;
        this.reduce_rate = reduceRate;
        this.tick = tick;
    }

    ElementalAura(ElementSource source , @Nullable Entity applier) {
        this.gauge = source.getGauge() ;
        this.reduce_rate = source.isPermanent() ? 0 : source.getElement().getReduceRate(gauge) ;
        this.applier = applier ;
    }

    public boolean reduce(){
        return this.reduce(reduce_rate * 0.05f);
    }

    public float getGauge() {
        return gauge;
    }

    public void setGauge(float gauge){
        this.gauge = gauge ;
    }

    public boolean reduce(float gauge){
        boolean flag = this.gauge > 0.25 ;
        this.gauge -= gauge ;
        return this.gauge < 0.25 && flag ;
    }

    public void tryToSetGauge(ElementSource source){
        if(this.gauge <= 0){
            this.gauge = source.getGauge() ;
            this.reduce_rate = source.isPermanent() ? 0 : source.getElement().getReduceRate(gauge) ;
        }
        else if(this.gauge < source.getGauge()){
            this.gauge = source.getGauge() ;
            if(source.getElement().overrideReduceRate())
                this.reduce_rate = source.isPermanent() ? 0 : source.getElement().getReduceRate(gauge) ;
        }
    }

    public void setReduceRate(float f){
        this.reduce_rate = f;
    }

    public float getReduceRate(){
        return reduce_rate;
    }

    public void addReduceRate(float f){
        this.reduce_rate += f;
    }

    public void setApplier(Entity applier) {
        this.applier = applier ;
    }

    public Entity getApplier() {
        return applier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ElementalAura that)) return false;
        return Float.compare(that.gauge, gauge) == 0
                && Float.compare(that.reduce_rate, reduce_rate) == 0
                && tick == that.tick;
    }

    @Override
    public int hashCode() {
        return Objects.hash(gauge, reduce_rate, tick);
    }
}