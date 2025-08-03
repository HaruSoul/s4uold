package com.android.s4u.ui;

import android.os.Bundle;
import android.preference.PreferenceManager;
import com.android.s4u.R;

/* loaded from: classes.dex */
public class MainActivity extends LeanbackActivity {
    @Override // android.support.v4.app.FragmentActivity, android.support.v4.app.SupportActivity, android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.main);
        PreferenceManager.getDefaultSharedPreferences(this);
    }
}
