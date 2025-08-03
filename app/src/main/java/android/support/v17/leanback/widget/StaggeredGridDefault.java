package android.support.v17.leanback.widget;

import android.support.v17.leanback.widget.StaggeredGrid;

/* loaded from: classes.dex */
final class StaggeredGridDefault extends StaggeredGrid {
    StaggeredGridDefault() {
    }

    int getRowMax(int i) {
        StaggeredGrid.Location location;
        if (this.mFirstVisibleIndex < 0) {
            return Integer.MIN_VALUE;
        }
        if (this.mReversedFlow) {
            int edge = this.mProvider.getEdge(this.mFirstVisibleIndex);
            if (getLocation(this.mFirstVisibleIndex).row == i) {
                return edge;
            }
            int i2 = this.mFirstVisibleIndex;
            do {
                i2++;
                if (i2 <= getLastIndex()) {
                    location = getLocation(i2);
                    edge += location.offset;
                }
            } while (location.row != i);
            return edge;
        }
        int edge2 = this.mProvider.getEdge(this.mLastVisibleIndex);
        StaggeredGrid.Location location2 = getLocation(this.mLastVisibleIndex);
        if (location2.row == i) {
            return edge2 + location2.size;
        }
        int i3 = this.mLastVisibleIndex;
        do {
            i3--;
            if (i3 >= getFirstIndex()) {
                edge2 -= location2.offset;
                location2 = getLocation(i3);
            }
        } while (location2.row != i);
        return edge2 + location2.size;
        return Integer.MIN_VALUE;
    }

