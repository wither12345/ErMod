package net.wither.er.item.data.ability;

import net.mcreator.er.EntityHurtEvent;
import net.mcreator.er.ErMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.wither.er.elements.*;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.init.MobEffectRegister;
import net.wither.er.init.ElementRegistry;
import net.wither.er.item.fortuna.StellaFortuna;

public class FunctionalAbilities {
    private static final ResourceKey<DamageType> PHYSICAL = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath(ErMod.MODID,"physical"));

    public static ElementSource anemoInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.ANEMO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, false);
    }

    public static ElementSource pyroInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.PYRO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static ElementSource hydroInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.HYDRO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static ElementSource cryoInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.CRYO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static ElementSource electroInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.ELECTRO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static ElementSource dendroInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.DENDRO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static ElementSource geoInfusion(ItemStack itemstack, Entity entity, int level){
        return new ElementSource(ElementRegistry.GEO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, false);
    }

    public static void coolSteel(DamageSource source, LivingEntity entity, EntityHurtEvent.DamageModifier modifier, int level){
        if(entity instanceof IAuraContainerOwner auraOwner &&
                (auraOwner.er$getAuraContainer().hasElementCategory(Element.Category.CRYO) ||
                auraOwner.er$getAuraContainer().hasElementCategory(Element.Category.HYDRO))){
            modifier.common_multiply += 0.09f + 0.03f * level;
        }
    }

    public static void darkIronSword(IAuraContainerOwner container, ElementSource elementToAdd, Element.Category elementReacted, EntityHurtEvent.DamageModifier damageModifier, Entity applier, int level){
        if(applier instanceof LivingEntity livingEntity && (elementReacted == Element.Category.ELECTRO || elementToAdd.getCategory() == Element.Category.ELECTRO)){
            livingEntity.addEffect(new MobEffectInstance(MobEffectRegister.OVERLOADED, 240, level - 1));
        }
    }

    public static void travelersHandySword(Entity orb, LivingEntity picker, int level){
        picker.heal((0.0075f + 0.0025f * level) * picker.getMaxHealth());
    }

    public static void skyriderSword(LivingEntity entity, StellaFortuna stellaFortuna, int level){
        entity.addEffect(new MobEffectInstance(MobEffectRegister.DETERMINATION, 300, level - 1));
    }

    public static void filletBlade(DamageSource source, LivingEntity entity, EntityHurtEvent.DamageModifier modifier, int level){
        if(source.getEntity() instanceof LivingEntity living && !living.hasEffect(MobEffectRegister.GASH) && living.getRandom().nextBoolean()){
            living.addEffect(new MobEffectInstance(MobEffectRegister.GASH, 320 - 20 * level, 0));
            AttributeInstance instance = living.getAttribute(Attributes.ATTACK_DAMAGE);
            if(instance != null)
                entity.hurt(living.damageSources().source(PHYSICAL, living), (float) instance.getValue() * (2 + 0.4f * level));
        }
    }

    public static void harbingerOfDawn(LivingEntity entity, int level){
        MobEffectInstance instance = entity.getEffect(MobEffectRegister.VIGOROUS);
        if((instance == null || instance.getDuration() < 5) && entity.getHealth() > 0.9 * entity.getMaxHealth())
            entity.addEffect(new MobEffectInstance(MobEffectRegister.VIGOROUS, 40, level - 1, false, false, false));
    }

    public static ElementSource pyroContainerWeapon(ItemStack itemstack, Entity entity, int level){
        AuraContainer container = itemstack.get(DataComponentsRegister.AURA_CONTAINER);
        if(container == null) return null;
        return container.getSingleContainer(Element.Category.PYRO).isEmpty() ? null : new ElementSource(ElementRegistry.PYRO.get(), ResourceLocation.parse("er:infusion"), 1 + level * 0.2f, true);
    }

    public static void ironSting(DamageSource source, LivingEntity entity, EntityHurtEvent.DamageModifier modifier, int level){
        Entity sourceEntity = source.getEntity() ;
        if(!(sourceEntity instanceof LivingEntity living)) return;
        MobEffectInstance instance = living.getEffect(MobEffectRegister.INFUSION_STINGER);
        boolean hasEffect = instance != null;
        if(hasEffect)
            modifier.common_multiply += (0.045f + 0.015f * level) * (1 + instance.getAmplifier());
        if(hasEffect && instance.getDuration() >= 100) return;
        if (((IElementSource) source).er$getSource() != null){
            living.addEffect(new MobEffectInstance(MobEffectRegister.INFUSION_STINGER, 120, hasEffect ? 1 : 0));
        }
    }

    public static void prototypeRancour(DamageSource source, LivingEntity entity, EntityHurtEvent.DamageModifier modifier, int level){
        Entity sourceEntity = source.getEntity() ;
        if(!(sourceEntity instanceof LivingEntity living)) return;
        MobEffectInstance instance = living.getEffect(MobEffectRegister.SMASHED_STONE);
        if(instance != null && instance.getDuration() >= 114) return;

        int nextAmp = Math.min(instance == null ? level - 1 : instance.getAmplifier() + (level + 3), (level + 2) * 4) ;

        living.addEffect(new MobEffectInstance(MobEffectRegister.SMASHED_STONE, 120, nextAmp));
    }
}