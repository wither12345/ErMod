package net.wither.er.init;

import net.mcreator.er.ErMod;
import net.minecraft.core.Holder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.wither.er.item.data.ability.*;

public class WeaponAbilityRegister {
    public static final DeferredRegister<Object> WEAPON_ABILITIES = DeferredRegister.create(AdditionalRegistries.WEAPON_ABILITY_REGISTRY, ErMod.MODID);

    public static final Holder<Object> ANEMO_INFUSION = WEAPON_ABILITIES.register("anemo_infusion", () -> (InfusionAbility)(FunctionalAbilities::anemoInfusion));
    public static final Holder<Object> PYRO_INFUSION = WEAPON_ABILITIES.register("pyro_infusion", () -> (InfusionAbility)(FunctionalAbilities::pyroInfusion));
    public static final Holder<Object> HYDRO_INFUSION = WEAPON_ABILITIES.register("hydro_infusion", () -> (InfusionAbility)(FunctionalAbilities::hydroInfusion));
    public static final Holder<Object> DENDRO_INFUSION = WEAPON_ABILITIES.register("dendro_infusion", () -> (InfusionAbility)(FunctionalAbilities::dendroInfusion));
    public static final Holder<Object> CRYO_INFUSION = WEAPON_ABILITIES.register("cryo_infusion", () -> (InfusionAbility)(FunctionalAbilities::cryoInfusion));
    public static final Holder<Object> ELECTRO_INFUSION = WEAPON_ABILITIES.register("electro_infusion", () -> (InfusionAbility)(FunctionalAbilities::electroInfusion));
    public static final Holder<Object> GEO_INFUSION = WEAPON_ABILITIES.register("geo_infusion", () -> (InfusionAbility)(FunctionalAbilities::geoInfusion));
    public static final Holder<Object> PYRO_CONTAINER = WEAPON_ABILITIES.register("pyro_container", () -> (InfusionAbility)(FunctionalAbilities::pyroContainerWeapon));

    public static final Holder<Object> COOL_STEEL = WEAPON_ABILITIES.register("bane_of_water_and_ice", () -> (DamageAbility) (FunctionalAbilities::coolSteel));
    public static final Holder<Object> DARK_IRON = WEAPON_ABILITIES.register("overloaded", () -> (ReactionAbility) (FunctionalAbilities::darkIronSword));
    public static final Holder<Object> JOURNEY = WEAPON_ABILITIES.register("journey", () -> (EnergyOrbPickupAbility) (FunctionalAbilities::travelersHandySword));
    public static final Holder<Object> DETERMINATION = WEAPON_ABILITIES.register("determination", () -> (OnBurstAbility) (FunctionalAbilities::skyriderSword));
    public static final Holder<Object> GASH = WEAPON_ABILITIES.register("gash", () -> (DamageAbility) (FunctionalAbilities::filletBlade));
    public static final Holder<Object> VIGOROUS = WEAPON_ABILITIES.register("vigorous", () -> (TickAbility) (FunctionalAbilities::harbingerOfDawn));
    public static final Holder<Object> INFUSION_STINGER = WEAPON_ABILITIES.register("infusion_stinger", () -> (DamageAbility) (FunctionalAbilities::ironSting));
    public static final Holder<Object> SMASHED_STONE = WEAPON_ABILITIES.register("smashed_stone", () -> (DamageAbility) (FunctionalAbilities::prototypeRancour));

}
