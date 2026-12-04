package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** sheet metal: a pillar (axis from the clicked face) with Create's vertical connected texture along the axis */
public class DPillar extends BlockRotatedPillar {
    public DPillar() {
        super(Material.IRON);
        DBase.metalProps(this);
        this.setSoundType(SoundType.METAL);
    }

    @Override
    protected BlockStateContainer createBlockState() { return CTProp.container(this, AXIS); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) { return CTProp.with(state, world, pos); }
}
