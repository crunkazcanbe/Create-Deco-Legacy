package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockDirectional;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 6-way blocks: HULL (hollow box, faces away from the clicked face) and SUPPORT (open frame along the clicked face's
 * axis; clicking a support with a support extends the pole like Create's placement helper).
 */
public class DFacing extends DBase {
    public enum Kind { HULL, SUPPORT }
    public static final net.minecraft.block.properties.PropertyDirection FACING = BlockDirectional.FACING;
    public final Kind kind;

    public DFacing(Kind kind) {
        super(Material.IRON, SoundType.METAL, 5F, 6F);
        this.kind = kind;
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(FACING).getIndex(); }

    @Override
    public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(FACING, EnumFacing.getFront(m)); }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, this.kind == Kind.HULL ? side.getOpposite() : side);
    }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) { return s.withProperty(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) { return s.withRotation(m.toRotation(s.getValue(FACING))); }

    static final double T = 2 / 16D;

    /** support frame: the 4 plates parallel to the facing axis */
    static AxisAlignedBB[] plates(EnumFacing.Axis a) {
        AxisAlignedBB n = new AxisAlignedBB(0, 0, 0, 1, 1, T), s = new AxisAlignedBB(0, 0, 1 - T, 1, 1, 1),
                e = new AxisAlignedBB(1 - T, 0, 0, 1, 1, 1), w = new AxisAlignedBB(0, 0, 0, T, 1, 1),
                u = new AxisAlignedBB(0, 1 - T, 0, 1, 1, 1), d = new AxisAlignedBB(0, 0, 0, 1, T, 1);
        switch (a) {
            case X: return new AxisAlignedBB[]{u, d, n, s};
            case Z: return new AxisAlignedBB[]{e, w, u, d};
            default: return new AxisAlignedBB[]{e, w, n, s};
        }
    }

    @Override
    public void addCollisionBoxToList(IBlockState s, World w, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> out, @Nullable Entity e, boolean actual) {
        if (this.kind == Kind.HULL) { super.addCollisionBoxToList(s, w, pos, mask, out, e, actual); return; }
        for (AxisAlignedBB b : plates(s.getValue(FACING).getAxis())) addCollisionBoxToList(pos, mask, out, b);
    }

    /** support pole helper: a support in hand on a support continues the pole (direction = where you look along it) */
    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState state, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (this.kind != Kind.SUPPORT) return false;
        ItemStack held = p.getHeldItem(hand);
        if (!(held.getItem() instanceof ItemBlock) || !(((ItemBlock) held.getItem()).getBlock() instanceof DFacing)
                || ((DFacing) ((ItemBlock) held.getItem()).getBlock()).kind != Kind.SUPPORT) return false;
        EnumFacing.Axis axis = state.getValue(FACING).getAxis();
        if (side.getAxis() == axis) return false;   // clicking the open end: normal placement
        // Create's PoleHelper: extend towards the end nearest to where you clicked (upper half of a side = up), else the other end
        double d = (axis == EnumFacing.Axis.X ? hx : axis == EnumFacing.Axis.Y ? hy : hz) - 0.5;
        EnumFacing first = EnumFacing.getFacingFromAxis(d >= 0 ? EnumFacing.AxisDirection.POSITIVE : EnumFacing.AxisDirection.NEGATIVE, axis);
        for (EnumFacing dir : new EnumFacing[]{first, first.getOpposite()}) {
            BlockPos at = pos;
            for (int i = 0; i < 16; i++) {
                at = at.offset(dir);
                IBlockState s = w.getBlockState(at);
                if (s.getBlock() instanceof DFacing && ((DFacing) s.getBlock()).kind == Kind.SUPPORT && s.getValue(FACING).getAxis() == axis) continue;
                if (!s.getBlock().isReplaceable(w, at)) break;
                if (!w.isRemote) {
                    IBlockState put = ((ItemBlock) held.getItem()).getBlock().getDefaultState().withProperty(FACING, state.getValue(FACING));
                    w.setBlockState(at, put, 3);
                    SoundType st = put.getBlock().getSoundType(put, w, at, p);
                    w.playSound(null, at, st.getPlaceSound(), SoundCategory.BLOCKS, (st.getVolume() + 1F) / 2F, st.getPitch() * 0.8F);
                    if (!p.capabilities.isCreativeMode) held.shrink(1);
                }
                return true;
            }
        }
        return false;
    }
}
