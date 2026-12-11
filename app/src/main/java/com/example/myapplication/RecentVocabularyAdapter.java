package com.example.myapplication;

import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

final class RecentVocabularyAdapter extends RecyclerView.Adapter<RecentVocabularyAdapter.WordHolder> {

    private final List<Vocabulary> words;

    RecentVocabularyAdapter(List<Vocabulary> words) {
        this.words = words;
    }

    @NonNull
    @Override
    public WordHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recent_vocabulary, parent, false);
        return new WordHolder(row);
    }

    @Override
    public void onBindViewHolder(@NonNull WordHolder holder, int position) {
        Vocabulary word = words.get(position);
        holder.word.setText(word.getWord());
        String details = word.getMeaning();
        if (!TextUtils.isEmpty(word.getPhonetic())) {
            details = holder.itemView.getContext().getString(
                    R.string.recent_word_details, word.getPhonetic(), word.getMeaning());
        }
        holder.details.setText(details);
    }

    @Override
    public int getItemCount() {
        return words.size();
    }

    static final class WordHolder extends RecyclerView.ViewHolder {
        private final TextView word;
        private final TextView details;

        WordHolder(@NonNull View row) {
            super(row);
            word = row.findViewById(R.id.recentWord);
            details = row.findViewById(R.id.recentWordDetails);
        }
    }
}
