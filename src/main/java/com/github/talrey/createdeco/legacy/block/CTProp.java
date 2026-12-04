package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.property.ExtendedBlockState;
import net.minecraftforge.common.property.IExtendedBlockState;
import net.minecraftforge.common.property.IUnlistedProperty;

/**
 * Connected textures: blocks with Create Deco CT carry where they are (world + pos) in their extended state, so the
 * client CT model can look at the neighbours while the chunk is built.
 */
public final class CTProp implements IUnlistedProperty<CTProp> {
    public static final CTProp CTX = new CTProp(null, null);

    public final IBlockAccess world;
    public final BlockPos pos;

    private CTProp(IBlockAccess w, BlockPos p) { this.world = w; this.pos = p; }

    public static BlockStateContainer container(Block b, IProperty<?>... props) {
        return new ExtendedBlockState(b, props, new IUnlistedProperty<?>[]{CTX});
    }

    public static IBlockState with(IBlockState s, IBlockAccess w, BlockPos p) {
        return s instanceof IExtendedBlockState ? ((IExtendedBlockState) s).withProperty(CTX, new CTProp(w, p)) : s;
    }

    @Override public String getName() { return "ct"; }
    @Override public boolean isValid(CTProp value) { return true; }
    @Override public Class<CTProp> getType() { return CTProp.class; }
    @Override public String valueToString(CTProp value) { return "ct"; }
}
