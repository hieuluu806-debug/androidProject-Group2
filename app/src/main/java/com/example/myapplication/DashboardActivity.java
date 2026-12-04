package com.example.myapplication;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageButton;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class DashboardActivity extends AppCompatActivity {

    // Đổi tên lớp này nếu Activity Chủ đề của nhóm dùng tên hoặc package khác.
    private static final String TOPIC_ACTIVITY_CLASS_NAME = "com.example.myapplication.TopicActivity";

    private TextView goalProgress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ConstraintLayout dashboard = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(dashboard, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupSearch(dashboard);
        setupBottomNavigation();

        goalProgress = findViewById(R.id.textView2);
        View goalCard = findViewById(R.id.goalCard);
        goalCard.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(DashboardActivity.this, DashboardDailyGoalActivity.class);
                startActivity(intent);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        int savedGoal = DashboardDailyGoalActivity.getSavedGoal(this);
        goalProgress.setText(getString(R.string.daily_goal_progress, 0, savedGoal));
    }

    private void setupBottomNavigation() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_topic) {
                openTopicActivity();
                // Giữ trạng thái tab của dashboard khi quay lại từ màn Chủ đề.
                return false;
            }
            return true;
        });

        View viewAllTopics = findViewById(R.id.viewAllTopics);
        viewAllTopics.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Dùng chung sự kiện chọn tab với thanh điều hướng.
                bottomNavigation.setSelectedItemId(R.id.nav_topic);
            }
        });
    }

    private void openTopicActivity() {
        Intent intent = new Intent();
        intent.setClassName(this, TOPIC_ACTIVITY_CLASS_NAME);

        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            Toast.makeText(this, R.string.topic_activity_unavailable, Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSearch(ConstraintLayout dashboard) {
        AutoCompleteTextView searchBar = findViewById(R.id.searchBar);

        String[] words = {
                "endeavor",
                "energy",
                "enthusiasm",
                "environment",
                "apple",
                "application",
                "banana"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, words);
        searchBar.setAdapter(adapter);
        searchBar.setThreshold(1);
        addClearSearchButton(dashboard, searchBar);
    }

    private void addClearSearchButton(ConstraintLayout dashboard, AutoCompleteTextView searchBar) {
        // Đặt vùng bấm trong suốt trùng với dấu X có sẵn trong ô tìm kiếm.
        AppCompatImageButton clearButton = new AppCompatImageButton(this);
        clearButton.setId(View.generateViewId());
        clearButton.setBackground(null);
        clearButton.setElevation(searchBar.getElevation());
        clearButton.setContentDescription(getString(R.string.clear_search));

        float density = getResources().getDisplayMetrics().density;
        int buttonWidth = Math.round(50 * density);
        ConstraintLayout.LayoutParams buttonLayout = new ConstraintLayout.LayoutParams(buttonWidth, 0);
        buttonLayout.topToTop = R.id.searchBar;
        buttonLayout.bottomToBottom = R.id.searchBar;
        buttonLayout.endToEnd = R.id.searchBar;
        dashboard.addView(clearButton, buttonLayout);

        clearButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                searchBar.setText("");
                searchBar.dismissDropDown();
            }
        });
    }
}
