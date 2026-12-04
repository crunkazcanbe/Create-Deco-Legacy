package com.github.talrey.createdeco.legacy.item;

import com.github.talrey.createdeco.legacy.block.DSlab;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** slab item: a slab put onto the open half of the same slab makes it double (clicked face or the spot in front) */
public class ItemSlab2 extends ItemBlock {
    public ItemSlab2(Block b) { super(b); }

    @Override
    public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        IBlockState s = w.getBlockState(pos);
        if (s.getBlock() == this.block) {
            DSlab.Type t = s.getValue(DSlab.TYPE);
            if ((t == DSlab.Type.BOTTOM && side == EnumFacing.UP) || (t == DSlab.Type.TOP && side == EnumFacing.DOWN)) return this.merge(p, w, pos, hand, s);
        }
        BlockPos o = pos.offset(side);
        IBlockState os = w.getBlockState(o);
        if (os.getBlock() == this.block && os.getValue(DSlab.TYPE) != DSlab.Type.DOUBLE) return this.merge(p, w, o, hand, os);
        return super.onItemUse(p, w, pos, hand, side, hx, hy, hz);
    }

    private EnumActionResult merge(EntityPlayer p, World w, BlockPos pos, EnumHand hand, IBlockState s) {
        IBlockState d = s.withProperty(DSlab.TYPE, DSlab.Type.DOUBLE);
        if (w.checkNoEntityCollision(d.getBoundingBox(w, pos).offset(pos))) {
            if (!w.isRemote) {
                w.setBlockState(pos, d, 3);
                Helpers.sound(w, pos, d, p);
                if (!p.capabilities.isCreativeMode) p.getHeldItem(hand).shrink(1);
            }
            return EnumActionResult.SUCCESS;
        }
        return EnumActionResult.FAIL;
    }
}
