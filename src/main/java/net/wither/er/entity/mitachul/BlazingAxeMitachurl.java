package net.wither.er.entity.mitachul;

import com.mojang.serialization.Dynamic;
import net.mcreator.er.EntityHurtEvent;
import net.mcreator.er.init.ErModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.behavior.BlockPosTracker;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.wither.er.elements.AuraContainer;
import net.wither.er.elements.Element;
import net.wither.er.elements.ElementSource;
import net.wither.er.init.DataComponentsRegister;
import net.wither.er.init.ElementRegistry;
import net.wither.er.item.data.ItemAuraContainer;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * 火斧丘丘王：手持大斧的进阶丘丘人，使用 Brain 驱动的四段技能循环。
 *
 * <ul>
 *   <li>二连劈：举斧横扫后接一记下劈</li>
 *   <li>获取史莱姆：手伸向身下抓出一只火史莱姆，若大斧尚未携带火元素则先附魔，再掷出火史莱姆（大斧始终在手上）</li>
 *   <li>旋转攻击：持斧原地旋转挥砍周身敌人</li>
 * </ul>
 */
public class BlazingAxeMitachurl extends AbstractMitachurl {

	/** 二连劈从起手到收招的完整刻数。 */
	public static final int SLASH_DURATION = 32;
	/** 旋转攻击持续时间（4 秒 = 80 刻）。 */
	public static final int SPIN_DURATION = 80;
	/** 旋转攻击挥砍判定开始刻（起手预备约 0.3s）。 */
	public static final int SPIN_DAMAGE_START = 6;
	/** 旋转攻击挥砍判定间隔（0.5 秒 = 10 刻一次）。 */
	public static final int SPIN_DAMAGE_INTERVAL = 10;
	/** 旋转攻击挥砍半径（格）。 */
	public static final double SPIN_DAMAGE_RANGE = 3;
	/** 获取史莱姆整套动作的时长（抓取 + 附魔 + 投掷）。 */
	public static final int GET_SLIME_DURATION = 12;
	/** 附魔动作时长。 */
	public static final int ENCHANT_DURATION = 12;
	/** 投掷史莱姆动作时长。 */
	public static final int THROW_DURATION = 12;

	/** 各技能冷却（刻）。 */
	public int doubleSlashCooldown = 0;
	public int spinCooldown = 0;
	public int grabSlimeCooldown = 0;

	// 技能执行局部状态
	private LivingEntity slashTarget;
	private int slashTicks;
	private int spinTicks;
	private int slimeCastTicks;

	public BlazingAxeMitachurl(EntityType<? extends AbstractMitachurl> entityType, Level level) {
		super(entityType, level);
	}

	// ==================== 生成与脑 ====================

