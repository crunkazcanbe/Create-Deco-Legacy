package com.github.talrey.createdeco.legacy;

import com.github.talrey.createdeco.legacy.block.DContainer;
import com.melonstudios.melonlib.blockdict.BlockDictionary;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Create Deco Legacy - a 1.12.2 port of Create Deco (talrey, CC0 / MIT) as an add-on for Create Legacy+.
 * MIT; see META-INF/LICENSE and META-INF/NOTICE.md.
 */
@Mod(modid = CreateDeco.MODID, name = "Create Deco Legacy", version = "0.2.0", dependencies = "required-after:create;required-after:melonlib", acceptedMinecraftVersions = "1.12.2")
public class CreateDeco {
    public static final String MODID = "createdeco";
    public static final Logger LOG = LogManager.getLogger("createdeco");

    @SidedProxy(clientSide = "com.github.talrey.createdeco.legacy.client.ClientProxy", serverSide = "com.github.talrey.createdeco.legacy.CommonProxy")
    public static CommonProxy proxy;

    public CreateDeco() { DContent.init(); }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
        GameRegistry.registerTileEntity(DContainer.TE.class, new ResourceLocation(MODID, "shipping_container"));
        proxy.preInit();
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        DContent.ores();
        for (Block b : DContent.WRENCH_PICKUP) BlockDictionary.registerOre("create:wrenchPickup", b, true);
        MachineRecipes.load();
        proxy.init();
    }

    @SubscribeEvent
    public void blocks(RegistryEvent.Register<Block> e) { for (Block b : DContent.BLOCKS) e.getRegistry().register(b); }

    @SubscribeEvent
    public void items(RegistryEvent.Register<Item> e) { for (Item i : DContent.ITEMS) e.getRegistry().register(i); }

    static void ore(String name, Item item) { OreDictionary.registerOre(name, new ItemStack(item)); }
}
