package com.juan.notepadmod;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import java.util.ArrayList;
import java.util.List;

public class StringUtils {

    public static final char[] FILTER_CHARS = new char[] { '\r', '\f' };
    private static FontRenderer fontRenderer = Minecraft.getMinecraft().fontRenderer;

    public static List<String> wrapToWidth(String str, int wrapWidth) {
        List<String> strings = new ArrayList<String>();
        String[] paragraphs = str.split("\n", -1);
        for (int p = 0; p < paragraphs.length; p++) {
            String paragraph = paragraphs[p];
            if (paragraph.isEmpty()) {
                strings.add("");
                continue;
            }
            String remaining = paragraph;
            while (!remaining.isEmpty()) {
                String line = fontRenderer.trimStringToWidth(remaining, wrapWidth);
                if (line.length() == remaining.length()) {
                    strings.add(remaining);
                    break;
                }
                // try to break at last space
                int breakPoint = line.lastIndexOf(' ');
                if (breakPoint > 0) {
                    strings.add(remaining.substring(0, breakPoint));
                    remaining = remaining.substring(breakPoint + 1);
                } else {
                    // no space found, hard break
                    strings.add(line);
                    remaining = remaining.substring(line.length());
                }
            }
        }
        if (strings.isEmpty()) strings.add("");
        return strings;
    }

    public static List<WrappedString> wrapToWidthWithIndication(String str, int wrapWidth) {
        List<WrappedString> strings = new ArrayList<WrappedString>();
        String[] paragraphs = str.split("\n", -1);
        for (int p = 0; p < paragraphs.length; p++) {
            String paragraph = paragraphs[p];
            if (paragraph.isEmpty()) {
                strings.add(new WrappedString("", false));
                continue;
            }
            String remaining = paragraph;
            while (!remaining.isEmpty()) {
                String line = fontRenderer.trimStringToWidth(remaining, wrapWidth);
                if (line.length() == remaining.length()) {
                    strings.add(new WrappedString(remaining, false));
                    break;
                }
                int breakPoint = line.lastIndexOf(' ');
                if (breakPoint > 0) {
                    strings.add(new WrappedString(remaining.substring(0, breakPoint), true));
                    remaining = remaining.substring(breakPoint + 1);
                } else {
                    // no space, hard break
                    strings.add(new WrappedString(line, true));
                    remaining = remaining.substring(line.length());
                }
            }
        }
        if (strings.isEmpty()) strings.add(new WrappedString("", false));
        return strings;
    }

    public static String filter(String s) {
        String filtered = s.replace(String.valueOf('\t'), "    ");
        for (char c : FILTER_CHARS) {
            filtered = filtered.replace(String.valueOf(c), "");
        }
        return filtered;
    }
    public static String insertStringAt(String insert, String insertTo, int pos) {
        return insertTo.substring(0, pos) + insert + insertTo.substring(pos);
    }
}
