package com.example.myapplication;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class VocabularyAdapter extends RecyclerView.Adapter<VocabularyAdapter.VocabViewHolder> {

    private Context context;
    private List<Vocabulary> vocabList;
    private List<Vocabulary> vocabListFull;
    private VocatDatabaseHelper dbHelper;
    private TextToSpeech tts;

    public VocabularyAdapter(Context context, List<Vocabulary> vocabList, VocatDatabaseHelper dbHelper) {
        this.context = context;
        this.vocabList = vocabList;
        this.vocabListFull = new ArrayList<>(vocabList);
        this.dbHelper = dbHelper;

        // Khởi tạo bộ đọc tiếng Anh chuẩn
        tts = new TextToSpeech(context, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
            }
        });
    }

    @NonNull
    @Override
    public VocabViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_vocabulary, parent, false);
        return new VocabViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VocabViewHolder holder, int position) {
        Vocabulary item = vocabList.get(position);

        holder.tvWord.setText(item.getWord());
        holder.tvPhonetic.setText(item.getPhonetic());
        holder.tvMeaning.setText("• " + item.getPartOfSpeech() + ": " + item.getMeaning());
        holder.imgVocabIcon.setImageResource(item.getIconResId());

        // Hiển thị trạng thái Đã thuộc & Yêu thích từ SQLite
        holder.btnLearned.setAlpha(item.isLearned() ? 1.0f : 0.25f);
        holder.btnFavorite.setImageResource(item.isFavorite()
                ? android.R.drawable.btn_star_big_on
                : android.R.drawable.btn_star_big_off);

        // Bấm nút loa để nghe phát âm
        holder.btnSpeakWord.setOnClickListener(v -> {
            if (tts != null) {
                tts.speak(item.getWord(), TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });

        // Bấm dấu tích để đổi trạng thái Đã thuộc trong SQLite
        holder.btnLearned.setOnClickListener(v -> {
            boolean newState = !item.isLearned();
            item.setLearned(newState);
            dbHelper.updateLearnedStatus(item.getId(), newState);
            notifyItemChanged(position);
        });

        // Bấm ngôi sao để đổi trạng thái Yêu thích trong SQLite
        holder.btnFavorite.setOnClickListener(v -> {
            boolean newFav = !item.isFavorite();
            item.setFavorite(newFav);
            dbHelper.updateFavoriteStatus(item.getId(), newFav);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return vocabList.size();
    }

    public void updateData(List<Vocabulary> newList) {
        vocabList.clear();
        vocabList.addAll(newList);
        vocabListFull = new ArrayList<>(newList);
        notifyDataSetChanged();
    }

    public void filter(String query) {
        vocabList.clear();
        if (query.isEmpty()) {
            vocabList.addAll(vocabListFull);
        } else {
            String lower = query.toLowerCase().trim();
            for (Vocabulary v : vocabListFull) {
                if (v.getWord().toLowerCase().contains(lower) || v.getMeaning().toLowerCase().contains(lower)) {
                    vocabList.add(v);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class VocabViewHolder extends RecyclerView.ViewHolder {
        ImageView imgVocabIcon, btnSpeakWord, btnFavorite, btnLearned;
        TextView tvWord, tvPhonetic, tvMeaning;

        public VocabViewHolder(@NonNull View itemView) {
            super(itemView);
            imgVocabIcon = itemView.findViewById(R.id.imgVocabIcon);
            btnSpeakWord = itemView.findViewById(R.id.btnSpeakWord);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            btnLearned = itemView.findViewById(R.id.btnLearned);
            tvWord = itemView.findViewById(R.id.tvWord);
            tvPhonetic = itemView.findViewById(R.id.tvPhonetic);
            tvMeaning = itemView.findViewById(R.id.tvMeaning);
        }
    }
}