package net.wither.er.item;

import net.mcreator.er.init.ErModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.wither.er.item.weapons.ErTiers;
import org.jetbrains.annotations.NotNull;

public class LeylineShovel extends ShovelItem {
    public LeylineShovel() {
        super(ErTiers.STAR_3, new Item.Properties().attributes(ShovelItem.createAttributes(Tiers.IRON, 1.5F, -3.0F)));
    }

    @Override
    public @NotNull InteractionResult useOn(@NotNull UseOnContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        Player entity = context.getPlayer();
        RandomSource randomSource = entity == null ? level.random : entity.getRandom();
        ItemStack itemStack = context.getItemInHand();

        if(level.getBlockState(pos).is(BlockTags.DIRT) && level instanceof ServerLevel serverLevel){
            if(randomSource.nextBoolean())
                ErModEntities.BLOSSOM_OF_WEALTH.get().spawn(serverLevel, pos.above(), MobSpawnType.NATURAL);
            else
                ErModEntities.BLOSSOM_OF_REVELATION.get().spawn(serverLevel, pos.above(), MobSpawnType.NATURAL);

            if(entity != null) {
                itemStack.hurtAndBreak(5, entity, LivingEntity.getSlotForHand(context.getHand()));
                entity.getCooldowns().addCooldown(itemStack.getItem(), 600);
            }
            return InteractionResult.SUCCESS;
        }
        return super.useOn(context);
    }
}