    int getRowMin(int i) {
        StaggeredGrid.Location location;
        if (this.mFirstVisibleIndex < 0) {
            return Integer.MAX_VALUE;
        }
        if (this.mReversedFlow) {
            int edge = this.mProvider.getEdge(this.mLastVisibleIndex);
            StaggeredGrid.Location location2 = getLocation(this.mLastVisibleIndex);
            if (location2.row == i) {
                return edge - location2.size;
            }
            int i2 = this.mLastVisibleIndex;
            do {
                i2--;
                if (i2 >= getFirstIndex()) {
                    edge -= location2.offset;
                    location2 = getLocation(i2);
                }
            } while (location2.row != i);
            return edge - location2.size;
        }
        int edge2 = this.mProvider.getEdge(this.mFirstVisibleIndex);
        if (getLocation(this.mFirstVisibleIndex).row == i) {
            return edge2;
        }
        int i3 = this.mFirstVisibleIndex;
        do {
            i3++;
            if (i3 <= getLastIndex()) {
                location = getLocation(i3);
                edge2 += location.offset;
            }
        } while (location.row != i);
        return edge2;
        return Integer.MAX_VALUE;
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0035  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x006d  */
    @Override // android.support.v17.leanback.widget.Grid
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int findRowMax(boolean r10, int r11, int[] r12) {
        /*
            r9 = this;
            android.support.v17.leanback.widget.Grid$Provider r0 = r9.mProvider
            int r0 = r0.getEdge(r11)
            android.support.v17.leanback.widget.StaggeredGrid$Location r1 = r9.getLocation(r11)
            int r2 = r1.row
            boolean r3 = r9.mReversedFlow
            r4 = 1
            if (r3 == 0) goto L3b
            int r1 = r11 + 1
            r5 = r11
            r6 = r0
            r3 = r2
            r11 = 1
        L17:
            int r7 = r9.mNumRows
            if (r11 >= r7) goto L75
            int r7 = r9.mLastVisibleIndex
            if (r1 > r7) goto L75
            android.support.v17.leanback.widget.StaggeredGrid$Location r7 = r9.getLocation(r1)
            int r8 = r7.offset
            int r0 = r0 + r8
            int r8 = r7.row
            if (r8 == r2) goto L38
            int r2 = r7.row
            int r11 = r11 + 1
            if (r10 == 0) goto L33
            if (r0 <= r6) goto L38
            goto L35
        L33:
            if (r0 >= r6) goto L38
        L35:
            r6 = r0
            r5 = r1
            r3 = r2
        L38:
            int r1 = r1 + 1
            goto L17
        L3b:
            android.support.v17.leanback.widget.Grid$Provider r3 = r9.mProvider
            int r3 = r3.getSize(r11)
            int r3 = r3 + r0
            int r5 = r11 + (-1)
            r6 = r11
            r7 = r3
            r11 = 1
            r3 = r2
        L48:
            int r8 = r9.mNumRows
            if (r11 >= r8) goto L73
            int r8 = r9.mFirstVisibleIndex
            if (r5 < r8) goto L73
            int r1 = r1.offset
            int r0 = r0 - r1
            android.support.v17.leanback.widget.StaggeredGrid$Location r1 = r9.getLocation(r5)
            int r8 = r1.row
            if (r8 == r2) goto L70
            int r2 = r1.row
            int r11 = r11 + 1
            android.support.v17.leanback.widget.Grid$Provider r8 = r9.mProvider
            int r8 = r8.getSize(r5)
            int r8 = r8 + r0
            if (r10 == 0) goto L6b
            if (r8 <= r7) goto L70
            goto L6d
        L6b:
            if (r8 >= r7) goto L70
        L6d:
            r3 = r2
            r6 = r5
            r7 = r8
        L70:
            int r5 = r5 + (-1)
            goto L48
        L73:
            r5 = r6
            r6 = r7
        L75:
            if (r12 == 0) goto L7c
            r10 = 0
            r12[r10] = r3
            r12[r4] = r5
        L7c:
            return r6
        */
        throw new UnsupportedOperationException("Method not decompiled: android.support.v17.leanback.widget.StaggeredGridDefault.findRowMax(boolean, int, int[]):int");
    }

    /* JADX WARN: Removed duplicated region for block: B:16:0x0045  */
    /* JADX WARN: Removed duplicated region for block: B:30:0x006f  */
    @Override // android.support.v17.leanback.widget.Grid
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public int findRowMin(boolean r10, int r11, int[] r12) {
        /*
            r9 = this;
            android.support.v17.leanback.widget.Grid$Provider r0 = r9.mProvider
            int r0 = r0.getEdge(r11)
            android.support.v17.leanback.widget.StaggeredGrid$Location r1 = r9.getLocation(r11)
            int r2 = r1.row
            boolean r3 = r9.mReversedFlow
            r4 = 1
            if (r3 == 0) goto L4b
            android.support.v17.leanback.widget.Grid$Provider r3 = r9.mProvider
            int r3 = r3.getSize(r11)
            int r3 = r0 - r3
            int r5 = r11 + (-1)
            r6 = r11
            r7 = r3
            r11 = 1
            r3 = r2
        L1f:
            int r8 = r9.mNumRows
            if (r11 >= r8) goto L75
            int r8 = r9.mFirstVisibleIndex
            if (r5 < r8) goto L75
            int r1 = r1.offset
            int r0 = r0 - r1
            android.support.v17.leanback.widget.StaggeredGrid$Location r1 = r9.getLocation(r5)
            int r8 = r1.row
            if (r8 == r2) goto L48
            int r2 = r1.row
            int r11 = r11 + 1
            android.support.v17.leanback.widget.Grid$Provider r8 = r9.mProvider
            int r8 = r8.getSize(r5)
            int r8 = r0 - r8
            if (r10 == 0) goto L43
            if (r8 <= r7) goto L48
            goto L45
        L43:
            if (r8 >= r7) goto L48
        L45:
            r3 = r2
            r6 = r5
            r7 = r8
        L48:
            int r5 = r5 + (-1)
            goto L1f
        L4b:
            int r1 = r11 + 1
            r6 = r11
            r7 = r0
            r3 = r2
            r11 = 1
        L51:
            int r5 = r9.mNumRows
            if (r11 >= r5) goto L75
            int r5 = r9.mLastVisibleIndex
            if (r1 > r5) goto L75
            android.support.v17.leanback.widget.StaggeredGrid$Location r5 = r9.getLocation(r1)
            int r8 = r5.offset
            int r0 = r0 + r8
            int r8 = r5.row
            if (r8 == r2) goto L72
            int r2 = r5.row
            int r11 = r11 + 1
            if (r10 == 0) goto L6d
            if (r0 <= r7) goto L72
            goto L6f
        L6d:
            if (r0 >= r7) goto L72
        L6f:
            r7 = r0
            r6 = r1
            r3 = r2
        L72:
            int r1 = r1 + 1
            goto L51
        L75:
            if (r12 == 0) goto L7c
            r10 = 0
            r12[r10] = r3
            r12[r4] = r6
        L7c:
            return r7
        */
        throw new UnsupportedOperationException("Method not decompiled: android.support.v17.leanback.widget.StaggeredGridDefault.findRowMin(boolean, int, int[]):int");
    }

    private int findRowEdgeLimitSearchIndex(boolean z) {
        boolean z2 = false;
        if (z) {
            for (int i = this.mLastVisibleIndex; i >= this.mFirstVisibleIndex; i--) {
                int i2 = getLocation(i).row;
                if (i2 == 0) {
                    z2 = true;
                } else if (z2 && i2 == this.mNumRows - 1) {
                    return i;
                }
            }
            return -1;
        }
        for (int i3 = this.mFirstVisibleIndex; i3 <= this.mLastVisibleIndex; i3++) {
            int i4 = getLocation(i3).row;
            if (i4 == this.mNumRows - 1) {
                z2 = true;
            } else if (z2 && i4 == 0) {
                return i3;
            }
        }
        return -1;
    }

    /* JADX WARN: Code restructure failed: missing block: B:104:0x013e, code lost:
    
        return true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:105:0x013f, code lost:
    
        r1 = r10;
     */
    /* JADX WARN: Code restructure failed: missing block: B:112:0x0156, code lost:
    
        return r7;
     */
    @Override // android.support.v17.leanback.widget.StaggeredGrid
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected boolean appendVisibleItemsWithoutCache(int r14, boolean r15) {
        /*
            Method dump skipped, instructions count: 364
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: android.support.v17.leanback.widget.StaggeredGridDefault.appendVisibleItemsWithoutCache(int, boolean):boolean");
    }

    /* JADX WARN: Code restructure failed: missing block: B:103:0x0139, code lost:
    
        return true;
     */
    /* JADX WARN: Code restructure failed: missing block: B:104:0x013a, code lost:
    
        r0 = r9;
     */
    /* JADX WARN: Code restructure failed: missing block: B:111:0x0151, code lost:
    
        return r6;
     */
    @Override // android.support.v17.leanback.widget.StaggeredGrid
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    protected boolean prependVisibleItemsWithoutCache(int r13, boolean r14) {
        /*
            Method dump skipped, instructions count: 361
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: android.support.v17.leanback.widget.StaggeredGridDefault.prependVisibleItemsWithoutCache(int, boolean):boolean");
    }
}
