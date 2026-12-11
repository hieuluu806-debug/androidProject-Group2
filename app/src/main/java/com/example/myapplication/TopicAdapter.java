package com.example.myapplication;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class TopicAdapter extends RecyclerView.Adapter<TopicAdapter.TopicViewHolder> {

    private Context context;
    private List<Topic> topicList;
    private List<Topic> topicListFull;
    private final int itemLayout;

    public TopicAdapter(Context context, List<Topic> topicList) {
        this(context, topicList, R.layout.item_topic);
    }

    public TopicAdapter(Context context, List<Topic> topicList, int itemLayout) {
        this.context = context;
        this.topicList = topicList;
        this.topicListFull = new ArrayList<>(topicList);
        this.itemLayout = itemLayout;
    }

    @NonNull
    @Override
    public TopicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(itemLayout, parent, false);
        return new TopicViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TopicViewHolder holder, int position) {
        Topic topic = topicList.get(position);

        holder.tvTopicName.setText(topic.getName());
        holder.tvWordCount.setText(topic.getWordCount());
        holder.imgTopicIcon.setImageResource(topic.getIconResId());

        holder.cardTopic.setCardBackgroundColor(Color.parseColor(topic.getBgColorHex()));
        holder.cardTopic.setStrokeColor(Color.parseColor(topic.getBorderColorHex()));

        holder.itemView.setOnClickListener(v -> {
            android.content.Intent intent = new android.content.Intent(context, ChiTietChuDeActivity.class);
            intent.putExtra("TOPIC_NAME", topic.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return topicList.size();
    }

    public void filter(String text) {
        topicList.clear();
        if (text.isEmpty()) {
            topicList.addAll(topicListFull);
        } else {
            text = text.toLowerCase().trim();
            for (Topic item : topicListFull) {
                if (item.getName().toLowerCase().contains(text)) {
                    topicList.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    public static class TopicViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardTopic;
        ImageView imgTopicIcon;
        TextView tvTopicName, tvWordCount;

        public TopicViewHolder(@NonNull View itemView) {
            super(itemView);
            cardTopic = itemView.findViewById(R.id.cardTopic);
            imgTopicIcon = itemView.findViewById(R.id.imgTopicIcon);
            tvTopicName = itemView.findViewById(R.id.tvTopicName);
            tvWordCount = itemView.findViewById(R.id.tvWordCount);
        }
    }
}
