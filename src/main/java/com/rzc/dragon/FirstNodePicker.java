package com.rzc.dragon;

import com.rzc.config.Config;
import com.rzc.config.Tower;
import net.minecraft.entity.ai.pathing.PathNode;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

public final class FirstNodePicker {
    private static final int OUTER_NODES = 12;

    // Separate from the dragon's own random, so the rest of the fight isn't affected.
    private static final Random RANDOM = new Random();

    private FirstNodePicker() {
    }

    /**
     * @param vanillaNode the node the game picked, which every mode takes its height from
     * @param vanillaRoll the 7/8 or 1/8 roll that led the game to it
     */
    public static FirstNode pick(Config config, PathNode[] pathNodes, Vec3d vanillaNode, Roll vanillaRoll) {
        double x = vanillaNode.x;
        double z = vanillaNode.z;
        Roll roll = Roll.NONE;

        switch (config.mode) {
            case Vanilla:
                roll = vanillaRoll;
                break;
            case FullyRandom: {
                double angle = RANDOM.nextDouble() * Math.PI * 2.0;
                double distance = MathHelper.lerp(RANDOM.nextDouble(), config.randomRingMin, config.randomRingMax);
                x = Math.round(Math.cos(angle) * distance);
                z = Math.round(Math.sin(angle) * distance);
                break;
            }
            case ExpandedZeroCycle: {
                Tower tower = config.towers[RANDOM.nextInt(config.towers.length)];
                roll = RANDOM.nextInt(8) == 0 ? Roll.ONE_EIGHTH : Roll.SEVEN_EIGHTHS;
                double[] node = roll == Roll.ONE_EIGHTH ? tower.oneEighth : tower.sevenEighths;
                x = node[0];
                z = node[1];
                break;
            }
            case TwelveVanillaNodes: {
                PathNode node = pathNodes[RANDOM.nextInt(OUTER_NODES)];
                x = node.x;
                z = node.z;
                break;
            }
            case ChooseXZ:
                x = config.chooseX;
                z = config.chooseZ;
                break;
        }

        double y = MathHelper.clamp(vanillaNode.y + config.yOffset, 0.0, Config.MAX_HEIGHT);
        return new FirstNode(config.mode, roll, new Vec3d(x, y, z), config.spawnHeight);
    }
}
