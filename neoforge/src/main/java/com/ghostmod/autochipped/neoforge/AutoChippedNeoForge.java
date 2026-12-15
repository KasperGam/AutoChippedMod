package com.ghostmod.autochipped.neoforge;

import net.neoforged.fml.common.Mod;

import com.ghostmod.autochipped.AutoChipped;

@Mod(AutoChipped.MOD_ID)
public final class AutoChippedNeoForge {
    public AutoChippedNeoForge() {
        // Run our common setup.
        AutoChipped.init();
    }
}
