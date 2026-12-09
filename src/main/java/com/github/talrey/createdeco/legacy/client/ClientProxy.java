package com.github.talrey.createdeco.legacy.client;

import com.github.talrey.createdeco.legacy.CommonProxy;
import com.github.talrey.createdeco.legacy.CreateDeco;
import com.github.talrey.createdeco.legacy.DContent;
import com.github.talrey.createdeco.legacy.block.*;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraft.client.renderer.block.statemap.StateMapperBase;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.*;

@SideOnly(Side.CLIENT)
public class ClientProxy extends CommonProxy {
    @Override
    public void preInit() { MinecraftForge.EVENT_BUS.register(this); }

    @SubscribeEvent
    public void models(ModelRegistryEvent e) {
        for (Block b : DContent.BLOCKS) {
            if (b instanceof BlockDoor) ModelLoader.setCustomStateMapper(b, new StateMap.Builder().ignore(BlockDoor.POWERED).build());
            if (b instanceof DLamp) {
                final DLamp lamp = (DLamp) b;
                ModelLoader.setCustomStateMapper(b, new StateMapperBase() {
                    @Override
                    protected ModelResourceLocation getModelResourceLocation(IBlockState s) {
                        return new ModelResourceLocation(lamp.unlit().getRegistryName(), this.getPropertyString(s.getProperties()) + ",lit=" + lamp.lit);
                    }
                });
            }
        }
        for (Item i : DContent.ITEMS) ModelLoader.setCustomModelResourceLocation(i, 0, new ModelResourceLocation(i.getRegistryName(), "inventory"));
    }

    // ------------------------------------------------------------------ connected textures
    private static final String P = CreateDeco.MODID + ":block/palettes/";

    /** base sprite -> connected sheet + Create CT type */
    static Map<String, Object[]> ctSheets() {
        Map<String, Object[]> m = new LinkedHashMap<>();
        for (String metal : DContent.METALS) {
            m.put(P + "sheet_metal/" + metal + "_sheet_metal", new Object[]{P + "sheet_metal/" + metal + "_sheet_metal_connected", CTModel.Type.VERTICAL, true});
            m.put(P + "windows/" + metal + "_window", new Object[]{P + "windows/" + metal + "_window_connected", CTModel.Type.VERTICAL, true});
            m.put(P + "catwalks/" + metal + "_catwalk", new Object[]{P + "catwalks/" + metal + "_catwalk_connected", CTModel.Type.OMNIDIRECTIONAL, false});
        }
        for (String c : DContent.DYES) for (String face : new String[]{"top", "bottom", "front", "side"}) {
            String base = P + "shipping_containers/" + c + "/vault_" + face;
            m.put(base + "_small", new Object[]{base + "_medium", CTModel.Type.RECTANGLE, false, base + "_large"});
        }
        return m;
    }

    @SubscribeEvent
    public void stitch(TextureStitchEvent.Pre e) {
        for (Object[] v : ctSheets().values()) {
            e.getMap().registerSprite(new ResourceLocation((String) v[0]));
            if (v.length > 3) e.getMap().registerSprite(new ResourceLocation((String) v[3]));
        }
    }

    @SubscribeEvent
    public void bake(ModelBakeEvent e) {
        TextureMap atlas = Minecraft.getMinecraft().getTextureMapBlocks();
        Map<TextureAtlasSprite, CTModel.Def> defs = new HashMap<>();
        TextureAtlasSprite missing = atlas.getMissingSprite();
        for (Map.Entry<String, Object[]> en : ctSheets().entrySet()) {
            TextureAtlasSprite base = atlas.getAtlasSprite(en.getKey()), conn = atlas.getAtlasSprite((String) en.getValue()[0]);
            if (base == missing || conn == missing) { CreateDeco.LOG.warn("CT sprite missing: {}", en.getKey()); continue; }
            Object[] v = en.getValue();
            TextureAtlasSprite large = v.length > 3 ? atlas.getAtlasSprite((String) v[3]) : null;
            defs.put(base, new CTModel.Def(conn, (CTModel.Type) v[1], (Boolean) v[2], large == missing ? null : large, en.getKey().endsWith("front_small")));
        }
        Set<String> ct = new HashSet<>();
        for (Block b : DContent.BLOCKS)
            if (b instanceof DWindow || b instanceof DWindowPane || b instanceof DPillar || b instanceof DCatwalk || b instanceof DContainer)
                ct.add(b.getRegistryName().toString());
        int n = 0;
        for (ModelResourceLocation mrl : e.getModelRegistry().getKeys()) {
            if (!"inventory".equals(mrl.getVariant()) && ct.contains(mrl.getResourceDomain() + ":" + mrl.getResourcePath())) {
                IBakedModel m = e.getModelRegistry().getObject(mrl);
                if (m != null) { e.getModelRegistry().putObject(mrl, new CTModel(m, defs)); n++; }
            }
        }
        CreateDeco.LOG.info("Create Deco: {} connected-texture sheets, {} block models wrapped", defs.size(), n);
    }
}
