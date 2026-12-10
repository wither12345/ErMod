package net.mcreator.er.procedures;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.wither.er.elements.IAuraContainerOwner;
import net.wither.er.elements.Element;
import net.wither.er.elements.ElementSource;
import net.wither.er.entity.IErEntity;
import net.wither.er.init.ElementRegistry;
import net.wither.er.shield.ShieldStack;

import javax.annotation.Nullable;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber
public class EntityTickProcedure {
	public static final TagKey<EntityType<?>> P_PYRO = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("er:permanent_pyro"));
	public static final TagKey<EntityType<?>> P_ELECTRO = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("er:permanent_electro"));
	public static final TagKey<EntityType<?>> P_HYDRO = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("er:permanent_hydro"));
	public static final TagKey<EntityType<?>> P_CRYO = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.parse("er:permanent_cryo"));
	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Pre event) {
		execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity());
	}

	public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
		execute(null, world, x, y, z, entity);
	}

	private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
		if (entity == null)
			return;
		if (entity.level() instanceof ServerLevel && entity instanceof IErEntity enti) {
			List<ShieldStack> shields = enti.er$getShieldStacks();
			boolean changed = false;
			Iterator<ShieldStack> iterator = shields.iterator();
			while (iterator.hasNext()) {
				ShieldStack shield = iterator.next();
				if (!shield.getShield().tick(shield, entity)) {
					shield.getShield().end(entity);
					changed = true;
					iterator.remove();
				}
			}
			if (changed)
				enti.er$syncShield();
		}
		if(!world.isClientSide() && entity instanceof IAuraContainerOwner auraOwner){
			auraOwner.er$getAuraContainer().tick(auraOwner);
			if (entity.getType().is(P_HYDRO) && auraOwner.er$getAuraContainer().getSingleContainer(Element.Category.HYDRO).isEmpty()) {
				auraOwner.er$getAuraContainer().addAura(auraOwner, new ElementSource(ElementRegistry.HYDRO.get(), null, 2, true, true));
			}
			else if(entity.getType().is(P_PYRO) && auraOwner.er$getAuraContainer().getSingleContainer(Element.Category.PYRO).isEmpty()){
				auraOwner.er$getAuraContainer().addAura(auraOwner, new ElementSource(ElementRegistry.PYRO.get(), null, 2, true, true));
			}
			else if(entity.getType().is(P_ELECTRO) && auraOwner.er$getAuraContainer().getSingleContainer(Element.Category.ELECTRO).isEmpty()){
				auraOwner.er$getAuraContainer().addAura(auraOwner, new ElementSource(ElementRegistry.ELECTRO.get(), null, 2, true, true));
			}
			else if(entity.getType().is(P_CRYO) && auraOwner.er$getAuraContainer().getSingleContainer(Element.Category.CRYO).isEmpty()){
				auraOwner.er$getAuraContainer().addAura(auraOwner, new ElementSource(ElementRegistry.CRYO.get(), null, 2, true, true));
			}
			else if(entity instanceof LivingEntity && entity.isInWaterRainOrBubble())
				auraOwner.er$getAuraContainer().addAura(auraOwner, new ElementSource(ElementRegistry.HYDRO.get(), null, 2, true, true));
		}
		if (entity.getPersistentData().getInt("Electro_Charged_Cd") > 0) {
			entity.getPersistentData().putInt("Electro_Charged_Cd", entity.getPersistentData().getInt("Electro_Charged_Cd") - 1);
		}
	}
}