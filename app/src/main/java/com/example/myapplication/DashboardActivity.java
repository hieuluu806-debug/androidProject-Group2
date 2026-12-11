package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.constraintlayout.widget.Group;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    private static final int RECENT_WORD_LIMIT = 5;
    private static final String[] FEATURED_TOPIC_NAMES = {
            "Giao tiếp", "Sức khỏe", "Môi trường", "Kinh doanh"
    };

    private TextView goalProgress;
    private AutoCompleteTextView searchBar;
    private BottomNavigationView bottomNavigation;
    private Group homeContent;
    private View topicsPanel;
    private View progressPanel;
    private View profilePanel;
    private OnBackPressedCallback backToHome;
    private RecyclerView featuredTopics;
    private TextView quickReviewCount;
    private View quickReviewButton;
    private RecyclerView recentWordsView;
    private TextView recentWordsEmpty;
    private List<Vocabulary> allVocabulary = new ArrayList<>();
    private Map<String, Vocabulary> vocabularyBySuggestion = new LinkedHashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ConstraintLayout dashboard = findViewById(R.id.main);
        homeContent = findViewById(R.id.homeContent);
        topicsPanel = findViewById(R.id.topicsPanel);
        progressPanel = findViewById(R.id.progressPanel);
        profilePanel = findViewById(R.id.profilePanel);
        ViewCompat.setOnApplyWindowInsetsListener(dashboard, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupSearch(dashboard);
        setupBottomNavigation();
        showTab(R.id.nav_homeq);

        featuredTopics = findViewById(R.id.featuredTopics);
        featuredTopics.setLayoutManager(new GridLayoutManager(this, FEATURED_TOPIC_NAMES.length));
        setupReviewAndRecentWords();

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
        try (VocatDatabaseHelper database = new VocatDatabaseHelper(this)) {
            List<Vocabulary> vocabulary = database.getAllVocabulary();
            allVocabulary = vocabulary;
            loadSearchSuggestions(vocabulary);
            loadFeaturedTopics(vocabulary);
            loadReviewAndRecentWords(vocabulary);
        }
        int savedGoal = DashboardDailyGoalActivity.getSavedGoal(this);
        int learnedCount = 0;
        for (Vocabulary word : allVocabulary) {
            if (word.isLearned()) learnedCount++;
        }
        int goalProgressCount = Math.min(learnedCount, savedGoal);
        goalProgress.setText(getString(R.string.daily_goal_progress, goalProgressCount, savedGoal));
        TextView goalPercent = findViewById(R.id.txtPercent);
        goalPercent.setText(savedGoal == 0 ? "0%" : (goalProgressCount * 100 / savedGoal) + "%");
    }

    private void setupReviewAndRecentWords() {
        quickReviewCount = findViewById(R.id.txtReviewCount);
        quickReviewButton = findViewById(R.id.btnQuickReview);
        quickReviewButton.setOnClickListener(view -> {
            Intent intent = new Intent(this, OnTapFlashcardActivity.class);
            intent.putExtra(OnTapFlashcardActivity.EXTRA_QUICK_REVIEW, true);
            startActivity(intent);
        });

        recentWordsView = findViewById(R.id.recentWordsRecyclerView);
        recentWordsView.setLayoutManager(new LinearLayoutManager(this));
        recentWordsEmpty = findViewById(R.id.recentWordsEmpty);
    }

    private void loadReviewAndRecentWords(List<Vocabulary> vocabulary) {
        int reviewCount = 0;
        for (Vocabulary word : vocabulary) {
            if (!word.isLearned()) {
                reviewCount++;
            }
        }
        quickReviewCount.setText(getString(R.string.quick_review_word_count, reviewCount));
        quickReviewButton.setEnabled(reviewCount > 0);

        List<Vocabulary> recent = new ArrayList<>();
        // The database returns vocabulary in ascending ID order.
        int first = Math.max(0, vocabulary.size() - RECENT_WORD_LIMIT);
        for (int index = vocabulary.size() - 1; index >= first; index--) {
            recent.add(vocabulary.get(index));
        }
        recentWordsView.setAdapter(new RecentVocabularyAdapter(recent));
        recentWordsView.setVisibility(recent.isEmpty() ? View.GONE : View.VISIBLE);
        recentWordsEmpty.setVisibility(recent.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottomNavigation);
        backToHome = new OnBackPressedCallback(false) {
            @Override
            public void handleOnBackPressed() {
                bottomNavigation.setSelectedItemId(R.id.nav_homeq);
            }
        };
        getOnBackPressedDispatcher().addCallback(this, backToHome);

        bottomNavigation.setOnItemSelectedListener(item -> {
            View focus = getCurrentFocus();
            if (focus instanceof EditText) {
                WindowCompat.getInsetsController(getWindow(), focus).hide(WindowInsetsCompat.Type.ime());
                focus.clearFocus();
            }
            showTab(item.getItemId());
            return true;
        });

        View viewAllTopics = findViewById(R.id.viewAllTopics);
        viewAllTopics.setOnClickListener(view -> bottomNavigation.setSelectedItemId(R.id.nav_topic));
        findViewById(R.id.imageButton2).setOnClickListener(view -> showReminderNotice());
    }

    private void showReminderNotice() {
        android.content.SharedPreferences preferences = getSharedPreferences("personal_settings", MODE_PRIVATE);
        boolean enabled = preferences.getBoolean("reminder_enabled", false);
        int hour = preferences.getInt("reminder_hour", 20);
        int minute = preferences.getInt("reminder_minute", 0);
        String message = enabled
                ? String.format(java.util.Locale.getDefault(), "Nhắc học từ vựng đang bật lúc %02d:%02d.", hour, minute)
                : "Bạn chưa bật nhắc học từ vựng.";

        new AlertDialog.Builder(this)
                .setTitle("Thông báo nhắc học")
                .setMessage(message)
                .setNegativeButton("Đóng", null)
                .setPositiveButton("Cài đặt", (dialog, which) ->
                        bottomNavigation.setSelectedItemId(R.id.nav_profile))
                .show();
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        showTab(bottomNavigation.getSelectedItemId());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        bottomNavigation.setSelectedItemId(
                intent.getIntExtra(TabNavigation.EXTRA_TAB_ID, R.id.nav_homeq));
    }

    private void showTab(int tabId) {
        boolean showHome = tabId == R.id.nav_homeq;
        boolean showTopics = tabId == R.id.nav_topic;
        boolean showProgress = tabId == R.id.nav_progress;
        boolean showProfile = tabId == R.id.nav_profile;
        homeContent.setVisibility(showHome ? View.VISIBLE : View.GONE);
        topicsPanel.setVisibility(showTopics ? View.VISIBLE : View.GONE);
        progressPanel.setVisibility(showProgress ? View.VISIBLE : View.GONE);
        profilePanel.setVisibility(showProfile ? View.VISIBLE : View.GONE);
        backToHome.setEnabled(!showHome);
    }

    private void setupSearch(ConstraintLayout dashboard) {
        searchBar = findViewById(R.id.searchBar);
        searchBar.setThreshold(1);
        homeContent.addView(SearchClearButton.attach(dashboard, searchBar));
        searchBar.setOnTouchListener((view, event) -> {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP
                    && event.getX() <= searchBar.getCompoundPaddingLeft()) {
                openSearchResult(searchBar.getText().toString());
                return true;
            }
            return false;
        });
        searchBar.setOnEditorActionListener((textView, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH
                    || (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER)) {
                openSearchResult(searchBar.getText().toString());
                return true;
            }
            return false;
        });
    }

    private void loadFeaturedTopics(List<Vocabulary> vocabulary) {
        Map<String, Integer> wordCounts = new LinkedHashMap<>();
        for (Vocabulary entry : vocabulary) {
            String topicName = entry.getTopic();
            wordCounts.put(topicName, wordCounts.getOrDefault(topicName, 0) + 1);
        }

        Map<String, Topic> topicsByName = new LinkedHashMap<>();
        for (Topic topic : Topic.createCatalog()) {
            topicsByName.put(topic.getName(), topic);
        }
        List<Topic> featured = new ArrayList<>();
        for (String name : FEATURED_TOPIC_NAMES) {
            Topic topic = topicsByName.get(name);
            if (topic != null) {
                String count = getString(R.string.featured_topic_word_count, wordCounts.getOrDefault(name, 0));
                featured.add(new Topic(name, count, topic.getIconResId(),
                        topic.getBgColorHex(), topic.getBorderColorHex()));
            }
        }
        featuredTopics.setAdapter(new TopicAdapter(this, featured, R.layout.item_featured_topic));
    }

    private void loadSearchSuggestions(List<Vocabulary> vocabulary) {
        vocabularyBySuggestion.clear();
        List<String> suggestions = new ArrayList<>();
        for (Vocabulary entry : vocabulary) {
            String suggestion = getString(R.string.vocabulary_search_suggestion,
                    entry.getWord(), entry.getPhonetic(), entry.getMeaning());
            suggestions.add(suggestion);
            vocabularyBySuggestion.put(suggestion, entry);
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line,
                suggestions);
        searchBar.setAdapter(adapter);
        searchBar.setOnClickListener(view -> {
            if (searchBar.getText().length() == 0) {
                searchBar.showDropDown();
            }
        });
        searchBar.setOnFocusChangeListener((view, hasFocus) -> {
            if (hasFocus && searchBar.getText().length() == 0 && !suggestions.isEmpty()) {
                searchBar.post(searchBar::showDropDown);
            }
        });
        searchBar.setOnItemClickListener((parent, view, position, id) -> {
            String suggestion = (String) parent.getItemAtPosition(position);
            Vocabulary result = vocabularyBySuggestion.get(suggestion);
            if (result != null) {
                searchBar.setText(result.getWord(), false);
                searchBar.setSelection(searchBar.length());
                openVocabulary(result);
            }
        });
    }

    private void openSearchResult(String query) {
        String normalizedQuery = query.trim().toLowerCase(java.util.Locale.ROOT);
        if (normalizedQuery.isEmpty()) return;
        for (Vocabulary vocabulary : allVocabulary) {
            if (vocabulary.getWord().toLowerCase(java.util.Locale.ROOT).contains(normalizedQuery)
                    || vocabulary.getMeaning().toLowerCase(java.util.Locale.ROOT).contains(normalizedQuery)) {
                openVocabulary(vocabulary);
                return;
            }
        }
        Toast.makeText(this, "Không tìm thấy từ vựng phù hợp", Toast.LENGTH_SHORT).show();
    }

    private void openVocabulary(Vocabulary vocabulary) {
        Intent intent = new Intent(this, ChiTietChuDeActivity.class);
        intent.putExtra("TOPIC_NAME", vocabulary.getTopic());
        startActivity(intent);
    }

}
