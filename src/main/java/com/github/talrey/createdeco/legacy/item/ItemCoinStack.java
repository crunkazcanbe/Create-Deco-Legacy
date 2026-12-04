package com.github.talrey.createdeco.legacy.item;

import com.github.talrey.createdeco.legacy.block.DCoinStack;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** coin stack item: placed it is a 1-layer pile; clicking a pile of the same metal adds a layer (up to 8) */
public class ItemCoinStack extends ItemBlock {
    public ItemCoinStack(Block b) { super(b); }

    @Override
    public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        IBlockState s = w.getBlockState(pos);
        if (s.getBlock() == this.block && s.getValue(DCoinStack.LAYERS) < 8) {
            if (!w.isRemote) {
                w.setBlockState(pos, s.withProperty(DCoinStack.LAYERS, s.getValue(DCoinStack.LAYERS) + 1), 3);
                w.playSound(null, pos, SoundEvents.BLOCK_METAL_PLACE, SoundCategory.BLOCKS, 1F, 1.4F);
                if (!p.capabilities.isCreativeMode) p.getHeldItem(hand).shrink(1);
            }
            return EnumActionResult.SUCCESS;
        }
        return super.onItemUse(p, w, pos, hand, side, hx, hy, hz);
    }
}
