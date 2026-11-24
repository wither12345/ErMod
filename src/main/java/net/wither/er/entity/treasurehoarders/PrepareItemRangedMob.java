package net.wither.er.entity.treasurehoarders;

import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.item.ItemStack;

public interface PrepareItemRangedMob extends RangedAttackMob {
    ItemStack getPrepareItem();

    default int getPrepareTime(){
        return 20;
    }

    default int getPrepareCd(){
        return 100;
    }

    void setPrepareCd();

    int getCurrentPrepareCd();
}
