package com.github.talrey.createdeco.legacy.block;

import net.minecraft.block.SoundType;
import nl.melonstudios.create.block.BlockPlacard;

/** dyed placard = Create Legacy+'s placard (shows an item, confirms with a redstone pulse) in Create Deco's colours */
public class DPlacard extends BlockPlacard {
    public DPlacard() {
        this.setSoundType(SoundType.METAL);
    }
}
