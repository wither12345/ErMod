package net.wither.er.entity.mitachul;

import com.mojang.serialization.Dynamic;
import net.mcreator.er.init.ErModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.Element;
import net.wither.er.init.DataComponentsRegister;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 火斧丘丘王：手持大斧的进阶丘丘人，使用 Brain 驱动的四段技能循环。
 *
 * <ul>
 *   <li>二连劈：举斧横扫后接一记下劈</li>
 *   <li>获取史莱姆：手伸向身下抓出一只火史莱姆，若大斧尚未携带火元素则先附魔，再掷出火史莱姆</li>
 *   <li>旋转攻击：持斧原地旋转挥砍周身敌人</li>
 * </ul>
 */
public class BlazingAxeMitachurl extends AbstractMitachurl {
	/** 二连劈从起手到收招的完整刻数。 */
	public static final int SLASH_DURATION = 32;
	/** 旋转攻击持续时间（4 秒 = 80 刻）。 */
	public static final int SPIN_DURATION = 80;
	/** 获取史莱姆整套动作的时长（抓取 + 附魔 + 投掷）。 */
	public static final int GET_SLIME_DURATION = 12;
	/** 附魔动作时长。 */
	public static final int ENCHANT_DURATION = 12;
	/** 投掷史莱姆动作时长。 */
	public static final int THROW_DURATION = 12;


	public BlazingAxeMitachurl(EntityType<? extends AbstractMitachurl> entityType, Level level) {
		super(entityType, level);
	}

	// ==================== 生成与脑 ====================

	@Override
	@SuppressWarnings("deprecation")
	public SpawnGroupData finalizeSpawn(@NotNull ServerLevelAccessor level, @NotNull DifficultyInstance difficulty, @NotNull MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
		this.setItemInHand(InteractionHand.MAIN_HAND, ErModItems.GREAT_AXE.get().getDefaultInstance());
		return super.finalizeSpawn(level, difficulty, spawnType, spawnGroupData);
	}

	protected Brain.@NotNull Provider<BlazingAxeMitachurl> brainProvider() {
		return Brain.provider(PyroAxeMitachurlAi.MEMORY_TYPES, PyroAxeMitachurlAi.SENSOR_TYPES);
	}

	@Override
	protected @NotNull Brain<?> makeBrain(@NotNull Dynamic<?> dynamic) {
		return PyroAxeMitachurlAi.makeBrain(this, this.brainProvider().makeBrain(dynamic));
	}

	@Override
	@SuppressWarnings("unchecked")
	public @NotNull Brain<BlazingAxeMitachurl> getBrain() {
		return (Brain<BlazingAxeMitachurl>) super.getBrain();
	}

	@Override
	public @Nullable LivingEntity getTarget() {
		return this.brain.getMemory(MemoryModuleType.ATTACK_TARGET).orElse(null);
	}
	@Override
	protected void customServerAiStep() {
		this.level().getProfiler().push("pyroAxeMitachurlBrain");
		this.getBrain().tick((ServerLevel) this.level(), this);
		this.level().getProfiler().pop();
		PyroAxeMitachurlAi.updateActivity(this);
		super.customServerAiStep();
	}


	/** 大斧是否已附魔（元素容器中存在火元素源）。 */
	public boolean axeHasPyroAura() {
		ItemStack axe = this.getItemInHand(InteractionHand.MAIN_HAND);
		AuraContainer aura = axe.get(DataComponentsRegister.AURA_CONTAINER.get());
		return aura != null && aura.hasElementCategory(Element.Category.PYRO);
	}

	public void lookAtTarget(LivingEntity target) {
		this.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(BlockPos.containing(target.getEyePosition())));
	}
}