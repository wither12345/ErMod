package net.wither.er.entity.outcrop;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.mcreator.er.ErMod;
import net.mcreator.er.procedures.ApplyErlevelProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import net.wither.er.network.SyncLevelData;

import java.util.ArrayList;
import java.util.List;

public record OutcropWave(int quality, ResourceLocation location, List<EntityWithModifier> pools, List<GlobalModifier.Category> categories) {
    public static final Codec<OutcropWave> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.INT.fieldOf("quality").forGetter(OutcropWave::quality),
                    ResourceLocation.CODEC.fieldOf("location").forGetter(OutcropWave::location),
                    EntityWithModifier.CODEC.listOf().fieldOf("pools").forGetter(OutcropWave::pools),
                    GlobalModifier.Category.CODEC.listOf()
                            .optionalFieldOf("categories", List.of(GlobalModifier.Category.GLOBAL))
                            .forGetter(OutcropWave::categories)
            ).apply(instance, OutcropWave::new)
    );

    public OutcropWave(List<EntityWithModifier> pools) {
        this(0, new ResourceLocation(ErMod.MODID, "empty"), pools, List.of(GlobalModifier.Category.GLOBAL));
    }

    @SuppressWarnings("ConstantConditions")
    public void encode(FriendlyByteBuf buffer) {
        buffer.writeInt(this.pools.size());
        for (EntityWithModifier pool : this.pools) {
            buffer.writeUtf(ForgeRegistries.ENTITY_TYPES.getKey(pool.type).toString());
            buffer.writeInt(pool.count);
            buffer.writeNbt(pool.tag);
            buffer.writeUtf(ForgeRegistries.ITEMS.getKey(pool.display).toString());
        }
    }

    public static OutcropWave decode(FriendlyByteBuf buffer) {
        int size = buffer.readInt();
        List<EntityWithModifier> pools = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(new ResourceLocation(buffer.readUtf()));
            int count = buffer.readInt();
            CompoundTag tag = buffer.readNbt();
            Item display = BuiltInRegistries.ITEM.get(new ResourceLocation(buffer.readUtf()));
            pools.add(new EntityWithModifier(type, count, tag == null ? new CompoundTag() : tag, display));
        }
        return new OutcropWave(pools);
    }

    public record EntityWithModifier(EntityType<?> type, int count, CompoundTag tag, Item display) {
        public static final Codec<EntityWithModifier> CODEC = RecordCodecBuilder.create(instance ->
                instance.group(
                        BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("type").forGetter(EntityWithModifier::type),
                        Codec.INT.fieldOf("count").forGetter(EntityWithModifier::count),
                        CompoundTag.CODEC.optionalFieldOf("tag", new CompoundTag()).forGetter(EntityWithModifier::tag),
                        BuiltInRegistries.ITEM.byNameCodec().optionalFieldOf("display", Items.AIR).forGetter(EntityWithModifier::display)
                ).apply(instance, EntityWithModifier::new)
        );

        public void spawn(ServerLevel level, int range, Blossom owner) {
            int x = (int) owner.getX();
            int y = (int) owner.getY();
            int z = (int) owner.getZ();
            int entityLevel = owner.getPersistentData().getInt("erLevel");
            for (int i = 0; i < this.count; i++) {
                int find_x = x + Mth.nextInt(RandomSource.create(), -range, range);
                int find_z = z + Mth.nextInt(RandomSource.create(), -range, range);
                BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos(find_x, y - 2, find_z);
                while (pos.getY() > level.getMinBuildHeight() && level.getBlockState(pos).canOcclude()) {
                    pos.move(Direction.UP);
                }

                Entity entityToSpawn = type.spawn(level, pos, MobSpawnType.MOB_SUMMONED);

                if (entityToSpawn instanceof LivingEntity living) {
                    living.readAdditionalSaveData(tag);
                    owner.modifyEntity(living);
                    ApplyErlevelProcedure.execute(entityToSpawn, entityLevel);
                    ErMod.PACKET_HANDLER.send(PacketDistributor.ALL.noArg(), new SyncLevelData(entityToSpawn.getId(), entityToSpawn.getPersistentData().getInt("erLevel")));
                    entityToSpawn.getPersistentData().putUUID("BlossomOwner", owner.getUUID());
                    level.addFreshEntity(living);
                    owner.putSummoning(living);
                }
            }
        }
    }
}