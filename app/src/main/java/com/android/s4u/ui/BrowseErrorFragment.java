package com.android.s4u.ui;

import android.app.Fragment;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.support.v17.leanback.app.ErrorFragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import com.android.s4u.R;

/* loaded from: classes.dex */
public class BrowseErrorFragment extends ErrorFragment {
    private static final int TIMER_DELAY = 1000;
    private static final boolean TRANSLUCENT = true;
    private final Handler mHandler = new Handler();
    private SpinnerFragment mSpinnerFragment;

    @Override // android.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        setTitle(getResources().getString(R.string.app_name));
        this.mSpinnerFragment = new SpinnerFragment();
        getFragmentManager().beginTransaction().add(R.id.main_frame, this.mSpinnerFragment).commit();
    }

    @Override // android.support.v17.leanback.app.ErrorFragment, android.support.v17.leanback.app.BrandedFragment, android.app.Fragment
    public void onStart() {
        super.onStart();
        this.mHandler.postDelayed(new Runnable() { // from class: com.android.s4u.ui.BrowseErrorFragment.1
            @Override // java.lang.Runnable
            public void run() {
                BrowseErrorFragment.this.getFragmentManager().beginTransaction().remove(BrowseErrorFragment.this.mSpinnerFragment).commit();
                BrowseErrorFragment.this.setErrorContent();
            }
        }, 1000L);
    }

    @Override // android.app.Fragment
    public void onStop() {
        super.onStop();
        this.mHandler.removeCallbacksAndMessages(null);
        getFragmentManager().beginTransaction().remove(this.mSpinnerFragment).commit();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setErrorContent() {
        setImageDrawable(getResources().getDrawable(R.drawable.lb_ic_sad_cloud, null));
        setMessage(getResources().getString(R.string.error_fragment_message));
        setDefaultBackground(true);
        setButtonText(getResources().getString(R.string.dismiss_error));
        setButtonClickListener(new View.OnClickListener() { // from class: com.android.s4u.ui.BrowseErrorFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                BrowseErrorFragment.this.getFragmentManager().beginTransaction().remove(BrowseErrorFragment.this).commit();
                BrowseErrorFragment.this.getFragmentManager().popBackStack();
            }
        });
    }

    public static class SpinnerFragment extends Fragment {
        @Override // android.app.Fragment
        public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
            ProgressBar progressBar = new ProgressBar(viewGroup.getContext());
            if (viewGroup instanceof FrameLayout) {
                Resources resources = getResources();
                progressBar.setLayoutParams(new FrameLayout.LayoutParams(resources.getDimensionPixelSize(R.dimen.spinner_width), resources.getDimensionPixelSize(R.dimen.spinner_height), 17));
            }
            return progressBar;
        }
    }
}
