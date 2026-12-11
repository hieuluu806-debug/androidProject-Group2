package com.example.myapplication;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TopicsFragment extends Fragment {

    public TopicsFragment() {
        super(R.layout.view_topics_content);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView rvTopics = view.findViewById(R.id.rvTopics);
        EditText edtSearch = view.findViewById(R.id.edtSearch);
        SearchClearButton.attach((ConstraintLayout) view, edtSearch);

        List<Topic> topicList = Topic.createCatalog();

        // Chia lưới thành 3 cột nè
        GridLayoutManager gridLayoutManager = new GridLayoutManager(requireContext(), 3);
        rvTopics.setLayoutManager(gridLayoutManager);

        TopicAdapter adapter = new TopicAdapter(requireContext(), topicList);
        rvTopics.setAdapter(adapter);

        // Chức năng tìm kiếm nè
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
