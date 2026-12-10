package com.example.myapplication;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class CaNhanActivity extends AppCompatActivity {
    private android.content.SharedPreferences prefs;
    private TextView timeText,goalText,nameText;
    @Override protected void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); setContentView(R.layout.activity_ca_nhan); prefs=getSharedPreferences("vocat_settings",MODE_PRIVATE); bindViews(); loadSettings(); setupActions(); }
    private void bindViews(){ timeText=findViewById(R.id.btn_reminder_time); goalText=findViewById(R.id.btn_goal); nameText=findViewById(R.id.txt_username); }
    private void loadSettings(){
        nameText.setText(prefs.getString("username","MeoVan99"));
        ((TextView)findViewById(R.id.txt_title)).setText(prefs.getString("badge","🐾 Mèo chăm chỉ"));
        ((Switch)findViewById(R.id.switch_reminder)).setChecked(prefs.getBoolean("reminder",true));
        ((Switch)findViewById(R.id.switch_sound)).setChecked(prefs.getBoolean("sound",true));
        timeText.setText("⏰  Giờ nhắc nhở: "+prefs.getString("reminder_time","20:00"));
        int goal=prefs.getInt("daily_goal",20); goalText.setText("🎯  Mục tiêu mỗi ngày: "+goal+" từ     ›");
        ((RadioGroup)findViewById(R.id.voice_group)).check(prefs.getString("voice","uk").equals("uk")?R.id.voice_uk:R.id.voice_us);
    }
    private void setupActions(){
        ((Switch)findViewById(R.id.switch_reminder)).setOnCheckedChangeListener((b,checked)->prefs.edit().putBoolean("reminder",checked).apply());
        ((Switch)findViewById(R.id.switch_sound)).setOnCheckedChangeListener((b,checked)->prefs.edit().putBoolean("sound",checked).apply());
        timeText.setOnClickListener(v->chooseTime());
        ((RadioGroup)findViewById(R.id.voice_group)).setOnCheckedChangeListener((g,id)->prefs.edit().putString("voice",id==R.id.voice_uk?"uk":"us").apply());
        goalText.setOnClickListener(v->chooseGoal());
        findViewById(R.id.btn_edit_name).setOnClickListener(v->editName());
        findViewById(R.id.btn_rate).setOnClickListener(v->Toast.makeText(this,"Cảm ơn bạn đã quan tâm đến Vocat!",Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_feedback).setOnClickListener(v->feedback());
        findViewById(R.id.btn_about).setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Về Vocat").setMessage("Vocat – Từ điển Anh-Việt\nỨng dụng hỗ trợ lưu trữ, phân loại và ôn tập từ vựng mỗi ngày.").setPositiveButton("Đóng",null).show());
        findViewById(R.id.nav_progress).setOnClickListener(v->startActivity(new android.content.Intent(this,TienDoActivity.class)));
        findViewById(R.id.nav_home).setOnClickListener(v->startActivity(new android.content.Intent(this,MainActivity.class)));
    }
    private void chooseTime(){ String[] t=prefs.getString("reminder_time","20:00").split(":"); int h=Integer.parseInt(t[0]),m=Integer.parseInt(t[1]); new TimePickerDialog(this,(view,hour,minute)->{String value=String.format(java.util.Locale.getDefault(),"%02d:%02d",hour,minute);prefs.edit().putString("reminder_time",value).apply();timeText.setText("⏰  Giờ nhắc nhở: "+value);},h,m,true).show(); }
    private void chooseGoal(){ int current=prefs.getInt("daily_goal",20); SeekBar seek=new SeekBar(this); seek.setMax(99); seek.setProgress(current-1); TextView label=new TextView(this); label.setText("Mục tiêu: "+current+" từ/ngày"); label.setPadding(24,20,24,8); seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int value,boolean user){label.setText("Mục tiêu: "+(value+1)+" từ/ngày");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}}); android.widget.LinearLayout box=new android.widget.LinearLayout(this);box.setPadding(24,8,24,8);box.setOrientation(android.widget.LinearLayout.VERTICAL);box.addView(label);box.addView(seek); new AlertDialog.Builder(this).setTitle("Mục tiêu mỗi ngày").setView(box).setNegativeButton("Hủy",null).setPositiveButton("Lưu",(d,w)->{int goal=seek.getProgress()+1;prefs.edit().putInt("daily_goal",goal).apply();goalText.setText("🎯  Mục tiêu mỗi ngày: "+goal+" từ     ›");}).show(); }
    private void editName(){ EditText input=new EditText(this);input.setSingleLine();input.setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_FLAG_CAP_WORDS);input.setText(nameText.getText());new AlertDialog.Builder(this).setTitle("Tên người dùng").setView(input).setNegativeButton("Hủy",null).setPositiveButton("Lưu",(d,w)->{String name=input.getText().toString().trim();if(!name.isEmpty()){prefs.edit().putString("username",name).apply();nameText.setText(name);}}).show(); }
    private void feedback(){ EditText input=new EditText(this);input.setHint("Nhập góp ý của bạn...");input.setMinLines(3);new AlertDialog.Builder(this).setTitle("Góp ý và phản hồi").setView(input).setNegativeButton("Hủy",null).setPositiveButton("Gửi",(d,w)->Toast.makeText(this,"Cảm ơn bạn đã gửi góp ý!",Toast.LENGTH_SHORT).show()).show(); }
}
