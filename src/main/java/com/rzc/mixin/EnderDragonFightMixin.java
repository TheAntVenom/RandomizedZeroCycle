package com.rzc.mixin;

import com.rzc.config.Config;
import net.minecraft.entity.boss.dragon.EnderDragonFight;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(EnderDragonFight.class)
public abstract class EnderDragonFightMixin {

    @ModifyArg(
        method = "createDragon",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/boss/dragon/EnderDragonEntity;refreshPositionAndAngles(DDDFF)V"),
        index = 1
    )
    private double rzc$spawnAtConfiguredHeight(double y) {
        return Config.get().spawnHeight;
    }
}
