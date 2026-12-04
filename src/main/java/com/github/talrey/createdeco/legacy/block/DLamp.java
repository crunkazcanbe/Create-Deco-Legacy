package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDirectional;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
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

import java.util.Random;

/**
 * Cage lamp: hangs on a face; lit while the block it hangs on (or the lamp itself) gets redstone; right-click inverts
 * it (lit without power). 1.12 stores light per block, so "lit" is a twin block (other) with light 15.
 */
public class DLamp extends DBase {
    public static final net.minecraft.block.properties.PropertyDirection FACING = BlockDirectional.FACING;
    public static final PropertyBool INVERTED = PropertyBool.create("inverted");
    public final boolean lit;
    public DLamp other;

    public DLamp(boolean lit) {
        super(Material.IRON, SoundType.METAL, 2F, 6F);
        this.lit = lit;
        this.full = false;
        if (lit) this.setLightLevel(1F);
        this.setDefaultState(this.blockState.getBaseState().withProperty(FACING, EnumFacing.UP).withProperty(INVERTED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, FACING, INVERTED); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(FACING).getIndex() * 2 + (s.getValue(INVERTED) ? 1 : 0); }

    @Override
    public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(FACING, EnumFacing.getFront(m >> 1)).withProperty(INVERTED, (m & 1) != 0); }

    public DLamp unlit() { return this.lit ? this.other : this; }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) { return Item.getItemFromBlock(this.unlit()); }

    @Override
    public int damageDropped(IBlockState state) { return 0; }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(this.unlit()); }

    static boolean holds(IBlockAccess w, BlockPos pos, EnumFacing facing) {
        BlockPos on = pos.offset(facing.getOpposite());
        BlockFaceShape s = w.getBlockState(on).getBlockFaceShape(w, on, facing);
        return s == BlockFaceShape.SOLID || s == BlockFaceShape.CENTER || s == BlockFaceShape.CENTER_BIG || s == BlockFaceShape.MIDDLE_POLE
                || s == BlockFaceShape.MIDDLE_POLE_THICK || s == BlockFaceShape.MIDDLE_POLE_THIN;
    }

    @Override
    public boolean canPlaceBlockOnSide(World w, BlockPos pos, EnumFacing side) { return holds(w, pos, side); }

    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        return this.getDefaultState().withProperty(FACING, side);
    }

    static boolean powered(World w, BlockPos pos, IBlockState s) {
        return w.isBlockPowered(pos.offset(s.getValue(FACING).getOpposite())) || w.isBlockPowered(pos);
    }

    /** the right twin (lit / unlit) for the current power + inverted flag */
    void refresh(World w, BlockPos pos, IBlockState s) {
        boolean shouldLight = s.getValue(INVERTED) ^ powered(w, pos, s);
        if (shouldLight != this.lit) w.setBlockState(pos, this.other.getDefaultState().withProperty(FACING, s.getValue(FACING)).withProperty(INVERTED, s.getValue(INVERTED)), 3);
    }

    @Override
    public void onBlockAdded(World w, BlockPos pos, IBlockState s) { if (!w.isRemote) this.refresh(w, pos, s); }

    @Override
    public void neighborChanged(IBlockState s, World w, BlockPos pos, Block b, BlockPos from) {
        if (w.isRemote) return;
        if (!holds(w, pos, s.getValue(FACING))) {
            this.dropBlockAsItem(w, pos, s, 0);
            w.setBlockToAir(pos);
            return;
        }
        this.refresh(w, pos, s);
    }

    @Override
    public boolean onBlockActivated(World w, BlockPos pos, IBlockState s, EntityPlayer p, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (w.isRemote) return true;
        IBlockState next = s.cycleProperty(INVERTED);
        w.setBlockState(pos, next, 3);
        this.refresh(w, pos, next);
        w.playSound(null, pos, SoundEvents.BLOCK_COMPARATOR_CLICK, SoundCategory.BLOCKS, 0.3F, next.getValue(INVERTED) ? 0.6F : 0.5F);
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState s, IBlockAccess w, BlockPos pos) {
        switch (s.getValue(FACING)) {
            case DOWN: return new AxisAlignedBB(5 / 16D, 0.5, 5 / 16D, 11 / 16D, 1, 11 / 16D);
            case EAST: return new AxisAlignedBB(0, 5 / 16D, 5 / 16D, 0.5, 11 / 16D, 11 / 16D);
            case WEST: return new AxisAlignedBB(0.5, 5 / 16D, 5 / 16D, 1, 11 / 16D, 11 / 16D);
            case SOUTH: return new AxisAlignedBB(5 / 16D, 5 / 16D, 0, 11 / 16D, 11 / 16D, 0.5);
            case NORTH: return new AxisAlignedBB(5 / 16D, 5 / 16D, 0.5, 11 / 16D, 11 / 16D, 1);
            default: return new AxisAlignedBB(5 / 16D, 0, 5 / 16D, 11 / 16D, 0.5, 11 / 16D);
        }
    }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) { return s.withProperty(FACING, r.rotate(s.getValue(FACING))); }

    @Override
    public IBlockState withMirror(IBlockState s, Mirror m) { return s.withRotation(m.toRotation(s.getValue(FACING))); }
}