	@Override
	public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, MobSpawnType spawnType, @Nullable SpawnGroupData spawnGroupData) {
		// 初始生成即携带一把大斧
		this.setItemInHand(InteractionHand.MAIN_HAND, ErModItems.GREAT_AXE.get().getDefaultInstance());
		this.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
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
		this.tickCooldowns();
		this.tickSlash();
		this.tickSpin();
		this.tickSlimeCast();
		super.customServerAiStep();
	}

	private void tickCooldowns() {
		if (this.doubleSlashCooldown > 0) this.doubleSlashCooldown--;
		if (this.spinCooldown > 0) this.spinCooldown--;
		if (this.grabSlimeCooldown > 0) this.grabSlimeCooldown--;
	}

	// ==================== 技能 ====================

	/** 二连劈：举起大斧，第一段横扫，第二段下劈。 */
	public void doubleSlash(LivingEntity target) {
		if (this.doubleSlashCooldown > 0 || this.getAction() != Action.NORMAL) return;
		this.setAction(Action.DOUBLE_SLASH);
		this.navigation.stop();
		this.slashTarget = target;
		this.slashTicks = 0;
		this.doubleSlashCooldown = 100;
	}

	private void tickSlash() {
		if (this.getAction() != Action.DOUBLE_SLASH) return;
		LivingEntity target = this.slashTarget;
		if (target == null || !target.isAlive()) {
			this.slashTarget = null;
			this.setAction(Action.NORMAL);
			return;
		}
		this.lookAtTarget(target);
		this.slashTicks++;
		// 第一段：横扫判定
		if (this.slashTicks == 8) {
			this.dealDamage(target);
			this.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.9F);
		}
		// 第二段：下劈判定（前摇高举后手臂挥落至低位才命中）
		if (this.slashTicks == 26) {
			this.dealDamage(target);
			this.playSound(SoundEvents.PLAYER_ATTACK_CRIT, 1.0F, 0.8F);
		}
		if (this.slashTicks >= SLASH_DURATION) {
			this.slashTarget = null;
			this.setAction(Action.NORMAL);
		}
	}

	/** 旋转攻击：持斧旋转，周期性挥砍周身敌人。 */
	public void spinAttack() {
		if (this.spinCooldown > 0 || this.getAction() != Action.NORMAL) return;
		this.setAction(Action.SPIN);
		this.navigation.stop();
		this.spinTicks = 0;
		this.spinCooldown = 120;
	}

	private void tickSpin() {
		if (this.getAction() != Action.SPIN) return;
		this.spinTicks++;
		// 旋转期间持续朝攻击目标移动（目标不在范围内也追）
		this.getBrain().getMemory(MemoryModuleType.ATTACK_TARGET).ifPresent(target -> {
			if (target.isAlive()) {
				this.lookAtTarget(target);
				this.navigation.moveTo(target, 1.0D);
			}
		});
		// 每 0.5s 判定一次，周身 3 格半径横扫
		if (this.spinTicks >= SPIN_DAMAGE_START
				&& (this.spinTicks - SPIN_DAMAGE_START) % SPIN_DAMAGE_INTERVAL == 0) {
			Level level = this.level();
            level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(SPIN_DAMAGE_RANGE, 0, SPIN_DAMAGE_RANGE), e -> EntityHurtEvent.shouldHurt(e, this))
					.forEach(e -> e.hurt(this.damageSources().mobAttack(this), 0.8F * (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)));
		}
		if (this.spinTicks >= SPIN_DURATION) {
			this.setAction(Action.NORMAL);
		}
	}

	/**
	 * 获取史莱姆：手伸向身下抓出一只火史莱姆。
	 * 随后若大斧已带火元素则直接掷出史莱姆，否则先为大斧附魔再掷出（大斧始终在手上）。
	 */
	public void grabSlime() {
		if (this.grabSlimeCooldown > 0 || this.getAction() != Action.NORMAL) return;
		this.setAction(Action.GRAB_SLIME);
		this.navigation.stop();
		this.grabSlimeCooldown = 160;
		this.slimeCastTicks = 0;
	}

	private void tickSlimeCast() {
		this.slimeCastTicks++;
		switch (this.getAction()) {
			case GRAB_SLIME -> {
				// 抓取阶段：持物姿势举至出手位，附魔就绪后掷出
				if (this.slimeCastTicks >= GET_SLIME_DURATION) {
					this.slimeCastTicks = 0;
					if (this.axeHasPyroAura()) {
						// 大斧已附魔，直接掷出带火爆炸史莱姆
						this.throwSlime(false);
					} else {
						// 否则先为大斧附魔再掷出（附魔后史莱姆熄灭）
						this.enchantAxe();
					}
				}
			}
			case ENCHANT -> {
				// 附魔阶段：大斧注入火元素，史莱姆耗尽火变熄灭，随后掷出
				if (this.slimeCastTicks >= ENCHANT_DURATION) {
					this.slimeCastTicks = 0;
					this.throwSlime(true);
				}
			}
			case THROW_AXE -> {
				// 投掷阶段：收招回到待机
				if (this.slimeCastTicks >= THROW_DURATION) {
					this.slimeCastTicks = 0;
					this.setAction(Action.NORMAL);
				}
			}
			default -> this.slimeCastTicks = 0;
		}
	}

	/** 附魔：向手中大斧的元素容器注入火元素。斧头不脱手。 */
	public void enchantAxe() {
		if (this.getAction() == Action.THROW_AXE) return;
		this.setAction(Action.ENCHANT);
		this.navigation.stop();
		ItemStack axe = this.getItemInHand(InteractionHand.MAIN_HAND);
		if (this.axeHasPyroAura()) return;
		axe.update(DataComponentsRegister.AURA_CONTAINER.get(), new AuraContainer(), container -> {
			container.addAura(new ItemAuraContainer(this, container),
					new ElementSource(ElementRegistry.PYRO.get(), null, 1.2F, true));
			return container;
		});
		AuraContainer container = axe.get(DataComponentsRegister.AURA_CONTAINER.get());
		if(container != null)
			axe.set(DataComponentsRegister.AURA_ELEMENTS.get(), container.toInt());
	}

	/** 掷出史莱姆弹射物：大斧始终握在手上。
	 *  @param extinguished 史莱姆是否已熄灭（true=附魔耗尽火后被掷出，命中物理伤害；false=仍带火，命中火元素爆炸） */
	private void throwSlime(boolean extinguished) {
		this.setAction(Action.THROW_AXE);
		this.navigation.stop();
		Level level = this.level();
		if (level instanceof ServerLevel serverlevel) {
			MitachurlThrownSlime slime = new MitachurlThrownSlime(this, extinguished);
			serverlevel.addFreshEntity(slime);
			this.playSound(SoundEvents.SLIME_SQUISH, 1.0F, 0.8F);
		}
	}

	// ==================== 工具 ====================

	/** 大斧是否已附魔（元素容器中存在火元素源）。 */
	public boolean axeHasPyroAura() {
		ItemStack axe = this.getItemInHand(InteractionHand.MAIN_HAND);
		AuraContainer aura = axe.get(DataComponentsRegister.AURA_CONTAINER.get());
		return aura != null && aura.hasElementCategory(Element.Category.PYRO);
	}

	public void lookAtTarget(LivingEntity target) {
		this.getBrain().setMemory(MemoryModuleType.LOOK_TARGET, new BlockPosTracker(BlockPos.containing(target.getEyePosition())));
	}

	private void dealDamage(LivingEntity target) {
		if (target == null || !target.isAlive()) return;
		target.hurt(this.damageSources().mobAttack(this), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag tag) {
		super.addAdditionalSaveData(tag);
		tag.putInt("DoubleSlashCooldown", this.doubleSlashCooldown);
		tag.putInt("SpinCooldown", this.spinCooldown);
		tag.putInt("GrabSlimeCooldown", this.grabSlimeCooldown);
	}

	@Override
	public void readAdditionalSaveData(CompoundTag tag) {
		super.readAdditionalSaveData(tag);
		this.doubleSlashCooldown = tag.getInt("DoubleSlashCooldown");
		this.spinCooldown = tag.getInt("SpinCooldown");
		this.grabSlimeCooldown = tag.getInt("GrabSlimeCooldown");
	}
}