package net.wither.er.entity.mitachul;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import net.mcreator.er.ErMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Unit;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BehaviorControl;
import net.minecraft.world.entity.ai.behavior.LookAtTargetSink;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.sensing.SensorType;
import net.minecraft.world.entity.schedule.Activity;

import java.util.List;
import java.util.Optional;

/**
 * 丘丘王（PyroAxeMitachurl）的 Brain 装配逻辑，参考 {@code HydroSamachurlAi} 的声明式写法。
 *
 * <p>负责注册记忆模块与感知器，把 CORE / IDLE / FIGHT 三个活动装配进 Brain：
 * <ul>
 *   <li>FIGHT：技能行为（二连劈、旋转、抓史莱姆、附魔投掷，最高优先级）为 15；追击/站位行为为 10；</li>
 *   <li>技能行为之间通过 {@code mob.getAction()} 互斥，保证同一时刻只会由一个技能霸占身体。</li>
 * </ul>
 */
public class PyroAxeMitachurlAi {
    public static final TagKey<EntityType<?>> HILICHURL_TAG = TagKey.create(
            Registries.ENTITY_TYPE, new ResourceLocation(ErMod.MODID, "hilichurl")
    );

    /** 感知器扫描半径（格）。 */
    static final double SENSOR_RANGE = 24.0D;

    /** 二连劈触发距（格）。 */
    public static final double SLASH_RANGE_SQRT = 9;
    /** 旋转攻击触发距（格）。 */
    public static final double SPIN_RANGE = 4.5D;
    /** 获取史莱姆触发距（格）。 */
    public static final double GRAB_SLIME_RANGE = 12.0D;


    public static final MemoryModuleType<Unit> SPIN_COOLDOWN = new MemoryModuleType<>(Optional.empty());
    public static final MemoryModuleType<Unit> SLASH_COOLDOWN = new MemoryModuleType<>(Optional.empty());
    public static final MemoryModuleType<Unit> SLIME_COOLDOWN = new MemoryModuleType<>(Optional.empty());
    /** 附近的友军（命中 HILICHURL_TAG 的存活实体）。 */
    public static final MemoryModuleType<List<LivingEntity>> NEARBY_ALLIES = new MemoryModuleType<>(Optional.empty());

    /** 自定义感知器。 */
    public static final SensorType<PyroAxeMitachurlSensor> PYRO_AXE_MITACHURL_SENSOR = new SensorType<>(PyroAxeMitachurlSensor::new);

    /** 向 Brain 注册的记忆模块集合。 */
    public static final ImmutableList<MemoryModuleType<?>> MEMORY_TYPES = ImmutableList.of(
            MemoryModuleType.LOOK_TARGET,
            MemoryModuleType.WALK_TARGET,
            MemoryModuleType.ATTACK_TARGET,
            MemoryModuleType.PATH,
            MemoryModuleType.CANT_REACH_WALK_TARGET_SINCE,
            NEARBY_ALLIES, SPIN_COOLDOWN, SLIME_COOLDOWN, SLASH_COOLDOWN
    );

    /** 向 Brain 注册的感知器集合。 */
    public static final ImmutableList<SensorType<? extends Sensor<? super BlazingAxeMitachurl>>> SENSOR_TYPES = ImmutableList.of(
            PYRO_AXE_MITACHURL_SENSOR
    );

    protected static Brain<BlazingAxeMitachurl> makeBrain(BlazingAxeMitachurl mob, Brain<BlazingAxeMitachurl> brain) {
        initCoreActivity(brain);
        initIdleActivity(brain);
        initFightActivity(brain);
        brain.setCoreActivities(ImmutableSet.of(Activity.CORE));
        brain.setDefaultActivity(Activity.IDLE);
        brain.useDefaultActivity();
        return brain;
    }

    /** 核心活动：待机观察与移动。 */
    private static void initCoreActivity(Brain<BlazingAxeMitachurl> brain) {
        brain.addActivity(Activity.CORE, 0, ImmutableList.<BehaviorControl<? super BlazingAxeMitachurl>>of(
                new LookAtTargetSink(45, 90),
                new MoveToTargetSink()
        ));
    }

    /** 闲置活动：无敌人且没在施放技能时随机游荡。 */
    private static void initIdleActivity(Brain<BlazingAxeMitachurl> brain) {
        brain.addActivity(Activity.IDLE, 10, ImmutableList.<BehaviorControl<? super BlazingAxeMitachurl>>of(
                new MitachurlWander()
        ));
    }

    /** 战斗活动：三个技能（高优先级 15，同一时刻仅一个可运行）+ 追击/站位（低优先级 10）。 */
    private static void initFightActivity(Brain<BlazingAxeMitachurl> brain) {
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.FIGHT,
                15,
                ImmutableList.<BehaviorControl<? super BlazingAxeMitachurl>>of(
                        new MitachurlDoubleSlashBehavior(),
                        new MitachurlGetSlimeBehavior(),
                        new MitachurlSpinBehavior()
                ),
                MemoryModuleType.ATTACK_TARGET
        );
        brain.addActivityAndRemoveMemoryWhenStopped(
                Activity.FIGHT,
                10,
                ImmutableList.<BehaviorControl<? super BlazingAxeMitachurl>>of(
                        new MitachurlFightBehavior()
                ),
                MemoryModuleType.ATTACK_TARGET
        );
    }

    /**
     * 每 tick 刷新当前活动：有敌人时切换到 FIGHT，否则回落到 IDLE 随机游荡。
     */
    protected static void updateActivity(BlazingAxeMitachurl mob) {
        mob.getBrain().setActiveActivityIfPossible(Activity.FIGHT);
    }

    /** 是否正处于技能动作中（技能期间应保持原地）。 */
    public static boolean isBusy(BlazingAxeMitachurl mob) {
        return mob.getAction() != AbstractMitachurl.Action.NORMAL;
    }
}