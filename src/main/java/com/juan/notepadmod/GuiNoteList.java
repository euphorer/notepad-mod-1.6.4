package com.juan.notepadmod;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import java.util.List;

public class GuiNoteList extends GuiScreen {

    private List<Note> notes;
    private GuiButton newButton;
    private GuiButton closeButton;
    private static final int ENTRY_HEIGHT = 24;
    private static final int LIST_TOP = 40;

    @Override
    public void initGui() {
        notes = Note.getAllNotes();
        buttonList.clear();
        newButton = new GuiButton(0, width / 2 - 155, height - 30, 150, 20, "New Note");
        closeButton = new GuiButton(1, width / 2 + 5, height - 30, 150, 20, "Close");
        buttonList.add(newButton);
        buttonList.add(closeButton);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == newButton) {
            mc.displayGuiScreen(new GuiEditNote(this, null));
        } else if (button == closeButton) {
            mc.displayGuiScreen(null);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton == 0) {
            for (int i = 0; i < notes.size(); i++) {
                int entryY = LIST_TOP + i * ENTRY_HEIGHT;
                if (mouseX >= width / 2 - 150 && mouseX <= width / 2 + 150
                        && mouseY >= entryY && mouseY <= entryY + ENTRY_HEIGHT - 2) {
                    mc.displayGuiScreen(new GuiEditNote(this, notes.get(i)));
                    return;
                }
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, "Notes", width / 2, 15, 0xFFFFFF);

        if (notes.isEmpty()) {
            drawCenteredString(fontRenderer, "No notes yet.", width / 2, height / 2, 0x888888);
        } else {
            for (int i = 0; i < notes.size(); i++) {
                int entryY = LIST_TOP + i * ENTRY_HEIGHT;
                boolean hovered = mouseX >= width / 2 - 150 && mouseX <= width / 2 + 150
                        && mouseY >= entryY && mouseY <= entryY + ENTRY_HEIGHT - 2;
                drawRect(width / 2 - 150, entryY, width / 2 + 150, entryY + ENTRY_HEIGHT - 2,
                        hovered ? 0x80FFFFFF : 0x50000000);
                fontRenderer.drawString(notes.get(i).getTitle(), width / 2 - 144, entryY + 7, 0xFFFFFF);
            }
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() { return true; }
}