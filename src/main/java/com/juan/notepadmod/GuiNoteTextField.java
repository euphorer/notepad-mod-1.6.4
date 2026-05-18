package com.juan.notepadmod;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

public class GuiNoteTextField extends Gui {

    private final FontRenderer fontRenderer;
    private final java.util.Deque<String> undoStack = new java.util.ArrayDeque<String>();
    private final java.util.Deque<String> redoStack = new java.util.ArrayDeque<String>();
    public int xPosition;
    public int yPosition;
    public int width;
    public int height;
    private int margin;
    private String text = "";
    private int cursorCounter;
    private boolean isFocused = true;
    private boolean canLoseFocus = true;
    private int cursorPos = 0;
    private int selectionPos = -1;
    private int topVisibleLine = 0;
    private int bottomVisibleLine = 0;
    private int maxVisibleLines;
    private int wrapWidth;

    public GuiNoteTextField(FontRenderer fontRenderer, int x, int y, int width, int height, int margin) {
        this.fontRenderer = fontRenderer;
        this.xPosition = x;
        this.yPosition = y;
        this.width = width;
        this.height = height;
        this.margin = margin;
        this.maxVisibleLines = MathHelper.floor_double((height - (margin * 2)) / fontRenderer.FONT_HEIGHT) - 1;
        this.wrapWidth = width - (margin * 2);
    }

    public String getText() {
        return text;
    }

    public void setText(String newText) {
        text = newText == null ? "" : newText;
        updateVisibleLines();
    }

    public void setFocused(boolean focused) {
        if (focused && !isFocused) cursorCounter = 0;
        isFocused = focused;
    }

    public boolean isFocused() {
        return isFocused;
    }

    public void updateScreen() {
        cursorCounter++;
    }

    // --- Line helpers ---

    public List<String> toLines() {
        return StringUtils.wrapToWidth(text, wrapWidth);
    }

    public List<WrappedString> toLinesWithIndication() {
        return StringUtils.wrapToWidthWithIndication(text, wrapWidth);
    }

    public String getLine(int line) {
        List<String> lines = toLines();
        return (line >= 0 && line < lines.size()) ? lines.get(line) : getFinalLine();
    }

    public String getFinalLine() {
        List<String> lines = toLines();
        return lines.isEmpty() ? "" : lines.get(lines.size() - 1);
    }

    public String getCurrentLine() {
        return getLine(getCursorY());
    }

    public int getFinalLineIndex() {
        return Math.max(0, toLines().size() - 1);
    }

    public List<String> getVisibleLines() {
        List<String> lines = toLines();
        List<String> visible = new ArrayList<String>();
        for (int i = topVisibleLine; i <= bottomVisibleLine; i++) {
            if (i < lines.size()) visible.add(lines.get(i));
        }
        return visible;
    }

    // --- Cursor position ---

    private int getCursorY(int pos) {
        List<WrappedString> lines = toLinesWithIndication();
        int count = 0;
        for (int i = 0; i < lines.size(); i++) {
            WrappedString line = lines.get(i);
            count += line.getText().length();
            if (!line.isWrapped()) count++;
            if (count > pos) return i;
        }
        return getFinalLineIndex();
    }

    private int getCursorY() {
        return getCursorY(cursorPos);
    }
    private int getCursorX(int pos) {
        List<WrappedString> lines = toLinesWithIndication();
        int y = getCursorY(pos);
        int count = 0;
        for (int i = 0; i < y; i++) {
            if (i < lines.size()) {
                WrappedString line = lines.get(i);
                count += line.getText().length();
                if (!line.isWrapped()) count++;
            }
        }
        if (y > 0 && y < lines.size() && lines.get(y).isWrapped()) {
            count--;
        }
        return pos - count;
    }

    private int getCursorX() {
        return getCursorX(cursorPos);
    }

    private int countCharacters(int maxLineIndex) {
        List<WrappedString> lines = toLinesWithIndication();
        int count = 0;
        for (int i = 0; i < maxLineIndex; i++) {
            WrappedString line = lines.get(i);
            count += line.getText().length();
            if (!line.isWrapped()) count++;
        }
        return count;
    }

