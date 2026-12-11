package com.example.myapplication;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.Locale;

final class PersonalSettings {
    private static final String PREFS = "personal_settings";

    private PersonalSettings() {}

    static boolean isAutoSoundEnabled(Context context) {
        return preferences(context).getBoolean("sound_enabled", true);
    }

    static Locale getSpeechLocale(Context context) {
        int voiceId = preferences(context).getInt("voice_id", R.id.voice_uk);
        return voiceId == R.id.voice_uk ? Locale.UK : Locale.US;
    }

    private static SharedPreferences preferences(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
