package com.example.myapplication;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;

import java.util.List;

public class ChiTietChuDeActivity extends AppCompatActivity {

    private VocatDatabaseHelper dbHelper;
    private VocabularyAdapter adapter;
    private List<Vocabulary> vocabList;
    private String currentTopic = "Giao tiếp";

    private TextView tvDetailTopicTitle, tvTotalVocab;
    private RecyclerView rvVocabulary;
    private EditText edtSearchVocab;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chi_tiet_chu_de);

        // Nhận tên chủ đề được truyền từ màn hình trước
        if (getIntent().hasExtra("TOPIC_NAME")) {
            currentTopic = getIntent().getStringExtra("TOPIC_NAME");
        }

        dbHelper = new VocatDatabaseHelper(this);

        tvDetailTopicTitle = findViewById(R.id.tvDetailTopicTitle);
        tvTotalVocab = findViewById(R.id.tvTotalVocab);
        rvVocabulary = findViewById(R.id.rvVocabulary);
        edtSearchVocab = findViewById(R.id.edtSearchVocab);
        SearchClearButton.attach(findViewById(R.id.topicDetailScreen), edtSearchVocab);
        ImageView btnBack = findViewById(R.id.btnBack);
        Button btnStartReview = findViewById(R.id.btnStartReview);
        ExtendedFloatingActionButton fabAddVocab = findViewById(R.id.fabAddVocab);

        tvDetailTopicTitle.setText(currentTopic);

        // Lấy dữ liệu từ SQLite
        vocabList = dbHelper.getVocabByTopic(currentTopic);
        tvTotalVocab.setText("Tổng số: " + vocabList.size() + " từ vựng");

        rvVocabulary.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VocabularyAdapter(this, vocabList, dbHelper);
        rvVocabulary.setAdapter(adapter);

        // Tìm kiếm
        edtSearchVocab.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Quay lại màn hình 10 chủ đề
        btnBack.setOnClickListener(v -> finish());

        // Chuyển sang màn hình Ôn tập Flashcard (Hình 2)
        btnStartReview.setOnClickListener(v -> {
            if (vocabList.isEmpty()) {
                Toast.makeText(this, "Chưa có từ vựng để ôn tập!", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ChiTietChuDeActivity.this, OnTapFlashcardActivity.class);
            intent.putExtra("TOPIC_NAME", currentTopic);
            startActivity(intent);
        });

        // Mở hộp thoại Thêm từ mới vào SQLite
        fabAddVocab.setOnClickListener(v -> showAddVocabDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Tải lại dữ liệu từ SQLite mỗi khi quay về từ màn hình Ôn tập
        refreshList();
    }

    private void refreshList() {
        List<Vocabulary> updated = dbHelper.getVocabByTopic(currentTopic);
        adapter.updateData(updated);
        tvTotalVocab.setText("Tổng số: " + updated.size() + " từ vựng");
    }

    private void showAddVocabDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Thêm từ vựng mới (" + currentTopic + ")");

        android.widget.LinearLayout layout = new android.widget.LinearLayout(this);
        layout.setOrientation(android.widget.LinearLayout.VERTICAL);
        layout.setPadding(50, 30, 50, 10);

        final EditText edtWord = new EditText(this);
        edtWord.setHint("Từ tiếng Anh (VD: Welcome)");
        layout.addView(edtWord);

        final EditText edtPhonetic = new EditText(this);
        edtPhonetic.setHint("Phiên âm (VD: /ˈwelkəm/)");
        layout.addView(edtPhonetic);

        final EditText edtPos = new EditText(this);
        edtPos.setHint("Từ loại (VD: Động từ / Danh từ)");
        layout.addView(edtPos);

        final EditText edtMeaning = new EditText(this);
        edtMeaning.setHint("Nghĩa tiếng Việt (VD: Chào mừng)");
        layout.addView(edtMeaning);

        builder.setView(layout);

        builder.setPositiveButton("Lưu vào SQLite", (dialog, which) -> {
            String w = edtWord.getText().toString().trim();
            String p = edtPhonetic.getText().toString().trim();
            String pos = edtPos.getText().toString().trim();
            String m = edtMeaning.getText().toString().trim();

            if (!w.isEmpty() && !m.isEmpty()) {
                dbHelper.insertVocabulary(currentTopic, w, p, pos.isEmpty() ? "Từ vựng" : pos, m, R.drawable.icogniaotiep);
                refreshList();
                Toast.makeText(this, "Đã lưu từ \"" + w + "\"!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Vui lòng nhập từ và nghĩa!", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Hủy", null);
        builder.show();
    }
}
