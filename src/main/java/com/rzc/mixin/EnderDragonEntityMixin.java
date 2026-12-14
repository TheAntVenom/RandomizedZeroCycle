package com.rzc.mixin;

import com.rzc.command.Messages;
import com.rzc.config.Config;
import com.rzc.dragon.FirstNode;
import com.rzc.dragon.RzcDragon;
import com.rzc.marker.NodeMarker;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.entity.boss.dragon.EnderDragonEntity;
import net.minecraft.entity.boss.dragon.phase.PhaseManager;
import net.minecraft.entity.boss.dragon.phase.PhaseType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderDragonEntity.class)
public abstract class EnderDragonEntityMixin extends MobEntity implements RzcDragon {

    @Unique private static final String NBT_KEY = "rzc";
    /** Dragons older than this are already mid-fight and must not be moved. */
    @Unique private static final int JUST_SPAWNED_TICKS = 5;

    /** A quarter of a second, so the death message lands below a practice map's own message. */
    @Unique private static final int DEATH_MESSAGE_DELAY = 5;

    @Shadow @Final private PathNode[] pathNodes;
    @Shadow @Final private PhaseManager phaseManager;

    @Unique private FirstNode rzc$firstNode;
    /** Ticks until the death message is sent, or 0 if none is waiting. */
    @Unique private int rzc$deathMessageTimer;
    @Unique private final NodeMarker rzc$marker = new NodeMarker();

    protected EnderDragonEntityMixin(EntityType<? extends MobEntity> type, World world) {
        super(type, world);
    }

    @Override
    public FirstNode rzc$getFirstNode() {
        return this.rzc$firstNode;
    }

    @Override
    public void rzc$setFirstNode(FirstNode node) {
        this.rzc$firstNode = node;
    }

    @Override
    public PathNode[] rzc$getPathNodes() {
        return this.pathNodes;
    }

    /**
     * EnderDragonFightMixin sets the height of dragons the game spawns. This covers the ones that practice
     * maps and datapacks summon, before the dragon's first tick lays out its body from its height.
     */
    @Inject(method = "tickMovement", at = @At("HEAD"))
    private void rzc$moveSummonedDragonToSpawnHeight(CallbackInfo ci) {
        if (!this.world.isClient && this.rzc$firstNode == null && this.age < JUST_SPAWNED_TICKS
            && this.phaseManager.getCurrent().getType() == PhaseType.HOLDING_PATTERN) {
            this.refreshPositionAndAngles(this.getX(), Config.get().spawnHeight, this.getZ(), this.yaw, this.pitch);
        }
    }

    @Inject(method = "tickMovement", at = @At("TAIL"))
    private void rzc$updateMarker(CallbackInfo ci) {
        if (!this.world.isClient) {
            boolean fighting = !this.isDead() && this.phaseManager.getCurrent().getType() != PhaseType.DYING;
            this.rzc$marker.update((ServerWorld) this.world, fighting ? this.rzc$firstNode : null);
        }
    }

    /** Covers /kill and other ways for the dragon to vanish without dying. */
    @Override
    public void remove() {
        super.remove();
        if (!this.world.isClient) {
            this.rzc$marker.update((ServerWorld) this.world, null);
            if (this.rzc$deathMessageTimer > 0) {
                this.rzc$deathMessageTimer = 0;
                this.rzc$sendDeathMessage();
            }
        }
    }

    /** Runs as the killing blow lands, before the death animation. */
    @Inject(method = "parentDamage", at = @At("RETURN"))
    private void rzc$scheduleDeathMessage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && this.isDead() && this.rzc$firstNode != null && Config.get().deathMsg) {
            this.rzc$deathMessageTimer = DEATH_MESSAGE_DELAY;
        }
    }

    @Inject(method = "tickMovement", at = @At("TAIL"))
    private void rzc$tickDeathMessage(CallbackInfo ci) {
        if (this.rzc$deathMessageTimer > 0 && --this.rzc$deathMessageTimer == 0) {
            this.rzc$sendDeathMessage();
        }
    }

    @Unique
    private void rzc$sendDeathMessage() {
        Messages.broadcast((ServerWorld) this.world, Messages.death(this.rzc$firstNode));
    }

    @Inject(method = "writeCustomDataToTag", at = @At("TAIL"))
    private void rzc$save(CompoundTag tag, CallbackInfo ci) {
        if (this.rzc$firstNode != null) {
            tag.put(NBT_KEY, this.rzc$firstNode.toTag());
        }
    }

    @Inject(method = "readCustomDataFromTag", at = @At("TAIL"))
    private void rzc$load(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains(NBT_KEY)) {
            this.rzc$firstNode = FirstNode.fromTag(tag.getCompound(NBT_KEY));
        }
    }
}