    private void setCursorPos(int pos) {
        cursorPos = MathHelper.clamp_int(pos, 0, text.length());
        if (getCursorY() > bottomVisibleLine) incrementVisibleLines();
        else if (getCursorY() < topVisibleLine) decrementVisibleLines();
    }

    private void moveCursorPosBy(int amount) {
        setCursorPos(cursorPos + amount);
    }

    public int getCursorWidth() {
        String line = getCurrentLine();
        return fontRenderer.getStringWidth(line.substring(0, MathHelper.clamp_int(getCursorX(), 0, line.length())));
    }

    public boolean cursorIsValid() {
        int y = getCursorY();
        return y >= topVisibleLine && y <= bottomVisibleLine;
    }

    public int getRenderSafeCursorY() {
        return getCursorY() - topVisibleLine;
    }

    // --- Scrolling ---

    public int getVisibleLineCount() {
        return bottomVisibleLine - topVisibleLine + 1;
    }

    public void updateVisibleLines() {
        while (getVisibleLineCount() <= maxVisibleLines && bottomVisibleLine < getFinalLineIndex()) {
            bottomVisibleLine++;
        }
    }

    public boolean needsScrollBar() {
        return toLines().size() > getVisibleLineCount();
    }

    private void incrementVisibleLines() {
        if (bottomVisibleLine < getFinalLineIndex()) {
            topVisibleLine++;
            bottomVisibleLine++;
        }
    }

    private void decrementVisibleLines() {
        if (topVisibleLine > 0) {
            topVisibleLine--;
            bottomVisibleLine--;
        }
    }

    // --- Movement ---

    private boolean atBeginningOfNote() { return cursorPos == 0; }
    private boolean atEndOfNote() { return cursorPos >= text.length(); }

    private void moveRight() {
        if (!atEndOfNote()) moveCursorPosBy(1);
    }

    private void moveLeft() {
        if (!atBeginningOfNote()) moveCursorPosBy(-1);
    }

    private void moveUp() {
        int w = getCursorWidth();
        int y = getCursorY();
        while (cursorPos > 0 && (getCursorY() == y || getCursorWidth() > w)) moveLeft();
    }

    private void moveDown() {
        int w = getCursorWidth();
        int y = getCursorY();
        while (cursorPos < text.length() && (getCursorY() == y || getCursorWidth() < w)) moveRight();
    }

    private void moveToPrevWord() {
        if (atBeginningOfNote()) return;
        // skip spaces
        while (!atBeginningOfNote() && text.charAt(cursorPos - 1) == ' ') moveLeft();
        // skip word characters
        while (!atBeginningOfNote() && text.charAt(cursorPos - 1) != ' ' && text.charAt(cursorPos - 1) != '\n') moveLeft();
    }

    private void moveToNextWord() {
        if (atEndOfNote()) return;
        // skip word characters
        while (!atEndOfNote() && text.charAt(cursorPos) != ' ' && text.charAt(cursorPos) != '\n') moveRight();
        // skip spaces
        while (!atEndOfNote() && text.charAt(cursorPos) == ' ') moveRight();
    }

    // --- Selection ---

    private int getSelectionDifference() {
        return selectionPos > -1 ? cursorPos - selectionPos : 0;
    }

    private int getSelectionStart() {
        if (selectionPos > -1) {
            return Math.min(cursorPos, selectionPos);
        }
        return -1;
    }

    private int getSelectionEnd() {
        if (selectionPos > -1) {
            return Math.max(cursorPos, selectionPos);
        }
        return -1;
    }

    private String getSelectedText() {
        if (getSelectionStart() >= 0 && getSelectionEnd() >= 0) {
            return text.substring(getSelectionStart(), getSelectionEnd());
        }
        return "";
    }

    private void updateSelectionPos() {
        if (GuiScreen.isShiftKeyDown()) {
            if (selectionPos < 0) selectionPos = cursorPos;
        } else {
            selectionPos = -1;
        }
    }

    private boolean isInSelection(int pos) {
        return selectionPos > -1 && pos >= getSelectionStart() && pos <= getSelectionEnd();
    }

