package com.rzc.dragon;

import com.rzc.config.Mode;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.math.Vec3d;

/**
 * The first node one dragon was sent to, and the settings that led to it. It is saved with the dragon, so
 * unloading the dragon mid-fight neither loses the node marker nor picks a second "first" node.
 */
public class FirstNode {
    public final Mode mode;
    public final Roll roll;
    public final Vec3d pos;
    public final int spawnHeight;

    public FirstNode(Mode mode, Roll roll, Vec3d pos, int spawnHeight) {
        this.mode = mode;
        this.roll = roll;
        this.pos = pos;
        this.spawnHeight = spawnHeight;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        tag.putString("mode", mode.name());
        tag.putString("roll", roll.name());
        tag.putDouble("x", pos.x);
        tag.putDouble("y", pos.y);
        tag.putDouble("z", pos.z);
        tag.putInt("spawnHeight", spawnHeight);
        return tag;
    }

    public static FirstNode fromTag(CompoundTag tag) {
        return new FirstNode(
            Mode.valueOf(tag.getString("mode")),
            Roll.valueOf(tag.getString("roll")),
            new Vec3d(tag.getDouble("x"), tag.getDouble("y"), tag.getDouble("z")),
            tag.getInt("spawnHeight")
        );
    }
}
