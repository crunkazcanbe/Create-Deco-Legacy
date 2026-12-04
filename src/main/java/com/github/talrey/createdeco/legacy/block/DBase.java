package com.github.talrey.createdeco.legacy.block;

import com.github.talrey.createdeco.legacy.DContent;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** plain full block (the bricks) and the shared base of the non-full decoration blocks */
public class DBase extends Block {
    public boolean full = true;

    public DBase(Material m, SoundType s, float hardness, float resistance) {
        super(m);
        this.setHardness(hardness);
        this.setResistance(resistance);
        this.setSoundType(s);
        this.setHarvestLevel("pickaxe", 0);
    }

    /** Create Deco metal props: strength 5 / 6, metal sound */
    public static DBase metal() { DBase b = new DBase(Material.IRON, SoundType.METAL, 5F, 6F); return b; }

    @Override
    public boolean isOpaqueCube(IBlockState state) { return this.full; }

    @Override
    public boolean isFullCube(IBlockState state) { return this.full; }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess w, IBlockState s, BlockPos p, EnumFacing f) { return this.full ? BlockFaceShape.SOLID : BlockFaceShape.UNDEFINED; }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getBlockLayer() {
        return this.full ? BlockRenderLayer.SOLID : DContent.layerOf(this.getRegistryName().getResourcePath());
    }

    /** what the player is looking at (server-safe: Entity.rayTrace is client-only in 1.12) */
    public static net.minecraft.util.math.RayTraceResult hit(net.minecraft.entity.player.EntityPlayer p) {
        net.minecraft.util.math.Vec3d eye = new net.minecraft.util.math.Vec3d(p.posX, p.posY + p.getEyeHeight(), p.posZ);
        net.minecraft.util.math.Vec3d look = p.getLookVec();
        return p.world.rayTraceBlocks(eye, eye.addVector(look.x * 6, look.y * 6, look.z * 6), false, false, true);
    }

    /** metal props: break with a pickaxe like Create Deco (requiresCorrectToolForDrops) */
    static void metalProps(Block b) {
        b.setHardness(5F);
        b.setResistance(6F);
        b.setHarvestLevel("pickaxe", 0);
    }
}
