package com.android.s4u.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.preference.PreferenceManager;
import com.android.s4u.R;

/* loaded from: classes.dex */
public class MobileWelcomeActivity extends Activity {
    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setContentView(R.layout.main);
        PreferenceManager.getDefaultSharedPreferences(this);
    }
}
