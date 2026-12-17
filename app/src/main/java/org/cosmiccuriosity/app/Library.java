package org.cosmiccuriosity.app;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.io.*;
import java.util.*;

final class Library extends SQLiteOpenHelper {
    private final Context context;

    Library(Context context) {
        super(context, "cards.db", null, 1);
        this.context = context;
    }

    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE cards(id TEXT PRIMARY KEY, topic TEXT, title TEXT, source TEXT, body TEXT, summary TEXT, saved INTEGER)");
        try (Reader input = new InputStreamReader(context.getAssets().open("cards.tsv"), "UTF-8")) {
            SharedPreferences legacy = context.getSharedPreferences("library", 0);
            int i = 0;
            for (Card c : Card.read(input)) {
                db.execSQL("INSERT INTO cards VALUES(?,?,?,?,?,?,?)", new Object[]{
                    c.id,c.topic,c.title,c.source,c.body,c.summary,
                    legacy.getBoolean("saved_" + i++, false) ? 1 : 0});
            }
        } catch (IOException e) {
            throw new IllegalStateException("Invalid bundled catalog", e);
        }
    }

    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        throw new IllegalStateException("Migration required");
    }

    List<String> find(String query, boolean favorites) {
        List<String> ids = new ArrayList<>();
        try (Cursor rows = getReadableDatabase().rawQuery(
                "SELECT id FROM cards WHERE saved>=? AND instr(lower(title||' '||body||' '||topic),lower(?))>0 ORDER BY rowid",
                new String[]{favorites ? "1" : "0",query})) {
            while (rows.moveToNext()) ids.add(rows.getString(0));
        }
        return ids;
    }

    String related(String id) {
        try (Cursor row = getReadableDatabase().rawQuery(
                "SELECT id FROM cards WHERE topic=(SELECT topic FROM cards WHERE id=?) AND id<>? ORDER BY rowid LIMIT 1",
                new String[]{id,id})) {
            return row.moveToFirst() ? row.getString(0) : null;
        }
    }

    void toggle(String id) {
        getWritableDatabase().execSQL("UPDATE cards SET saved=1-saved WHERE id=?",new Object[]{id});
    }
}
