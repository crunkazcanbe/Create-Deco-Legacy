package com.github.talrey.createdeco.legacy.block;

import com.github.talrey.createdeco.legacy.DContent;
import net.minecraft.block.BlockFence;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import nl.melonstudios.create.kinetics.contraption.IWrenchable;

/** chain-link mesh fence: fence logic (1.5 high, connects to fences/solid blocks); the wrench toggles the top rail ("up") */
public class DMeshFence extends BlockFence implements IWrenchable {
    public static final PropertyBool UP = PropertyBool.create("up");

    public DMeshFence() {
        super(Material.IRON, MapColor.IRON);
        DBase.metalProps(this);
        this.setSoundType(SoundType.METAL);
        this.setDefaultState(this.blockState.getBaseState().withProperty(UP, false).withProperty(NORTH, false)
                .withProperty(EAST, false).withProperty(SOUTH, false).withProperty(WEST, false));
    }

    @Override
    protected BlockStateContainer createBlockState() { return new BlockStateContainer(this, UP, NORTH, EAST, WEST, SOUTH); }

    @Override
    public int getMetaFromState(IBlockState s) { return s.getValue(UP) ? 1 : 0; }

    @Override
    public IBlockState getStateFromMeta(int meta) { return this.getDefaultState().withProperty(UP, (meta & 1) != 0); }

    @Override
    public boolean onWrenched(World world, BlockPos pos, IBlockState state, EnumFacing side, float hx, float hy, float hz) {
        if (!world.isRemote) world.setBlockState(pos, state.cycleProperty(UP), 3);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() { return DContent.layerOf("mesh_fence"); }
}
