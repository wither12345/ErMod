package net.wither.er.entity.outcrop;

import net.mcreator.er.EntityHurtEvent;
import net.mcreator.er.ErMod;
import net.mcreator.er.entity.TrounceBlossomEntity;
import net.mcreator.er.init.ErModEntities;
import net.mcreator.er.init.ErModMobEffects;
import net.mcreator.er.procedures.ApplyErlevelProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.wither.er.network.PreviewBlossomData;
import net.wither.er.network.SyncLevelData;
import org.jetbrains.annotations.NotNull;

import java.util.*;

import static net.minecraft.world.effect.MobEffects.BAD_OMEN;

public abstract class Blossom extends Mob {
	public static final EntityDataAccessor<Integer> DATA_OMEN_LEVEL = SynchedEntityData.defineId(Blossom.class, EntityDataSerializers.INT);
	private final ServerBossEvent bossInfo = new ServerBossEvent(this.getDisplayName(), ServerBossEvent.BossBarColor.YELLOW, ServerBossEvent.BossBarOverlay.PROGRESS);
	private final ArrayList<OutcropWave> waves = new ArrayList<>();
	private final ArrayList<UUID> summoningUUID = new ArrayList<>();
	private final ArrayList<GlobalModifier> modifiers = new ArrayList<>();
	private final EnumSet<GlobalModifier.Category> categories = EnumSet.noneOf(GlobalModifier.Category.class);
	private float totalHealth = 0;
	private float currentHealth = 0;
	private int wave_count = 0;


