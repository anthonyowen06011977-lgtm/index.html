package org.cosmiccuriosity.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.widget.*;
import android.view.*;
public final class MainActivity extends Activity {
 private final String[][] cards = {
 {"Observation","Separate what you observe from what you infer. Write both down before drawing a conclusion."},
 {"Learning","After reading, close the material and try explaining its central idea in your own words."},
 {"Systems","When examining a system, identify its inputs, outputs and feedback loops."}
 };
 private int index; private SharedPreferences prefs; private TextView title, body; private Button save;
 @Override public void onCreate(Bundle state) {
 super.onCreate(state); prefs=getSharedPreferences("library",MODE_PRIVATE);
 index=Math.floorMod(prefs.getInt("index",0),cards.length);
 LinearLayout layout=new LinearLayout(this); layout.setOrientation(LinearLayout.VERTICAL); layout.setPadding(32,64,32,32);
 title=new TextView(this); title.setTextSize(28); layout.addView(title);
 body=new TextView(this); body.setTextSize(20); layout.addView(body,new LinearLayout.LayoutParams(-1,0,1));
 TextView source=new TextView(this); source.setText("Source: original Cosmic Curiosity editorial sample"); layout.addView(source);
 save=new Button(this); save.setOnClickListener(v->{String key="saved_"+index; prefs.edit().putBoolean(key,!prefs.getBoolean(key,false)).apply(); render();}); layout.addView(save);
 Button next=new Button(this); next.setText("Next idea"); next.setOnClickListener(v->{index=(index+1)%cards.length; prefs.edit().putInt("index",index).apply(); render();}); layout.addView(next);
 setContentView(layout); render();
 }
 private void render(){title.setText(cards[index][0]);body.setText(cards[index][1]);save.setText(prefs.getBoolean("saved_"+index,false)?"Remove bookmark":"Bookmark");}
}
