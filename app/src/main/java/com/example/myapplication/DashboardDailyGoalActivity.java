package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class DashboardDailyGoalActivity extends AppCompatActivity {

    private static final String PREFERENCES_NAME = "daily_goal";
    private static final String SAVED_GOAL_KEY = "word_count";
    private static final String DRAFT_GOAL_KEY = "draft_word_count";

    private int wordCount;
    private TextView goalCount;
    private MaterialButton decreaseButton;
    private MaterialButton increaseButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SystemBarStyle lightBars = SystemBarStyle.light(
                Color.TRANSPARENT, getColor(R.color.daily_goal_accent));
        EdgeToEdge.enable(this, lightBars, lightBars);
        setContentView(R.layout.activity_dashboard_daily_goal);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.dailyGoalScreen), (view, insets) -> {
            Insets safeArea = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safeArea.left, safeArea.top, safeArea.right, safeArea.bottom);
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.dailyGoalToolbar);
        toolbar.setNavigationOnClickListener(view -> finish());
        goalCount = findViewById(R.id.dailyGoalCount);
        decreaseButton = findViewById(R.id.decreaseGoalButton);
        increaseButton = findViewById(R.id.increaseGoalButton);
        decreaseButton.setOnClickListener(view -> updateWordCount(wordCount - 1));
        increaseButton.setOnClickListener(view -> updateWordCount(wordCount + 1));
        findViewById(R.id.saveGoalButton).setOnClickListener(view -> {
            goalPreferences(this).edit().putInt(SAVED_GOAL_KEY, wordCount).apply();
            finish();
        });

        updateWordCount(savedInstanceState == null
                ? getSavedGoal(this)
                : savedInstanceState.getInt(DRAFT_GOAL_KEY));
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(DRAFT_GOAL_KEY, wordCount);
    }

    static int getSavedGoal(Context context) {
        return goalPreferences(context).getInt(SAVED_GOAL_KEY, 0);
    }

    private static SharedPreferences goalPreferences(Context context) {
        return context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
    }

    private void updateWordCount(int count) {
        wordCount = count;
        goalCount.setText(getString(R.string.daily_goal_count, wordCount));
        decreaseButton.setEnabled(wordCount > 0);
        increaseButton.setEnabled(wordCount < Integer.MAX_VALUE);
    }
}
