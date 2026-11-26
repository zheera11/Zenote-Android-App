package com.example.noteapp.Model;

import android.graphics.drawable.Drawable;

public class NoteModel {

    private int id;
    private String title;
    private String description;
    private String note_type;
    private int color;


    public NoteModel() {
    }


    public NoteModel(String title, String description,String note_type, int color) {
        this.title = title;
        this.description = description;
        this.note_type = note_type;
        this.color = color;
    }

    public NoteModel(int id, String title, String description, String note_type, int color) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.note_type = note_type;
        this.color = color;
    }

    public int getId() {

        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public String getNote_type() {
        return note_type;
    }

    public void setNote_type(String note_type) {
        this.note_type = note_type;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