    private boolean hasSelectionOnLine(int line) {
        if (selectionPos > -1) {
            List<WrappedString> lines = toLinesWithIndication();
            int count = 0;
            for (int i = 0; i <= line; i++) {
                WrappedString w = lines.get(i);
                for (int j = 0; j < w.getText().length(); j++) {
                    count++;
                    if (line == i && isInSelection(count)) return true;
                }
                if (!w.isWrapped()) count++;
            }
        }
        return false;
    }

    // --- Editing ---

    public void insert(String newText) {
        if (selectionPos > -1) deleteSelectedText();
        String finalText = StringUtils.insertStringAt(newText, text, cursorPos);
        setText(finalText);
        moveCursorPosBy(newText.length());
    }

    private void insertNewLine() {
        insert(String.valueOf('\n'));
    }

    private void deleteNext() {
        pushUndo();
        if (!atEndOfNote() && !text.isEmpty()) {
            StringBuilder sb = new StringBuilder(text);
            sb.deleteCharAt(cursorPos);
            setText(sb.toString());
        }
    }

    private void deletePrev() {
        pushUndo();
        if (!atBeginningOfNote() && !text.isEmpty()) {
            cursorPos--;
            StringBuilder sb = new StringBuilder(text);
            sb.deleteCharAt(cursorPos);
            setText(sb.toString());
        }
    }

    private void deletePrevWord() {
        if (!atBeginningOfNote()) {
            char prev = text.charAt(cursorPos - 1);
            if (prev == ' ') {
                while (prev == ' ') {
                    deletePrev();
                    if (atBeginningOfNote()) return;
                    prev = text.charAt(cursorPos - 1);
                }
            } else {
                while (prev != ' ' && prev != '\n') {
                    deletePrev();
                    if (atBeginningOfNote()) return;
                    prev = text.charAt(cursorPos - 1);
                }
            }
        }
    }

    private void deleteNextWord() {
        if (!atEndOfNote()) {
            char next = text.charAt(cursorPos);
            if (next == ' ') {
                while (next == ' ') {
                    deleteNext();
                    if (atEndOfNote()) return;
                    next = text.charAt(cursorPos);
                }
            } else {
                while (next != ' ' && next != '\n') {
                    deleteNext();
                    if (atEndOfNote()) return;
                    next = text.charAt(cursorPos);
                }
            }
        }
    }

    private void deleteSelectedText() {
        if (selectionPos < 0) return;
        pushUndo();
        int start = getSelectionStart();
        int end = getSelectionEnd();
        text = text.substring(0, start) + text.substring(end);
        cursorPos = start;
        selectionPos = -1;
        setText(text);
    }

    // --- Input handling ---

