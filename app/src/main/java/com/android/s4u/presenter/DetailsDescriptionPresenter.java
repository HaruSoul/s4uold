package com.android.s4u.presenter;

import android.support.v17.leanback.widget.AbstractDetailsDescriptionPresenter;
import com.android.s4u.model.Video;

/* loaded from: classes.dex */
public class DetailsDescriptionPresenter extends AbstractDetailsDescriptionPresenter {
    @Override // android.support.v17.leanback.widget.AbstractDetailsDescriptionPresenter
    protected void onBindDescription(AbstractDetailsDescriptionPresenter.ViewHolder viewHolder, Object obj) {
        Video video = (Video) obj;
        if (video != null) {
            viewHolder.getTitle().setText(video.title);
            viewHolder.getSubtitle().setText(video.studio);
            viewHolder.getBody().setText(video.description);
        }
    }
}
