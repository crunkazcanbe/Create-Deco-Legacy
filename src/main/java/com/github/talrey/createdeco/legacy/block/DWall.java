package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockWall;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** 1.16-style wall: sides none / low / tall (tall when something sits on top), post only where needed */
public class DWall extends DBase {
    public enum Side implements IStringSerializable {
        NONE, LOW, TALL;
        @Override public String getName() { return this.name().toLowerCase(java.util.Locale.ROOT); }
    }
    public static final PropertyBool UP = PropertyBool.create("up");
    public static final PropertyEnum<Side> NORTH = PropertyEnum.create("north", Side.class), EAST = PropertyEnum.create("east", Side.class),
            SOUTH = PropertyEnum.create("south", Side.class), WEST = PropertyEnum.create("west", Side.class);

    public DWall() {
        super(Material.ROCK, SoundType.STONE, 2F, 6F);
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(UP, true).withProperty(NORTH, Side.NONE).withProperty(EAST, Side.NONE)
                .withProperty(SOUTH, Side.NONE).withProperty(WEST, Side.NONE));
    }

    static PropertyEnum<Side> side(EnumFacing f) {
        switch (f) { case EAST: return EAST; case SOUTH: return SOUTH; case WEST: return WEST; default: return NORTH; }
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, UP, NORTH, EAST, SOUTH, WEST); }

    @Override
    public int getMetaFromState(IBlockState s) { return 0; }

    static boolean connects(IBlockAccess w, BlockPos pos, EnumFacing f) {
        BlockPos o = pos.offset(f);
        IBlockState s = w.getBlockState(o);
        Block b = s.getBlock();
        BlockFaceShape shape = s.getBlockFaceShape(w, o, f.getOpposite());
        return b instanceof DWall || b instanceof BlockWall || b instanceof BlockFenceGate || shape == BlockFaceShape.MIDDLE_POLE_THICK
                || (shape == BlockFaceShape.SOLID && !isExceptBlockForAttachWithPiston(b));
    }

    @Override
    public IBlockState getActualState(IBlockState state, IBlockAccess w, BlockPos pos) {
        IBlockState above = w.getBlockState(pos.up());
        boolean coveredAbove = above.getBlockFaceShape(w, pos.up(), EnumFacing.DOWN) == BlockFaceShape.SOLID;
        IBlockState s = state;
        boolean[] c = new boolean[4];
        for (EnumFacing f : EnumFacing.HORIZONTALS) {
            boolean con = connects(w, pos, f);
            c[f.getHorizontalIndex()] = con;
            boolean tall = con && (coveredAbove || (above.getBlock() instanceof DWall && connects(w, pos.up(), f)));
            s = s.withProperty(side(f), !con ? Side.NONE : tall ? Side.TALL : Side.LOW);
        }
        boolean ns = c[EnumFacing.NORTH.getHorizontalIndex()] && c[EnumFacing.SOUTH.getHorizontalIndex()] && !c[EnumFacing.EAST.getHorizontalIndex()] && !c[EnumFacing.WEST.getHorizontalIndex()];
        boolean ew = c[EnumFacing.EAST.getHorizontalIndex()] && c[EnumFacing.WEST.getHorizontalIndex()] && !c[EnumFacing.NORTH.getHorizontalIndex()] && !c[EnumFacing.SOUTH.getHorizontalIndex()];
        boolean post = !(ns || ew) || (above.getBlock() instanceof DWall && above.getActualState(w, pos.up()).getValue(UP)) || (!above.getBlock().isAir(above, w, pos.up()) && !coveredAbove && !(above.getBlock() instanceof DWall));
        return s.withProperty(UP, post);
    }

    static final AxisAlignedBB POST = new AxisAlignedBB(0.25, 0, 0.25, 0.75, 1, 0.75);

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess w, BlockPos pos) {
        IBlockState s = state.getActualState(w, pos);
        double x0 = 0.25, z0 = 0.25, x1 = 0.75, z1 = 0.75;
        if (s.getValue(NORTH) != Side.NONE) z0 = 0;
        if (s.getValue(SOUTH) != Side.NONE) z1 = 1;
        if (s.getValue(WEST) != Side.NONE) x0 = 0;
        if (s.getValue(EAST) != Side.NONE) x1 = 1;
        return new AxisAlignedBB(x0, 0, z0, x1, 1, z1);
    }

    @Override
    public void addCollisionBoxToList(IBlockState state, World w, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> out, @Nullable Entity e, boolean actual) {
        AxisAlignedBB b = this.getBoundingBox(state, w, pos);
        addCollisionBoxToList(pos, mask, out, new AxisAlignedBB(b.minX, 0, b.minZ, b.maxX, 1.5, b.maxZ));
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) {
        return f != EnumFacing.UP && f != EnumFacing.DOWN ? BlockFaceShape.MIDDLE_POLE_THICK : BlockFaceShape.CENTER_BIG;
    }

    @Override
    public boolean canPlaceTorchOnTop(IBlockState state, IBlockAccess world, BlockPos pos) { return true; }

    @Override
    @net.minecraftforge.fml.relauncher.SideOnly(net.minecraftforge.fml.relauncher.Side.CLIENT)
    public net.minecraft.util.BlockRenderLayer getBlockLayer() { return net.minecraft.util.BlockRenderLayer.SOLID; }
}
