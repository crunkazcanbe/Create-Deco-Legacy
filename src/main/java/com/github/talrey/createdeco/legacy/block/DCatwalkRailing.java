package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import nl.melonstudios.create.kinetics.contraption.IWrenchable;

import javax.annotation.Nullable;
import java.util.List;

/** catwalk railing: up to 4 sides in one block; the railing item adds sides, a sneak-wrench takes one back */
public class DCatwalkRailing extends DBase implements IWrenchable {
    public static final PropertyBool NORTH = PropertyBool.create("north"), EAST = PropertyBool.create("east"),
            SOUTH = PropertyBool.create("south"), WEST = PropertyBool.create("west");
    static final AxisAlignedBB N = new AxisAlignedBB(0, 0, 0, 1, 14 / 16D, 2 / 16D), S = new AxisAlignedBB(0, 0, 14 / 16D, 1, 14 / 16D, 1),
            E = new AxisAlignedBB(14 / 16D, 0, 0, 1, 14 / 16D, 1), W = new AxisAlignedBB(0, 0, 0, 2 / 16D, 14 / 16D, 1);

    public DCatwalkRailing() {
        super(Material.IRON, SoundType.METAL, 5F, 6F);
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(NORTH, true).withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
    }

    public static PropertyBool side(EnumFacing f) {
        switch (f) { case SOUTH: return SOUTH; case EAST: return EAST; case WEST: return WEST; default: return NORTH; }
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, NORTH, EAST, SOUTH, WEST); }

    @Override
    public int getMetaFromState(IBlockState s) { return (s.getValue(NORTH) ? 1 : 0) | (s.getValue(EAST) ? 2 : 0) | (s.getValue(SOUTH) ? 4 : 0) | (s.getValue(WEST) ? 8 : 0); }

    @Override
    public IBlockState getStateFromMeta(int m) {
        if ((m & 15) == 0) m = 1;
        return this.getDefaultState().withProperty(NORTH, (m & 1) != 0).withProperty(EAST, (m & 2) != 0).withProperty(SOUTH, (m & 4) != 0).withProperty(WEST, (m & 8) != 0);
    }

    @Override
    public int damageDropped(IBlockState state) { return 0; }

    @Override
    public int quantityDropped(IBlockState state, int fortune, java.util.Random random) { return Integer.bitCount(this.getMetaFromState(state)); }

    /** placed on its own: the side the player looks towards (like Create Deco) */
    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        EnumFacing f = placer.getHorizontalFacing();
        return this.getDefaultState().withProperty(NORTH, f == EnumFacing.NORTH).withProperty(SOUTH, f == EnumFacing.SOUTH)
                .withProperty(EAST, f == EnumFacing.EAST).withProperty(WEST, f == EnumFacing.WEST);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) {
        AxisAlignedBB b = null;
        for (EnumFacing f : EnumFacing.HORIZONTALS) if (s.getValue(side(f))) { AxisAlignedBB x = box(f); b = b == null ? x : b.union(x); }
        return b == null ? N : b;
    }

    static AxisAlignedBB box(EnumFacing f) { return f == EnumFacing.SOUTH ? S : f == EnumFacing.EAST ? E : f == EnumFacing.WEST ? W : N; }

    @Override
    public void addCollisionBoxToList(IBlockState s, World w, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> out, @Nullable Entity e, boolean actual) {
        for (EnumFacing f : EnumFacing.HORIZONTALS) if (s.getValue(side(f))) addCollisionBoxToList(pos, mask, out, box(f));
    }

    @Override
    public boolean onWrenched(World world, BlockPos pos, IBlockState state, EnumFacing side, float hx, float hy, float hz) { return false; }

    /** sneak-wrench: take back the side you clicked (Create Deco's rules: top face = the quarter you clicked,
     *  inner face of a panel = that panel, outer face = that side, or the panel the point lies in) */
    @Override
    public boolean onSneakWrenched(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        net.minecraft.util.math.RayTraceResult hit = DBase.hit(player);
        if (hit == null || !pos.equals(hit.getBlockPos()) || hit.sideHit == EnumFacing.DOWN) return false;
        double x = hit.hitVec.x - pos.getX() - 0.5, z = hit.hitVec.z - pos.getZ() - 0.5, e = 1e-3;
        IBlockState next = state;
        EnumFacing face = hit.sideHit;
        if (face == EnumFacing.UP) {
            boolean bl = x < -z, tl = x < z;
            EnumFacing dir = EnumFacing.WEST;
            if (!bl && tl) dir = EnumFacing.SOUTH;
            if (!bl && !tl) dir = EnumFacing.EAST;
            if (bl && !tl) dir = EnumFacing.NORTH;
            if (!state.getValue(side(dir))) return false;
            next = state.withProperty(side(dir), false);
        } else {
            if (Math.abs(Math.abs(x) - 0.375) < e || Math.abs(Math.abs(z) - 0.375) < e) next = next.withProperty(side(face.getOpposite()), false);
            if (Math.abs(Math.abs(x) - 0.5) < e || Math.abs(Math.abs(z) - 0.5) < e) {
                if (!state.getValue(side(face))) {
                    if (x >= 0.375 - e) next = next.withProperty(EAST, false);
                    if (x <= -0.375 + e) next = next.withProperty(WEST, false);
                    if (z <= -0.375 + e) next = next.withProperty(NORTH, false);
                    if (z >= 0.375 - e) next = next.withProperty(SOUTH, false);
                } else next = next.withProperty(side(face), false);
            }
        }
        int removed = Integer.bitCount(this.getMetaFromState(state)) - Integer.bitCount(this.getMetaFromState(next));
        if (removed <= 0) return false;
        if (world.isRemote) return true;
        if (this.getMetaFromState(next) == 0) world.setBlockToAir(pos); else world.setBlockState(pos, next, 3);
        if (!player.capabilities.isCreativeMode) {
            ItemStack give = new ItemStack(this, removed);
            if (!player.inventory.addItemStackToInventory(give)) player.dropItem(give, false);
        }
        return true;
    }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) {
        IBlockState o = s;
        for (EnumFacing f : EnumFacing.HORIZONTALS) o = o.withProperty(side(r.rotate(f)), s.getValue(side(f)));
        return o;
    }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) {
        IBlockState o = s;
        for (EnumFacing f : EnumFacing.HORIZONTALS) o = o.withProperty(side(m.mirror(f)), s.getValue(side(f)));
        return o;
    }

    public static boolean isRailing(Block b) { return b instanceof DCatwalkRailing; }

    /** used by the railing item when it adds a side */
    public static boolean addSide(World w, BlockPos pos, IBlockState s, EnumFacing f, EntityPlayer p, EnumHand hand) {
        if (s.getValue(side(f))) return false;
        if (!w.isRemote) w.setBlockState(pos, s.withProperty(side(f), true), 3);
        return true;
    }
}
