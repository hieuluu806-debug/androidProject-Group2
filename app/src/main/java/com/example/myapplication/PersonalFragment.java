package com.example.myapplication;

import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.Locale;

public class PersonalFragment extends Fragment {
    private static final String PREFS = "personal_settings";
    private SharedPreferences preferences;
    private TextView reminderTime;

    public PersonalFragment() {
        super(R.layout.activity_ca_nhan);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        preferences = requireContext().getSharedPreferences(PREFS, 0);

        TextView username = view.findViewById(R.id.txt_username);
        username.setText(preferences.getString("username", "MeoVan99"));
        view.findViewById(R.id.btn_edit_name).setOnClickListener(button -> editName(username));

        Switch reminderSwitch = view.findViewById(R.id.switch_reminder);
        reminderSwitch.setChecked(preferences.getBoolean("reminder_enabled", false));
        reminderTime = view.findViewById(R.id.btn_reminder_time);
        updateReminderTime();
        reminderTime.setEnabled(reminderSwitch.isChecked());
        reminderSwitch.setOnCheckedChangeListener((button, checked) -> {
            preferences.edit().putBoolean("reminder_enabled", checked).apply();
            reminderTime.setEnabled(checked);
        });
        reminderTime.setOnClickListener(button -> chooseReminderTime());

        Switch soundSwitch = view.findViewById(R.id.switch_sound);
        soundSwitch.setChecked(preferences.getBoolean("sound_enabled", true));
        soundSwitch.setOnCheckedChangeListener((button, checked) ->
                preferences.edit().putBoolean("sound_enabled", checked).apply());

        RadioGroup voiceGroup = view.findViewById(R.id.voice_group);
        voiceGroup.check(preferences.getInt("voice_id", R.id.voice_uk));
        voiceGroup.setOnCheckedChangeListener((group, checkedId) ->
                preferences.edit().putInt("voice_id", checkedId).apply());

        view.findViewById(R.id.btn_goal).setOnClickListener(button ->
                startActivity(new android.content.Intent(requireContext(), DashboardDailyGoalActivity.class)));
        view.findViewById(R.id.btn_rate).setOnClickListener(button -> showMessage("Cảm ơn bạn đã sử dụng Vocat!"));
        view.findViewById(R.id.btn_feedback).setOnClickListener(button -> showMessage("Tính năng góp ý sẽ sớm có mặt."));
        view.findViewById(R.id.btn_about).setOnClickListener(button -> showMessage("Vocat giúp bạn học từ vựng theo chủ đề."));
        updateGoalText(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view != null) updateGoalText(view);
    }

    private void updateGoalText(View view) {
        int goal = DashboardDailyGoalActivity.getSavedGoal(requireContext());
        ((TextView) view.findViewById(R.id.btn_goal)).setText(
                "🎯  Mục tiêu mỗi ngày: " + goal + " từ     ›");
    }

    private void editName(TextView username) {
        EditText input = new EditText(requireContext());
        input.setSingleLine(true);
        input.setText(username.getText());
        new AlertDialog.Builder(requireContext())
                .setTitle("Đổi tên")
                .setView(input)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = input.getText().toString().trim();
                    if (!name.isEmpty()) {
                        preferences.edit().putString("username", name).apply();
                        username.setText(name);
                    }
                })
                .show();
    }

    private void chooseReminderTime() {
        int hour = preferences.getInt("reminder_hour", 20);
        int minute = preferences.getInt("reminder_minute", 0);
        new TimePickerDialog(requireContext(), (picker, selectedHour, selectedMinute) -> {
            preferences.edit().putInt("reminder_hour", selectedHour)
                    .putInt("reminder_minute", selectedMinute).apply();
            updateReminderTime();
        }, hour, minute, true).show();
    }

    private void updateReminderTime() {
        int hour = preferences.getInt("reminder_hour", 20);
        int minute = preferences.getInt("reminder_minute", 0);
        reminderTime.setText(String.format(Locale.getDefault(), "⏰  Giờ nhắc nhở: %02d:%02d", hour, minute));
    }

    private void showMessage(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
    }
}
