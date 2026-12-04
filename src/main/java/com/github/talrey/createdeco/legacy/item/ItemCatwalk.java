package com.github.talrey.createdeco.legacy.item;

import com.github.talrey.createdeco.legacy.block.DCatwalk;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** catwalk placement helper: click the side of a catwalk to continue it; click its top/bottom to add one beside it (nearest edge) */
public class ItemCatwalk extends ItemBlock {
    public ItemCatwalk(Block b) { super(b); }

    @Override
    public EnumActionResult onItemUse(EntityPlayer p, World w, BlockPos pos, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        IBlockState s = w.getBlockState(pos);
        if (!DCatwalk.isCatwalk(s.getBlock()) || p.isSneaking()) return super.onItemUse(p, w, pos, hand, side, hx, hy, hz);
        BlockPos at;
        if (side.getAxis() != EnumFacing.Axis.Y) at = pos.offset(side);
        else {
            at = null;
            for (EnumFacing f : Helpers.byDistance(hx, hz)) {
                BlockPos n = pos.offset(f);
                if (w.getBlockState(n).getBlock().isReplaceable(w, n)) { at = n; break; }
            }
            if (at == null) return EnumActionResult.FAIL;
        }
        return Helpers.place(this, p, w, at, hand, side, this.block.getDefaultState());
    }
}
