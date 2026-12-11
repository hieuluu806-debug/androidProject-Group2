package com.example.myapplication;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.example.myapplication.database.DatabaseHelper;

public class TienDoActivity extends AppCompatActivity {
    private DatabaseHelper db;
    @Override protected void onCreate(Bundle savedInstanceState) { super.onCreate(savedInstanceState); setContentView(R.layout.activity_tien_do); db=new DatabaseHelper(this); showStats(); showTopics(); setupNavigation(); }
    private void showStats() {
        int total=db.countWords(), learned=db.countLearned(), review=db.countReview(); int rate=total==0?0:learned*100/total;
        setStat(R.id.stat_saved,"Đã lưu",total); setStat(R.id.stat_learned,"Đã nhớ",learned); setStat(R.id.stat_review,"Cần ôn",review); setStat(R.id.stat_rate,"Ghi nhớ",rate+"%");
        int goal=getSharedPreferences("vocat_settings",MODE_PRIVATE).getInt("daily_goal",20); int today=Math.min(learned,goal); // Du lieu hoc mau; thay bang so tu hoc trong ngay khi tich hop.
        ((TextView)findViewById(R.id.txt_goal)).setText("Đã học "+today+" / "+goal+" từ"); ProgressBar bar=findViewById(R.id.progress_goal); bar.setMax(100); bar.setProgress(goal==0?0:today*100/goal);
        ((TextView)findViewById(R.id.txt_goal_status)).setText(today>=goal?"🎉 Bạn đã hoàn thành mục tiêu hôm nay!":"Còn "+Math.max(0,goal-today)+" từ để hoàn thành mục tiêu!");
        ProgressChartView chart=findViewById(R.id.chart_view); chart.setValues(db.getSevenDayProgress(),new String[]{"T4","T5","T6","T7","CN","T2","T3"});
        findViewById(R.id.chart_week).setOnClickListener(v->chart.setValues(new int[]{3,5,4,7,6,8,5},new String[]{"T4","T5","T6","T7","CN","T2","T3"}));
        findViewById(R.id.chart_month).setOnClickListener(v->chart.setValues(new int[]{12,18,15,22},new String[]{"T1","T2","T3","T4"}));
    }
    private void setStat(int id,String label,Object value) { View v=findViewById(id); ((TextView)v.findViewById(R.id.stat_label)).setText(label); ((TextView)v.findViewById(R.id.stat_value)).setText(String.valueOf(value)); }
    private void showTopics() {
        LinearLayout box=findViewById(R.id.topic_container); Cursor c=db.getTopicProgress();
        try { while(c.moveToNext()) { String name=c.getString(0); int total=c.getInt(1), learned=c.getInt(2); int percent=total==0?0:learned*100/total;
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.VERTICAL); row.setPadding(4,10,4,10);
            TextView title=new TextView(this); title.setText(name+"     Đã nhớ "+learned+" / "+total+" từ     "+percent+"%"); title.setTextColor(0xFF23443F); title.setTextSize(14); row.addView(title);
            ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setMax(100); progress.setProgress(percent); progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF278F82)); row.addView(progress,new LinearLayout.LayoutParams(-1,12)); box.addView(row);
        }} finally { c.close(); }
    }
    private void setupNavigation() {
        findViewById(R.id.nav_profile).setOnClickListener(v->startActivity(new Intent(this,CaNhanActivity.class)));
        findViewById(R.id.nav_home).setOnClickListener(v->startActivity(new Intent(this,MainActivity.class)));
    }
    @Override protected void onResume(){super.onResume(); if(db!=null){showStats();}}
    @Override protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