    public void keyTyped(char typedChar, int keyCode) {
        if (!isFocused) return;

        if (isKeyComboCtrlC(keyCode)) {
            GuiScreen.setClipboardString(getSelectedText());
        } else if (isKeyComboCtrlV(keyCode)) {
            insert(GuiScreen.getClipboardString());
        } else if (isKeyComboCtrlA(keyCode)) {
            selectionPos = 0;
            setCursorPos(text.length());
        } else if (isKeyComboCtrlX(keyCode)) {
            GuiScreen.setClipboardString(getSelectedText());
            deleteSelectedText();
        } else if (isKeyComboCtrlZ(keyCode)) {
            if (!undoStack.isEmpty()) {
                redoStack.push(text);
                text = undoStack.pop();
                cursorPos = MathHelper.clamp_int(cursorPos, 0, text.length());
                selectionPos = -1;
                updateVisibleLines();
            }
        } else if (isKeyComboCtrlY(keyCode)) {
            if (!redoStack.isEmpty()) {
                undoStack.push(text);
                text = redoStack.pop();
                cursorPos = MathHelper.clamp_int(cursorPos, 0, text.length());
                selectionPos = -1;
                updateVisibleLines();
            }
        } else if (isKeyComboCtrlBack(keyCode)) {
            deletePrevWord();
        } else {
            switch (keyCode) {
                case Keyboard.KEY_BACK:
                    if (selectionPos > -1) deleteSelectedText();
                    else deletePrev();
                    break;
                case Keyboard.KEY_DELETE:
                    if (selectionPos > -1) deleteSelectedText();
                    else deleteNext();
                    break;
                case Keyboard.KEY_RETURN:
                case Keyboard.KEY_NUMPADENTER:
                    insertNewLine();
                    break;
                case Keyboard.KEY_HOME:
                    updateSelectionPos();
                    setCursorPos(0);
                    break;
                case Keyboard.KEY_END:
                    updateSelectionPos();
                    setCursorPos(text.length());
                    break;
                case Keyboard.KEY_UP:
                    updateSelectionPos();
                    moveUp();
                    break;
                case Keyboard.KEY_DOWN:
                    updateSelectionPos();
                    moveDown();
                    break;
                case Keyboard.KEY_LEFT:
                    if (GuiScreen.isShiftKeyDown()) {
                        if (selectionPos < 0) selectionPos = cursorPos;
                    } else {
                        if (selectionPos > -1) {
                            setCursorPos(getSelectionStart());
                            selectionPos = -1;
                            break;
                        }
                        selectionPos = -1;
                    }
                    if (GuiScreen.isCtrlKeyDown()) {
                        moveToPrevWord();
                    } else {
                        moveLeft();
                    }
                    break;
                case Keyboard.KEY_RIGHT:
                    if (GuiScreen.isShiftKeyDown()) {
                        if (selectionPos < 0) selectionPos = cursorPos;
                    } else {
                        if (selectionPos > -1) {
                            setCursorPos(getSelectionEnd());
                            selectionPos = -1;
                            break;
                        }
                        selectionPos = -1;
                    }
                    if (GuiScreen.isCtrlKeyDown()) {
                        moveToNextWord();
                    } else {
                        moveRight();
                    }
                    break;
                default:
                    if (isValidChar(typedChar)) insert(Character.toString(typedChar));
                    break;
            }
        }

        updateVisibleLines();
    }

    private boolean isValidChar(char c) {
        return c >= 32 && c != 127;
    }

    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        boolean within = isWithinBounds(mouseX, mouseY);
        if (canLoseFocus) setFocused(within);

