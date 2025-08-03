package com.android.s4u.ui;

import android.R;
import android.app.Activity;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v17.leanback.app.GuidedStepFragment;
import android.support.v17.leanback.widget.GuidanceStylist;
import android.support.v17.leanback.widget.GuidedAction;
import android.widget.Toast;
import com.google.android.exoplayer2.extractor.ts.TsExtractor;
import java.util.List;

/* loaded from: classes.dex */
public class AuthenticationActivity extends Activity {
    private static final int CONTINUE = 2;

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle == null) {
            GuidedStepFragment.addAsRoot(this, new FirstStepFragment(), R.id.content);
        }
    }

    public static class FirstStepFragment extends GuidedStepFragment {
        @Override // android.support.v17.leanback.app.GuidedStepFragment
        public int onProvideTheme() {
            return com.android.s4u.R.style.Theme_Example_Leanback_GuidedStep_First;
        }

        @Override // android.support.v17.leanback.app.GuidedStepFragment
        @NonNull
        public GuidanceStylist.Guidance onCreateGuidance(@NonNull Bundle bundle) {
            return new GuidanceStylist.Guidance(getString(com.android.s4u.R.string.pref_title_screen_signin), getString(com.android.s4u.R.string.pref_title_login_description), "", getActivity().getDrawable(com.android.s4u.R.drawable.ic_main_icon));
        }

        @Override // android.support.v17.leanback.app.GuidedStepFragment
        public void onCreateActions(@NonNull List<GuidedAction> list, Bundle bundle) {
            GuidedAction guidedActionBuild = new GuidedAction.Builder().title(getString(com.android.s4u.R.string.pref_title_username)).descriptionEditable(true).build();
            GuidedAction guidedActionBuild2 = new GuidedAction.Builder().title(getString(com.android.s4u.R.string.pref_title_password)).descriptionEditable(true).descriptionInputType(TsExtractor.TS_STREAM_TYPE_AC3).build();
            GuidedAction guidedActionBuild3 = new GuidedAction.Builder().id(2L).title(getString(com.android.s4u.R.string.guidedstep_continue)).build();
            list.add(guidedActionBuild);
            list.add(guidedActionBuild2);
            list.add(guidedActionBuild3);
        }

        @Override // android.support.v17.leanback.app.GuidedStepFragment
        public void onGuidedActionClicked(GuidedAction guidedAction) {
            if (guidedAction.getId() == 2) {
                Toast.makeText(getActivity(), "Welcome!", 0).show();
                getActivity().finishAfterTransition();
            }
        }
    }
}
