package com.github.talrey.createdeco.legacy;

import com.github.talrey.createdeco.legacy.block.*;
import com.github.talrey.createdeco.legacy.item.*;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockRenderLayer;

import java.util.*;
import java.util.function.Function;

/** every Create Deco Legacy block + item (registry names = Create Deco's) */
public final class DContent {
    private DContent() {}

    public static final List<Block> BLOCKS = new ArrayList<>();
    public static final List<Item> ITEMS = new ArrayList<>();
    public static final Map<String, Block> BY_NAME = new LinkedHashMap<>();
    public static final Map<String, Item> ITEM_BY_NAME = new LinkedHashMap<>();
    public static final List<Block> WRENCH_PICKUP = new ArrayList<>();

    public static final String[] METALS = {"andesite", "brass", "copper", "iron", "zinc", "industrial_iron"};
    public static final String[] DYES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray",
            "cyan", "purple", "blue", "brown", "green", "red", "black"};
    public static final String[] LAMP_COLORS = {"yellow", "red", "green", "blue"};
    public static final String[] DECALS = {"creeper", "cross", "down", "down_left", "down_right", "electrical", "fire_diamond", "fire",
            "flow", "fluid", "ice", "left", "no_entry", "radioactive", "right", "skull", "top_left", "top_right", "up", "warning"};
    public static final String[] COIN_METALS = {"brass", "copper", "gold", "industrial_iron", "iron", "netherite", "zinc"};
    public static final String[] BRICK_COLORS = {"blue", "dean", "dusk", "pearl", "red", "scarlet", "umber", "verdant"};
    public static final String[] BRICK_VARIANTS = {"", "corner_", "cracked_", "long_", "mossy_", "short_", "tiled_"};

    public static final CreativeTabs PROPS = new CreativeTabs("createdeco.props_tab") {
        @Override
        public ItemStack getTabIconItem() { return new ItemStack(Item.getItemFromBlock(BY_NAME.get("andesite_catwalk"))); }
    };
    public static final CreativeTabs BRICKS = new CreativeTabs("createdeco.bricks_tab") {
        @Override
        public ItemStack getTabIconItem() { return new ItemStack(Item.getItemFromBlock(BY_NAME.get("blue_bricks"))); }
    };

    // ------------------------------------------------------------------ helpers
    public static <B extends Block> B add(String name, B b, CreativeTabs tab, Function<Block, Item> item) {
        b.setRegistryName(CreateDeco.MODID, name);
        b.setUnlocalizedName(CreateDeco.MODID + "." + name);
        if (tab != null) b.setCreativeTab(tab);
        BLOCKS.add(b);
        BY_NAME.put(name, b);
        if (item != null) {
            Item i = item.apply(b);
            i.setRegistryName(b.getRegistryName());
            i.setUnlocalizedName(CreateDeco.MODID + "." + name);
            ITEMS.add(i);
            ITEM_BY_NAME.put(name, i);
        }
        return b;
    }

    static <B extends Block> B add(String name, B b, CreativeTabs tab) { return add(name, b, tab, ItemBlock::new); }

    static Item item(String name) {
        Item i = new Item().setRegistryName(CreateDeco.MODID, name).setUnlocalizedName(CreateDeco.MODID + "." + name).setCreativeTab(PROPS);
        ITEMS.add(i);
        ITEM_BY_NAME.put(name, i);
        return i;
    }

    public static Block block(String name) { return BY_NAME.get(name); }

    public static Item itemOf(String name) {
        Item i = ITEM_BY_NAME.get(name);
        return i != null ? i : Item.getItemFromBlock(BY_NAME.get(name));
    }

    // ------------------------------------------------------------------ content (order = creative tab order)
    public static void init() {
        item("andesite_sheet");
        item("zinc_sheet");
        item("industrial_iron_ingot");
        item("industrial_iron_nugget");
        item("netherite_nugget");   // upstream: netherite ingot <-> 9 nuggets (Future MC's ingot here)
        for (String m : COIN_METALS) item(m + "_coin");

        for (String m : METALS) metal(m);
        for (String c : LAMP_COLORS) for (String m : METALS) {
            DLamp off = add(c + "_" + m + "_lamp", new DLamp(false), PROPS);
            DLamp on = add(c + "_" + m + "_lamp_lit", new DLamp(true), null, null);
            off.other = on; on.other = off;
        }
        for (String d : DYES) if (!d.equals("white")) add(d + "_placard", new DPlacard(), PROPS);
        for (String d : DYES) add(d + "_shipping_container", new DContainer(), PROPS);
        for (String d : DECALS) add("decal_" + d, new DDecal(), PROPS);
        for (String m : COIN_METALS) add(m + "_coinstack", new DCoinStack(m), PROPS, ItemCoinStack::new);

        for (String c : BRICK_COLORS) for (String v : BRICK_VARIANTS) {
            if (c.equals("red") && v.isEmpty()) continue;   // = vanilla bricks
            String base = v + c;
            Block full = add(base + "_bricks", new DBase(Material.ROCK, SoundType.STONE, 2F, 6F), BRICKS);
            add(base + "_brick_stairs", new DStairs(full.getDefaultState()), BRICKS);
            add(base + "_brick_slab", new DSlab(), BRICKS, ItemSlab2::new);
            add(base + "_brick_wall", new DWall(), BRICKS);
        }
    }

    static void metal(String m) {
        if (!m.equals("iron")) add(m + "_bars", new DBars(), PROPS);
        add(m + "_bars_overlay", new DBars(), PROPS);
        add(m + "_mesh_fence", new DMeshFence(), PROPS);
        add(m + "_catwalk", new DCatwalk(), PROPS, ItemCatwalk::new);
        add(m + "_catwalk_railing", new DCatwalkRailing(), PROPS, ItemRailing::new);
        add(m + "_catwalk_stairs", new DCatwalkStairs(m), PROPS, ItemCatwalkStairs::new);
        if (m.equals("iron") || m.equals("industrial_iron") || m.equals("zinc")) add(m + "_ladder", new DLadder(), PROPS);
        add(m + "_hull", new DFacing(DFacing.Kind.HULL), PROPS);
        add(m + "_support", new DFacing(DFacing.Kind.SUPPORT), PROPS);
        add(m + "_support_wedge", new DWedge(), PROPS);
        add(m + "_sheet_metal", new DPillar(), PROPS);
        add(m + "_window", new DWindow(), PROPS);
        add(m + "_window_pane", new DWindowPane(), PROPS);
        if (!m.equals("iron")) {   // iron = vanilla's iron door / trapdoor
            add(m + "_door", new DDoor(false), PROPS, ItemDoor::new);
            add("locked_" + m + "_door", new DDoor(true), PROPS, ItemDoor::new);
            add(m + "_trapdoor", new DTrapdoor(), PROPS);
        }
        for (String s : new String[]{"_bars", "_bars_overlay", "_mesh_fence", "_catwalk", "_catwalk_railing", "_catwalk_stairs", "_ladder", "_hull",
                "_support", "_support_wedge", "_sheet_metal", "_window_pane", "_door", "_trapdoor"}) {
            Block b = BY_NAME.get(m + s);
            if (b != null && !(b instanceof DCatwalkRailing) && !(b instanceof DCatwalkStairs)) WRENCH_PICKUP.add(b);
        }
    }

    /** ore dictionary names our items stand for (the 1.21 c: tags the recipes use) */
    static void ores() {
        CreateDeco.ore("plateAndesiteAlloy", itemOf("andesite_sheet"));
        CreateDeco.ore("plateZinc", itemOf("zinc_sheet"));
        CreateDeco.ore("ingotIndustrialIron", itemOf("industrial_iron_ingot"));
        CreateDeco.ore("nuggetIndustrialIron", itemOf("industrial_iron_nugget"));
        CreateDeco.ore("nuggetNetherite", itemOf("netherite_nugget"));
        CreateDeco.ore("createdecoPlacard", Item.getItemFromBlock(net.minecraft.block.Block.getBlockFromName("create:placard")));
        for (String d : DYES) if (!d.equals("white")) CreateDeco.ore("createdecoPlacard", itemOf(d + "_placard"));
        for (String m : COIN_METALS) CreateDeco.ore("coin" + camel(m), itemOf(m + "_coin"));
    }

    static String camel(String s) {
        StringBuilder b = new StringBuilder();
        for (String p : s.split("_")) b.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
        return b.toString();
    }

    public static BlockRenderLayer layerOf(String name) {
        if (name.contains("catwalk") || name.contains("support")) return BlockRenderLayer.TRANSLUCENT;
        return BlockRenderLayer.CUTOUT_MIPPED;
    }

}
