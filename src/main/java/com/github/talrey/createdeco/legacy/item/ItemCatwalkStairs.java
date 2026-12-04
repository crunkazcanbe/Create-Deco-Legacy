package com.github.talrey.createdeco.legacy.item;

import com.github.talrey.createdeco.legacy.block.DCatwalkStairs;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** catwalk stair helper: click a catwalk stair to put the next one on top of the flight (same facing) */
public class ItemCatwalkStairs extends ItemBlock {
    public ItemCatwalkStairs(Block b) { super(b); }

    @Override
    public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        IBlockState s = w.getBlockState(pos);
        if (!(s.getBlock() instanceof DCatwalkStairs) || p.isSneaking()) return super.onItemUse(p, w, pos, hand, side, hx, hy, hz);
        EnumFacing facing = s.getValue(DCatwalkStairs.FACING);
        BlockPos at = pos.offset(facing.getOpposite()).up();
        return Helpers.place(this, p, w, at, hand, side, this.block.getDefaultState().withProperty(DCatwalkStairs.FACING, facing));
    }
}
