package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class HeaderChuDe extends AppCompatActivity {

    private RecyclerView rvTopics;
    private TopicAdapter adapter;
    private List<Topic> topicList;
    private EditText edtSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_header_chu_de);

        rvTopics = findViewById(R.id.rvTopics);
        edtSearch = findViewById(R.id.edtSearch);

        topicList = new ArrayList<>();

        // 6 chủ đề cũ
        topicList.add(new Topic("Học tập", "45 từ", R.drawable.hoctap, "#FFF6EA", "#F2D5A7"));
        topicList.add(new Topic("Công nghệ", "45 từ", R.drawable.congnghe, "#F2F3F9", "#C5CBE1"));
        topicList.add(new Topic("Du lịch", "45 từ", R.drawable.dulich, "#EBF8FC", "#B2E0F0"));
        topicList.add(new Topic("Môi trường", "45 từ", R.drawable.moitruong, "#EDF8EE", "#B5DFB8"));
        topicList.add(new Topic("Kinh doanh", "35 từ", R.drawable.kinhdoanh, "#F6EFEA", "#D8C0AE"));
        topicList.add(new Topic("Giải trí", "40 từ", R.drawable.giaitri, "#F4EFFA", "#D3C2E8"));

        // 4 chủ đề mới thêm
        topicList.add(new Topic("Giao tiếp", "50 từ", R.drawable.icogniaotiep, "#FAF1F2", "#A3D9CE"));
        topicList.add(new Topic("Sức khỏe", "40 từ", R.drawable.suckhoe, "#F0F5FA", "#B2E0F0"));
        topicList.add(new Topic("Ẩm thực", "55 từ", R.drawable.amthuc, "#FFF4E6", "#F7CCA0"));
        topicList.add(new Topic("Cảm xúc", "30 từ", R.drawable.dangcapcaonhat, "#FAD6C8", "#FAD6C8"));

        // Chia lưới thành 3 cột
        GridLayoutManager gridLayoutManager = new GridLayoutManager(this, 3);
        rvTopics.setLayoutManager(gridLayoutManager);

        adapter = new TopicAdapter(this, topicList);
        rvTopics.setAdapter(adapter);

        // Chức năng tìm kiếm
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}