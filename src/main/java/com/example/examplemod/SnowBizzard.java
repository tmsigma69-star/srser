package com.example.blizzardmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod(BlizzardMod.MODID)
public class BlizzardMod {
    public static final String MODID = "blizzardmod";

    public BlizzardMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(new BlizzardEvents());
    }
}
