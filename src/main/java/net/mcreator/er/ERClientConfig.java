package net.mcreator.er;

import net.minecraftforge.common.ForgeConfigSpec;

public class ERClientConfig {
	public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
	public static final ForgeConfigSpec SPEC;
	public static final ForgeConfigSpec.EnumValue<HealthBarEnum> PLAYER_HEALTH;

    public static final ForgeConfigSpec.ConfigValue<String> LEVEL_DISPLAY;
    public static final ForgeConfigSpec.BooleanValue DAMAGE_DISPLAY;
    public static final ForgeConfigSpec.BooleanValue REACTION_DISPLAY;
    public static final ForgeConfigSpec.DoubleValue DAMAGE_SCALE;
    public static final ForgeConfigSpec.DoubleValue CRITICAL_SCALE;
    public static final ForgeConfigSpec.DoubleValue REACTION_SCALE;
    public static final ForgeConfigSpec.IntValue DAMAGE_SHADE;
	static {
        BUILDER.push("level");
        LEVEL_DISPLAY = BUILDER.comment("Enable level display").define("display_level" , "level.<lv>");
        BUILDER.pop();
		BUILDER.push("health_bar");
		PLAYER_HEALTH = BUILDER.comment("This will change health bar's display").defineEnum("player_health_bar" , HealthBarEnum.BAR, HealthBarEnum.values());
        BUILDER.pop();
		BUILDER.push("damage");
		DAMAGE_DISPLAY = BUILDER.comment("Enable damage display").define("display_damage" , true);
        REACTION_DISPLAY = BUILDER.comment("Enable reaction display").define("display_reaction" , true);
        DAMAGE_SCALE = BUILDER.comment("Control the damage display's size").defineInRange("size" , 1, 0.1, 10);
        CRITICAL_SCALE = BUILDER.comment("Control the critical damage display's size").defineInRange("critical_size" , 1, 0.1,  10);
        REACTION_SCALE = BUILDER.comment("Control the reaction display's size").defineInRange("reaction_size" , 1, 0.1,  10);
        DAMAGE_SHADE = BUILDER.comment("Control the damage display's shade count").defineInRange("shade_layer" , 8, 1, 1024);
        BUILDER.pop();
		SPEC = BUILDER.build();
	}
	public enum HealthBarEnum{
        VANILLA,
        BAR;
	}
}