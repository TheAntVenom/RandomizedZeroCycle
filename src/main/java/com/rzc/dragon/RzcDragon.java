package com.rzc.dragon;

import net.minecraft.entity.ai.pathing.PathNode;

/** What the mod adds to every ender dragon. */
public interface RzcDragon {
    /** Null until the dragon has picked its first node. */
    FirstNode rzc$getFirstNode();

    void rzc$setFirstNode(FirstNode node);

    /** The dragon's 24 flight nodes. The first 12 are the outer ring. */
    PathNode[] rzc$getPathNodes();
}
