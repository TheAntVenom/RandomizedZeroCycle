package com.rzc.mixin;

import com.rzc.command.Messages;
import com.rzc.config.Config;
import com.rzc.dragon.FirstNode;
import com.rzc.dragon.FirstNodePicker;
import com.rzc.dragon.Roll;
import com.rzc.dragon.RzcDragon;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.AbstractPhase;
import net.minecraft.entity.boss.dragon.phase.HoldingPatternPhase;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Replaces the first node the dragon circles to. Every node after that is left to the game. */
@Mixin(HoldingPatternPhase.class)
public abstract class HoldingPatternPhaseMixin extends AbstractPhase {

    @Unique private static final double VANILLA_SPAWN_HEIGHT = 128.0;

    @Shadow private Vec3d target;

    /** Which way the dragon circles. Starts out false, and the game's 1-in-8 roll flips it. */
    @Shadow private boolean field_7044;

    public HoldingPatternPhaseMixin(EnderDragonEntity dragon) {
        super(dragon);
    }

    /**
     * The game starts from the node nearest to the dragon. Measuring from the usual spawn height keeps the
     * vanilla 7/8 and 1/8 nodes the same whatever spawnHeight is set to.
     */
    @Redirect(
        method = "method_6841",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/boss/dragon/EnderDragonEntity;getNearestPathNodeIndex()I")
    )
    private int rzc$startFromVanillaHeight(EnderDragonEntity dragon) {
        // Must be called even if unused: the first call is what sets up the dragon's nodes.
        int nearest = dragon.getNearestPathNodeIndex();
        if (((RzcDragon) dragon).rzc$getFirstNode() != null) {
            return nearest;
        }
        return dragon.getNearestPathNodeIndex(dragon.getX(), VANILLA_SPAWN_HEIGHT, dragon.getZ());
    }

    /** method_6842 points the dragon at the next node of its path. */
    @Inject(method = "method_6842", at = @At("TAIL"))
    private void rzc$replaceFirstNode(CallbackInfo ci) {
        RzcDragon rzcDragon = (RzcDragon) this.dragon;
        if (this.target == null || rzcDragon.rzc$getFirstNode() != null) {
            return;
        }

        Config config = Config.get();
        Roll vanillaRoll = this.field_7044 ? Roll.ONE_EIGHTH : Roll.SEVEN_EIGHTHS;
        FirstNode node = FirstNodePicker.pick(config, rzcDragon.rzc$getPathNodes(), this.target, vanillaRoll);
        rzcDragon.rzc$setFirstNode(node);
        this.target = node.pos;

        if (config.spawnMsg) {
            Messages.broadcast((ServerWorld) this.dragon.world, Messages.spawn(node));
        }
    }

    /** A high spawn or a far node can start out beyond the 150 blocks at which the dragon gives up on a node. */
    @ModifyConstant(method = "serverTick", constant = @Constant(doubleValue = 22500.0))
    private double rzc$neverGiveUpOnFirstNode(double maxSquaredDistance) {
        FirstNode node = ((RzcDragon) this.dragon).rzc$getFirstNode();
        return node != null && this.target == node.pos ? Double.MAX_VALUE : maxSquaredDistance;
    }
}
