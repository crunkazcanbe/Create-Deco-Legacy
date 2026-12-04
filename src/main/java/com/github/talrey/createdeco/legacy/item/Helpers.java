package com.github.talrey.createdeco.legacy.item;

import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

/** Create's placement-helper bits used by the catwalk / railing / stair items */
public final class Helpers {
    private Helpers() {}

    /** horizontal sides ordered by how close the hit point (block-local x/z) is to them (IPlacementHelper.orderedByDistanceExceptAxis) */
    public static List<EnumFacing> byDistance(float hx, float hz) {
        EnumFacing[] f = EnumFacing.HORIZONTALS.clone();
        Arrays.sort(f, Comparator.comparingDouble(d -> {
            double cx = 0.5 + d.getFrontOffsetX() * 0.5, cz = 0.5 + d.getFrontOffsetZ() * 0.5;
            return d.getAxis() == EnumFacing.Axis.X ? Math.abs(hx - cx) : Math.abs(hz - cz);
        }));
        return Arrays.asList(f);
    }

    /** put a block state somewhere else than the clicked spot, like a normal block placement */
    public static EnumActionResult place(ItemBlock item, EntityPlayer p, World w, BlockPos at, EnumHand hand, EnumFacing side, IBlockState state) {
        ItemStack held = p.getHeldItem(hand);
        if (held.isEmpty() || !p.canPlayerEdit(at, side, held) || !w.getBlockState(at).getBlock().isReplaceable(w, at)) return EnumActionResult.FAIL;
        if (!w.mayPlace(item.getBlock(), at, false, side, p)) return EnumActionResult.FAIL;
        if (!w.isRemote) {
            w.setBlockState(at, state, 3);
            SoundType st = state.getBlock().getSoundType(state, w, at, p);
            w.playSound(null, at, st.getPlaceSound(), SoundCategory.BLOCKS, (st.getVolume() + 1F) / 2F, st.getPitch() * 0.8F);
            if (!p.capabilities.isCreativeMode) held.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    public static void sound(World w, BlockPos at, IBlockState state, EntityPlayer p) {
        SoundType st = state.getBlock().getSoundType(state, w, at, p);
        w.playSound(null, at, st.getPlaceSound(), SoundCategory.BLOCKS, (st.getVolume() + 1F) / 2F, st.getPitch() * 0.8F);
    }
}
