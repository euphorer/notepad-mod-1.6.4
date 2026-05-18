package com.juan.notepadmod;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class GuiEditNote extends GuiScreen {

    private final GuiScreen parentScreen;
    private Note note;
    private GuiTextField titleField;
    private GuiNoteTextField noteTextField;
    private GuiButton saveButton;
    private GuiButton deleteButton;
    private GuiButton cancelButton;
    private GuiButton confirmYesButton;
    private GuiButton confirmNoButton;
    private final boolean isNew;
    private boolean confirmingDelete = false;

    public GuiEditNote(GuiScreen parentScreen, Note note) {
        this.parentScreen = parentScreen;
        if (note != null) {
            this.note = note;
            this.isNew = false;
        } else {
            this.note = new Note("New Note", "");
            this.isNew = true;
        }
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);

        titleField = new GuiTextField(fontRenderer, width / 2 - 150, 30, 300, 20);
        titleField.setMaxStringLength(64);
        titleField.setText(note.getTitle());
        titleField.setFocused(true);

        noteTextField = new GuiNoteTextField(fontRenderer, width / 2 - 150, 60, 300, height - 100, 5);
        noteTextField.setText(StringUtils.filter(note.getText()));

        int buttonWidth = 94;
        int spacing = 6;
        int startX = width / 2 - (buttonWidth * 3 + spacing * 2) / 2;

        saveButton = new GuiButton(0, startX, height - 30, buttonWidth, 20, "Save");
        deleteButton = new GuiButton(1, startX + buttonWidth + spacing, height - 30, buttonWidth, 20, "Delete");
        cancelButton = new GuiButton(2, startX + (buttonWidth + spacing) * 2, height - 30, buttonWidth, 20, "Cancel");
        confirmYesButton = new GuiButton(3, width / 2 - 100, height - 30, 94, 20, "Yes, delete");
        confirmNoButton = new GuiButton(4, width / 2 + 6, height - 30, 94, 20, "No, keep it");

        if (isNew) deleteButton.enabled = false;

        showNormalButtons();
    }

    private void showNormalButtons() {
        buttonList.clear();
        buttonList.add(saveButton);
        buttonList.add(deleteButton);
        buttonList.add(cancelButton);
        confirmingDelete = false;
    }

    private void showConfirmButtons() {
        buttonList.clear();
        buttonList.add(confirmYesButton);
        buttonList.add(confirmNoButton);
        confirmingDelete = true;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public void updateScreen() {
        titleField.updateCursorCounter();
        noteTextField.updateScreen();
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button == saveButton) {
            note = new Note(titleField.getText(), noteTextField.getText());
            note.save();
            mc.displayGuiScreen(parentScreen);
        } else if (button == deleteButton) {
            showConfirmButtons();
        } else if (button == confirmYesButton) {
            note.delete();
            mc.displayGuiScreen(parentScreen);
        } else if (button == confirmNoButton) {
            showNormalButtons();
        } else if (button == cancelButton) {
            mc.displayGuiScreen(parentScreen);
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (confirmingDelete) return;
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parentScreen);
        } else if (keyCode == Keyboard.KEY_TAB && titleField.isFocused()) {
            titleField.setFocused(false);
            noteTextField.setFocused(true);
        } else if (titleField.isFocused()) {
            titleField.textboxKeyTyped(typedChar, keyCode);
        } else if (noteTextField.isFocused()) {
            noteTextField.keyTyped(typedChar, keyCode);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (!confirmingDelete) {
            titleField.mouseClicked(mouseX, mouseY, mouseButton);
            noteTextField.mouseClicked(mouseX, mouseY, mouseButton);
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRenderer, isNew ? "New Note" : "Edit Note", width / 2, 15, 0xFFFFFF);

        if (!confirmingDelete) {
            titleField.drawTextBox();
            noteTextField.drawScreen(mouseX, mouseY, partialTicks);
        } else {
            drawCenteredString(fontRenderer, "Delete \"" + note.getTitle() + "\"?", width / 2, height / 2, 0xFF5555);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean doesGuiPauseGame() { return true; }
}