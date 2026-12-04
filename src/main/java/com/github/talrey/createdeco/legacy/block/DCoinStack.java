package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import java.util.Random;

/** coin stack: 1..8 layers of coins (each layer = one coin stack item); needs a block under it */
public class DCoinStack extends DBase {
    public static final PropertyInteger LAYERS = PropertyInteger.create("layers", 1, 8);
    public final String metal;

    public DCoinStack(String metal) {
        super(Material.IRON, SoundType.METAL, 1F, 6F);
        this.metal = metal;
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(LAYERS, 1));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, LAYERS); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(LAYERS) - 1; }

    @Override
    public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(LAYERS, (m & 7) + 1); }

    @Override
    public int damageDropped(IBlockState state) { return 0; }

    @Override
    public int quantityDropped(IBlockState state, int fortune, Random random) { return state.getValue(LAYERS); }

    @Override
    public boolean isFullCube(IBlockState state) { return false; }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) { return new AxisAlignedBB(0, 0, 0, 1, s.getValue(LAYERS) / 8D, 1); }

    @Override
    public boolean canPlaceBlockAt(World w, BlockPos pos) { return super.canPlaceBlockAt(w, pos) && !w.isAirBlock(pos.down()); }

    @Override
    public void neighborChanged(IBlockState s, World w, BlockPos pos, Block b, BlockPos from) {
        if (!w.isRemote && w.isAirBlock(pos.down())) {
            this.dropBlockAsItem(w, pos, s, 0);
            w.setBlockToAir(pos);
        }
    }
}
