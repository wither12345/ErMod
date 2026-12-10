package net.wither.er.entity.mitachul;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.wither.er.init.ErAttributeRegister;
import org.jetbrains.annotations.NotNull;

/**
 * 丘丘王（Protected Mitachurl）通用基类。
 *
 * <p>与 {@link net.wither.er.entity.samachurl.Samachurl} 相同，通过 SynchedEntityData
 * 同步 {@code ANIMATION} 序号，客户端渲染端据此切换 {@link Action} 动画。
 */
public abstract class AbstractMitachurl extends PathfinderMob implements Enemy {

    private static final EntityDataAccessor<Integer> ANIMATION = SynchedEntityData.defineId(AbstractMitachurl.class, EntityDataSerializers.INT);

    private Action action = Action.NORMAL;
    public float startTick = 0;
    public Action lastAction = Action.NORMAL;

    protected AbstractMitachurl(EntityType<? extends AbstractMitachurl> entityType, Level level) {
        super(entityType, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 30)
            .add(Attributes.ATTACK_DAMAGE, 3)
            .add(Attributes.MOVEMENT_SPEED, 0.3)
            .add(Attributes.FOLLOW_RANGE, 32.0D)
            .add(Attributes.KNOCKBACK_RESISTANCE, 0.2D)
            .add(ErAttributeRegister.ANEMO_RES.get(), 10)
            .add(ErAttributeRegister.CRYO_RES.get(), 10)
            .add(ErAttributeRegister.GEO_RES.get(), 10)
            .add(ErAttributeRegister.DENDRO_RES.get(), 10)
            .add(ErAttributeRegister.PYRO_RES.get(), 30)
            .add(ErAttributeRegister.HYDRO_RES.get(), 10)
            .add(ErAttributeRegister.ELECTRO_RES.get(), 10)
            .add(ErAttributeRegister.PHYSICAL_RES.get(), 10);
    }

    public Action getAction() {
        return this.action;
    }

    public void setAction(Action action) {
        this.entityData.set(ANIMATION, action.ordinal());
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ANIMATION, 0);
    }

    @Override
    public void onSyncedDataUpdated(@NotNull EntityDataAccessor<?> accessor) {
        if (accessor == ANIMATION) {
            this.action = Action.byInt(entityData.get(ANIMATION));
            this.startTick = this.level().getGameTime();
        }
        super.onSyncedDataUpdated(accessor);
    }

    /**
     * 丘丘王动作状态，由渲染端 {@code MitachurlModel} 依据枚举序号播放对应动画。
     */
    public enum Action {
        /** 待机/移动。 */
        NORMAL,
        /** 二连劈：举斧，第一段横扫，第二段下劈。 */
        DOUBLE_SLASH,
        /** 获取史莱姆：手伸向地面抓起一只火史莱姆。 */
        GRAB_SLIME,
        /** 附魔：给手中大斧灌注火元素。 */
        ENCHANT,
        /** 投掷：掷出火史莱姆（大斧始终在手上）。 */
        THROW_SLIME,
        /** 旋转攻击：持斧原地旋转挥砍。 */
        SPIN;

        public static Action byInt(int i) {
            return values()[i];
        }
    }
}