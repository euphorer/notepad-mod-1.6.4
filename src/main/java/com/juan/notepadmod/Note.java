package com.juan.notepadmod;

import net.minecraft.client.Minecraft;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Note {

    private String title;
    private String text;
    private File saveFile;

    private static File getNotesDir() {
        File dir = new File(Minecraft.getMinecraft().mcDataDir, "notes");
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    public Note(String title, String text) {
        this.title = title;
        this.text = text;
        this.saveFile = new File(getNotesDir(), title + ".txt");
    }

    public Note(File file) {
        this.saveFile = file;
        this.title = file.getName().replace(".txt", "");
        StringBuilder sb = new StringBuilder();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line).append("\n");
            }
            reader.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        this.text = sb.toString();
    }

    public String getTitle() { return title; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public void save() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(saveFile));
            writer.write(text);
            writer.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void delete() {
        saveFile.delete();
    }

    public static List<Note> getAllNotes() {
        List<Note> notes = new ArrayList<Note>();
        File[] files = getNotesDir().listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.getName().endsWith(".txt")) {
                    notes.add(new Note(file));
                }
            }
        }
        return notes;
    }
}