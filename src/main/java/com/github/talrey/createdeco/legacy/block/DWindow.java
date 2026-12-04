package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** metal-framed window block: like glass (drops itself), vertical connected texture on the sides */
public class DWindow extends DBase {
    public DWindow() {
        super(Material.GLASS, SoundType.GLASS, 0.3F, 0.3F);
        this.full = false;
    }

    @Override
    protected BlockStateContainer createBlockState() { return CTProp.container(this); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) { return CTProp.with(state, world, pos); }

    @Override
    public int quantityDropped(Random random) { return 1; }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean shouldSideBeRendered(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        IBlockState n = world.getBlockState(pos.offset(side));
        return n.getBlock() != this && super.shouldSideBeRendered(state, world, pos, side);
    }

    @Override
    public net.minecraft.block.state.BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) {
        return net.minecraft.block.state.BlockFaceShape.SOLID;
    }
}
