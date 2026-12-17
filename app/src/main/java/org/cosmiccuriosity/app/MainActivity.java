package org.cosmiccuriosity.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.speech.tts.TextToSpeech;
import android.widget.*;
import android.view.*;
import java.util.*;

public final class MainActivity extends Activity {
    private Library library;
    private SharedPreferences prefs;
    private LinearLayout layout;
    private TextView title, body, source;
    private Button save, speak, next, related;
    private CheckBox brief, favorites;
    private EditText search;
    private TextToSpeech speech;
    private boolean voiceReady;
    private String current;
    private List<String> ids;

    private Button button(String label, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setOnClickListener(v -> action.run());
        layout.addView(b);
        return b;
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        library = new Library(this);
        prefs = getSharedPreferences("library", MODE_PRIVATE);
        ScrollView scroll = new ScrollView(this);
        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40,80,40,64);
        scroll.addView(layout);
        search = new EditText(this);
        search.setHint("Search ideas");
        search.setSingleLine();
        search.setSaveEnabled(false);
        layout.addView(search);
        button("Search", () -> render(null));
        favorites = new CheckBox(this);
        favorites.setText("Bookmarks only");
        favorites.setSaveEnabled(false);
        favorites.setOnClickListener(v -> render(null));
        layout.addView(favorites);
        brief = new CheckBox(this);
        brief.setText("Short summaries");
        brief.setChecked(prefs.getBoolean("brief",false));
        brief.setOnClickListener(v -> {
            prefs.edit().putBoolean("brief",brief.isChecked()).apply();
            render(current);
        });
        layout.addView(brief);
        title = new TextView(this);
        title.setTextSize(28);
        layout.addView(title);
        body = new TextView(this);
        body.setTextSize(19);
        layout.addView(body);
        source = new TextView(this);
        layout.addView(source);
        save = button("Bookmark", () -> {
            library.toggle(current);
            render(current);
        });
        next = button("Next idea", () -> render(ids.get((ids.indexOf(current)+1)%ids.size())));
        related = button("Related idea", () -> {
            favorites.setChecked(false);
            search.setText("");
            render(library.related(current));
        });
        speak = button("Read aloud", this::narrate);
        setContentView(scroll);
        String[] legacy = {"observation","learning","systems"};
        render(prefs.getString("current",legacy[Math.floorMod(prefs.getInt("index",0),3)]));
    }

    private void render(String preferred) {
        if (speech != null) speech.stop();
        ids = library.find(search.getText().toString().trim(), favorites.isChecked());
        current = ids.contains(preferred) ? preferred : ids.isEmpty() ? null : ids.get(0);
        for (Button b : new Button[]{save,next,related,speak}) b.setEnabled(current != null);
        if (current == null) {
            title.setText("No ideas found");
            body.setText("");
            source.setText("");
            return;
        }
        prefs.edit().putString("current",current).apply();
        try (Cursor row = library.getReadableDatabase().rawQuery(
                "SELECT title,body,summary,source,saved FROM cards WHERE id=?",new String[]{current})) {
            row.moveToFirst();
            title.setText(row.getString(0));
            body.setText(row.getString(brief.isChecked()?2:1));
            source.setText(row.getString(3));
            save.setText(row.getInt(4)==1 ? "Remove bookmark" : "Bookmark");
        }
        related.setEnabled(library.related(current)!=null);
    }

    private void narrate() {
        if (speech != null) {
            if (voiceReady) speakCurrent();
            return;
        }
        speech = new TextToSpeech(this, status -> runOnUiThread(() -> {
            if (speech == null || isDestroyed()) return;
            if (status == TextToSpeech.SUCCESS && speech.getVoices()!=null) {
                for (android.speech.tts.Voice v : speech.getVoices()) {
                    if ("en".equals(v.getLocale().getLanguage()) && !v.isNetworkConnectionRequired()
                            && !v.getFeatures().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
                            && speech.setVoice(v)==TextToSpeech.SUCCESS) {
                        voiceReady = true;
                        speakCurrent();
                        return;
                    }
                }
            }
            speech.shutdown();
            speech = null;
            Toast.makeText(this,"Install an offline English voice to listen",Toast.LENGTH_LONG).show();
        }));
    }

    private void speakCurrent() {
        if (current != null) speech.speak(body.getText(),TextToSpeech.QUEUE_FLUSH,null,current);
    }

    @Override protected void onDestroy() {
        if (speech != null) speech.shutdown();
        speech = null;
        library.close();
        super.onDestroy();
    }
}