        if (isFocused && within && mouseButton == 0) {
            int relX = mouseX - xPosition - margin;
            int relY = mouseY - yPosition - margin;
            int y = MathHelper.clamp_int((relY / fontRenderer.FONT_HEIGHT) + topVisibleLine, 0, getFinalLineIndex());
            int x = fontRenderer.trimStringToWidth(getLine(y), relX).length();
            setCursorPos(countCharacters(y) + x);
            selectionPos = -1;
        }
    }

    public void mouseReleased(int mouseX, int mouseY, int state) {
        boolean within = isWithinBounds(mouseX, mouseY);
        if (canLoseFocus) setFocused(within);

        if (isFocused && within && state == 0) {
            int relX = mouseX - xPosition - margin;
            int relY = mouseY - yPosition - margin;
            int y = MathHelper.clamp_int((relY / fontRenderer.FONT_HEIGHT) + topVisibleLine, 0, getFinalLineIndex());
            int x = fontRenderer.trimStringToWidth(getLine(y), relX).length();
            int pos = MathHelper.clamp_int(countCharacters(y) + x, 0, text.length());
            if (pos != cursorPos) {
                selectionPos = cursorPos;
                setCursorPos(pos);
            } else {
                selectionPos = -1;
            }
        }
    }

    public void handleMouseInput() {
        int scroll = Mouse.getEventDWheel();
        if (scroll < 0) incrementVisibleLines();
        else if (scroll > 0) decrementVisibleLines();
    }

    public boolean isWithinBounds(int mouseX, int mouseY) {
        return mouseX >= xPosition && mouseX < xPosition + width
                && mouseY >= yPosition && mouseY < yPosition + height;
    }

    // --- Rendering ---

    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawRect(xPosition, yPosition, xPosition + width, yPosition + height, 0x80000000);
        renderVisibleText();
        renderCursor();
        renderScrollBar();
    }

    private void renderVisibleText() {
        int renderY = yPosition + margin;
        int y = topVisibleLine;
        for (String line : getVisibleLines()) {
            fontRenderer.drawStringWithShadow(line, xPosition + margin, renderY, 0xFFFFFF);
            renderSelectionBox(y, renderY, line);
            renderY += fontRenderer.FONT_HEIGHT;
            y++;
        }
    }

    private void renderCursor() {
        if (isFocused && cursorCounter / 6 % 2 == 0 && cursorIsValid()) {
            String line = getCurrentLine();
            int renderCursorX = xPosition + margin + fontRenderer.getStringWidth(
                    line.substring(0, MathHelper.clamp_int(getCursorX(), 0, line.length())));
            int renderCursorY = yPosition + margin + (getRenderSafeCursorY() * fontRenderer.FONT_HEIGHT);
            drawRect(renderCursorX, renderCursorY - 1, renderCursorX + 1, renderCursorY + fontRenderer.FONT_HEIGHT + 1, -3092272);
        }
    }

    private void renderScrollBar() {
        if (needsScrollBar()) {
            List<String> lines = toLines();
            int effectiveHeight = height - (margin / 2);
            int scrollBarHeight = MathHelper.floor_double(effectiveHeight * ((double) getVisibleLineCount() / lines.size()));
            int scrollBarTop = yPosition + (margin / 4) + MathHelper.floor_double(((double) topVisibleLine / lines.size()) * effectiveHeight);
            int diff = (scrollBarTop + scrollBarHeight) - (yPosition + height);
            if (diff > 0) scrollBarTop -= diff;
            drawRect(xPosition + width - (margin * 3 / 4), scrollBarTop, xPosition + width - (margin / 4), scrollBarTop + scrollBarHeight, -3092272);
        }
    }

    private void renderSelectionBox(int y, int renderY, String line) {
        if (hasSelectionOnLine(y)) {
            String absoluteLine = getLine(y);
            List<WrappedString> lines = toLinesWithIndication();
            int count = 0;
            for (int i = 0; i < y; i++) {
                WrappedString w = lines.get(i);
                count += w.getText().length();
                if (!w.isWrapped()) count++;
            }

            int start = getSelectionStart() - count;
            if (start < 0) start = 0;
            int end = getSelectionEnd() - count;
            if (end > line.length()) end = line.length();

            if (start >= end) return;

            int startX = xPosition + margin + fontRenderer.getStringWidth(absoluteLine.substring(0, start));
            int endX = xPosition + margin + fontRenderer.getStringWidth(absoluteLine.substring(0, end));
            drawSelectionBox(startX, renderY, endX, renderY + fontRenderer.FONT_HEIGHT);
        }
    }

    private void drawSelectionBox(int startX, int startY, int endX, int endY) {
        Tessellator tessellator = Tessellator.instance;
        GL11.glColor4f(0.0F, 0.0F, 255.0F, 255.0F);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glLogicOp(GL11.GL_OR_REVERSE);
        tessellator.startDrawingQuads();
        tessellator.addVertex(startX, endY, 0.0D);
        tessellator.addVertex(endX, endY, 0.0D);
        tessellator.addVertex(endX, startY, 0.0D);
        tessellator.addVertex(startX, startY, 0.0D);
        tessellator.draw();
        GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    // --- Key combos ---

    public static boolean isAltKeyDown() {
        return Keyboard.isKeyDown(56) || Keyboard.isKeyDown(184);
    }

    public boolean isKeyComboCtrlBack(int keyCode) {
        return keyCode == Keyboard.KEY_BACK && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    public static boolean isKeyComboCtrlX(int keyID) {
        return keyID == 45 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    public static boolean isKeyComboCtrlV(int keyID) {
        return keyID == 47 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    public static boolean isKeyComboCtrlC(int keyID) {
        return keyID == 46 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    public static boolean isKeyComboCtrlA(int keyID) {
        return keyID == 30 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }
    public static boolean isKeyComboCtrlZ(int keyID) {
        return keyID == 44 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    public static boolean isKeyComboCtrlY(int keyID) {
        return keyID == 21 && GuiScreen.isCtrlKeyDown() && !GuiScreen.isShiftKeyDown() && !isAltKeyDown();
    }

    private void pushUndo() {
        undoStack.push(text);
        redoStack.clear();
    }
}