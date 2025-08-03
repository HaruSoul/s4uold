package android.support.v17.leanback.widget;

import android.support.v17.leanback.widget.RowPresenter;
import android.view.View;

/* loaded from: classes.dex */
public abstract class PlaybackRowPresenter extends RowPresenter {
    public void onReappear(RowPresenter.ViewHolder viewHolder) {
    }

    public static class ViewHolder extends RowPresenter.ViewHolder {
        public ViewHolder(View view) {
            super(view);
        }
    }
}
