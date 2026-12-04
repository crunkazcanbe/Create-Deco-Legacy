package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.ITileEntityProvider;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.inventory.InventoryHelper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.ItemHandlerHelper;
import net.minecraftforge.items.ItemStackHandler;
import net.minecraftforge.items.wrapper.CombinedInvWrapper;

import javax.annotation.Nullable;
import java.util.*;

/**
 * Shipping container: Create Deco's coloured item vault. 20 slots per block; same-colour containers along the same
 * horizontal axis in a row or a full 2x2 / 3x3 box share one inventory (fill/empty with funnels, chutes, hoppers).
 * Logic adapted from Create Legacy+'s TileEntityItemVault (MIT).
 */
public class DContainer extends DBase implements ITileEntityProvider {
    public static final PropertyEnum<EnumFacing.Axis> AXIS = PropertyEnum.create("axis", EnumFacing.Axis.class, EnumFacing.Axis.X, EnumFacing.Axis.Z);

    public DContainer() {
        super(Material.IRON, SoundType.METAL, 3F, 6F);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Z));
    }

    @Override
    protected BlockStateContainer createBlockState() { return CTProp.container(this, AXIS); }

    @Override
    public IBlockState getExtendedState(IBlockState state, IBlockAccess world, BlockPos pos) { return CTProp.with(state, world, pos); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(AXIS) == EnumFacing.Axis.X ? 1 : 0; }

    @Override
    public IBlockState getStateFromMeta(int m) { return this.getDefaultState().withProperty(AXIS, (m & 1) != 0 ? EnumFacing.Axis.X : EnumFacing.Axis.Z); }

    /** long axis = where you look; placed against a container it keeps that one's axis (to grow boxes) */
    @Override
    public IBlockState getStateForPlacement(World w, BlockPos pos, EnumFacing side, float hx, float hy, float hz, int meta, EntityLivingBase placer) {
        EnumFacing.Axis a = placer.getHorizontalFacing().getAxis();
        if (!placer.isSneaking()) {
            IBlockState n = w.getBlockState(pos.offset(side.getOpposite()));
            if (n.getBlock() == this) a = n.getValue(AXIS);
        }
        return this.getDefaultState().withProperty(AXIS, a);
    }

    @Override
    public IBlockState withRotation(IBlockState s, Rotation r) {
        return r == Rotation.CLOCKWISE_90 || r == Rotation.COUNTERCLOCKWISE_90
                ? s.withProperty(AXIS, s.getValue(AXIS) == EnumFacing.Axis.X ? EnumFacing.Axis.Z : EnumFacing.Axis.X) : s;
    }

    @Nullable
    @Override
    public TileEntity createNewTileEntity(World world, int meta) { return new TE(); }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TE) for (int i = 0; i < ((TE) te).items.getSlots(); i++)
            InventoryHelper.spawnItemStack(world, pos.getX(), pos.getY(), pos.getZ(), ((TE) te).items.getStackInSlot(i));
        super.breakBlock(world, pos, state);
    }

    @Override
    public boolean hasComparatorInputOverride(IBlockState state) { return true; }

    @Override
    public int getComparatorInputOverride(IBlockState state, World world, BlockPos pos) {
        TileEntity te = world.getTileEntity(pos);
        return te instanceof TE ? ItemHandlerHelper.calcRedstoneFromInventory(((TE) te).whole()) : 0;
    }

    public static class TE extends TileEntity {
        public static final int SLOTS = 20, MAX_LENGTH = 8, MAX_WIDTH = 3;
        public final ItemStackHandler items = new ItemStackHandler(SLOTS) {
            @Override
            protected void onContentsChanged(int slot) { TE.this.markDirty(); }
        };
        private List<BlockPos> cached;
        private long cachedAt = Long.MIN_VALUE;

        /** every block of this container (a full box with a square 2x2 / 3x3 cross-section, else the row) */
        public List<BlockPos> group() {
            long now = this.world.getTotalWorldTime();
            if (this.cached != null && this.cachedAt == now) return this.cached;
            IBlockState s = this.world.getBlockState(this.pos);
            List<BlockPos> g = Collections.singletonList(this.pos);
            if (s.getBlock() instanceof DContainer) {
                EnumFacing.Axis axis = s.getValue(AXIS);
                g = this.box(s, axis);
                if (g == null) g = this.row(s, axis);
            }
            this.cached = g;
            this.cachedAt = now;
            return g;
        }

        private boolean same(BlockPos p, IBlockState me, EnumFacing.Axis axis) {
            IBlockState s = this.world.getBlockState(p);
            return s.getBlock() == me.getBlock() && s.getValue(AXIS) == axis && this.world.getTileEntity(p) instanceof TE;
        }

        @Nullable
        private List<BlockPos> box(IBlockState me, EnumFacing.Axis axis) {
            int cap = MAX_WIDTH * MAX_WIDTH * MAX_WIDTH * 3;
            Set<BlockPos> seen = new HashSet<>();
            ArrayDeque<BlockPos> todo = new ArrayDeque<>();
            seen.add(this.pos);
            todo.add(this.pos);
            int x0 = this.pos.getX(), y0 = this.pos.getY(), z0 = this.pos.getZ(), x1 = x0, y1 = y0, z1 = z0;
            while (!todo.isEmpty()) {
                BlockPos p = todo.poll();
                for (EnumFacing f : EnumFacing.VALUES) {
                    BlockPos n = p.offset(f);
                    if (seen.contains(n) || !this.same(n, me, axis)) continue;
                    if (seen.size() >= cap) return null;
                    seen.add(n);
                    todo.add(n);
                    x0 = Math.min(x0, n.getX()); y0 = Math.min(y0, n.getY()); z0 = Math.min(z0, n.getZ());
                    x1 = Math.max(x1, n.getX()); y1 = Math.max(y1, n.getY()); z1 = Math.max(z1, n.getZ());
                }
            }
            int dx = x1 - x0 + 1, dy = y1 - y0 + 1, dz = z1 - z0 + 1;
            if (seen.size() != dx * dy * dz) return null;
            int len = axis == EnumFacing.Axis.X ? dx : dz, a = dy, b = axis == EnumFacing.Axis.X ? dz : dx;
            if (a != b || a < 2 || a > MAX_WIDTH || len > 3 * a) return null;
            List<BlockPos> members = new ArrayList<>(seen);
            members.sort(Comparator.comparingInt(BlockPos::getY).thenComparingInt(BlockPos::getX).thenComparingInt(BlockPos::getZ));
            return members;
        }

        private List<BlockPos> row(IBlockState me, EnumFacing.Axis axis) {
            EnumFacing back = EnumFacing.getFacingFromAxis(EnumFacing.AxisDirection.NEGATIVE, axis);
            BlockPos start = this.pos;
            for (int i = 0; i < MAX_LENGTH && this.same(start.offset(back), me, axis); i++) start = start.offset(back);
            List<BlockPos> run = new ArrayList<>();
            for (BlockPos p = start; run.size() < MAX_LENGTH && this.same(p, me, axis); p = p.offset(back.getOpposite())) run.add(p);
            if (run.isEmpty()) run.add(this.pos);
            return run;
        }

        public IItemHandlerModifiable whole() {
            List<IItemHandlerModifiable> inv = new ArrayList<>();
            for (BlockPos p : this.group()) {
                TileEntity te = this.world.getTileEntity(p);
                if (te instanceof TE) inv.add(((TE) te).items);
            }
            return inv.size() <= 1 ? this.items : new CombinedInvWrapper(inv.toArray(new IItemHandlerModifiable[0]));
        }

        @Override
        public boolean hasCapability(Capability<?> cap, @Nullable EnumFacing side) {
            return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY || super.hasCapability(cap, side);
        }

        @Override
        public <T> T getCapability(Capability<T> cap, @Nullable EnumFacing side) {
            return cap == CapabilityItemHandler.ITEM_HANDLER_CAPABILITY ? CapabilityItemHandler.ITEM_HANDLER_CAPABILITY.cast(this.whole()) : super.getCapability(cap, side);
        }

        @Override
        public NBTTagCompound writeToNBT(NBTTagCompound nbt) { super.writeToNBT(nbt); nbt.setTag("Inventory", this.items.serializeNBT()); return nbt; }

        @Override
        public void readFromNBT(NBTTagCompound nbt) { super.readFromNBT(nbt); this.items.deserializeNBT(nbt.getCompoundTag("Inventory")); }
    }
}
