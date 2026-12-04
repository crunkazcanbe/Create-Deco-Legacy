package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.BlockLadder;
import net.minecraft.block.SoundType;

/** metal ladder (iron, industrial iron, zinc) */
public class DLadder extends BlockLadder {
    public DLadder() {
        DBase.metalProps(this);
        this.setHardness(2F);
        this.setSoundType(SoundType.METAL);
    }
}
