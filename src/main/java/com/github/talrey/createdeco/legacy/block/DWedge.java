package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyInteger;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/** support wedge: a small bracket on a wall, 4 facings x 4 orientations (which corner of the face you clicked) */
public class DWedge extends DBase {
    public static final net.minecraft.block.properties.PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyInteger ORIENTATION = PropertyInteger.create("orientation", 1, 4);

    public DWedge() {
        super(Material.IRON, SoundType.METAL, 5F, 6F);
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(ORIENTATION, 1));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, ORIENTATION); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(FACING).getHorizontalIndex() * 4 + s.getValue(ORIENTATION) - 1; }

    @Override
    public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(m >> 2)).withProperty(ORIENTATION, (m & 3) + 1); }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        double x = hx - 0.5, y = hy - 0.5, z = hz - 0.5;
        int loc = 1;
        if (side.getAxis() == EnumFacing.Axis.Z || side.getAxis() == EnumFacing.Axis.X) {
            double a = side.getAxis() == EnumFacing.Axis.Z ? x : z;
            boolean bottomleft = a < -y, topleft = a < y;
            if (!bottomleft && topleft) loc = 1;
            if (!bottomleft && !topleft) loc = 2;
            if (bottomleft && !topleft) loc = 3;
            if (bottomleft && topleft) loc = 4;
        }
        if (side == EnumFacing.UP) loc = 3;
        EnumFacing f = placer.getHorizontalFacing().getOpposite();   // Create Deco: opposite of where you look
        return this.getDefaultState().withProperty(FACING, f).withProperty(ORIENTATION, loc);
    }

    // Create Deco's shapes for NORTH, in pixels
    static final double[][][] NORTH = {
            {{5, 8, 14, 11, 14, 16}, {5, 14, 8, 11, 16, 16}},
            {{8, 5, 14, 14, 11, 16}, {14, 5, 8, 16, 11, 16}},
            {{5, 2, 14, 11, 8, 16}, {5, 0, 8, 11, 2, 16}},
            {{2, 5, 14, 8, 11, 16}, {0, 5, 8, 2, 11, 16}}};

    static AxisAlignedBB[] boxes(IBlockState s) {
        double[][] b = NORTH[s.getValue(ORIENTATION) - 1];
        EnumFacing f = s.getValue(FACING);
        AxisAlignedBB[] out = new AxisAlignedBB[2];
        for (int i = 0; i < 2; i++) {
            double[] q = b[i];
            double x0 = q[0] / 16, y0 = q[1] / 16, z0 = q[2] / 16, x1 = q[3] / 16, y1 = q[4] / 16, z1 = q[5] / 16;
            switch (f) {   // Create Deco's own per-facing boxes (mirrors of the north ones)
                case SOUTH: out[i] = new AxisAlignedBB(x0, y0, 1 - z1, x1, y1, 1 - z0); break;
                case EAST: out[i] = new AxisAlignedBB(1 - z1, y0, x0, 1 - z0, y1, x1); break;
                case WEST: out[i] = new AxisAlignedBB(z0, y0, x0, z1, y1, x1); break;
                default: out[i] = new AxisAlignedBB(x0, y0, z0, x1, y1, z1);
            }
        }
        return out;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos p) { AxisAlignedBB[] b = boxes(s); return b[0].union(b[1]); }

    @Override
    public void addCollisionBoxToList(IBlockState s, World w, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> out, @Nullable Entity e, boolean actual) {
        for (AxisAlignedBB b : boxes(s)) addCollisionBoxToList(pos, mask, out, b);
    }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) { return s.withProperty(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) { return s.withRotation(m.toRotation(s.getValue(FACING))); }
}
