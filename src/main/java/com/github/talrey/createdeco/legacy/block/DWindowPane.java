package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockPane;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** metal window pane: glass pane logic + Create's connected window texture */
public class DWindowPane extends BlockPane {
    public DWindowPane() {
        super(Material.GLASS, true);
        this.setHardness(0.3F);
        this.setSoundType(SoundType.GLASS);
    }

    @Override
    protected BlockStateContainer createBlockState() { return CTProp.container(this, NORTH, EAST, WEST, SOUTH); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) { return CTProp.with(state, world, pos); }
}
