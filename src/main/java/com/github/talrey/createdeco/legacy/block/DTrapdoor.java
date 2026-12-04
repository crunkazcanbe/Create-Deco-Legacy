package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

/** metal trapdoor that opens by hand (and by redstone) */
public class DTrapdoor extends BlockTrapDoor {
    public DTrapdoor() {
        super(Material.IRON);
        DBase.metalProps(this);
        this.setSoundType(SoundType.METAL);
        this.disableStats();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        state = state.cycleProperty(OPEN);
        world.setBlockState(pos, state, 2);
        this.playSound(player, world, pos, state.getValue(OPEN));
        return true;
    }
}
