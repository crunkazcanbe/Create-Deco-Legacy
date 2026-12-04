package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockPane;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

/** metal bars + bar panels ("overlay"): iron-bars logic, Create Deco multipart models */
public class DBars extends BlockPane {
    public DBars() {
        super(Material.IRON, true);
        DBase.metalProps(this);
        this.setSoundType(SoundType.METAL);
    }
}
