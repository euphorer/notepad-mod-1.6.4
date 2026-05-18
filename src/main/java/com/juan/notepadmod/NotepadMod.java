package com.juan.notepadmod;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = NotepadMod.MODID, version = NotepadMod.VERSION)
public class NotepadMod {

    public static final String MODID = "notepadmod";
    public static final String VERSION = "1.0";

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        KeyHandler.init();
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {}
}