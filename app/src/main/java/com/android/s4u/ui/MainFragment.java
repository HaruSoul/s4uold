package com.android.s4u.ui;

import android.app.Activity;
import android.app.LoaderManager;
import android.content.CursorLoader;
import android.content.Intent;
import android.content.Loader;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.support.v17.leanback.app.BackgroundManager;
import android.support.v17.leanback.app.BrowseFragment;
import android.support.v17.leanback.widget.ArrayObjectAdapter;
import android.support.v17.leanback.widget.CursorObjectAdapter;
import android.support.v17.leanback.widget.HeaderItem;
import android.support.v17.leanback.widget.ImageCardView;
import android.support.v17.leanback.widget.ListRow;
import android.support.v17.leanback.widget.ListRowPresenter;
import android.support.v17.leanback.widget.OnItemViewClickedListener;
import android.support.v17.leanback.widget.OnItemViewSelectedListener;
import android.support.v17.leanback.widget.Presenter;
import android.support.v17.leanback.widget.PresenterSelector;
import android.support.v17.leanback.widget.Row;
import android.support.v17.leanback.widget.RowPresenter;
import android.support.v4.app.ActivityOptionsCompat;
import android.support.v4.content.ContextCompat;
import android.support.v4.util.Pair;
import android.util.DisplayMetrics;
import android.widget.Toast;
import com.android.s4u.R;
import com.android.s4u.data.FetchVideoService;
import com.android.s4u.data.VideoContract;
import com.android.s4u.model.Video;
import com.android.s4u.model.VideoCursorMapper;
import com.android.s4u.presenter.CardPresenter;
import com.android.s4u.presenter.GridItemPresenter;
import com.android.s4u.presenter.IconHeaderItemPresenter;
import com.android.s4u.recommendation.UpdateRecommendationsService;
import com.bumptech.glide.Glide;
import com.bumptech.glide.RequestBuilder;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

/* loaded from: classes.dex */
public class MainFragment extends BrowseFragment implements LoaderManager.LoaderCallbacks<Cursor> {
    private static final int BACKGROUND_UPDATE_DELAY = 300;
    private static final int CATEGORY_LOADER = 123;
    private BackgroundManager mBackgroundManager;
    private Timer mBackgroundTimer;
    private Uri mBackgroundURI;
    private ArrayObjectAdapter mCategoryRowAdapter;
    private Drawable mDefaultBackground;
    private final Handler mHandler = new Handler();
    private DisplayMetrics mMetrics;
    private Map<Integer, CursorObjectAdapter> mVideoCursorAdapters;

