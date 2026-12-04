package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** metal door: opens by hand (Create Deco's metal block set) or, when locked, only by redstone like an iron door */
public class DDoor extends BlockDoor {
    public final boolean locked;

    public DDoor(boolean locked) {
        super(Material.IRON);
        this.locked = locked;
        DBase.metalProps(this);
        this.setSoundType(SoundType.METAL);
        this.disableStats();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (this.locked) return false;
        BlockPos lower = state.getValue(HALF) == EnumDoorHalf.LOWER ? pos : pos.down();
        IBlockState ls = pos.equals(lower) ? state : world.getBlockState(lower);
        if (ls.getBlock() != this) return false;
        ls = ls.cycleProperty(OPEN);
        world.setBlockState(lower, ls, 10);
        world.markBlockRangeForRenderUpdate(lower, pos);
        world.playEvent(player, ls.getValue(OPEN) ? 1005 : 1011, pos, 0);
        return true;
    }

    @Override
    public Item getItemDropped(IBlockState state, Random rand, int fortune) {
        return state.getValue(HALF) == EnumDoorHalf.UPPER ? Items.AIR : Item.getItemFromBlock(this) == Items.AIR ? this.item() : this.item();
    }

    @Override
    public ItemStack getItem(World world, BlockPos pos, IBlockState state) { return new ItemStack(this.item()); }

    private Item item() { return Item.REGISTRY.getObject(this.getRegistryName()); }
}
