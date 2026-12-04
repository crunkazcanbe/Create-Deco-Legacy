package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import nl.melonstudios.create.block.BlockAnalogLever;

/** decal: a thin metal sign plate on a floor, wall or ceiling (face-attached like a button) */
public class DDecal extends DBase {
    public static final PropertyEnum<BlockAnalogLever.Face> FACE = PropertyEnum.create("face", BlockAnalogLever.Face.class);
    public static final net.minecraft.block.properties.PropertyDirection FACING = BlockHorizontal.FACING;

    public DDecal() {
        super(Material.IRON, SoundType.METAL, 1F, 6F);
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACE, BlockAnalogLever.Face.WALL).withProperty(FACING, EnumFacing.NORTH));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACE, FACING); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(FACE).ordinal() * 4 + s.getValue(FACING).getHorizontalIndex(); }

    @Override
    public IBlockState getStateFromMeta(int m) {
        return this.getDefaultState().withProperty(FACE, BlockAnalogLever.Face.values()[Math.min(2, m / 4)]).withProperty(FACING, EnumFacing.getHorizontal(m & 3));
    }

    static EnumFacing attached(IBlockState s) {
        switch (s.getValue(FACE)) {
            case FLOOR: return EnumFacing.DOWN;
            case CEILING: return EnumFacing.UP;
            default: return s.getValue(FACING).getOpposite();
        }
    }

    static boolean holds(IBlockAccess w, BlockPos on, EnumFacing face) { return w.getBlockState(on).getBlockFaceShape(w, on, face) == BlockFaceShape.SOLID; }

    @Override
    public boolean canPlaceBlockOnSide(World w, BlockPos pos, EnumFacing side) { return holds(w, pos.offset(side.getOpposite()), side); }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        if (side == EnumFacing.UP) return this.getDefaultState().withProperty(FACE, BlockAnalogLever.Face.FLOOR).withProperty(FACING, placer.getHorizontalFacing());
        if (side == EnumFacing.DOWN) return this.getDefaultState().withProperty(FACE, BlockAnalogLever.Face.CEILING).withProperty(FACING, placer.getHorizontalFacing());
        return this.getDefaultState().withProperty(FACE, BlockAnalogLever.Face.WALL).withProperty(FACING, side);
    }

    @Override
    public void neighborChanged(IBlockState s, World w, BlockPos pos, Block b, BlockPos from) {
        EnumFacing a = attached(s);
        if (!w.isRemote && !holds(w, pos.offset(a), a.getOpposite())) {
            this.dropBlockAsItem(w, pos, s, 0);
            w.setBlockToAir(pos);
        }
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) {
        double a = 2 / 16D, b = 14 / 16D;
        switch (s.getValue(FACE)) {
            case FLOOR: return new AxisAlignedBB(a, 0, a, b, a, b);
            case CEILING: return new AxisAlignedBB(a, b, a, b, 1, b);
            default:
                switch (s.getValue(FACING)) {
                    case EAST: return new AxisAlignedBB(0, a, a, a, b, b);
                    case WEST: return new AxisAlignedBB(b, a, a, 1, b, b);
                    case SOUTH: return new AxisAlignedBB(a, a, 0, b, b, a);
                    default: return new AxisAlignedBB(a, a, b, b, b, 1);
                }
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) { return NULL_AABB; }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) { return s.withProperty(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) { return s.withRotation(m.toRotation(s.getValue(FACING))); }
}