	protected Blossom(EntityType<? extends Mob> type, Level level) {
		super(type, level);
		xpReward = 0;
		setNoAi(true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_OMEN_LEVEL, 0);
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	public void addAdditionalSaveData(@NotNull CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putInt("DataOmenLevel", this.entityData.get(DATA_OMEN_LEVEL));
		compound.putInt("wave_count" , wave_count);
		compound.putFloat("totalHealth", totalHealth);
		compound.putFloat("currentHealth", currentHealth);
        if(!this.waves.isEmpty()){
            ListTag waveTag = new ListTag();
            for(OutcropWave wave : waves)
                waveTag.add(StringTag.valueOf(wave.location().toString()));
            compound.put("waves", waveTag);
        }
		if(!this.modifiers.isEmpty()){
			ListTag modifierTag = new ListTag();
			for(GlobalModifier modifier : modifiers)
				modifierTag.add(StringTag.valueOf(modifier.getLocation().toString()));
			compound.put("modifiers", modifierTag);
		}
        if(!this.summoningUUID.isEmpty()){
            ListTag summoningTag = new ListTag();
            for(UUID uuid : summoningUUID)
                summoningTag.add(StringTag.valueOf(uuid.toString()));
            compound.put("summonings", summoningTag);
        }
	}

	public void readAdditionalSaveData(@NotNull CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		if (compound.contains("DataOmenLevel"))
			this.entityData.set(DATA_OMEN_LEVEL, compound.getInt("DataOmenLevel"));
		if (compound.contains("wave_count"))
			wave_count =  compound.getInt("wave_count");
		if(compound.contains("totalHealth"))
			totalHealth = compound.getFloat("totalHealth");
		if(compound.contains("currentHealth"))
			currentHealth = compound.getFloat("currentHealth");
        if(compound.contains("waves", 9)){
            ListTag waveTag = compound.getList("waves", 8);
			waveTag.forEach(tag -> {
				ResourceLocation location = ResourceLocation.parse(tag.getAsString());
				OutcropWave newWave = OutcropWaveDataListener.getByLocation(location);
				if(newWave != null)
					this.putWave(newWave);
			});
        }
		if(compound.contains("modifiers", 9)){
			ListTag modifierTag = compound.getList("modifiers", 8);
			modifierTag.forEach(tag -> {
				ResourceLocation location = ResourceLocation.parse(tag.getAsString());
				GlobalModifier modifier = OutcropModifierDataListener.getByLocation(location);
				if(modifier != null)
					this.modifiers.add(modifier);
			});
		}
		if(compound.contains("global_modifiers", 9)){
			ListTag globalModifierTag = compound.getList("global_modifiers", 8);
			globalModifierTag.forEach(tag -> {
				GlobalModifier.Category category = GlobalModifier.Category.byString(tag.getAsString());
				if(category != null)
					this.categories.add(category);
			});
		}
		if(compound.contains("summonings", 9)){
			ListTag summoningTag = compound.getList("summonings", 8);
			summoningTag.forEach(tag -> {
				UUID uuid = UUID.fromString(tag.getAsString());
				this.summoningUUID.add(uuid);
			});
		}
		this.updateBossInfo();
	}

	@Override
	public @NotNull InteractionResult mobInteract(@NotNull Player player, @NotNull InteractionHand hand) {
		InteractionResult result = InteractionResult.sidedSuccess(this.level().isClientSide());
		super.mobInteract(player, hand);
		if(player instanceof ServerPlayer serverPlayer) {
			this.bossInfo.addPlayer(serverPlayer);
			if (waves.isEmpty()) {
				this.updateOmenLevel(player);

				if (this.level() instanceof ServerLevel) {
					this.rollWaves(this.getQuality(), this.getWavesCount());
					this.rollModifiers(this.getQuality() / 10);
				}
			}
			if(this.wave_count == 0 && this.summoningUUID.isEmpty())
				PacketDistributor.sendToPlayersTrackingEntity(this, new PreviewBlossomData(new ArrayList<>(this.waves), this.getId(), serverPlayer.getId()));
		}
		return result;
	}

	@SuppressWarnings("ConstantConditions")
	private void updateOmenLevel(Player player){
		if (player.hasEffect(ErModMobEffects.DISORDER_OMEN)) {
			if (player.hasEffect(BAD_OMEN) && !player.level().isClientSide()) {
				int amp_bad = player.getEffect(BAD_OMEN).getAmplifier();
				player.addEffect(new MobEffectInstance(ErModMobEffects.DISORDER_OMEN, 18000 * amp_bad + 18000, amp_bad));
				player.removeEffect(BAD_OMEN);
			}
			this.getEntityData().set(Blossom.DATA_OMEN_LEVEL, player.getEffect(ErModMobEffects.DISORDER_OMEN).getAmplifier() + 1);
			this.getPersistentData().putInt("erLevel", this.getPersistentData().getInt("erLevel") + this.getEntityData().get(Blossom.DATA_OMEN_LEVEL));
			PacketDistributor.sendToAllPlayers(new SyncLevelData(this.getId(), this.getPersistentData().getInt("erLevel")));
		} else if (player.hasEffect(MobEffects.BAD_OMEN)) {
			int amp = player.getEffect(BAD_OMEN).getAmplifier();
			if (!player.level().isClientSide())
				player.addEffect(new MobEffectInstance(ErModMobEffects.DISORDER_OMEN, 18000 * (amp) + 18000, amp));
			this.getEntityData().set(Blossom.DATA_OMEN_LEVEL, amp + 1);
			player.removeEffect(MobEffects.BAD_OMEN);
			this.getPersistentData().putInt("erLevel", this.getPersistentData().getInt("erLevel") + this.getEntityData().get(Blossom.DATA_OMEN_LEVEL));
			PacketDistributor.sendToAllPlayers(new SyncLevelData(this.getId(), this.getPersistentData().getInt("erLevel")));
		}
	}

	public void start(){
		if(waves.isEmpty() || wave_count > 0 || !this.summoningUUID.isEmpty())
			return;
		wave_count = 0 ;
		this.spawnPool(waves.get(wave_count).pools());

		if(this.modifiers.isEmpty()) return;
		List<Component> components = this.getDisorderLore();
		this.bossInfo.getPlayers().forEach(p -> {
			components.forEach(p::sendSystemMessage);
		});
	}

	private List<Component> getDisorderLore(){
		List<Component> components = new ArrayList<>(this.modifiers.size() + 1);
		components.add(Component.translatable("er.lore.disorder"));
		this.modifiers.forEach(m -> components.add(m.getComponent()));
		return components;
	}

	private void spawnPool(Collection<OutcropWave.EntityWithModifier> pools){
		this.summoningUUID.clear();
		this.totalHealth = 0;
		this.currentHealth = 0;
		if (this.level() instanceof ServerLevel serverLevel)
			pools.forEach(p -> p.spawn(serverLevel, 4, this));
		this.updateBossInfo();
	}

	public void putWave(OutcropWave wave){
		this.waves.add(wave);
		this.categories.addAll(wave.categories());
	}

	public void modifyEntity(LivingEntity livingEntity){
		this.modifiers.forEach(m -> m.applyTo(livingEntity));
	}

	public void putSummoning(LivingEntity livingEntity){
		this.summoningUUID.add(livingEntity.getUUID());
		this.totalHealth += livingEntity.getMaxHealth() ;
		this.currentHealth += livingEntity.getMaxHealth() ;
	}

	/**
	 * 移除一个召唤物
	 * @return 剩余的召唤物数量
	 */
	public int removeSummoning(LivingEntity livingEntity){
		this.summoningUUID.remove(livingEntity.getUUID());
		this.currentHealth -= livingEntity.getMaxHealth() ;
		if(this.level() instanceof ServerLevel serverLevel)
			summoningUUID.removeIf(uuid -> !(serverLevel.getEntity(uuid) instanceof LivingEntity living && living.isAlive()));
		return this.summoningUUID.size();
	}

    private void rollWaves(int maxQuality, int count) {
		ArrayList<OutcropWave> allWaves = OutcropWaveDataListener.getAllWaves();
		this.waves.clear();
		while(count > 0){
			int maxQua = count > 2 ? (maxQuality * 2) / count : maxQuality / count;
			int minQua = maxQua / 2;
			int l = 0 , r = allWaves.size() - 1 ;
			while (l < r) {
				int mid = (l + r - 1) / 2 ;
				if(allWaves.get(mid).quality() < minQua)
					l = mid + 1 ;
				else
					r = mid ;
			}
			int left = l ;
			r = allWaves.size() - 1 ;
			while (l < r) {
				int mid =  l + (r - l + 1) / 2;
				if(allWaves.get(mid).quality() > maxQua)
					r = mid - 1 ;
				else
					l = mid ;
			}
			int right = r ;
			if(r < l){
				ErMod.LOGGER.error("cannot find any waves for blossom between {} and {}", minQua, maxQua);
				break;
			}
			OutcropWave wave = allWaves.get(Mth.nextInt(RandomSource.create(), left, right));
			this.putWave(wave);
			maxQuality -= wave.quality();
			count -- ;
		}
		waves.sort(Comparator.comparingInt(OutcropWave::quality));
	}

	private void rollModifiers(int maxQuality){
		ArrayList<GlobalModifier> allModifiers = OutcropModifierDataListener.getAllModifiers(this.categories, maxQuality);
		int total = allModifiers.size();
		int count = this.getEntityData().get(DATA_OMEN_LEVEL);
		if (total == 0)
			return;
		RandomSource random = RandomSource.create();
		for (int i = total - 1; i > 0; i--) {
			int j = Mth.nextInt(random, 0, i);
			Collections.swap(allModifiers, i, j);
		}
		this.modifiers.clear();
		Map<String, GlobalModifier> modifierMap = new HashMap<>();
		for (int i = 0; i < total && count > 0; i++) {
			GlobalModifier modifier = allModifiers.get(i);
			if(modifier.getQuality() > maxQuality) continue;
			maxQuality -= modifier.getQuality();

			if(modifier.getFlag().isEmpty()) {
				this.modifiers.add(modifier);
				count -- ;
			}
			else
				modifierMap.merge(modifier.getFlag(), modifier,
						(pre, cur) -> pre.getQuality() < cur.getQuality() ? cur : pre);
		}
        this.modifiers.addAll(modifierMap.values());
	}

    private int getQuality() {
		int lv = this.getEntityData().get(DATA_OMEN_LEVEL);
        return switch (lv){
            case 0 -> 200;
            case 1 -> 300;
            case 2 -> 500;
            case 3 -> 750;
            case 4 -> 1000;
            default -> lv * 400;
        };
    }

    private int getWavesCount() {
		int lv = this.getEntityData().get(DATA_OMEN_LEVEL);
        return switch (lv){
            case 0, 1, 2 -> 2;
            case 3, 4 -> 3;
            default -> lv;
        };
    }

	public abstract LootTable getLoot() ;

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0);
		builder = builder.add(Attributes.MAX_HEALTH, 100);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 0);
		builder = builder.add(Attributes.FOLLOW_RANGE, 0);
		builder = builder.add(Attributes.STEP_HEIGHT, 0);
		return builder;
	}

	@Override
	public boolean hurt(DamageSource damagesource, float amount) {
		if(damagesource.getEntity() != null)
			return false;
		return super.hurt(damagesource,amount);
	}

	@Override
	public boolean ignoreExplosion(@NotNull Explosion explosion) {
		return true;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public void startSeenByPlayer(@NotNull ServerPlayer player) {
		if(!this.waves.isEmpty())
			this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(@NotNull ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	public void declineMobLeft(LivingEntity livingEntity){
		int rest = this.removeSummoning(livingEntity);
		this.updateBossInfo();
		if(rest == 0){
			wave_count ++ ;
			if(this.level() instanceof ServerLevel serverLevel) {
				if (wave_count >= waves.size()) {
					TrounceBlossomEntity trounceBlossom = ErModEntities.TROUNCE_BLOSSOM.get().spawn(serverLevel, BlockPos.containing(this.getX(), this.getY(), this.getZ()), MobSpawnType.MOB_SUMMONED);
                    if (trounceBlossom != null) {
                        trounceBlossom.setLootTable(this.getLoot());
						trounceBlossom.setOmenLevel(this.entityData.get(DATA_OMEN_LEVEL));
                        ApplyErlevelProcedure.execute(trounceBlossom, this.getPersistentData().getInt("erLevel"));
						ApplyErlevelProcedure.execute(trounceBlossom , EntityHurtEvent.getEntityLevel(this));
					}
					this.bossInfo.removeAllPlayers();
					this.discard();
				}
				else {
					Collection<OutcropWave.EntityWithModifier> pools = waves.get(wave_count).pools();
					this.spawnPool(pools);
				}
			}
		}
	}

	private void updateBossInfo(){
		if(this.totalHealth <= 0 || this.waves.isEmpty()) return;
		float progressRaw = 1 - (wave_count + 1f) / waves.size();
		float p = this.currentHealth / totalHealth / waves.size();
		this.bossInfo.setProgress(progressRaw + p);
	}
}