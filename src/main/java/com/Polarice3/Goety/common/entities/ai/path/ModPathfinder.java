package com.Polarice3.Goety.common.entities.ai.path;

import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.PathFinder;

// Based on l_ender's CMPathFinder in Cataclysm.
// https://github.com/lender544/new1.20.1/blob/master/src/main/java/com/github/L_Ender/cataclysm/entity/etc/path/CMPathFinder.java
// The native Path already uses the same width-adjusted node center for positive entity widths.
public class ModPathfinder extends PathFinder {
    public ModPathfinder(NodeEvaluator processor, int maxVisitedNodes) {
        super(processor, maxVisitedNodes);
    }
}
