package com.example.myapplication;

import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.Locale;

public class OnTapFlashcardActivity extends AppCompatActivity {

    public static final String EXTRA_QUICK_REVIEW = "QUICK_REVIEW";

    private VocatDatabaseHelper dbHelper;
    private List<Vocabulary> vocabList;
    private int currentIndex = 0;
    private boolean isShowingBack = false;
    private boolean quickReview;
    private TextToSpeech tts;
    private boolean ttsReady;

    private TextView tvReviewHeader, tvProgressCount, tvFlashWord, tvFlashPhonetic, tvFlipHint;
    private ProgressBar progressReview;
    private ImageView imgFlashIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_on_tap_flashcard);

        String topicName = getIntent().getStringExtra("TOPIC_NAME");
        if (topicName == null) topicName = "Giao tiếp";

        quickReview = getIntent().getBooleanExtra(EXTRA_QUICK_REVIEW, false);
        dbHelper = new VocatDatabaseHelper(this);
        if (quickReview) {
            vocabList = dbHelper.getAllVocabulary();
            vocabList.removeIf(Vocabulary::isLearned);
        } else {
            vocabList = dbHelper.getVocabByTopic(topicName);
        }
        if (vocabList.isEmpty()) {
            Toast.makeText(this, R.string.review_no_words, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvReviewHeader = findViewById(R.id.tvReviewHeader);
        tvProgressCount = findViewById(R.id.tvProgressCount);
        tvFlashWord = findViewById(R.id.tvFlashWord);
        tvFlashPhonetic = findViewById(R.id.tvFlashPhonetic);
        tvFlipHint = findViewById(R.id.tvFlipHint);
        progressReview = findViewById(R.id.progressReview);
        imgFlashIcon = findViewById(R.id.imgFlashIcon);

        MaterialCardView cardFlashcard = findViewById(R.id.cardFlashcard);
        ImageView btnCloseReview = findViewById(R.id.btnCloseReview);
        ImageView btnFlashSpeak = findViewById(R.id.btnFlashSpeak);
        Button btnNotLearned = findViewById(R.id.btnNotLearned);
        Button btnMastered = findViewById(R.id.btnMastered);

        tvReviewHeader.setText(quickReview ? getString(R.string.quick_review_title) : "Ôn tập: " + topicName);
        progressReview.setMax(vocabList.size());

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS && tts != null) {
                ttsReady = true;
                tts.setLanguage(PersonalSettings.getSpeechLocale(this));
                if (PersonalSettings.isAutoSoundEnabled(this)) speakCurrentWord();
            }
        });

        showCurrentCard();

        // Chạm vào thẻ để lật mặt trước (Tiếng Anh) <-> mặt sau (Nghĩa Tiếng Việt)
        cardFlashcard.setOnClickListener(v -> {
            isShowingBack = !isShowingBack;
            updateCardFace();
        });

        // Nghe phát âm
        btnFlashSpeak.setOnClickListener(v -> {
            speakCurrentWord();
        });

        // Bấm "Chưa thuộc" -> Lưu SQLite = 0 và chuyển từ tiếp theo
        btnNotLearned.setOnClickListener(v -> {
            Vocabulary current = vocabList.get(currentIndex);
            dbHelper.updateLearnedStatus(current.getId(), false);
            nextCard();
        });

        // Bấm "Đã thuộc" -> Lưu SQLite = 1 và chuyển từ tiếp theo
        btnMastered.setOnClickListener(v -> {
            Vocabulary current = vocabList.get(currentIndex);
            dbHelper.updateLearnedStatus(current.getId(), true);
            nextCard();
        });

        btnCloseReview.setOnClickListener(v -> finish());
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.shutdown();
            tts = null;
        }
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    private void showCurrentCard() {
        isShowingBack = false;
        tvProgressCount.setText((currentIndex + 1) + " / " + vocabList.size());
        progressReview.setProgress(currentIndex + 1);
        updateCardFace();
        if (ttsReady && PersonalSettings.isAutoSoundEnabled(this)) speakCurrentWord();
    }

    private void speakCurrentWord() {
        if (ttsReady && tts != null && !vocabList.isEmpty()) {
            tts.speak(vocabList.get(currentIndex).getWord(), TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void updateCardFace() {
        Vocabulary current = vocabList.get(currentIndex);
        imgFlashIcon.setImageResource(current.getIconResId());

        if (!isShowingBack) {
            // Mặt trước: Từ tiếng Anh + Phiên âm
            tvFlashWord.setText(current.getWord());
            tvFlashPhonetic.setText(current.getPhonetic());
            tvFlipHint.setText("👆 Chạm vào thẻ để lật xem nghĩa");
        } else {
            // Mặt sau: Nghĩa tiếng Việt + Từ loại
            tvFlashWord.setText(current.getMeaning());
            tvFlashPhonetic.setText("(" + current.getPartOfSpeech() + ")");
            tvFlipHint.setText("👆 Chạm để quay lại từ tiếng Anh");
        }
    }

    private void nextCard() {
        if (currentIndex < vocabList.size() - 1) {
            currentIndex++;
            showCurrentCard();
        } else {
            String message = quickReview ? getString(R.string.quick_review_complete)
                    : "Chúc mừng! Bạn đã ôn xong chủ đề này!";
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            finish();
        }
    }
}
