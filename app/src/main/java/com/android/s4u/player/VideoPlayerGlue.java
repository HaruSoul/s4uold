package com.android.s4u.player;

import android.content.Context;
import android.os.Handler;
import android.support.v17.leanback.media.PlaybackTransportControlGlue;
import android.support.v17.leanback.widget.Action;
import android.support.v17.leanback.widget.ArrayObjectAdapter;
import android.support.v17.leanback.widget.PlaybackControlsRow;
import android.view.KeyEvent;
import android.view.View;
import com.google.android.exoplayer2.DefaultRenderersFactory;
import com.google.android.exoplayer2.ext.leanback.LeanbackPlayerAdapter;
import com.google.android.exoplayer2.source.chunk.ChunkedTrackBlacklistUtil;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class VideoPlayerGlue extends PlaybackTransportControlGlue<LeanbackPlayerAdapter> {
    private static final long TEN_SECONDS = TimeUnit.SECONDS.toMillis(10);
    private long currentFastForwardDelay;
    private long currentRewindDelay;
    private long delayDecrement;
    private long fastForwardIncrement;
    private Runnable fastForwardRunnable;
    private Handler handler;
    private long incrementStep;
    private long initialDelay;
    private boolean isFastForwarding;
    private boolean isRewinding;
    private final OnActionClickedListener mActionListener;
    private PlaybackControlsRow.FastForwardAction mFastForwardAction;
    private PlaybackControlsRow.RepeatAction mRepeatAction;
    private PlaybackControlsRow.RewindAction mRewindAction;
    private PlaybackControlsRow.SkipNextAction mSkipNextAction;
    private PlaybackControlsRow.SkipPreviousAction mSkipPreviousAction;
    private PlaybackControlsRow.ThumbsDownAction mThumbsDownAction;
    private PlaybackControlsRow.ThumbsUpAction mThumbsUpAction;
    private long maxIncrement;
    private long minDelay;
    private long rewindIncrement;
    private Runnable rewindRunnable;

    public interface OnActionClickedListener {
        void onNext();

        void onPrevious();
    }

    public VideoPlayerGlue(Context context, LeanbackPlayerAdapter leanbackPlayerAdapter, OnActionClickedListener onActionClickedListener) {
        super(context, leanbackPlayerAdapter);
        this.handler = new Handler();
        this.isRewinding = false;
        this.isFastForwarding = false;
        this.rewindIncrement = 10000L;
        this.fastForwardIncrement = 10000L;
        this.maxIncrement = ChunkedTrackBlacklistUtil.DEFAULT_TRACK_BLACKLIST_MS;
        this.incrementStep = DefaultRenderersFactory.DEFAULT_ALLOWED_VIDEO_JOINING_TIME_MS;
        this.initialDelay = 200L;
        this.minDelay = 10L;
        this.delayDecrement = 10L;
        this.currentRewindDelay = this.initialDelay;
        this.currentFastForwardDelay = this.initialDelay;
        this.rewindRunnable = new Runnable() { // from class: com.android.s4u.player.VideoPlayerGlue.1
            @Override // java.lang.Runnable
            public void run() {
                if (VideoPlayerGlue.this.isRewinding) {
                    long currentPosition = VideoPlayerGlue.this.getCurrentPosition() - VideoPlayerGlue.this.rewindIncrement;
                    if (currentPosition < 0) {
                        currentPosition = 0;
                    }
                    VideoPlayerGlue.this.seekTo(currentPosition);
                    VideoPlayerGlue.this.rewindIncrement = Math.min(VideoPlayerGlue.this.rewindIncrement + VideoPlayerGlue.this.incrementStep, VideoPlayerGlue.this.maxIncrement);
                    VideoPlayerGlue.this.currentRewindDelay = Math.max(VideoPlayerGlue.this.currentRewindDelay - VideoPlayerGlue.this.delayDecrement, VideoPlayerGlue.this.minDelay);
                    VideoPlayerGlue.this.handler.postDelayed(this, VideoPlayerGlue.this.currentRewindDelay);
                }
            }
        };
        this.fastForwardRunnable = new Runnable() { // from class: com.android.s4u.player.VideoPlayerGlue.2
            @Override // java.lang.Runnable
            public void run() {
                if (VideoPlayerGlue.this.isFastForwarding) {
                    long currentPosition = VideoPlayerGlue.this.getCurrentPosition() + VideoPlayerGlue.this.fastForwardIncrement;
                    if (currentPosition > VideoPlayerGlue.this.getDuration()) {
                        currentPosition = VideoPlayerGlue.this.getDuration();
                    }
                    VideoPlayerGlue.this.seekTo(currentPosition);
                    VideoPlayerGlue.this.fastForwardIncrement = Math.min(VideoPlayerGlue.this.fastForwardIncrement + VideoPlayerGlue.this.incrementStep, VideoPlayerGlue.this.maxIncrement);
                    VideoPlayerGlue.this.currentFastForwardDelay = Math.max(VideoPlayerGlue.this.currentFastForwardDelay - VideoPlayerGlue.this.delayDecrement, VideoPlayerGlue.this.minDelay);
                    VideoPlayerGlue.this.handler.postDelayed(this, VideoPlayerGlue.this.currentFastForwardDelay);
                }
            }
        };
        this.mActionListener = onActionClickedListener;
        this.mSkipPreviousAction = new PlaybackControlsRow.SkipPreviousAction(context);
        this.mSkipNextAction = new PlaybackControlsRow.SkipNextAction(context);
        this.mFastForwardAction = new PlaybackControlsRow.FastForwardAction(context);
        this.mRewindAction = new PlaybackControlsRow.RewindAction(context);
        this.mThumbsUpAction = new PlaybackControlsRow.ThumbsUpAction(context);
        this.mThumbsUpAction.setIndex(1);
        this.mThumbsDownAction = new PlaybackControlsRow.ThumbsDownAction(context);
        this.mThumbsDownAction.setIndex(1);
        this.mRepeatAction = new PlaybackControlsRow.RepeatAction(context);
    }

    @Override // android.support.v17.leanback.media.PlaybackTransportControlGlue, android.support.v17.leanback.media.PlaybackBaseControlGlue
    protected void onCreatePrimaryActions(ArrayObjectAdapter arrayObjectAdapter) {
        super.onCreatePrimaryActions(arrayObjectAdapter);
        arrayObjectAdapter.add(this.mSkipPreviousAction);
        arrayObjectAdapter.add(this.mRewindAction);
        arrayObjectAdapter.add(this.mFastForwardAction);
        arrayObjectAdapter.add(this.mSkipNextAction);
    }

    @Override // android.support.v17.leanback.media.PlaybackBaseControlGlue
    protected void onCreateSecondaryActions(ArrayObjectAdapter arrayObjectAdapter) {
        super.onCreateSecondaryActions(arrayObjectAdapter);
        arrayObjectAdapter.add(this.mThumbsDownAction);
        arrayObjectAdapter.add(this.mThumbsUpAction);
        arrayObjectAdapter.add(this.mRepeatAction);
    }

    @Override // android.support.v17.leanback.media.PlaybackTransportControlGlue, android.support.v17.leanback.media.PlaybackBaseControlGlue, android.support.v17.leanback.widget.OnActionClickedListener
    public void onActionClicked(Action action) {
        if (shouldDispatchAction(action)) {
            dispatchAction(action);
        } else {
            super.onActionClicked(action);
        }
    }

    private boolean shouldDispatchAction(Action action) {
        return action == this.mRewindAction || action == this.mFastForwardAction || action == this.mThumbsDownAction || action == this.mThumbsUpAction || action == this.mRepeatAction;
    }

    private void dispatchAction(Action action) {
        if (action == this.mRewindAction) {
            rewind();
            return;
        }
        if (action == this.mFastForwardAction) {
            fastForward();
        } else if (action instanceof PlaybackControlsRow.MultiAction) {
            PlaybackControlsRow.MultiAction multiAction = (PlaybackControlsRow.MultiAction) action;
            multiAction.nextIndex();
            notifyActionChanged(multiAction, (ArrayObjectAdapter) getControlsRow().getSecondaryActionsAdapter());
        }
    }

    private void notifyActionChanged(PlaybackControlsRow.MultiAction multiAction, ArrayObjectAdapter arrayObjectAdapter) {
        int iIndexOf;
        if (arrayObjectAdapter == null || (iIndexOf = arrayObjectAdapter.indexOf(multiAction)) < 0) {
            return;
        }
        arrayObjectAdapter.notifyArrayItemRangeChanged(iIndexOf, 1);
    }

    @Override // android.support.v17.leanback.media.PlaybackBaseControlGlue, android.support.v17.leanback.media.PlaybackGlue
    public void next() {
        this.mActionListener.onNext();
    }

    @Override // android.support.v17.leanback.media.PlaybackBaseControlGlue, android.support.v17.leanback.media.PlaybackGlue
    public void previous() {
        this.mActionListener.onPrevious();
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void rewind() {
        long currentPosition = getCurrentPosition() - TEN_SECONDS;
        if (currentPosition < 0) {
            currentPosition = 0;
        }
        ((LeanbackPlayerAdapter) getPlayerAdapter()).seekTo(currentPosition);
    }

    /* JADX WARN: Multi-variable type inference failed */
    public void fastForward() {
        if (getDuration() > -1) {
            long currentPosition = getCurrentPosition() + TEN_SECONDS;
            if (currentPosition > getDuration()) {
                currentPosition = getDuration();
            }
            ((LeanbackPlayerAdapter) getPlayerAdapter()).seekTo(currentPosition);
        }
    }

    @Override // android.support.v17.leanback.media.PlaybackTransportControlGlue, android.support.v17.leanback.media.PlaybackBaseControlGlue, android.view.View.OnKeyListener
    public boolean onKey(View view, int i, KeyEvent keyEvent) {
        View viewFindFocus = view.findFocus();
        String string = viewFindFocus.toString();
        if (viewFindFocus != null && string.indexOf("SeekBar") > -1) {
            switch (keyEvent.getAction()) {
                case 0:
                    switch (i) {
                        case 21:
                            if (!this.isRewinding) {
                                this.isRewinding = true;
                                this.currentRewindDelay = this.initialDelay;
                                this.rewindRunnable.run();
                                break;
                            }
                            break;
                        case 22:
                            if (!this.isFastForwarding) {
                                this.isFastForwarding = true;
                                this.currentFastForwardDelay = this.initialDelay;
                                this.fastForwardRunnable.run();
                                break;
                            }
                            break;
                    }
                    return true;
                case 1:
                    switch (i) {
                        case 21:
                            this.isRewinding = false;
                            this.rewindIncrement = 10000L;
                            this.handler.removeCallbacks(this.rewindRunnable);
                            break;
                        case 22:
                            this.isFastForwarding = false;
                            this.fastForwardIncrement = 10000L;
                            this.handler.removeCallbacks(this.fastForwardRunnable);
                            break;
                    }
                    return true;
            }
        }
        return super.onKey(view, i, keyEvent);
    }
}
