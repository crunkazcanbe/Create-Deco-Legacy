package com.github.talrey.createdeco.legacy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.melonstudios.melonlib.recipe.Ingredient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;
import nl.melonstudios.create.recipe.server.CuttingRecipes;
import nl.melonstudios.create.recipe.server.PressingRecipes;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

/**
 * Create Deco's non-crafting recipes (assets/createdeco/machine_recipes.json, made by tools/gen_assets.py):
 * stonecutting -> Create Legacy+ mechanical saw (1.12 has no stonecutter; the saw's filter picks the result),
 * create:pressing -> Legacy+ press, smelting -> furnace.
 */
public final class MachineRecipes {
    private MachineRecipes() {}

    public static void load() {
        JsonObject root;
        try (InputStream in = MachineRecipes.class.getResourceAsStream("/assets/createdeco/machine_recipes.json")) {
            root = new JsonParser().parse(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (Exception e) {
            CreateDeco.LOG.error("machine_recipes.json missing", e);
            return;
        }
        int cut = 0, press = 0, smelt = 0, bad = 0;
        for (JsonElement je : root.getAsJsonArray("cutting")) {
            JsonObject r = je.getAsJsonObject();
            Ingredient in = ingredient(r.getAsJsonObject("in"));
            ItemStack out = stack(r.getAsJsonObject("out"));
            if (in == null || out.isEmpty()) { bad++; continue; }
            CuttingRecipes.instance.addRecipe(r.get("id").getAsString(), in, out, 100);
            cut++;
        }
        for (JsonElement je : root.getAsJsonArray("pressing")) {
            JsonObject r = je.getAsJsonObject();
            Ingredient in = ingredient(r.getAsJsonObject("in"));
            ItemStack out = stack(r.getAsJsonObject("out"));
            if (in == null || out.isEmpty()) { bad++; continue; }
            PressingRecipes.instance.addRecipe(r.get("id").getAsString(), in, out);
            press++;
        }
        for (JsonElement je : root.getAsJsonArray("smelting")) {
            JsonObject r = je.getAsJsonObject();
            ItemStack in = stack(r.getAsJsonObject("in"));
            ItemStack out = stack(r.getAsJsonObject("out"));
            if (in.isEmpty() || out.isEmpty()) { bad++; continue; }
            FurnaceRecipes.instance().addSmeltingRecipe(in, out, r.get("xp").getAsFloat());
            smelt++;
        }
        CreateDeco.LOG.info("Create Deco machine recipes: {} saw, {} press, {} furnace ({} unresolved)", cut, press, smelt, bad);
    }

    @Nullable
    static Ingredient ingredient(JsonObject o) {
        if (o.has("ore")) return Ingredient.of(o.get("ore").getAsString());
        ItemStack s = stack(o);
        return s.isEmpty() ? null : Ingredient.of(s, false);
    }

    static ItemStack stack(JsonObject o) {
        if (!o.has("item")) return ItemStack.EMPTY;
        Item i = Item.REGISTRY.getObject(new ResourceLocation(o.get("item").getAsString()));
        if (i == null) { CreateDeco.LOG.warn("Create Deco recipe: unknown item {}", o.get("item").getAsString()); return ItemStack.EMPTY; }
        return new ItemStack(i, o.has("count") ? o.get("count").getAsInt() : 1, o.has("data") ? o.get("data").getAsInt() : 0);
    }
}
