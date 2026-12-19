package net.mcreator.er;

import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;
import net.mcreator.er.init.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.TickTask;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.wither.er.client.gui.ErConfigScreens;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.util.thread.SidedThreadGroups;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.wither.er.entity.outcrop.GlobalModifiers;
import net.wither.er.init.*;
import net.wither.er.loottables.LootConditionRegister;
import net.wither.er.loottables.RegisterLootFunction;
import net.wither.er.loottables.RegisterLootModifier;
import net.wither.er.shield.ShieldRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Mod("er")
public class ErMod {
	public static final Logger LOGGER = LogManager.getLogger(ErMod.class);
	public static final String MODID = "er";

	public ErMod(FMLJavaModLoadingContext context) {
		// Start of user code block mod constructor
		// End of user code block mod constructor
		MinecraftForge.EVENT_BUS.register(this);
		IEventBus bus = context.getModEventBus();
		ErModBlocks.REGISTRY.register(bus);
		ErModBlockEntities.REGISTRY.register(bus);
		ErModItems.REGISTRY.register(bus);
		ErModEntities.REGISTRY.register(bus);
		ErModTabs.REGISTRY.register(bus);
		ErModFeatures.REGISTRY.register(bus);
		ErModPotions.REGISTRY.register(bus);
		ErModMobEffects.REGISTRY.register(bus);
		ErModEnchantments.REGISTRY.register(bus);
		ErModParticleTypes.REGISTRY.register(bus);
		ErModAttributes.REGISTRY.register(bus);
		// Start of user code block mod init
		RegisterLootModifier.GLOBAL_LOOT_MODIFIER_SERIALIZERS.register(bus);
		RegisterLootFunction.LOOT_FUNCTION_TYPES.register(bus);
		ShieldRegistry.SHIELDS.register(bus);
		ElementRegistry.ELEMENTS.register(bus);
		AdditionalRegistries.ARTIFACT_EFFECTS.register(bus);
		ElementalAttributesRegister.EFFECT_REGISTRY.register(bus);
		ElementalAttributesRegister.POT_REGISTRY.register(bus);
		RecipeTypeRegister.RECIPE_SERIALIZERS.register(bus);
		ErMenus.REGISTRY.register(bus);
		MobEffectRegister.REGISTRY.register(bus);
		ExtraTabs.REGISTRY.register(bus);
		RecipeSerializerRegister.RECIPE_SERIALIZERS.register(bus);
		ErAttributeRegister.REGISTRY.register(bus);
		SerializerRegister.SERIALIZERS.register(bus);
		LootConditionRegister.LOOT_CONDITION_TYPES.register(bus);
		WeaponAbilityRegister.ABILITIES.register(bus);
		GlobalModifiers.MODIFIERS.register(bus);
		context.registerConfig(ModConfig.Type.CLIENT, ERClientConfig.SPEC);
		context.registerConfig(ModConfig.Type.SERVER, ERConfig.SPEC);
		DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ErConfigScreens::register);
		// End of user code block mod init
	}

	// Start of user code block mod methods
	// End of user code block mod methods
	private static final String PROTOCOL_VERSION = "1";
	public static final SimpleChannel PACKET_HANDLER = NetworkRegistry.newSimpleChannel(new ResourceLocation(MODID, MODID), () -> PROTOCOL_VERSION, PROTOCOL_VERSION::equals, PROTOCOL_VERSION::equals);
	private static int messageID = 0;

	public static <T> void addNetworkMessage(Class<T> messageType, BiConsumer<T, FriendlyByteBuf> encoder, Function<FriendlyByteBuf, T> decoder, BiConsumer<T, Supplier<NetworkEvent.Context>> messageConsumer) {
		PACKET_HANDLER.registerMessage(messageID, messageType, encoder, decoder, messageConsumer);
		messageID++;
	}

	private static final Queue<IntObjectPair<Runnable>> workToBeScheduled = new ConcurrentLinkedQueue<>();
	private static final PriorityQueue<TickTask> workQueue = new PriorityQueue<>(Comparator.comparingInt(TickTask::getTick));

	public static void queueServerWork(int delay, Runnable action) {
		if (Thread.currentThread().getThreadGroup() == SidedThreadGroups.SERVER)
			workToBeScheduled.add(new IntObjectImmutablePair<>(delay, action));
	}

	@SubscribeEvent
	public void tick(TickEvent.ServerTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			int currentTick = event.getServer().getTickCount();
			IntObjectPair<Runnable> work;
			while ((work = workToBeScheduled.poll()) != null) {
				workQueue.add(new TickTask(currentTick + work.leftInt(), work.right()));
			}
			while (!workQueue.isEmpty() && currentTick >= workQueue.peek().getTick()) {
				workQueue.poll().run();
			}
		}
	}
}