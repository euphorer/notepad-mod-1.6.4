package com.juan.notepadmod;

import cpw.mods.fml.client.registry.KeyBindingRegistry;
import cpw.mods.fml.common.TickType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;
import java.util.EnumSet;

public class KeyHandler extends KeyBindingRegistry.KeyHandler {

    public static KeyBinding keyOpenNotes = new KeyBinding("key.notes.open", Keyboard.KEY_GRAVE);

    public KeyHandler() {
        super(new KeyBinding[]{ keyOpenNotes }, new boolean[]{ false });
    }

    public static void init() {
        KeyBindingRegistry.registerKeyBinding(new KeyHandler());
    }

    @Override
    public String getLabel() { return "NotesKeyHandler"; }

    @Override
    public void keyDown(EnumSet<TickType> types, KeyBinding kb, boolean tickEnd, boolean isRepeat) {
        if (tickEnd && kb == keyOpenNotes) {
            Minecraft.getMinecraft().displayGuiScreen(new GuiNoteList());
        }
    }

    @Override
    public void keyUp(EnumSet<TickType> types, KeyBinding kb, boolean tickEnd) {}

    @Override
    public EnumSet<TickType> ticks() { return EnumSet.of(TickType.CLIENT); }
}