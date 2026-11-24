package net.wither.er.client.models;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.wither.er.entity.treasurehoarders.TreasureHoardersScout;

public class TreasureHoardersModel<T extends TreasureHoardersScout> extends HumanoidModel<T> {
    public TreasureHoardersModel(ModelPart modelPart) {
        super(modelPart);
    }
}
