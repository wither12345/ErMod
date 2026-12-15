package net.wither.er.entity;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.mcreator.er.entity.ElectroCicinEntity;
import net.mcreator.er.entity.TartagliaEntity;
import net.mcreator.er.init.ErModAttributes;
import net.mcreator.er.init.ErModItems;
import net.mcreator.er.procedures.ApplyErlevelProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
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
import net.minecraft.world.entity.projectile.windcharge.BreezeWindCharge;
import net.minecraft.world.entity.projectile.windcharge.WindCharge;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.wither.er.elements.ElementSourceInterface;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.init.ElementRegistry;
import net.wither.er.init.ErGameRules;
import net.wither.er.item.Vision;
import net.wither.er.item.artifact_effect.ArtifactEffect;
import net.wither.er.item.data.ItemAuraContainer;
import net.wither.er.item.data.ability.HealthFloatingAbility;
import net.wither.er.item.data.ability.TickAbility;
import net.wither.er.item.data.weapon.WeaponRefinement;
import net.wither.er.network.ErItemVariables;

@EventBusSubscriber
public class OnEvents {
    private static final TagKey<EntityType<?>> NO_LEVEL = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("er:no_level"));
    private static final ResourceLocation PROJECTILE_ELEMENT = ResourceLocation.parse("er:projectile");

    @SubscribeEvent
    public static void onHeal(LivingHealEvent event){
        LivingEntity entity = event.getEntity();
        if(entity.getAttributes().hasAttribute(ErModAttributes.INCOMING_HEALING_BONUS))
            event.setAmount(event.getAmount() * (float)entity.getAttributeValue(ErModAttributes.INCOMING_HEALING_BONUS));
    }

    @SubscribeEvent
    public static void onTick(EntityTickEvent.Pre event){
        Entity entity = event.getEntity();
        if(entity instanceof IErEntity erEntity && entity instanceof LivingEntity living){
            Object2IntMap<Holder<ArtifactEffect>> map = erEntity.er$getEffectMap();
            for(Object2IntMap.Entry<Holder<ArtifactEffect>> effect : map.object2IntEntrySet()){
                if(effect.getKey().value() instanceof TickAbility ability){
                    ability.tick(living, effect.getIntValue());
                }
            }
            WeaponRefinement refinement = living.getMainHandItem().get(DataComponentsRegister.WEAPON_REFINEMENT.get());
            if(refinement != null && refinement.getAbility() instanceof TickAbility ability){
                ability.tick(living, refinement.refineLevel());
            }
            if(!(entity instanceof Player)){
                ItemStack itemStack = living.getItemInHand(InteractionHand.MAIN_HAND);
                if(!itemStack.isEmpty())
                    ItemAuraContainer.tick(itemStack, living);

                ItemStack offItem = living.getItemInHand(InteractionHand.OFF_HAND);
                if(!offItem.isEmpty())
                    ItemAuraContainer.tick(offItem, living);
            }
        }
    }

    @SubscribeEvent
    public static void onDrop(LivingDropsEvent event) {
        LivingEntity entity = event.getEntity();
        if(entity instanceof Frog){
            event.getDrops().add(new ItemEntity(entity.level(), entity.getX(), entity.getY(), entity.getZ(), new ItemStack(ErModItems.FROG.get())));
        }
    }

    @SubscribeEvent
    public static void onSpawn(EntityJoinLevelEvent event){
        Entity entity = event.getEntity();
        if(!(entity.level() instanceof ServerLevel))
            return;
        if (entity instanceof Projectile pro) {
            Entity owner = pro.getOwner();
            if (owner instanceof Stray)
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.CRYO.get(), PROJECTILE_ELEMENT, 1);
            if (owner instanceof ElectroCicinEntity)
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.ELECTRO.get(), PROJECTILE_ELEMENT, 1);
            if (owner instanceof TartagliaEntity)
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.HYDRO.get(), PROJECTILE_ELEMENT, 1);
            else if (entity instanceof WindCharge || entity instanceof BreezeWindCharge)
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.ANEMO.get(), PROJECTILE_ELEMENT, 1);
            else if (entity instanceof Arrow && owner instanceof Player player && player.getData(ErItemVariables.PLAYER_VARIABLES).Vision.getItem() instanceof Vision vision)
                ((ElementSourceInterface) pro).er$setElement(vision.getCategory().getDefault(), PROJECTILE_ELEMENT, 1);
            if (entity instanceof SmallFireball || entity instanceof LargeFireball)
                ((ElementSourceInterface) pro).er$setElement(ElementRegistry.PYRO.get(), PROJECTILE_ELEMENT, 1);
        }
        else if (entity instanceof LivingEntity && !entity.getType().is(NO_LEVEL)) {
            if (!entity.getPersistentData().contains("erLevel") && !(entity instanceof Player) && entity.level() instanceof ServerLevel) {
                BlockPos pos = entity.blockPosition();
                int levelTime = (int) (entity.level().getChunkAt(pos).getInhabitedTime() / 72000);
                int spawnDistance = (int) Math.sqrt(Math.pow(entity.getX() - entity.level().getLevelData().getSpawnPos().getX(), 2) + Math.pow(entity.getZ() - entity.level().getLevelData().getSpawnPos().getZ(), 2));
                int scaling = entity.level().getGameRules().getInt(ErGameRules.LEVEL_SCALING);
                if(scaling > 0) {
                    int level = Mth.clamp(levelTime + spawnDistance / (scaling * 4), spawnDistance / (scaling * 8), Math.min(spawnDistance / scaling, 89)) + 1;
                    ApplyErlevelProcedure.execute(entity, level);
                }
            }
        }
    }

    public static void onFloating(LivingEntity entity, float d){
        if(entity instanceof IErEntity erEntity){
            Object2IntMap<Holder<ArtifactEffect>> map = erEntity.er$getEffectMap();
            for(Object2IntMap.Entry<Holder<ArtifactEffect>> effect : map.object2IntEntrySet()){
                if(effect.getKey().value() instanceof HealthFloatingAbility ability){
                    ability.onFloat(entity, d, effect.getIntValue());
                }
            }
        }
        WeaponRefinement refinement = entity.getMainHandItem().get(DataComponentsRegister.WEAPON_REFINEMENT.get());
        if(refinement != null && refinement.getAbility() instanceof HealthFloatingAbility ability){
            ability.onFloat(entity, d, refinement.refineLevel());
        }
    }
}