    @Override // android.app.Fragment
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        this.mVideoCursorAdapters = new HashMap();
        getLoaderManager().initLoader(CATEGORY_LOADER, null, this);
    }

    @Override // android.app.Fragment
    public void onActivityCreated(Bundle bundle) {
        super.onActivityCreated(bundle);
        prepareBackgroundManager();
        setupUIElements();
        setupEventListeners();
        prepareEntranceTransition();
        this.mCategoryRowAdapter = new ArrayObjectAdapter(new ListRowPresenter());
        setAdapter(this.mCategoryRowAdapter);
        updateInitialGamesAndFeeds();
        updateRecommendations();
    }

    @Override // android.support.v17.leanback.app.BrowseFragment, android.app.Fragment
    public void onDestroy() {
        if (this.mBackgroundTimer != null) {
            this.mBackgroundTimer.cancel();
            this.mBackgroundTimer = null;
        }
        this.mBackgroundManager = null;
        super.onDestroy();
    }

    @Override // android.app.Fragment
    public void onStop() {
        this.mBackgroundManager.release();
        super.onStop();
    }

    private void prepareBackgroundManager() {
        this.mBackgroundManager = BackgroundManager.getInstance(getActivity());
        this.mBackgroundManager.attach(getActivity().getWindow());
        this.mDefaultBackground = getResources().getDrawable(R.drawable.default_background, null);
        this.mMetrics = new DisplayMetrics();
        getActivity().getWindowManager().getDefaultDisplay().getMetrics(this.mMetrics);
    }

    private void setupUIElements() {
        setBadgeDrawable(getActivity().getResources().getDrawable(R.drawable.videos_by_google_banner, null));
        setTitle(getString(R.string.browse_title));
        setHeadersState(1);
        setHeadersTransitionOnBackEnabled(true);
        setBrandColor(ContextCompat.getColor(getActivity(), R.color.fastlane_background));
        setHeaderPresenterSelector(new PresenterSelector() { // from class: com.android.s4u.ui.MainFragment.1
            @Override // android.support.v17.leanback.widget.PresenterSelector
            public Presenter getPresenter(Object obj) {
                return new IconHeaderItemPresenter();
            }
        });
    }

    private void setupEventListeners() {
        setOnItemViewClickedListener(new ItemViewClickedListener());
        setOnItemViewSelectedListener(new ItemViewSelectedListener());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void updateBackground(String str) {
        int i = this.mMetrics.widthPixels;
        int i2 = this.mMetrics.heightPixels;
        Glide.with(this).asBitmap().load(str).apply(new RequestOptions().centerCrop().error(this.mDefaultBackground)).into((RequestBuilder<Bitmap>) new SimpleTarget<Bitmap>(i, i2) { // from class: com.android.s4u.ui.MainFragment.2
            @Override // com.bumptech.glide.request.target.Target
            public /* bridge */ /* synthetic */ void onResourceReady(Object obj, Transition transition) {
                onResourceReady((Bitmap) obj, (Transition<? super Bitmap>) transition);
            }

            public void onResourceReady(Bitmap bitmap, Transition<? super Bitmap> transition) {
                MainFragment.this.mBackgroundManager.setBitmap(bitmap);
            }
        });
        this.mBackgroundTimer.cancel();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startBackgroundTimer() {
        if (this.mBackgroundTimer != null) {
            this.mBackgroundTimer.cancel();
        }
        this.mBackgroundTimer = new Timer();
        this.mBackgroundTimer.schedule(new UpdateBackgroundTask(), 300L);
    }

    private void updateRecommendations() {
        getActivity().startService(new Intent(getActivity(), (Class<?>) UpdateRecommendationsService.class));
    }

    private void updateInitialGamesAndFeeds() {
        getActivity().startService(new Intent(getActivity(), (Class<?>) FetchVideoService.class));
    }

    @Override // android.app.LoaderManager.LoaderCallbacks
    public Loader<Cursor> onCreateLoader(int i, Bundle bundle) {
        if (i == CATEGORY_LOADER) {
            return new CursorLoader(getActivity(), VideoContract.VideoEntry.CONTENT_URI, new String[]{"DISTINCT category"}, null, null, null);
        }
        return new CursorLoader(getActivity(), VideoContract.VideoEntry.CONTENT_URI, null, "category = ?", new String[]{bundle.getString("category")}, null);
    }

    @Override // android.app.LoaderManager.LoaderCallbacks
    public void onLoadFinished(Loader<Cursor> loader, Cursor cursor) {
        if (cursor == null || !cursor.moveToFirst()) {
            return;
        }
        int id = loader.getId();
        if (id == CATEGORY_LOADER) {
            this.mCategoryRowAdapter.clear();
            while (!cursor.isAfterLast()) {
                String string = cursor.getString(cursor.getColumnIndex("category"));
                HeaderItem headerItem = new HeaderItem(string);
                int iHashCode = string.hashCode();
                CursorObjectAdapter cursorObjectAdapter = this.mVideoCursorAdapters.get(Integer.valueOf(iHashCode));
                if (cursorObjectAdapter == null) {
                    CursorObjectAdapter cursorObjectAdapter2 = new CursorObjectAdapter(new CardPresenter());
                    cursorObjectAdapter2.setMapper(new VideoCursorMapper());
                    this.mVideoCursorAdapters.put(Integer.valueOf(iHashCode), cursorObjectAdapter2);
                    this.mCategoryRowAdapter.add(new ListRow(headerItem, cursorObjectAdapter2));
                    Bundle bundle = new Bundle();
                    bundle.putString("category", string);
                    getLoaderManager().initLoader(iHashCode, bundle, this);
                } else {
                    this.mCategoryRowAdapter.add(new ListRow(headerItem, cursorObjectAdapter));
                }
                cursor.moveToNext();
            }
            HeaderItem headerItem2 = new HeaderItem(getString(R.string.refresh_list));
            ArrayObjectAdapter arrayObjectAdapter = new ArrayObjectAdapter(new GridItemPresenter(this));
            arrayObjectAdapter.add(getString(R.string.refresh_grid));
            this.mCategoryRowAdapter.add(new ListRow(headerItem2, arrayObjectAdapter));
            startEntranceTransition();
            return;
        }
        this.mVideoCursorAdapters.get(Integer.valueOf(id)).changeCursor(cursor);
    }

    @Override // android.app.LoaderManager.LoaderCallbacks
    public void onLoaderReset(Loader<Cursor> loader) {
        int id = loader.getId();
        if (id != CATEGORY_LOADER) {
            this.mVideoCursorAdapters.get(Integer.valueOf(id)).changeCursor(null);
        } else {
            this.mCategoryRowAdapter.clear();
        }
    }

    private class UpdateBackgroundTask extends TimerTask {
        private UpdateBackgroundTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            MainFragment.this.mHandler.post(new Runnable() { // from class: com.android.s4u.ui.MainFragment.UpdateBackgroundTask.1
                @Override // java.lang.Runnable
                public void run() {
                    if (MainFragment.this.mBackgroundURI != null) {
                        MainFragment.this.updateBackground(MainFragment.this.mBackgroundURI.toString());
                    }
                }
            });
        }
    }

    private final class ItemViewClickedListener implements OnItemViewClickedListener {
        private ItemViewClickedListener() {
        }

        @Override // android.support.v17.leanback.widget.BaseOnItemViewClickedListener
        public void onItemClicked(Presenter.ViewHolder viewHolder, Object obj, RowPresenter.ViewHolder viewHolder2, Row row) {
            if (obj instanceof Video) {
                Intent intent = new Intent(MainFragment.this.getActivity(), (Class<?>) VideoDetailsActivity.class);
                intent.putExtra(VideoDetailsActivity.VIDEO, (Video) obj);
                MainFragment.this.getActivity().startActivity(intent, ActivityOptionsCompat.makeSceneTransitionAnimation(MainFragment.this.getActivity(), ((ImageCardView) viewHolder.view).getMainImageView(), VideoDetailsActivity.SHARED_ELEMENT_NAME).toBundle());
                return;
            }
            if (obj instanceof String) {
                String str = (String) obj;
                if (str.contains(MainFragment.this.getString(R.string.grid_view))) {
                    MainFragment.this.startActivity(new Intent(MainFragment.this.getActivity(), (Class<?>) VerticalGridActivity.class), ActivityOptionsCompat.makeSceneTransitionAnimation(MainFragment.this.getActivity(), new Pair[0]).toBundle());
                    return;
                }
                if (str.contains(MainFragment.this.getString(R.string.guidedstep_first_title))) {
                    MainFragment.this.startActivity(new Intent(MainFragment.this.getActivity(), (Class<?>) GuidedStepActivity.class), ActivityOptionsCompat.makeSceneTransitionAnimation(MainFragment.this.getActivity(), new Pair[0]).toBundle());
                } else if (str.contains(MainFragment.this.getString(R.string.error_fragment))) {
                    MainFragment.this.getFragmentManager().beginTransaction().replace(R.id.main_frame, new BrowseErrorFragment()).addToBackStack(null).commit();
                } else if (str.contains(MainFragment.this.getString(R.string.personal_settings))) {
                    MainFragment.this.startActivity(new Intent(MainFragment.this.getActivity(), (Class<?>) SettingsActivity.class), ActivityOptionsCompat.makeSceneTransitionAnimation(MainFragment.this.getActivity(), new Pair[0]).toBundle());
                } else if (str.contains(MainFragment.this.getString(R.string.refresh_grid))) {
                    MainFragment.this.getActivity().startService(new Intent(MainFragment.this.getActivity(), (Class<?>) FetchVideoService.class));
                } else {
                    Toast.makeText(MainFragment.this.getActivity(), str, 0).show();
                }
            }
        }
    }

    private final class ItemViewSelectedListener implements OnItemViewSelectedListener {
        private ItemViewSelectedListener() {
        }

        @Override // android.support.v17.leanback.widget.BaseOnItemViewSelectedListener
        public void onItemSelected(Presenter.ViewHolder viewHolder, Object obj, RowPresenter.ViewHolder viewHolder2, Row row) {
            if (obj instanceof Video) {
                MainFragment.this.mBackgroundURI = Uri.parse(((Video) obj).bgImageUrl);
                MainFragment.this.startBackgroundTimer();
            }
        }
    }
}
