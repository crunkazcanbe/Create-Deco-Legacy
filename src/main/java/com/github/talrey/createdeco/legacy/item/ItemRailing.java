package com.github.talrey.createdeco.legacy.item;

import com.github.talrey.createdeco.legacy.DContent;
import com.github.talrey.createdeco.legacy.block.DCatwalkRailing;
import com.github.talrey.createdeco.legacy.block.DCatwalkStairs;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/**
 * Catwalk railing item: on a catwalk stair of the same metal it adds the left/right railing; on a railing block (or
 * next to one) it adds the side nearest to where you clicked; otherwise a new railing block on the side you face.
 */
public class ItemRailing extends ItemBlock {
    public ItemRailing(Block b) { super(b); }

    @Override
    public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        IBlockState s = w.getBlockState(pos);
        ItemStack held = p.getHeldItem(hand);
        if (s.getBlock() instanceof DCatwalkStairs && DContent.block(((DCatwalkStairs) s.getBlock()).metal + "_catwalk_railing") == this.block) {
            boolean left = DCatwalkStairs.leftSide(s.getValue(DCatwalkStairs.FACING), hx - 0.5, hz - 0.5);
            net.minecraft.block.properties.PropertyBool prop = left ? DCatwalkStairs.LEFT : DCatwalkStairs.RIGHT;
            if (s.getValue(prop)) return EnumActionResult.PASS;
            if (!w.isRemote) {
                w.setBlockState(pos, s.withProperty(prop, true), 3);
                Helpers.sound(w, pos, this.block.getDefaultState(), p);
                if (!p.capabilities.isCreativeMode) held.shrink(1);
            }
            return EnumActionResult.SUCCESS;
        }
        if (!p.isSneaking()) {
            BlockPos at = pos;
            IBlockState rs = s;
            if (!DCatwalkRailing.isRailing(rs.getBlock())) { at = pos.offset(side); rs = w.getBlockState(at); }
            if (rs.getBlock() == this.block) {
                for (EnumFacing f : Helpers.byDistance(hx, hz)) {
                    if (rs.getValue(DCatwalkRailing.side(f))) continue;
                    if (!w.isRemote) {
                        w.setBlockState(at, rs.withProperty(DCatwalkRailing.side(f), true), 3);
                        Helpers.sound(w, at, rs, p);
                        if (!p.capabilities.isCreativeMode) held.shrink(1);
                    }
                    return EnumActionResult.SUCCESS;
                }
                return EnumActionResult.FAIL;
            }
        }
        return super.onItemUse(p, w, pos, hand, side, hx, hy, hz);
    }
}
