package com.example.mctierengine;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;

@Mod("mctier_engine")
public class ExampleMod {
    public ExampleMod(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(EventHandler.class);
    }
}