package com.example.myapplication;

import android.view.View;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;

import androidx.appcompat.widget.AppCompatImageButton;
import androidx.constraintlayout.widget.ConstraintLayout;

final class SearchClearButton {

    private SearchClearButton() {}

    static View attach(ConstraintLayout parent, EditText searchField) {
        // Vùng bấm nằm trên dấu X mà ô tìm kiếm đã vẽ.
        AppCompatImageButton button = new AppCompatImageButton(parent.getContext());
        button.setId(View.generateViewId());
        button.setBackground(null);
        button.setElevation(searchField.getElevation());
        button.setContentDescription(parent.getContext().getString(R.string.clear_search));

        float density = parent.getResources().getDisplayMetrics().density;
        ConstraintLayout.LayoutParams layout = new ConstraintLayout.LayoutParams(
                Math.round(50 * density), 0);
        layout.topToTop = searchField.getId();
        layout.bottomToBottom = searchField.getId();
        layout.endToEnd = searchField.getId();
        parent.addView(button, layout);

        button.setOnClickListener(view -> {
            searchField.setText("");
            if (searchField instanceof AutoCompleteTextView) {
                ((AutoCompleteTextView) searchField).dismissDropDown();
            }
        });
        return button;
    }
}
