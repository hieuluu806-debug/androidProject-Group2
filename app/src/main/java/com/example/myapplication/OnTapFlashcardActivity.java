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

    private VocatDatabaseHelper dbHelper;
    private List<Vocabulary> vocabList;
    private int currentIndex = 0;
    private boolean isShowingBack = false;
    private TextToSpeech tts;

    private TextView tvReviewHeader, tvProgressCount, tvFlashWord, tvFlashPhonetic, tvFlipHint;
    private ProgressBar progressReview;
    private ImageView imgFlashIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_on_tap_flashcard);

        String topicName = getIntent().getStringExtra("TOPIC_NAME");
        if (topicName == null) topicName = "Giao tiếp";

        dbHelper = new VocatDatabaseHelper(this);
        vocabList = dbHelper.getVocabByTopic(topicName);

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

        tvReviewHeader.setText("Ôn tập: " + topicName);
        progressReview.setMax(vocabList.size());

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(Locale.US);
        });

        showCurrentCard();

        // Chạm vào thẻ để lật mặt trước (Tiếng Anh) <-> mặt sau (Nghĩa Tiếng Việt)
        cardFlashcard.setOnClickListener(v -> {
            isShowingBack = !isShowingBack;
            updateCardFace();
        });

        // Nghe phát âm
        btnFlashSpeak.setOnClickListener(v -> {
            if (tts != null && !vocabList.isEmpty()) {
                tts.speak(vocabList.get(currentIndex).getWord(), TextToSpeech.QUEUE_FLUSH, null, null);
            }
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

    private void showCurrentCard() {
        isShowingBack = false;
        tvProgressCount.setText((currentIndex + 1) + " / " + vocabList.size());
        progressReview.setProgress(currentIndex + 1);
        updateCardFace();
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
            Toast.makeText(this, "Chúc mừng! Bạn đã ôn xong chủ đề này!", Toast.LENGTH_LONG).show();
            finish();
        }
    }
}