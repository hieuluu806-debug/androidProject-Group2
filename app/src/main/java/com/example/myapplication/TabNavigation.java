package com.example.myapplication;

import android.app.Activity;
import android.content.Intent;

final class TabNavigation {
    static final String EXTRA_TAB_ID = "selected_tab_id";

    private TabNavigation() {}

    static void openDashboardTab(Activity activity, int tabId) {
        Intent intent = new Intent(activity, DashboardActivity.class);
        intent.putExtra(EXTRA_TAB_ID, tabId);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        activity.startActivity(intent);
        activity.finish();
    }
}
