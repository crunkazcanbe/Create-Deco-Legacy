package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;

/** brick stairs (vanilla stair logic) */
public class DStairs extends BlockStairs {
    public DStairs(IBlockState base) {
        super(base);
        this.setHardness(2F);
        this.setResistance(6F);
        this.setHarvestLevel("pickaxe", 0);
        this.useNeighborBrightness = true;
    }
}
