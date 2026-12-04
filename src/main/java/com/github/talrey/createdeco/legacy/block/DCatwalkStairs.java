package com.github.talrey.createdeco.legacy.block;

import com.github.talrey.createdeco.legacy.DContent;
import net.minecraft.block.BlockHorizontal;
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
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import nl.melonstudios.create.kinetics.contraption.IWrenchable;

import javax.annotation.Nullable;
import java.util.List;

/** catwalk stairs: two grate steps; railings on the left/right (added with the railing item, sneak-wrench removes) */
public class DCatwalkStairs extends DBase implements IWrenchable {
    public static final net.minecraft.block.properties.PropertyDirection FACING = BlockHorizontal.FACING;
    public static final PropertyBool LEFT = PropertyBool.create("railing_left"), RIGHT = PropertyBool.create("railing_right");
    public final String metal;

    public DCatwalkStairs(String metal) {
        super(Material.IRON, SoundType.METAL, 5F, 6F);
        this.metal = metal;
        this.full = false;
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.NORTH).withProperty(LEFT, false).withProperty(RIGHT, false));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, LEFT, RIGHT); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(FACING).getHorizontalIndex() | (s.getValue(LEFT) ? 4 : 0) | (s.getValue(RIGHT) ? 8 : 0); }

    @Override
    public IBlockState getStateFromMeta(int m) {
        return this.getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(m & 3)).withProperty(LEFT, (m & 4) != 0).withProperty(RIGHT, (m & 8) != 0);
    }

    @Override
    public int damageDropped(IBlockState state) { return 0; }

    @Override
    public void getDrops(net.minecraft.util.NonNullList<ItemStack> drops, IBlockAccess world, BlockPos pos, IBlockState state, int fortune) {
        drops.add(new ItemStack(this));
        int rails = (state.getValue(LEFT) ? 1 : 0) + (state.getValue(RIGHT) ? 1 : 0);
        if (rails > 0) drops.add(new ItemStack(DContent.block(this.metal + "_catwalk_railing"), rails));
    }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    /** the two steps for facing north: high half at z 8..16, low half at z 0..8 */
    static AxisAlignedBB rot(EnumFacing f, double x0, double y0, double z0, double x1, double y1, double z1) {
        switch (f) {
            case SOUTH: return new AxisAlignedBB(1 - x1, y0, 1 - z1, 1 - x0, y1, 1 - z0);
            case EAST: return new AxisAlignedBB(1 - z1, y0, x0, 1 - z0, y1, x1);
            case WEST: return new AxisAlignedBB(z0, y0, 1 - x1, z1, y1, 1 - x0);
            default: return new AxisAlignedBB(x0, y0, z0, x1, y1, z1);
        }
    }

    static AxisAlignedBB[] steps(EnumFacing f) {
        return new AxisAlignedBB[]{rot(f, 0, 14 / 16D, 0.5, 1, 1, 1), rot(f, 0, 6 / 16D, 0, 1, 0.5, 0.5)};
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) {
        AxisAlignedBB[] st = steps(s.getValue(FACING));
        return st[0].union(st[1]);
    }

    @Override
    public void addCollisionBoxToList(IBlockState s, World w, BlockPos pos, AxisAlignedBB mask, List<AxisAlignedBB> out, @Nullable Entity e, boolean actual) {
        for (AxisAlignedBB b : steps(s.getValue(FACING))) addCollisionBoxToList(pos, mask, out, b);
        EnumFacing f = s.getValue(FACING);
        if (s.getValue(LEFT)) addCollisionBoxToList(pos, mask, out, rot(f, 14 / 16D, 0.5, 0, 1, 1, 1));
        if (s.getValue(RIGHT)) addCollisionBoxToList(pos, mask, out, rot(f, 0, 0.5, 0, 2 / 16D, 1, 1));
    }

    /** which railing side a point in the block is on (Create Deco: by x/z relative to the facing) */
    public static boolean leftSide(EnumFacing dir, double x, double z) {
        switch (dir) {
            case SOUTH: return x < 0;
            case EAST: return z > 0;
            case WEST: return z < 0;
            default: return x > 0;
        }
    }

    @Override
    public boolean onWrenched(World world, BlockPos pos, IBlockState state, EnumFacing side, float hx, float hy, float hz) { return false; }

    @Override
    public boolean onSneakWrenched(World world, BlockPos pos, IBlockState state, EntityPlayer player) {
        net.minecraft.util.math.RayTraceResult hit = DBase.hit(player);
        if (hit == null || !pos.equals(hit.getBlockPos())) return false;
        if (state.getValue(LEFT) || state.getValue(RIGHT)) {
            boolean left = leftSide(state.getValue(FACING), hit.hitVec.x - pos.getX() - 0.5, hit.hitVec.z - pos.getZ() - 0.5);
            PropertyBool p = left ? LEFT : RIGHT;
            if (!state.getValue(p)) return false;
            if (!world.isRemote) {
                world.setBlockState(pos, state.withProperty(p, false), 3);
                if (!player.capabilities.isCreativeMode) give(player, new ItemStack(DContent.block(this.metal + "_catwalk_railing")));
            }
            return true;
        }
        if (!world.isRemote) {
            world.setBlockToAir(pos);
            if (!player.capabilities.isCreativeMode) give(player, new ItemStack(this));
        }
        return true;
    }

    static void give(EntityPlayer p, ItemStack s) { if (!p.inventory.addItemStackToInventory(s)) p.dropItem(s, false); }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) { return s.withProperty(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) { return s.withRotation(m.toRotation(s.getValue(FACING))); }
}
