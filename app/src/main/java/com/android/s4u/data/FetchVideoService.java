package com.android.s4u.data;

import android.app.IntentService;
import android.content.ContentValues;
import android.content.Intent;
import android.util.Log;
import com.android.s4u.R;
import com.android.s4u.data.VideoContract;
import java.io.IOException;
import java.util.List;
import org.json.JSONException;

/* loaded from: classes.dex */
public class FetchVideoService extends IntentService {
    private static final String TAG = "FetchVideoService";

    public FetchVideoService() {
        super(TAG);
    }

    @Override // android.app.IntentService
    protected void onHandleIntent(Intent intent) {
        try {
            List<ContentValues> listFetch = new VideoDbBuilder(getApplicationContext()).fetch(getResources().getString(R.string.catalog_url));
            ContentValues[] contentValuesArr = (ContentValues[]) listFetch.toArray(new ContentValues[listFetch.size()]);
            getApplicationContext().getContentResolver().delete(VideoContract.VideoEntry.CONTENT_URI, "1==1", null);
            getApplicationContext().getContentResolver().bulkInsert(VideoContract.VideoEntry.CONTENT_URI, contentValuesArr);
        } catch (IOException | JSONException e) {
            Log.e(TAG, "Error occurred in downloading videos");
            e.printStackTrace();
        }
    }
}
