/*
*    MCreator note: This file will be REGENERATED on each build.
*/
package net.mcreator.er.init;

import net.wither.er.item.data.weapon.ForgeBlueprintData;
import net.wither.er.shield.ShieldRegistry;
import net.wither.er.item.weapons.ErTiers;
import net.wither.er.item.weapons.ElementalTiers;
import net.wither.er.item.weapons.Claymore;
import net.wither.er.item.weapons.AbilitySword;
import net.wither.er.item.weapons.AbilityAxe;
import net.wither.er.item.morabag.MoraBagItem;
import net.wither.er.item.fortuna.MemoryOfRovingGalesItem;
import net.wither.er.item.fortuna.EmptyFortuna;
import net.wither.er.item.data.weapon.WeaponLevelData;
import net.wither.er.item.data.weapon.WeaponAbilityData;
import net.wither.er.item.data.ItemAuraContainer;
import net.wither.er.item.data.DelusionData;
import net.wither.er.item.artifact_effect.ArtifactEffectRegistry;
import net.wither.er.item.*;
import net.wither.er.init.WeaponAbilityRegister;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.entity.ArtifactSlot;
import net.wither.er.elements.Element;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.item.ItemProperties;

import net.mcreator.er.procedures.RarityGemstone_CountProcedure;
import net.mcreator.er.item.*;
import net.mcreator.er.ErMod;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ErModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, ErMod.MODID);
	public static final RegistryObject<Item> MIST_FLOWER_SPAWN_EGG;
	public static final RegistryObject<Item> FLAMING_FLOWER_SPAWN_EGG;
	public static final RegistryObject<Item> MIST_FLOWER_COROLLA;
	public static final RegistryObject<Item> FLAMING_FLOWER_STAMEN;
	public static final RegistryObject<Item> HUNTERS_BOW;
	public static final RegistryObject<Item> CRYSTAL_CORE;
	public static final RegistryObject<Item> ANEMO_CRYSTALFLY_SPAWN_EGG;
	public static final RegistryObject<Item> MORA;
	public static final RegistryObject<Item> POLAR_STAR;
	public static final RegistryObject<Item> TARTAGLIA_SPAWN_EGG;
	public static final RegistryObject<Item> ELECTRO_CRYSTAL_ORE;
	public static final RegistryObject<Item> ELECTRO_CRYSTAL;
	public static final RegistryObject<Item> SUMERU_ROSE;
	public static final RegistryObject<Item> COR_LAPIS_ORE;
	public static final RegistryObject<Item> COR_LAPIS;
	public static final RegistryObject<Item> DANDELION_SEED;
	public static final RegistryObject<Item> LOTUS_HEAD;
	public static final RegistryObject<Item> MAIN_AFFIX_SHARD;
	public static final RegistryObject<Item> MINOR_AFFIX_SHARD;
	public static final RegistryObject<Item> RARITY_GEMSTONE;
	public static final RegistryObject<Item> MINOR_UPGRADES;
	public static final RegistryObject<Item> ELEMENT_ANVIL;
	public static final RegistryObject<Item> IRON_CHUNK;
	public static final RegistryObject<Item> WHITE_IRON_CHUNK;
	public static final RegistryObject<Item> WHITE_IRON_ORE;
	public static final RegistryObject<Item> DEEPSLATE_WHITE_IRON_ORE;
	public static final RegistryObject<Item> CRYSTAL_CHUNK;
	public static final RegistryObject<Item> HILICHURL_SPAWN_EGG;
	public static final RegistryObject<Item> CRATE;
	public static final RegistryObject<Item> CUIHUA_LOG;
	public static final RegistryObject<Item> CUIHUA_LEAVES;
	public static final RegistryObject<Item> CUIHUA_PLANKS;
	public static final RegistryObject<Item> CUIHUA_STAIRS;
	public static final RegistryObject<Item> CUIHUA_SLAB;
	public static final RegistryObject<Item> CUIHUA_FENCE;
	public static final RegistryObject<Item> CUIHUA_FENCE_GATE;
	public static final RegistryObject<Item> SUNSETTIA;
	public static final RegistryObject<Item> ELECTRO_CICIN_SPAWN_EGG;
	public static final RegistryObject<Item> FATUI_ELECTRO_CICIN_MAGE_SPAWN_EGG;
	public static final RegistryObject<Item> ELECTRO_MIST_GRASS_LANTERN;
	public static final RegistryObject<Item> CRAFTING_BENCH;
	public static final RegistryObject<Item> CUIHUA_SAPLING;
	public static final RegistryObject<Item> LEY_LINE_MAP;
	public static final RegistryObject<Item> EMPTY_LEY_LINE_MAP;
	public static final RegistryObject<Item> STATUEOF_THE_SEVEN;
	public static final RegistryObject<Item> STATUEOF_THE_SEVEN_CORE;
	public static final RegistryObject<Item> STATUEOF_THE_SEVEN_2;
	public static final RegistryObject<Item> STATUEOF_THE_SEVEN_3;
	public static final RegistryObject<Item> TELEPORT_WAYPOINT_BASE;
	public static final RegistryObject<Item> TELEPORT_WAYPOINT;
	public static final RegistryObject<Item> PRIMOGEM;
	public static final RegistryObject<Item> A_BAG_OF_MORA;
	public static final RegistryObject<Item> BLOSSOM_OF_WEALTH_SPAWN_EGG;
	public static final RegistryObject<Item> BLOSSOM_OF_REVELATION_SPAWN_EGG;
	public static final RegistryObject<Item> BUTTERFLY_SPAWN_EGG;
	public static final RegistryObject<Item> BUTTERFLY_WINGS;
	public static final RegistryObject<Item> ARTIFACT_TRANSMUTER;
	static {
		MIST_FLOWER_SPAWN_EGG = REGISTRY.register("mist_flower_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.MIST_FLOWER, -16711681, -6684673, new Item.Properties()));
		FLAMING_FLOWER_SPAWN_EGG = REGISTRY.register("flaming_flower_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.FLAMING_FLOWER, -65536, -39424, new Item.Properties()));
		MIST_FLOWER_COROLLA = REGISTRY.register("mist_flower_corolla", MistFlowerCorollaItem::new);
		FLAMING_FLOWER_STAMEN = REGISTRY.register("flaming_flower_stamen", FlamingFlowerStamenItem::new);
		HUNTERS_BOW = REGISTRY.register("hunters_bow", HuntersBowItem::new);
		CRYSTAL_CORE = REGISTRY.register("crystal_core", CrystalCoreItem::new);
		ANEMO_CRYSTALFLY_SPAWN_EGG = REGISTRY.register("anemo_crystalfly_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.ANEMO_CRYSTALFLY, -16718409, -16719617, new Item.Properties()));
		MORA = REGISTRY.register("mora", MoraItem::new);
		POLAR_STAR = REGISTRY.register("polar_star", PolarStarItem::new);
		TARTAGLIA_SPAWN_EGG = REGISTRY.register("tartaglia_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.TARTAGLIA, -6724096, -16737793, new Item.Properties()));
		ELECTRO_CRYSTAL_ORE = block(ErModBlocks.ELECTRO_CRYSTAL_ORE);
		ELECTRO_CRYSTAL = REGISTRY.register("electro_crystal", ElectroCrystalItem::new);
		SUMERU_ROSE = block(ErModBlocks.SUMERU_ROSE);
		COR_LAPIS_ORE = block(ErModBlocks.COR_LAPIS_ORE);
		COR_LAPIS = REGISTRY.register("cor_lapis", CorLapisItem::new);
		DANDELION_SEED = REGISTRY.register("dandelion_seed", DandelionSeedItem::new);
		LOTUS_HEAD = block(ErModBlocks.LOTUS_HEAD);
		MAIN_AFFIX_SHARD = REGISTRY.register("main_affix_shard", MainAffixShardItem::new);
		MINOR_AFFIX_SHARD = REGISTRY.register("minor_affix_shard", MinorAffixShardItem::new);
		RARITY_GEMSTONE = REGISTRY.register("rarity_gemstone", RarityGemstoneItem::new);
		MINOR_UPGRADES = REGISTRY.register("minor_upgrades", MinorUpgradesItem::new);
		ELEMENT_ANVIL = block(ErModBlocks.ELEMENT_ANVIL);
		IRON_CHUNK = REGISTRY.register("iron_chunk", IronChunkItem::new);
		WHITE_IRON_CHUNK = REGISTRY.register("white_iron_chunk", WhiteIronChunkItem::new);
		WHITE_IRON_ORE = block(ErModBlocks.WHITE_IRON_ORE);
		DEEPSLATE_WHITE_IRON_ORE = block(ErModBlocks.DEEPSLATE_WHITE_IRON_ORE);
		CRYSTAL_CHUNK = REGISTRY.register("crystal_chunk", CrystalChunkItem::new);
		HILICHURL_SPAWN_EGG = REGISTRY.register("hilichurl_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.HILICHURL, -13421773, -6780581, new Item.Properties()));
		CRATE = block(ErModBlocks.CRATE);
		CUIHUA_LOG = block(ErModBlocks.CUIHUA_LOG);
		CUIHUA_LEAVES = block(ErModBlocks.CUIHUA_LEAVES);
		CUIHUA_PLANKS = block(ErModBlocks.CUIHUA_PLANKS);
		CUIHUA_STAIRS = block(ErModBlocks.CUIHUA_STAIRS);
		CUIHUA_SLAB = block(ErModBlocks.CUIHUA_SLAB);
		CUIHUA_FENCE = block(ErModBlocks.CUIHUA_FENCE);
		CUIHUA_FENCE_GATE = block(ErModBlocks.CUIHUA_FENCE_GATE);
		SUNSETTIA = REGISTRY.register("sunsettia", SunsettiaItem::new);
		ELECTRO_CICIN_SPAWN_EGG = REGISTRY.register("electro_cicin_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.ELECTRO_CICIN, -10092340, -13434778, new Item.Properties()));
		FATUI_ELECTRO_CICIN_MAGE_SPAWN_EGG = REGISTRY.register("fatui_electro_cicin_mage_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.FATUI_ELECTRO_CICIN_MAGE, -13434778, -6736897, new Item.Properties()));
		ELECTRO_MIST_GRASS_LANTERN = REGISTRY.register("electro_mist_grass_lantern", ElectroMistGrassLanternItem::new);
		CRAFTING_BENCH = block(ErModBlocks.CRAFTING_BENCH);
		CUIHUA_SAPLING = block(ErModBlocks.CUIHUA_SAPLING);
		LEY_LINE_MAP = REGISTRY.register("ley_line_map", LeyLineMapItem::new);
		EMPTY_LEY_LINE_MAP = REGISTRY.register("empty_ley_line_map", EmptyLeyLineMapItem::new);
		STATUEOF_THE_SEVEN = block(ErModBlocks.STATUEOF_THE_SEVEN);
		STATUEOF_THE_SEVEN_CORE = block(ErModBlocks.STATUEOF_THE_SEVEN_CORE);
		STATUEOF_THE_SEVEN_2 = block(ErModBlocks.STATUEOF_THE_SEVEN_2);
		STATUEOF_THE_SEVEN_3 = block(ErModBlocks.STATUEOF_THE_SEVEN_3);
		TELEPORT_WAYPOINT_BASE = block(ErModBlocks.TELEPORT_WAYPOINT_BASE);
		TELEPORT_WAYPOINT = block(ErModBlocks.TELEPORT_WAYPOINT);
		PRIMOGEM = REGISTRY.register("primogem", PrimogemItem::new);
		A_BAG_OF_MORA = REGISTRY.register("a_bag_of_mora", ABagofMoraItem::new);
		BLOSSOM_OF_WEALTH_SPAWN_EGG = REGISTRY.register("blossom_of_wealth_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.BLOSSOM_OF_WEALTH, -256, -3368704, new Item.Properties()));
		BLOSSOM_OF_REVELATION_SPAWN_EGG = REGISTRY.register("blossom_of_revelation_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.BLOSSOM_OF_REVELATION, -6684673, -10040065, new Item.Properties()));
		BUTTERFLY_SPAWN_EGG = REGISTRY.register("butterfly_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.BUTTERFLY, -16729601, -15654060, new Item.Properties()));
		BUTTERFLY_WINGS = REGISTRY.register("butterfly_wings", ButterflyWingsItem::new);
		ARTIFACT_TRANSMUTER = block(ErModBlocks.ARTIFACT_TRANSMUTER);
	}
	// Start of user code block custom items
	public static final RegistryObject<Item> WANDERERS_ADVICE = REGISTRY.register("wanderers_advice", () -> new ExperienceBook(new Item.Properties(), 40));
	public static final RegistryObject<Item> ADVENTURES_EXPERIENCE = REGISTRY.register("adventurers_experience", () -> new ExperienceBook(new Item.Properties(), 200));
	public static final RegistryObject<Item> HEROS_WIT = REGISTRY.register("heros_wit", () -> new ExperienceBook(new Item.Properties().rarity(Rarity.UNCOMMON), 800));
	public static final RegistryObject<Item> LIZARD_TAIL = REGISTRY.register("lizard_tail", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> FROG = REGISTRY.register("frog", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> ENCHANTED_MYSTIC_ENHANCEMENT_ORE = REGISTRY.register("enchanted_mystic_enhancement_ore", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LUCKY_DOGS_CLOVER = REGISTRY.register("lucky_dogs_clover", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.LUCKY_DOG));
	public static final RegistryObject<Item> LUCKY_DOGS_EAGLE_FEATHER = REGISTRY.register("lucky_dogs_eagle_feather", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.LUCKY_DOG));
	public static final RegistryObject<Item> LUCKY_DOGS_HOURGLASS = REGISTRY.register("lucky_dogs_hourglass", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.LUCKY_DOG));
	public static final RegistryObject<Item> LUCKY_DOGS_GOBLET = REGISTRY.register("lucky_dogs_goblet", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.LUCKY_DOG));
	public static final RegistryObject<Item> LUCKY_DOGS_SILVER_CIRCLET = REGISTRY.register("lucky_dogs_silver_circlet", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.LUCKY_DOG));
	public static final RegistryObject<Item> SANCTIFYING_UNCTION = REGISTRY.register("sanctifying_unction", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SANCTIFYING_ESSENCE = REGISTRY.register("sanctifying_essence", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> ELECTRO_SLIME_SPAWN_EGG = REGISTRY.register("electro_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.ELECTRO_SLIME, 0x9933ff, 0x6600cc, new Item.Properties()));
	public static final RegistryObject<Item> PYRO_SLIME_SPAWN_EGG = REGISTRY.register("pyro_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.PYRO_SLIME, 0xff6600, 0xcc0000, new Item.Properties()));
	public static final RegistryObject<Item> GEO_SLIME_SPAWN_EGG = REGISTRY.register("geo_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.GEO_SLIME, 0xcc9900, 0x996600, new Item.Properties()));
	public static final RegistryObject<Item> CRYO_SLIME_SPAWN_EGG = REGISTRY.register("cryo_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.CRYO_SLIME, 0x00ffff, 0xccffff, new Item.Properties()));
	public static final RegistryObject<Item> HYDRO_SLIME_SPAWN_EGG = REGISTRY.register("hydro_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.HYDRO_SLIME, 0x3366ff, 0x0000cc, new Item.Properties()));
	public static final RegistryObject<Item> DENDRO_SLIME_SPAWN_EGG = REGISTRY.register("dendro_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.DENDRO_SLIME, 0x00ff00, 0x009900, new Item.Properties()));
	public static final RegistryObject<Item> ANEMO_SLIME_SPAWN_EGG = REGISTRY.register("anemo_slime_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.ANEMO_SLIME, 0x33ffcc, 0xccffcc, new Item.Properties()));
	public static final RegistryObject<Item> ADVENTURERS_FLOWER = REGISTRY.register("adventurers_flower", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.ADVENTURER));
	public static final RegistryObject<Item> ADVENTURERS_TAIL_FEATHER = REGISTRY.register("adventurers_tail_feather", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.ADVENTURER));
	public static final RegistryObject<Item> ADVENTURERS_POCKET_WATCH = REGISTRY.register("adventurers_pocket_watch", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.ADVENTURER));
	public static final RegistryObject<Item> ADVENTURERS_GOLDEN_GOBLET = REGISTRY.register("adventurers_golden_goblet", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.ADVENTURER));
	public static final RegistryObject<Item> ADVENTURERS_BANDANA = REGISTRY.register("adventurers_bandana", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.ADVENTURER));
	public static final RegistryObject<Item> SLIME_CONDENSATE = REGISTRY.register("slime_condensate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SLIME_SECRETIONS = REGISTRY.register("slime_secretions", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SLIME_CONCENTRATE = REGISTRY.register("slime_concentrate", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> TRAVELING_DOCTORS_SILVER_LOTUS = REGISTRY.register("traveling_doctors_silver_lotus", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.TRAVELING_DOCTOR));
	public static final RegistryObject<Item> TRAVELING_DOCTORS_OWL_FEATHER = REGISTRY.register("traveling_doctors_owl_feather", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.TRAVELING_DOCTOR));
	public static final RegistryObject<Item> TRAVELING_DOCTORS_POCKET_WATCH = REGISTRY.register("traveling_doctors_pocket_watch", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.TRAVELING_DOCTOR));
	public static final RegistryObject<Item> TRAVELING_DOCTORS_MEDICINE_POT = REGISTRY.register("traveling_doctors_medicine_pot", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.TRAVELING_DOCTOR));
	public static final RegistryObject<Item> TRAVELING_DOCTORS_HANDKERCHIEF = REGISTRY.register("traveling_doctors_handkerchief", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.TRAVELING_DOCTOR));
	public static final RegistryObject<Item> DUST_OF_AZOTH = REGISTRY.register("dust_of_azoth", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> BERSERKERS_ROSE = REGISTRY.register("berserkers_rose", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.BERSERKER));
	public static final RegistryObject<Item> BERSERKERS_INDIGO_FEATHER = REGISTRY.register("berserkers_indigo_feather", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.BERSERKER));
	public static final RegistryObject<Item> BERSERKERS_TIMEPIECE = REGISTRY.register("berserkers_timepiece", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.BERSERKER));
	public static final RegistryObject<Item> BERSERKERS_BONE_GOBLET = REGISTRY.register("berserkers_bone_goblet", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.BERSERKER));
	public static final RegistryObject<Item> BERSERKERS_BATTLE_MASK = REGISTRY.register("berserkers_battle_mask", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.BERSERKER));
	//Condensed elements
	public static final RegistryObject<Item> CONDENSED_ANEMO = REGISTRY.register("condensed_anemo", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_CRYO = REGISTRY.register("condensed_cryo", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_HYDRO = REGISTRY.register("condensed_hydro", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_DENDRO = REGISTRY.register("condensed_dendro", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_GEO = REGISTRY.register("condensed_geo", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_ELECTRO = REGISTRY.register("condensed_electro", ErModItems::SimpeItem);
	public static final RegistryObject<Item> CONDENSED_PYRO = REGISTRY.register("condensed_pyro", ErModItems::SimpeItem);
	//Tools
	public static final RegistryObject<Item> PYRO_PICKAXE = REGISTRY.register("pyro_pickaxe", () -> new PickaxeItem(ElementalTiers.PYRO, 1, -2.8f, new Item.Properties().fireResistant()));
	//public static final RegistryObject<Item> GEO_PICKAXE = REGISTRY.register("geo_pickaxe", () -> new PickaxeItem(ElementalTiers.GEO, 1, -2.8f, new Item.Properties().fireResistant()));
	//Swords
	//-element swords
	public static final RegistryObject<Item> CRYO_SWORD = REGISTRY.register("cryo_sword",
			() -> new AbilitySword(ElementalTiers.CRYO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.CRYO_INFUSION)));
	public static final RegistryObject<Item> PYRO_SWORD = REGISTRY.register("pyro_sword",
			() -> new AbilitySword(ElementalTiers.PYRO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.PYRO_INFUSION)));
	public static final RegistryObject<Item> ELECTRO_SWORD = REGISTRY.register("electro_sword",
			() -> new AbilitySword(ElementalTiers.ELECTRO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.ELECTRO_INFUSION)));
	public static final RegistryObject<Item> DENDRO_SWORD = REGISTRY.register("dendro_sword",
			() -> new AbilitySword(ElementalTiers.DENDRO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.DENDRO_INFUSION)));
	public static final RegistryObject<Item> GEO_SWORD = REGISTRY.register("geo_sword", () -> new AbilitySword(ElementalTiers.GEO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.GEO_INFUSION)));
	public static final RegistryObject<Item> ANEMO_SWORD = REGISTRY.register("anemo_sword",
			() -> new AbilitySword(ElementalTiers.ANEMO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.ANEMO_INFUSION)));
	public static final RegistryObject<Item> HYDRO_SWORD = REGISTRY.register("hydro_sword",
			() -> new AbilitySword(ElementalTiers.HYDRO, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.HYDRO_INFUSION)));
	public static final RegistryObject<Item> WOODEN_CLUB = REGISTRY.register("wooden_club", () -> new AbilitySword(Tiers.WOOD, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.PYRO_CONTAINER)));
	public static final RegistryObject<Item> KNIFE = REGISTRY.register("knife", KnifeItem::new);
	public static final RegistryObject<Item> GREAT_AXE = REGISTRY.register("great_axe", () -> new AbilityAxe(ErTiers.STAR_3, 6.0F, -3.4F, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.PYRO_CONTAINER)));
	public static final RegistryObject<Item> BLAZING_AXE_MITACHURL_SPAWN_EGG = REGISTRY.register("blazing_axe_mitachurl_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.BLAZING_AXE_MITACHURL, -1, -1, new Item.Properties()));
	//-normal swords
	public static final RegistryObject<Item> DULL_BLADE = REGISTRY.register("dull_blade", () -> new SwordItem(ErTiers.STAR_1, 1, -2.4f, new Item.Properties()));
	public static final RegistryObject<Item> SILVER_SWORD = REGISTRY.register("silver_sword", () -> new SwordItem(ErTiers.STAR_2, 2, -2.4f, new Item.Properties()));
	public static final RegistryObject<Item> WASTER_GREATSWORD = REGISTRY.register("waster_greatsword", () -> new Claymore(ErTiers.STAR_1, new Item.Properties()));
	public static final RegistryObject<Item> COOL_STEEL = REGISTRY.register("cool_steel",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.COOL_STEEL, ErModItems.COOL_STEEL, Attributes.ATTACK_DAMAGE, 0.0765, true)));
	public static final RegistryObject<Item> DARK_IRON_SWORD = REGISTRY.register("dark_iron_sword",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.DARK_IRON, ErModItems.DARK_IRON_SWORD, ErModAttributes.ELEMENTAL_MASTERY.get(), 30.6, false)));
	public static final RegistryObject<Item> TRAVELERS_HANDY_SWORD = REGISTRY.register("travelers_handy_sword",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.JOURNEY, ErModItems.TRAVELERS_HANDY_SWORD, Attributes.ARMOR, 0.0636, true)));
	public static final RegistryObject<Item> SKYRIDER_SWORD = REGISTRY.register("skyrider_sword",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.DETERMINATION, ErModItems.SKYRIDER_SWORD, ErModAttributes.ENERGY_RECHARGE.get(), 0.113, true)));
	public static final RegistryObject<Item> FILLET_BLADE = REGISTRY.register("fillet_blade",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.GASH, ErModItems.FILLET_BLADE, Attributes.ATTACK_DAMAGE, 0.0765, true)));
	public static final RegistryObject<Item> HARBINGER_OF_DAWN = REGISTRY.register("harbinger_of_dawn",
			() -> new AbilitySword(ErTiers.STAR_3, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.VIGOROUS, ErModItems.HARBINGER_OF_DAWN, ErModAttributes.CRIT_DAMAGE.get(), 0.102, false)));
	public static final RegistryObject<Item> IRON_STING = REGISTRY.register("iron_sting",
			() -> new AbilitySword(ErTiers.STAR_4, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.INFUSION_STINGER, ErModItems.IRON_STING, ErModAttributes.ELEMENTAL_MASTERY.get(), 36, false)));
	public static final RegistryObject<Item> PROTOTYPE_RANCOUR = REGISTRY.register("prototype_rancour",
			() -> new AbilitySword(ErTiers.STAR_4, 3, -2.4f, new Item.Properties(), () -> new WeaponAbilityData.CapabilityProvider(WeaponAbilityRegister.SMASHED_STONE, ErModItems.PROTOTYPE_RANCOUR, ErModAttributes.PHYSICAL_DMG_BONUS.get(), 0.075, true)));


	//Visions
	public static final RegistryObject<Item> UNOWNED_VISION = REGISTRY.register("unowned_vision", EmptyVision::new);
	public static final RegistryObject<Item> PYRO_VISION = REGISTRY.register("pyro_vision", () -> new Vision(Element.Category.PYRO));
	public static final RegistryObject<Item> CRYO_VISION = REGISTRY.register("cryo_vision", () -> new Vision(Element.Category.CRYO));
	public static final RegistryObject<Item> ANEMO_VISION = REGISTRY.register("anemo_vision", () -> new Vision(Element.Category.ANEMO));
	public static final RegistryObject<Item> GEO_VISION = REGISTRY.register("geo_vision", () -> new Vision(Element.Category.GEO));
	public static final RegistryObject<Item> HYDRO_VISION = REGISTRY.register("hydro_vision", () -> new Vision(Element.Category.HYDRO));
	public static final RegistryObject<Item> DENDRO_VISION = REGISTRY.register("dendro_vision", () -> new Vision(Element.Category.DENDRO));
	public static final RegistryObject<Item> ELECTRO_VISION = REGISTRY.register("electro_vision", () -> new Vision(Element.Category.ELECTRO));
	public static final RegistryObject<Item> UNOWNED_DELUSION = REGISTRY.register("unowned_delusion", () -> new EmptyVision(new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> PYRO_DELUSION = REGISTRY.register("pyro_delusion", () -> new Vision(Element.Category.PYRO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> CRYO_DELUSION = REGISTRY.register("cryo_delusion", () -> new Vision(Element.Category.CRYO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> ANEMO_DELUSION = REGISTRY.register("anemo_delusion", () -> new Vision(Element.Category.ANEMO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> GEO_DELUSION = REGISTRY.register("geo_delusion", () -> new Vision(Element.Category.GEO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> HYDRO_DELUSION = REGISTRY.register("hydro_delusion", () -> new Vision(Element.Category.HYDRO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> DENDRO_DELUSION = REGISTRY.register("dendro_delusion", () -> new Vision(Element.Category.DENDRO, new DelusionData.CapabilityProvider()));
	public static final RegistryObject<Item> ELECTRO_DELUSION = REGISTRY.register("electro_delusion", () -> new Vision(Element.Category.ELECTRO, new DelusionData.CapabilityProvider()));
	//tools
	public static final RegistryObject<Item> LYELINE_SHOVEL = REGISTRY.register("leyline_shovel", LeylineShovel::new);
	public static final RegistryObject<Item> PYRO_HOE = REGISTRY.register("pyro_hoe", () -> new ElementalHoe(Element.Category.PYRO));
	public static final RegistryObject<Item> ELECTRO_HOE = REGISTRY.register("electro_hoe", () -> new ElementalHoe(Element.Category.ELECTRO));
	public static final RegistryObject<Item> CRYO_HOE = REGISTRY.register("cryo_hoe", () -> new ElementalHoe(Element.Category.CRYO));
	public static final RegistryObject<Item> GEO_HOE = REGISTRY.register("geo_hoe", () -> new ElementalHoe(Element.Category.GEO));
	public static final RegistryObject<Item> ANEMO_HOE = REGISTRY.register("anemo_hoe", () -> new ElementalHoe(Element.Category.ANEMO));
	public static final RegistryObject<Item> DENDRO_HOE = REGISTRY.register("dendro_hoe", () -> new ElementalHoe(Element.Category.DENDRO));
	public static final RegistryObject<Item> HYDRO_HOE = REGISTRY.register("hydro_hoe", () -> new ElementalHoe(Element.Category.HYDRO));
	//blueprints
    public static final RegistryObject<Item> IRON_STING_BLUEPRINT = REGISTRY.register("iron_sting_blueprint",
			() -> new ForgeBlueprintItem(new ForgeBlueprintData(ErModItems.NORTHLANDER_SWORD_BILLET, ErModItems.CRYSTAL_CHUNK, ErModItems.WHITE_IRON_CHUNK, ErModItems.IRON_STING)));
	public static final RegistryObject<Item> PROTOTYPE_RANCOUR_BLUEPRINT = REGISTRY.register("prototype_rancour_blueprint",
			() -> new ForgeBlueprintItem(new ForgeBlueprintData(ErModItems.NORTHLANDER_SWORD_BILLET, ErModItems.CRYSTAL_CHUNK, ErModItems.WHITE_IRON_CHUNK, ErModItems.PROTOTYPE_RANCOUR)));


	public static final RegistryObject<Item> FIRM_ARROWHEAD = REGISTRY.register("firm_arrowhead", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SHARP_ARROWHEAD = REGISTRY.register("sharp_arrowhead", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> WEATHERED_ARROWHEAD = REGISTRY.register("weathered_arrowhead", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> TREASURE_HOARDER_INSIGNIA = REGISTRY.register("treasure_hoarder_insignia", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SILVER_RAVEN_INSIGNIA = REGISTRY.register("silver_raven_insignia", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> GOLDEN_RAVEN_INSIGNIA = REGISTRY.register("golden_raven_insignia", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> PYRO_WHOPPERFLOWER_FRUIT = REGISTRY.register("pyro_whopperflower_fruit", () -> new WhopperflowerFruit(ShieldRegistry.PYRO_WHOPPERFLOWER));
	public static final RegistryObject<Item> WHOPPERFLOWER_NECTAR = REGISTRY.register("whopperflower_nectar", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> SHIMMERING_NECTAR = REGISTRY.register("shimmering_nectar", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> ENERGY_NECTAR = REGISTRY.register("energy_nectar", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> PYRO_FLOWER_SPAWN_EGG = REGISTRY.register("pyro_flower_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.PYRO_WHOPPERFLOWER, 0xff0000, 0xff9900, new Item.Properties()));
	public static final RegistryObject<Item> BURNING_DIRT = block(ErModBlocks.BURNING_DIRT);
	public static final RegistryObject<Item> SWEET_FLOWER = block(ErModBlocks.SWEET_FLOWER);
	public static final RegistryObject<Item> WHOPPERFLOWER_SEED = REGISTRY.register("whopperflower_seed", WhopperflowerSeedItem::new);
	public static final RegistryObject<Item> CRYO_WHOPPERFLOWER_FRUIT = REGISTRY.register("cryo_whopperflower_fruit", () -> new WhopperflowerFruit(ShieldRegistry.CRYO_WHOPPERFLOWER));
	public static final ElementalArmorItem.Group ANEMO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.ANEMO, Element.Category.ANEMO);
	public static final ElementalArmorItem.Group HYDRO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.HYDRO, Element.Category.HYDRO);
	public static final ElementalArmorItem.Group CRYO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.CRYO, Element.Category.CRYO);
	public static final ElementalArmorItem.Group ELECTRO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.ELECTRO, Element.Category.ELECTRO);
	public static final ElementalArmorItem.Group PYRO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.PYRO, Element.Category.PYRO);
	public static final ElementalArmorItem.Group DENDRO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.DENDRO, Element.Category.DENDRO);
	public static final ElementalArmorItem.Group GEO_ARMOR = ElementalArmorItem.Group.createBasic(REGISTRY, ErArmorMaterials.GEO, Element.Category.GEO);
	public static final RegistryObject<Item> CRYO_FLOWER_SPAWN_EGG = REGISTRY.register("cryo_flower_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.CRYO_WHOPPERFLOWER, 0x00ccff, 0xccffff, new Item.Properties()));
	public static final RegistryObject<Item> MORA_BAG = REGISTRY.register("mora_bag", MoraBagItem::new);
	public static final RegistryObject<Item> SCHOLARS_BOOKMARK = REGISTRY.register("scholars_bookmark", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.SCHOLAR));
	public static final RegistryObject<Item> SCHOLARS_QUILL_PEN = REGISTRY.register("scholars_quill_pen", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.SCHOLAR));
	public static final RegistryObject<Item> SCHOLARS_CLOCK = REGISTRY.register("scholars_clock", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.SCHOLAR));
	public static final RegistryObject<Item> SCHOLARS_INK_CUP = REGISTRY.register("scholars_ink_cup", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.SCHOLAR));
	public static final RegistryObject<Item> SCHOLARS_LENS = REGISTRY.register("scholars_lens", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.SCHOLAR));
	public static final RegistryObject<Item> GAMBLERS_BROOCH = REGISTRY.register("gamblers_brooch", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.GAMBLER));
	public static final RegistryObject<Item> GAMBLERS_FEATHER_ACCESSORY = REGISTRY.register("gamblers_feather_accessory", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.GAMBLER));
	public static final RegistryObject<Item> GAMBLERS_POCKET_WATCH = REGISTRY.register("gamblers_pocket_watch", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.GAMBLER));
	public static final RegistryObject<Item> GAMBLERS_DICE_CUP = REGISTRY.register("gamblers_dice_cup", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.GAMBLER));
	public static final RegistryObject<Item> GAMBLERS_EARRINGS = REGISTRY.register("gamblers_earrings", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.GAMBLER));
	public static final RegistryObject<Item> FRAGILE_RESIN = REGISTRY.register("fragile_resin", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> ORIGINAL_RESIN = REGISTRY.register("original_resin", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> INSTRUCTORS_BROOCH = REGISTRY.register("instructors_brooch", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.INSTRUCTOR));
	public static final RegistryObject<Item> INSTRUCTORS_FEATHER_ACCESSORY = REGISTRY.register("instructors_feather_accessory", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.INSTRUCTOR));
	public static final RegistryObject<Item> INSTRUCTORS_POCKET_WATCH = REGISTRY.register("instructors_pocket_watch", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.INSTRUCTOR));
	public static final RegistryObject<Item> INSTRUCTORS_TEA_CUP = REGISTRY.register("instructors_tea_cup", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.INSTRUCTOR));
	public static final RegistryObject<Item> INSTRUCTORS_CAP = REGISTRY.register("instructors_cap", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.INSTRUCTOR));
	public static final RegistryObject<Item> LINK_MECHANISM = REGISTRY.register("link_mechanism", LinkMechanismItem::new);
	public static final RegistryObject<Item> PRIME_ICE_RESOURCE = REGISTRY.register("prime_ice_resource", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> STORAGE_DEVICE = REGISTRY.register("storage_device", StorageDeviceItem::new);
	public static final RegistryObject<Item> AMBIENT_BOLLARD = REGISTRY.register("ambient_bollard", () -> new BlockItem(ErModBlocks.AMBIENT_BOLLARD.get(), new Item.Properties()));
	public static final RegistryObject<Item> MEDAL_OF_THE_BRAVE = REGISTRY.register("medal_of_the_brave", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.BRAVE_HEART));
	public static final RegistryObject<Item> PROSPECT_OF_THE_BRAVE = REGISTRY.register("prospect_of_the_brave", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.BRAVE_HEART));
	public static final RegistryObject<Item> FORTITUDE_OF_THE_BRAVE = REGISTRY.register("fortitude_of_the_brave", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.BRAVE_HEART));
	public static final RegistryObject<Item> OUTSET_OF_THE_BRAVE = REGISTRY.register("outset_of_the_brave", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.BRAVE_HEART));
	public static final RegistryObject<Item> CROWN_OF_THE_BRAVE = REGISTRY.register("crown_of_the_brave", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.BRAVE_HEART));
	public static final RegistryObject<Item> TINY_MIRACLES_FLOWER = REGISTRY.register("tiny_miracles_flower", () -> new Artifact(ArtifactSlot.FLOWER_OF_LIFE, ArtifactEffectRegistry.TINY_MIRACLE));
	public static final RegistryObject<Item> TINY_MIRACLES_FEATHER = REGISTRY.register("tiny_miracles_feather", () -> new Artifact(ArtifactSlot.PLUME_OF_DEATH, ArtifactEffectRegistry.TINY_MIRACLE));
	public static final RegistryObject<Item> TINY_MIRACLES_HOURGLASS = REGISTRY.register("tiny_miracles_hourglass", () -> new Artifact(ArtifactSlot.SAND_OF_EON, ArtifactEffectRegistry.TINY_MIRACLE));
	public static final RegistryObject<Item> TINY_MIRACLES_GOBLET = REGISTRY.register("tiny_miracles_goblet", () -> new Artifact(ArtifactSlot.GOBLET_OF_EONOTHEM, ArtifactEffectRegistry.TINY_MIRACLE));
	public static final RegistryObject<Item> TINY_MIRACLES_EARRINGS = REGISTRY.register("tiny_miracles_earrings", () -> new Artifact(ArtifactSlot.CIRCLET_OF_LOGOS, ArtifactEffectRegistry.TINY_MIRACLE));
	public static final RegistryObject<Item> LIGHTNING_PRISM = REGISTRY.register("lightning_prism", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LIGHTNING_PRISM_UPGRADE = REGISTRY.register("lightning_prism_upgrade", () -> new Item(new Item.Properties()));
	public static final ElementGemstones BRILLIANT_DIAMOND = new ElementGemstones(REGISTRY, "brilliant_diamond");
	public static final ElementGemstones AGNIDUS_AGATE = new ElementGemstones(REGISTRY, "agnidus_agate");
	public static final ElementGemstones VARUNADA_LAZURITE = new ElementGemstones(REGISTRY, "varunada_lazurite");
	public static final ElementGemstones VAJRADA_AMETHYST = new ElementGemstones(REGISTRY, "vajrada_amethyst");
	public static final ElementGemstones VAYUDA_TURQUOISE = new ElementGemstones(REGISTRY, "vayuda_turquoise");
	public static final ElementGemstones SHIVADA_JADE = new ElementGemstones(REGISTRY, "shivada_jade");
	public static final ElementGemstones PRITHIVA_TOPAZ = new ElementGemstones(REGISTRY, "prithiva_topaz");
	public static final ElementGemstones NAGADUS_EMERALD = new ElementGemstones(REGISTRY, "nagadus_emerald");
	public static final RegistryObject<Item> ELECTRO_HYPOSTASIS_CUBE_SPAWN_EGG = REGISTRY.register("electro_hypostasis_cube_egg", () -> new ForgeSpawnEggItem(ErModEntities.ELECTRO_HYPOSTASIS_CUBE, 0xff88ff, 0xffddff, new Item.Properties()));
	public static final RegistryObject<Item> BOSS_SPAWNER = block(ErModBlocks.BOSS_SPAWNER);
	public static final RegistryObject<Item> FORTUNA_ENHANCER = block(ErModBlocks.FORTUNA_ENHANCER);
	public static final RegistryObject<Item> SEAL_OF_LIFE = REGISTRY.register("seal_of_life", () -> new Item(new Item.Properties()));
	public static final RegistryObject<Item> LANTERN_OF_LIFE = REGISTRY.register("lantern_of_life", () -> new Item(new Item.Properties().stacksTo(1).durability(32)));
	public static final RegistryObject<Item> NRE = REGISTRY.register("nre_menu_30", NREItem::new);
	public static final RegistryObject<Item> MYSTIC_ENHANCEMENT_ORE = REGISTRY.register("mystic_enhancement_ore", ErModItems::SimpeItem);
	public static final RegistryObject<Item> FINE_ENHANCEMENT_ORE = REGISTRY.register("fine_enhancement_ore", ErModItems::SimpeItem);
	public static final RegistryObject<Item> ENHANCEMENT_ORE = REGISTRY.register("enhancement_ore", ErModItems::SimpeItem);
	public static final RegistryObject<Item> EMPTY_FORTUNA = REGISTRY.register("empty_fortuna", EmptyFortuna::new);
	public static final RegistryObject<Item> MEMORY_OF_ROVING_GALES = REGISTRY.register("memory_of_roving_gales", MemoryOfRovingGalesItem::new);
	public static final RegistryObject<Item> DAMAGED_MASK = REGISTRY.register("damaged_mask", ErModItems::SimpeItem);
	public static final RegistryObject<Item> STAINED_MASK = REGISTRY.register("stained_mask", ErModItems::SimpeItem);
	public static final RegistryObject<Item> OMINOUS_MASK = REGISTRY.register("ominous_mask", ErModItems::SimpeItem);
	public static final RegistryObject<Item> MIST_GRASS_POLLEN = REGISTRY.register("mist_grass_pollen", ErModItems::SimpeItem);
	public static final RegistryObject<Item> MIST_GRASS = REGISTRY.register("mist_grass", ErModItems::SimpeItem);
	public static final RegistryObject<Item> MIST_GRASS_WICK = REGISTRY.register("mist_grass_wick", ErModItems::SimpeItem);
	public static final RegistryObject<Item> RAIN_PRAYER = REGISTRY.register("rain_prayer", (RainPrayer::new));
	public static final RegistryObject<Item> DIVING_SCROLL = REGISTRY.register("divining_scroll", ErModItems::SimpeItem);
	public static final RegistryObject<Item> SEALED_SCROLL = REGISTRY.register("sealed_scroll", ErModItems::SimpeItem);
	public static final RegistryObject<Item> FORBIDDEN_CURSE_SCROLL = REGISTRY.register("forbidden_curse_scroll", ErModItems::SimpeItem);
	public static final RegistryObject<Item> HYDRO_SAMACHURL_SPAWN_EGG = REGISTRY.register("hydro_samachurl_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.HYDRO_SAMACHURL, 0xffffff, 0xffffff, new Item.Properties()));
	public static final RegistryObject<Item> TREASURE_HOARDERS_SPAWN_SPAWN_EGG = REGISTRY.register("treasure_hoarders_scout_spawn_egg", () -> new ForgeSpawnEggItem(ErModEntities.TREASURE_HOARDERS_SCOUT, 0xffffff, 0xffffff, new Item.Properties()));
	public static final RegistryObject<Item> HEAVY_HORN = REGISTRY.register("heavy_horn", ErModItems::SimpeItem);
	public static final RegistryObject<Item> BLACK_BRONZE_HORN = REGISTRY.register("black_bronze_horn", ErModItems::SimpeItem);
	public static final RegistryObject<Item> BLACK_CRYSTAL_HORN = REGISTRY.register("black_crystal_horn", ErModItems::SimpeItem);
	public static final RegistryObject<Item> NORTHLANDER_SWORD_BILLET = REGISTRY.register("northlander_sword_billet", ErModItems::SimpeItem);

	@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
	public static class BowItemsClientSideHandler {
		@SubscribeEvent
		@OnlyIn(Dist.CLIENT)
		public static void clientLoad(FMLClientSetupEvent event) {
			registerBowItem(HUNTERS_BOW.get());
			registerBowItem(POLAR_STAR.get());
			registerWeapon(DULL_BLADE.get());
			registerWeapon(SILVER_SWORD.get());
			registerWeapon(WASTER_GREATSWORD.get());
			registerWeapon(COOL_STEEL.get());
			registerWeapon(DARK_IRON_SWORD.get());
			registerWeapon(TRAVELERS_HANDY_SWORD.get());
			registerWeapon(SKYRIDER_SWORD.get());
			registerWeapon(FILLET_BLADE.get());
			registerWeapon(HARBINGER_OF_DAWN.get());
			registerWeapon(IRON_STING.get());
			registerWeapon(PROTOTYPE_RANCOUR.get());

			registerVision(UNOWNED_VISION.get());
			registerVision(PYRO_VISION.get());
			registerVision(CRYO_VISION.get());
			registerVision(ANEMO_VISION.get());
			registerVision(GEO_VISION.get());
			registerVision(HYDRO_VISION.get());
			registerVision(DENDRO_VISION.get());
			registerVision(ELECTRO_VISION.get());
			registerVision(UNOWNED_DELUSION.get());
			registerVision(PYRO_DELUSION.get());
			registerVision(CRYO_DELUSION.get());
			registerVision(ANEMO_DELUSION.get());
			registerVision(GEO_DELUSION.get());
			registerVision(HYDRO_DELUSION.get());
			registerVision(DENDRO_DELUSION.get());
			registerVision(ELECTRO_DELUSION.get());
			ItemProperties.register(GREAT_AXE.get(), new ResourceLocation("er:aura"), ItemAuraContainer::checkItem);
			ItemProperties.register(WOODEN_CLUB.get(), new ResourceLocation("er:aura"), ItemAuraContainer::checkItem);
		}

		private static void registerVision(Item vision) {
			ItemProperties.register(vision, new ResourceLocation(ErMod.MODID, "vision_frame"), (itemStackToRender, clientWorld, entity, itemEntityId) -> itemStackToRender.getOrCreateTag().getInt("frame"));
		}

		private static void registerBowItem(Item bowItem) {
			ItemProperties.register(bowItem, new ResourceLocation("er:ascension"), (itemStackToRender, clientWorld, entity, itemEntityId) -> getAscension(itemStackToRender));
			ItemProperties.register(bowItem, new ResourceLocation("er:pull"), (itemStackToRender, clientWorld, entity, itemEntityId) -> {
				if (entity == null) {
					return 0.0F;
				} else {
					return entity.getUseItem() != itemStackToRender ? 0.0F : (float) (itemStackToRender.getUseDuration() - entity.getUseItemRemainingTicks()) / 20.0F;
				}
			});
			ItemProperties.register(bowItem, new ResourceLocation("er:pulling"), (itemStackToRender, clientWorld, entity, itemEntityId) -> entity != null && entity.isUsingItem() && entity.getUseItem() == itemStackToRender ? 1.0F : 0.0F);
		}

		private static void registerWeapon(Item item) {
			ItemProperties.register(item, new ResourceLocation("er:ascension"), (itemStackToRender, clientWorld, entity, itemEntityId) -> getAscension(itemStackToRender));
		}

		private static int getAscension(ItemStack itemStack) {
			WeaponLevelData data = DataComponentsRegister.WEAPON_LEVEL.getData(itemStack);
			if (data == null)
				return 0;
			return data.ascension();
		}
	}

	private static Item SimpeItem() {
		return new Item(new Item.Properties());
	}

	// End of user code block custom items
	private static RegistryObject<Item> block(RegistryObject<Block> block) {
		return block(block, new Item.Properties());
	}

	private static RegistryObject<Item> block(RegistryObject<Block> block, Item.Properties properties) {
		return REGISTRY.register(block.getId().getPath(), () -> new BlockItem(block.get(), properties));
	}

	@SubscribeEvent
	@OnlyIn(Dist.CLIENT)
	public static void clientLoad(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			ItemProperties.register(RARITY_GEMSTONE.get(), new ResourceLocation("er:rarity_gemstone_item_count"), (itemStackToRender, clientWorld, entity, itemEntityId) -> (float) RarityGemstone_CountProcedure.execute(itemStackToRender));
		});
	}
}