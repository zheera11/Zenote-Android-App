package com.example.noteapp.Database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.noteapp.Model.NoteModel;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "notes.db";
    public static final int DATABASE_VERSION = 2;

    public DatabaseHelper(@Nullable Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
       String sql_create_table = "CREATE TABLE my_notes(id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT, description TEXT, note_type TEXT, color INTEGER)";
       db.execSQL(sql_create_table);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE my_notes ADD COLUMN note_type TEXT");
            // Set a default value for existing rows to prevent nulls
            db.execSQL("UPDATE my_notes SET note_type = 'Normal note' WHERE note_type IS NULL");
        }
    }

    public long add_note(NoteModel note){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        // If we are undoing a delete, we might already have an ID. 
        // We try to preserve it to keep the original list order.
        if (note.getId() > 0) {
            values.put("id", note.getId());
        }
        values.put("title", note.getTitle());
        values.put("description", note.getDescription());
        values.put("note_type", note.getNote_type());
        values.put("color", note.getColor());

        return db.insert("my_notes", null, values);
    }

    public List<NoteModel> get_all_notes(){
        List<NoteModel> notes = new ArrayList<NoteModel>();
        SQLiteDatabase db = this.getReadableDatabase();
        String sql_select_all = "SELECT * FROM my_notes";
        Cursor cursor = db.rawQuery(sql_select_all, null);

        if(cursor != null) {
            if(cursor.moveToFirst()){
                do{
                  NoteModel note = new NoteModel();
                  note.setId(cursor.getInt(0));
                  note.setTitle(cursor.getString(1));
                  note.setDescription(cursor.getString(2));
                  note.setNote_type(cursor.getString(3));
                  note.setColor(cursor.getInt(4));
                  notes.add(note);
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return notes;
    }

    public void delete_note(int id){
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("my_notes", "id = ?", new String[]{String.valueOf(id)});
    }

    public void update_note(NoteModel note){
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("title", note.getTitle());
        values.put("description", note.getDescription());
        values.put("note_type", note.getNote_type());
        values.put("color", note.getColor());

        db.update("my_notes", values, "id = ?" , new String[]{String.valueOf(note.getId())} );
    }


}
