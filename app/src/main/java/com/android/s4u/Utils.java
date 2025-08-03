package com.android.s4u;

import android.app.Activity;
import android.content.Context;
import android.graphics.Point;
import android.media.MediaMetadataRetriever;
import android.os.Build;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.VideoView;
import java.util.HashMap;

/* loaded from: classes.dex */
public class Utils {

    public interface MediaDimensions {
        public static final double MEDIA_BOTTOM_MARGIN = 0.025d;
        public static final double MEDIA_HEIGHT = 0.95d;
        public static final double MEDIA_LEFT_MARGIN = 0.025d;
        public static final double MEDIA_RIGHT_MARGIN = 0.025d;
        public static final double MEDIA_TOP_MARGIN = 0.025d;
        public static final double MEDIA_WIDTH = 0.95d;
    }

    private Utils() {
    }

    public static Point getDisplaySize(Context context) {
        Display defaultDisplay = ((WindowManager) context.getSystemService("window")).getDefaultDisplay();
        Point point = new Point();
        defaultDisplay.getSize(point);
        return point;
    }

    public static int convertDpToPixel(Context context, int i) {
        return Math.round(i * context.getResources().getDisplayMetrics().density);
    }

    public void overScan(Activity activity, VideoView videoView) {
        activity.getWindowManager().getDefaultDisplay().getMetrics(new DisplayMetrics());
        int i = (int) (r0.widthPixels * 0.95d);
        int i2 = (int) (r0.heightPixels * 0.95d);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(i, i2);
        layoutParams.setMargins((int) (r0.widthPixels * 0.025d), (int) (r0.heightPixels * 0.025d), (int) (r0.widthPixels * 0.025d), (int) (r0.heightPixels * 0.025d));
        videoView.setLayoutParams(layoutParams);
    }

    public static long getDuration(String str) throws IllegalArgumentException {
        MediaMetadataRetriever mediaMetadataRetriever = new MediaMetadataRetriever();
        if (Build.VERSION.SDK_INT >= 14) {
            mediaMetadataRetriever.setDataSource(str, new HashMap());
        } else {
            mediaMetadataRetriever.setDataSource(str);
        }
        return Long.parseLong(mediaMetadataRetriever.extractMetadata(9));
    }
}
