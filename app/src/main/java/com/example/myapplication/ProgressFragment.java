package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ProgressFragment extends Fragment {
    public ProgressFragment() {
        super(R.layout.activity_tien_do);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view != null) loadProgress(view);
    }

    private void loadProgress(View root) {
        List<Vocabulary> words;
        try (VocatDatabaseHelper database = new VocatDatabaseHelper(requireContext())) {
            words = database.getAllVocabulary();
        }
        int learned = 0;
        Map<String, int[]> topics = new LinkedHashMap<>();
        for (Vocabulary word : words) {
            int[] counts = topics.computeIfAbsent(word.getTopic(), key -> new int[2]);
            counts[0]++;
            if (word.isLearned()) {
                learned++;
                counts[1]++;
            }
        }

        int review = words.size() - learned;
        int rate = words.isEmpty() ? 0 : learned * 100 / words.size();
        setStat(root, R.id.stat_saved, String.valueOf(words.size()), "Đã lưu");
        setStat(root, R.id.stat_learned, String.valueOf(learned), "Đã học");
        setStat(root, R.id.stat_review, String.valueOf(review), "Cần ôn");
        setStat(root, R.id.stat_rate, rate + "%", "Hoàn thành");

        int goal = DashboardDailyGoalActivity.getSavedGoal(requireContext());
        ((TextView) root.findViewById(R.id.txt_goal)).setText(
                getString(R.string.daily_goal_progress, Math.min(learned, goal), goal));
        ProgressBar progress = root.findViewById(R.id.progress_goal);
        progress.setMax(Math.max(1, goal));
        progress.setProgress(Math.min(learned, goal));
        ((TextView) root.findViewById(R.id.txt_goal_status)).setText(goal > 0 && learned >= goal
                ? "Bạn đã hoàn thành mục tiêu!"
                : "Tiến độ dựa trên số từ đã đánh dấu là đã học.");

        LinearLayout topicContainer = root.findViewById(R.id.topic_container);
        topicContainer.removeAllViews();
        for (Map.Entry<String, int[]> entry : topics.entrySet()) {
            TextView row = new TextView(requireContext());
            row.setText(entry.getKey() + "   " + entry.getValue()[1] + "/" + entry.getValue()[0] + " đã học");
            row.setTextColor(requireContext().getColor(R.color.vocat_text));
            row.setPadding(8, 12, 8, 12);
            topicContainer.addView(row);
        }
        if (topics.isEmpty()) {
            TextView empty = new TextView(requireContext());
            empty.setText("Chưa có từ vựng để thống kê.");
            empty.setPadding(8, 12, 8, 12);
            topicContainer.addView(empty);
        }
    }

    private void setStat(View root, int containerId, String value, String label) {
        View item = root.findViewById(containerId);
        ((TextView) item.findViewById(R.id.statValue)).setText(value);
        ((TextView) item.findViewById(R.id.statLabel)).setText(label);
    }
}
