package net.wither.er.entity;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.mcreator.er.entity.ElectroCicinEntity;
import net.mcreator.er.entity.TartagliaEntity;
import net.mcreator.er.init.ErModAttributes;
import net.mcreator.er.init.ErModItems;
import net.mcreator.er.procedures.ApplyErlevelProcedure;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.frog.Frog;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Stray;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.wither.er.elements.ElementSourceInterface;
import net.wither.er.init.ElementRegistry;
import net.wither.er.init.ErGameRules;
import net.wither.er.item.Vision;
import net.wither.er.item.artifact_effect.ArtifactEffect;
import net.wither.er.item.data.ItemAuraContainer;
import net.wither.er.item.data.ability.HealthFloatingAbility;
import net.wither.er.item.data.ability.TickAbility;
import net.wither.er.item.data.weapon.WeaponAbilityData;
import net.wither.er.network.ErItemVariables;

@Mod.EventBusSubscriber
public class OnEvents {
    private static final TagKey<EntityType<?>> NO_LEVEL = TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("er:no_level"));
    private static final ResourceLocation PROJECTILE_ELEMENT = new ResourceLocation("er:projectile");

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event){
        LivingEntity entity = event.getEntity();
        if(entity.getAttributes().hasAttribute(ErModAttributes.INCOMING_HEALING_BONUS.get()))
            event.setAmount(event.getAmount() * (float)entity.getAttributeValue(ErModAttributes.INCOMING_HEALING_BONUS.get()));
    }

    @SubscribeEvent
    public static void onTick(LivingEvent.LivingTickEvent event){
        LivingEntity entity = event.getEntity();
        if(entity instanceof IErEntity erEntity){
            Object2IntMap<ArtifactEffect> map = erEntity.er$getEffectMap();
            for(Object2IntMap.Entry<ArtifactEffect> effect : map.object2IntEntrySet()){
                if(effect.getKey() instanceof TickAbility ability){
                    ability.tick(entity, effect.getIntValue());
                }
            }
        }
        ItemStack handItem = entity.getMainHandItem();
        handItem.getCapability(WeaponAbilityData.WEAPON_ABILITY).ifPresent(weaponAbility -> {
            if (weaponAbility.ability().get() instanceof TickAbility ability) {
                CompoundTag tag = handItem.getOrCreateTag();
                int refinement = tag.contains("refinement") ? tag.getInt("refinement") : 1;
                ability.tick(entity, refinement);
            }
        });
        if(!(entity instanceof Player)){
            ItemStack mainHand = entity.getMainHandItem();
            if(!mainHand.isEmpty())
                ItemAuraContainer.tick(mainHand, entity);

            ItemStack offHand = entity.getOffhandItem();
            if(!offHand.isEmpty())
                ItemAuraContainer.tick(offHand, entity);
        }
    }

    @SubscribeEvent
    public static void onDropItem(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if(entity instanceof Frog){
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(ErModItems.FROG.get())));
        }
    }

    @SubscribeEvent
    public static void onSpawn(EntityJoinLevelEvent event){
        Entity entity = event.getEntity();
        if (entity instanceof Projectile pro) {
            if (pro.getOwner() instanceof Stray) {
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.CRYO.get(), PROJECTILE_ELEMENT, 1);
            }
            if (pro.getOwner() instanceof ElectroCicinEntity) {
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.ELECTRO.get(), PROJECTILE_ELEMENT, 1);
            }
            if (pro.getOwner() instanceof TartagliaEntity) {
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.HYDRO.get(), PROJECTILE_ELEMENT, 1);
            } else if (entity instanceof Arrow && pro.getOwner() instanceof Player player) {
                player.getCapability(ErItemVariables.PLAYER_VARIABLES).ifPresent(playerVariables -> {
                    if (playerVariables.Vision.getItem() instanceof Vision vision)
                        ((ElementSourceInterface) pro).er$setElement(vision.getCategory().getDefault(), PROJECTILE_ELEMENT, 1);
                });
            }
            if (entity instanceof SmallFireball || entity instanceof LargeFireball) {
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.PYRO.get(), PROJECTILE_ELEMENT, 1);
            }
        } else if (entity instanceof LivingEntity && !entity.getType().is(NO_LEVEL)) {
            if (!entity.getPersistentData().contains("erLevel") && !(entity instanceof Player) && entity.level() instanceof ServerLevel) {
                int spawnDistance = (int) Math.sqrt(Math.pow(entity.getX() - entity.level().getLevelData().getXSpawn(), 2) + Math.pow(entity.getZ() - entity.level().getLevelData().getZSpawn(), 2));
                int scaling = entity.level().getGameRules().getInt(ErGameRules.LEVEL_SCALING);
                if(scaling > 0) {
                    int level = Mth.clamp(spawnDistance / (scaling * 4), spawnDistance / (scaling * 8), Math.min(spawnDistance / scaling, 89)) + 1;
                    ApplyErlevelProcedure.execute(entity, level);
                }
            }
        }
    }

    public static void onFloating(LivingEntity entity, float d){
        if(entity instanceof IErEntity erEntity){
            Object2IntMap<ArtifactEffect> map = erEntity.er$getEffectMap();
            for(Object2IntMap.Entry<ArtifactEffect> effect : map.object2IntEntrySet()){
                if(effect.getKey() instanceof HealthFloatingAbility ability){
                    ability.onFloat(entity, d, effect.getIntValue());
                }
            }
        }
        ItemStack handItem = entity.getMainHandItem();
        handItem.getCapability(WeaponAbilityData.WEAPON_ABILITY).ifPresent(weaponAbility -> {
            if (weaponAbility.ability().get() instanceof HealthFloatingAbility ability) {
                CompoundTag tag = handItem.getOrCreateTag();
                int refinement = tag.contains("refinement") ? tag.getInt("refinement") : 1;
                ability.onFloat(entity, d, refinement);
            }
        });
    }
}