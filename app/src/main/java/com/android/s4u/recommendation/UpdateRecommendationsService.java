package com.android.s4u.recommendation;

import android.app.IntentService;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.res.Resources;
import android.database.Cursor;
import android.preference.PreferenceManager;
import android.support.app.recommendation.ContentRecommendation;
import android.util.Log;
import com.android.s4u.R;
import com.android.s4u.data.VideoContract;
import com.android.s4u.model.Video;
import com.android.s4u.model.VideoCursorMapper;
import com.android.s4u.ui.VideoDetailsActivity;
import com.bumptech.glide.Glide;
import java.util.concurrent.ExecutionException;

/* loaded from: classes.dex */
public class UpdateRecommendationsService extends IntentService {
    private static final int MAX_RECOMMENDATIONS = 3;
    private static final String TAG = "RecommendationService";
    private static final VideoCursorMapper mVideoCursorMapper = new VideoCursorMapper();
    private NotificationManager mNotifManager;

    public UpdateRecommendationsService() {
        super(TAG);
    }

    @Override // android.app.IntentService, android.app.Service
    public void onCreate() {
        super.onCreate();
        if (this.mNotifManager == null) {
            this.mNotifManager = (NotificationManager) getSystemService("notification");
        }
    }

    @Override // android.app.IntentService
    protected void onHandleIntent(Intent intent) throws Resources.NotFoundException {
        if (!PreferenceManager.getDefaultSharedPreferences(this).getBoolean(getString(R.string.pref_key_recommendations), true)) {
            Log.d(TAG, "Recommendations disabled");
            this.mNotifManager.cancelAll();
            return;
        }
        Resources resources = getResources();
        int dimensionPixelSize = resources.getDimensionPixelSize(R.dimen.card_width);
        int dimensionPixelSize2 = resources.getDimensionPixelSize(R.dimen.card_height);
        ContentRecommendation.Builder badgeIcon = new ContentRecommendation.Builder().setBadgeIcon(R.drawable.videos_by_google_icon);
        Cursor cursorQuery = getContentResolver().query(VideoContract.VideoEntry.CONTENT_URI, null, null, null, "RANDOM() LIMIT 3");
        if (cursorQuery == null || !cursorQuery.moveToNext()) {
            return;
        }
        do {
            try {
                try {
                    Video video = (Video) mVideoCursorMapper.convert(cursorQuery);
                    int iHashCode = Long.valueOf(video.id).hashCode();
                    badgeIcon.setIdTag(VideoDetailsActivity.VIDEO + iHashCode).setTitle(video.title).setText(getString(R.string.popular_header)).setContentIntentData(1, buildPendingIntent(video, iHashCode), 0, null);
                    badgeIcon.setContentImage(Glide.with(getApplication()).asBitmap().load(video.cardImageUrl).submit(dimensionPixelSize, dimensionPixelSize2).get());
                    this.mNotifManager.notify(iHashCode, badgeIcon.build().getNotificationObject(getApplicationContext()));
                } catch (InterruptedException | ExecutionException e) {
                    Log.e(TAG, "Could not create recommendation.", e);
                }
            } finally {
                cursorQuery.close();
            }
        } while (cursorQuery.moveToNext());
    }

    private Intent buildPendingIntent(Video video, int i) {
        Intent intent = new Intent(this, (Class<?>) VideoDetailsActivity.class);
        intent.putExtra(VideoDetailsActivity.VIDEO, video);
        intent.putExtra(VideoDetailsActivity.NOTIFICATION_ID, i);
        intent.setAction(Long.toString(video.id));
        return intent;
    }
}
