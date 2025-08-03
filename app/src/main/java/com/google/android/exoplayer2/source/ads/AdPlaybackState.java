package com.google.android.exoplayer2.source.ads;

import android.net.Uri;
import com.google.android.exoplayer2.C;
import java.util.Arrays;

/* loaded from: classes.dex */
public final class AdPlaybackState {
    public final int[] adCounts;
    public final int adGroupCount;
    public final long[] adGroupTimesUs;
    public long adResumePositionUs;
    public final Uri[][] adUris;
    public final int[] adsLoadedCounts;
    public final int[] adsPlayedCounts;
    public long contentDurationUs;

    public AdPlaybackState(long[] jArr) {
        this.adGroupTimesUs = jArr;
        this.adGroupCount = jArr.length;
        this.adsPlayedCounts = new int[this.adGroupCount];
        this.adCounts = new int[this.adGroupCount];
        Arrays.fill(this.adCounts, -1);
        this.adUris = new Uri[this.adGroupCount][];
        Arrays.fill(this.adUris, new Uri[0]);
        this.adsLoadedCounts = new int[jArr.length];
        this.contentDurationUs = C.TIME_UNSET;
    }

    private AdPlaybackState(long[] jArr, int[] iArr, int[] iArr2, int[] iArr3, Uri[][] uriArr, long j, long j2) {
        this.adGroupTimesUs = jArr;
        this.adCounts = iArr;
        this.adsLoadedCounts = iArr2;
        this.adsPlayedCounts = iArr3;
        this.adUris = uriArr;
        this.contentDurationUs = j;
        this.adResumePositionUs = j2;
        this.adGroupCount = jArr.length;
    }

    public AdPlaybackState copy() {
        Uri[][] uriArr = new Uri[this.adGroupTimesUs.length][];
        for (int i = 0; i < this.adUris.length; i++) {
            uriArr[i] = (Uri[]) Arrays.copyOf(this.adUris[i], this.adUris[i].length);
        }
        return new AdPlaybackState(Arrays.copyOf(this.adGroupTimesUs, this.adGroupCount), Arrays.copyOf(this.adCounts, this.adGroupCount), Arrays.copyOf(this.adsLoadedCounts, this.adGroupCount), Arrays.copyOf(this.adsPlayedCounts, this.adGroupCount), uriArr, this.contentDurationUs, this.adResumePositionUs);
    }

    public void setAdCount(int i, int i2) {
        this.adCounts[i] = i2;
    }

    public void addAdUri(int i, Uri uri) {
        int length = this.adUris[i].length;
        this.adUris[i] = (Uri[]) Arrays.copyOf(this.adUris[i], length + 1);
        this.adUris[i][length] = uri;
        int[] iArr = this.adsLoadedCounts;
        iArr[i] = iArr[i] + 1;
    }

    public void playedAd(int i) {
        this.adResumePositionUs = 0L;
        int[] iArr = this.adsPlayedCounts;
        iArr[i] = iArr[i] + 1;
    }

    public void playedAdGroup(int i) {
        this.adResumePositionUs = 0L;
        if (this.adCounts[i] == -1) {
            this.adCounts[i] = 0;
        }
        this.adsPlayedCounts[i] = this.adCounts[i];
    }

    public void setAdResumePositionUs(long j) {
        this.adResumePositionUs = j;
    }
}
