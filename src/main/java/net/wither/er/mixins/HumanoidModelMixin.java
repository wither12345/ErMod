package net.wither.er.mixins;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.wither.er.client.model.IHumanoidModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Function;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin implements IHumanoidModel {
    @Unique private ModelPart er$root;

    @Inject(method = "<init>(Lnet/minecraft/client/model/geom/ModelPart;Ljava/util/function/Function;)V", at = @At("TAIL"))
    public void init(ModelPart modelPart, Function<?,?> function, CallbackInfo ci){
        this.er$root = modelPart;
    }

    @Inject(method = "copyPropertiesTo", at = @At("HEAD"))
    public void copyPropertiesTo(HumanoidModel<?> model, CallbackInfo ci) {
        if((Object)this instanceof PlayerModel<?>){
            ((IHumanoidModel)model).er$getRoot().copyFrom(this.er$root);
        }
    }

    @Override
    public ModelPart er$getRoot() {
        return this.er$root;
    }
}
