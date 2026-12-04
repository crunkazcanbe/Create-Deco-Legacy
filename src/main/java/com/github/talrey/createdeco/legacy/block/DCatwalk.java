package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

/**
 * Catwalk: a 2-px grate at the top of the block (connected texture); standing on a support it fills the block and
 * shows the support frame under it ("bottom").
 */
public class DCatwalk extends DBase {
    public static final PropertyBool BOTTOM = PropertyBool.create("bottom");
    static final AxisAlignedBB TOP = new AxisAlignedBB(0, 14 / 16D, 0, 1, 1, 1);

    public DCatwalk() {
        super(Material.IRON, SoundType.METAL, 5F, 6F);
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(BOTTOM, false));
    }

    @Override
    protected BlockStateContainer createBlockState() { return CTProp.container(this, BOTTOM); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) { return CTProp.with(state, world, pos); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(BOTTOM) ? 1 : 0; }

    @Override
    public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(BOTTOM, (meta & 1) != 0); }

    public static boolean isCatwalk(Block b) { return b instanceof DCatwalk || b instanceof DCatwalkStairs; }

    static boolean supported(IBlockAccess w, BlockPos pos) { return w.getBlockState(pos.down()).getBlock() instanceof DFacing && ((DFacing) w.getBlockState(pos.down()).getBlock()).kind == DFacing.Kind.SUPPORT; }

    @Override
    public void onBlockAdded(World w, BlockPos pos, IBlockState state) { this.update(w, pos, state); }

    @Override
    public void neighborChanged(IBlockState state, World w, BlockPos pos, Block b, BlockPos from) { this.update(w, pos, state); }

    private void update(World w, BlockPos pos, IBlockState state) {
        boolean s = supported(w, pos);
        if (!w.isRemote && s != state.getValue(BOTTOM)) w.setBlockState(pos, state.withProperty(BOTTOM, s), 3);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return state.getValue(BOTTOM) ? FULL_BLOCK_AABB : TOP; }
}
