package com.google.android.exoplayer2.source.hls;

import android.util.Pair;
import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.drm.DrmInitData;
import com.google.android.exoplayer2.extractor.DefaultExtractorInput;
import com.google.android.exoplayer2.extractor.Extractor;
import com.google.android.exoplayer2.extractor.ExtractorInput;
import com.google.android.exoplayer2.metadata.Metadata;
import com.google.android.exoplayer2.metadata.id3.Id3Decoder;
import com.google.android.exoplayer2.metadata.id3.PrivFrame;
import com.google.android.exoplayer2.source.chunk.MediaChunk;
import com.google.android.exoplayer2.source.hls.playlist.HlsMasterPlaylist;
import com.google.android.exoplayer2.upstream.DataSource;
import com.google.android.exoplayer2.upstream.DataSpec;
import com.google.android.exoplayer2.util.ParsableByteArray;
import com.google.android.exoplayer2.util.TimestampAdjuster;
import com.google.android.exoplayer2.util.Util;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/* loaded from: classes.dex */
final class HlsMediaChunk extends MediaChunk {
    private static final String PRIV_TIMESTAMP_FRAME_OWNER = "com.apple.streaming.transportStreamTimestamp";
    private static final AtomicInteger uidSource = new AtomicInteger();
    private int bytesLoaded;
    public final int discontinuitySequenceNumber;
    private final Extractor extractor;
    public final HlsMasterPlaylist.HlsUrl hlsUrl;
    private final ParsableByteArray id3Data;
    private final Id3Decoder id3Decoder;
    private boolean id3TimestampPeeked;
    private final DataSource initDataSource;
    private final DataSpec initDataSpec;
    private boolean initLoadCompleted;
    private int initSegmentBytesLoaded;
    private final boolean isEncrypted;
    private final boolean isMasterTimestampSource;
    private final boolean isPackedAudioExtractor;
    private volatile boolean loadCanceled;
    private volatile boolean loadCompleted;
    private HlsSampleStreamWrapper output;
    private final boolean reusingExtractor;
    private final boolean shouldSpliceIn;
    private final TimestampAdjuster timestampAdjuster;
    public final int uid;

    public HlsMediaChunk(HlsExtractorFactory hlsExtractorFactory, DataSource dataSource, DataSpec dataSpec, DataSpec dataSpec2, HlsMasterPlaylist.HlsUrl hlsUrl, List<Format> list, int i, Object obj, long j, long j2, int i2, int i3, boolean z, TimestampAdjuster timestampAdjuster, HlsMediaChunk hlsMediaChunk, DrmInitData drmInitData, byte[] bArr, byte[] bArr2) {
        DataSpec dataSpec3;
        Extractor extractor;
        super(buildDataSource(dataSource, bArr, bArr2), dataSpec, hlsUrl.format, i, obj, j, j2, i2);
        this.discontinuitySequenceNumber = i3;
        this.initDataSpec = dataSpec2;
        this.hlsUrl = hlsUrl;
        this.isMasterTimestampSource = z;
        this.timestampAdjuster = timestampAdjuster;
        this.isEncrypted = this.dataSource instanceof Aes128DataSource;
        if (hlsMediaChunk != null) {
            this.shouldSpliceIn = hlsMediaChunk.hlsUrl != hlsUrl;
            extractor = (hlsMediaChunk.discontinuitySequenceNumber != i3 || this.shouldSpliceIn) ? null : hlsMediaChunk.extractor;
            dataSpec3 = dataSpec;
        } else {
            this.shouldSpliceIn = false;
            dataSpec3 = dataSpec;
            extractor = null;
        }
        Pair<Extractor, Boolean> pairCreateExtractor = hlsExtractorFactory.createExtractor(extractor, dataSpec3.uri, this.trackFormat, list, drmInitData, timestampAdjuster);
        this.extractor = (Extractor) pairCreateExtractor.first;
        this.isPackedAudioExtractor = ((Boolean) pairCreateExtractor.second).booleanValue();
        this.reusingExtractor = this.extractor == extractor;
        this.initLoadCompleted = this.reusingExtractor && dataSpec2 != null;
        if (this.isPackedAudioExtractor) {
            this.id3Decoder = hlsMediaChunk != null ? hlsMediaChunk.id3Decoder : new Id3Decoder();
            this.id3Data = hlsMediaChunk != null ? hlsMediaChunk.id3Data : new ParsableByteArray(10);
        } else {
            this.id3Decoder = null;
            this.id3Data = null;
        }
        this.initDataSource = dataSource;
        this.uid = uidSource.getAndIncrement();
    }

    public void init(HlsSampleStreamWrapper hlsSampleStreamWrapper) {
        this.output = hlsSampleStreamWrapper;
        hlsSampleStreamWrapper.init(this.uid, this.shouldSpliceIn);
        if (this.reusingExtractor) {
            return;
        }
        this.extractor.init(hlsSampleStreamWrapper);
    }

    @Override // com.google.android.exoplayer2.source.chunk.MediaChunk
    public boolean isLoadCompleted() {
        return this.loadCompleted;
    }

    @Override // com.google.android.exoplayer2.source.chunk.Chunk
    public long bytesLoaded() {
        return this.bytesLoaded;
    }

    @Override // com.google.android.exoplayer2.upstream.Loader.Loadable
    public void cancelLoad() {
        this.loadCanceled = true;
    }

    @Override // com.google.android.exoplayer2.upstream.Loader.Loadable
    public boolean isLoadCanceled() {
        return this.loadCanceled;
    }

    @Override // com.google.android.exoplayer2.upstream.Loader.Loadable
    public void load() throws InterruptedException, IOException {
        maybeLoadInitData();
        if (this.loadCanceled) {
            return;
        }
        loadMedia();
    }

    private void maybeLoadInitData() throws InterruptedException, IOException {
        if (this.initLoadCompleted || this.initDataSpec == null) {
            return;
        }
        DataSpec dataSpecSubrange = this.initDataSpec.subrange(this.initSegmentBytesLoaded);
        try {
            DefaultExtractorInput defaultExtractorInput = new DefaultExtractorInput(this.initDataSource, dataSpecSubrange.absoluteStreamPosition, this.initDataSource.open(dataSpecSubrange));
            int i = 0;
            while (i == 0) {
                try {
                    if (this.loadCanceled) {
                        break;
                    } else {
                        i = this.extractor.read(defaultExtractorInput, null);
                    }
                } finally {
                    this.initSegmentBytesLoaded = (int) (defaultExtractorInput.getPosition() - this.initDataSpec.absoluteStreamPosition);
                }
            }
            Util.closeQuietly(this.dataSource);
            this.initLoadCompleted = true;
        } catch (Throwable th) {
            Util.closeQuietly(this.dataSource);
            throw th;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:11:0x001c  */
    /* JADX WARN: Removed duplicated region for block: B:12:0x0022  */
    /* JADX WARN: Removed duplicated region for block: B:21:0x0061 A[Catch: all -> 0x00a6, TryCatch #1 {all -> 0x00a6, blocks: (B:15:0x0038, B:17:0x004c, B:19:0x0050, B:21:0x0061, B:23:0x006a, B:22:0x0068, B:25:0x006f, B:34:0x0091, B:32:0x0083, B:33:0x0090, B:27:0x0076, B:29:0x007a), top: B:42:0x0038, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x0068 A[Catch: all -> 0x00a6, TryCatch #1 {all -> 0x00a6, blocks: (B:15:0x0038, B:17:0x004c, B:19:0x0050, B:21:0x0061, B:23:0x006a, B:22:0x0068, B:25:0x006f, B:34:0x0091, B:32:0x0083, B:33:0x0090, B:27:0x0076, B:29:0x007a), top: B:42:0x0038, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:25:0x006f A[Catch: all -> 0x00a6, TRY_LEAVE, TryCatch #1 {all -> 0x00a6, blocks: (B:15:0x0038, B:17:0x004c, B:19:0x0050, B:21:0x0061, B:23:0x006a, B:22:0x0068, B:25:0x006f, B:34:0x0091, B:32:0x0083, B:33:0x0090, B:27:0x0076, B:29:0x007a), top: B:42:0x0038, inners: #0 }] */
    /* JADX WARN: Removed duplicated region for block: B:40:0x0076 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void loadMedia() throws java.lang.InterruptedException, java.io.IOException {
        /*
            r13 = this;
            boolean r0 = r13.isEncrypted
            r1 = 1
            r2 = 0
            if (r0 == 0) goto Le
            com.google.android.exoplayer2.upstream.DataSpec r0 = r13.dataSpec
            int r3 = r13.bytesLoaded
            if (r3 == 0) goto L17
            r3 = 1
            goto L18
        Le:
            com.google.android.exoplayer2.upstream.DataSpec r0 = r13.dataSpec
            int r3 = r13.bytesLoaded
            long r3 = (long) r3
            com.google.android.exoplayer2.upstream.DataSpec r0 = r0.subrange(r3)
        L17:
            r3 = 0
        L18:
            boolean r4 = r13.isMasterTimestampSource
            if (r4 != 0) goto L22
            com.google.android.exoplayer2.util.TimestampAdjuster r4 = r13.timestampAdjuster
            r4.waitUntilInitialized()
            goto L38
        L22:
            com.google.android.exoplayer2.util.TimestampAdjuster r4 = r13.timestampAdjuster
            long r4 = r4.getFirstSampleTimestampUs()
            r6 = 9223372036854775807(0x7fffffffffffffff, double:NaN)
            int r4 = (r4 > r6 ? 1 : (r4 == r6 ? 0 : -1))
            if (r4 != 0) goto L38
            com.google.android.exoplayer2.util.TimestampAdjuster r4 = r13.timestampAdjuster
            long r5 = r13.startTimeUs
            r4.setFirstSampleTimestampUs(r5)
        L38:
            com.google.android.exoplayer2.extractor.DefaultExtractorInput r4 = new com.google.android.exoplayer2.extractor.DefaultExtractorInput     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.upstream.DataSource r8 = r13.dataSource     // Catch: java.lang.Throwable -> La6
            long r9 = r0.absoluteStreamPosition     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.upstream.DataSource r5 = r13.dataSource     // Catch: java.lang.Throwable -> La6
            long r11 = r5.open(r0)     // Catch: java.lang.Throwable -> La6
            r7 = r4
            r7.<init>(r8, r9, r11)     // Catch: java.lang.Throwable -> La6
            boolean r0 = r13.isPackedAudioExtractor     // Catch: java.lang.Throwable -> La6
            if (r0 == 0) goto L6d
            boolean r0 = r13.id3TimestampPeeked     // Catch: java.lang.Throwable -> La6
            if (r0 != 0) goto L6d
            long r5 = r13.peekId3PrivTimestamp(r4)     // Catch: java.lang.Throwable -> La6
            r13.id3TimestampPeeked = r1     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.source.hls.HlsSampleStreamWrapper r0 = r13.output     // Catch: java.lang.Throwable -> La6
            r7 = -9223372036854775807(0x8000000000000001, double:-4.9E-324)
            int r7 = (r5 > r7 ? 1 : (r5 == r7 ? 0 : -1))
            if (r7 == 0) goto L68
            com.google.android.exoplayer2.util.TimestampAdjuster r7 = r13.timestampAdjuster     // Catch: java.lang.Throwable -> La6
            long r5 = r7.adjustTsTimestamp(r5)     // Catch: java.lang.Throwable -> La6
            goto L6a
        L68:
            long r5 = r13.startTimeUs     // Catch: java.lang.Throwable -> La6
        L6a:
            r0.setSampleOffsetUs(r5)     // Catch: java.lang.Throwable -> La6
        L6d:
            if (r3 == 0) goto L74
            int r0 = r13.bytesLoaded     // Catch: java.lang.Throwable -> La6
            r4.skipFully(r0)     // Catch: java.lang.Throwable -> La6
        L74:
            if (r2 != 0) goto L91
            boolean r0 = r13.loadCanceled     // Catch: java.lang.Throwable -> L82
            if (r0 != 0) goto L91
            com.google.android.exoplayer2.extractor.Extractor r0 = r13.extractor     // Catch: java.lang.Throwable -> L82
            r2 = 0
            int r2 = r0.read(r4, r2)     // Catch: java.lang.Throwable -> L82
            goto L74
        L82:
            r0 = move-exception
            long r1 = r4.getPosition()     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.upstream.DataSpec r3 = r13.dataSpec     // Catch: java.lang.Throwable -> La6
            long r3 = r3.absoluteStreamPosition     // Catch: java.lang.Throwable -> La6
            r5 = 0
            long r1 = r1 - r3
            int r1 = (int) r1     // Catch: java.lang.Throwable -> La6
            r13.bytesLoaded = r1     // Catch: java.lang.Throwable -> La6
            throw r0     // Catch: java.lang.Throwable -> La6
        L91:
            long r2 = r4.getPosition()     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.upstream.DataSpec r0 = r13.dataSpec     // Catch: java.lang.Throwable -> La6
            long r4 = r0.absoluteStreamPosition     // Catch: java.lang.Throwable -> La6
            r0 = 0
            long r2 = r2 - r4
            int r0 = (int) r2     // Catch: java.lang.Throwable -> La6
            r13.bytesLoaded = r0     // Catch: java.lang.Throwable -> La6
            com.google.android.exoplayer2.upstream.DataSource r0 = r13.dataSource
            com.google.android.exoplayer2.util.Util.closeQuietly(r0)
            r13.loadCompleted = r1
            return
        La6:
            r0 = move-exception
            com.google.android.exoplayer2.upstream.DataSource r1 = r13.dataSource
            com.google.android.exoplayer2.util.Util.closeQuietly(r1)
            throw r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.source.hls.HlsMediaChunk.loadMedia():void");
    }

    private long peekId3PrivTimestamp(ExtractorInput extractorInput) throws InterruptedException, IOException {
        Metadata metadataDecode;
        extractorInput.resetPeekPosition();
        if (!extractorInput.peekFully(this.id3Data.data, 0, 10, true)) {
            return C.TIME_UNSET;
        }
        this.id3Data.reset(10);
        if (this.id3Data.readUnsignedInt24() != Id3Decoder.ID3_TAG) {
            return C.TIME_UNSET;
        }
        this.id3Data.skipBytes(3);
        int synchSafeInt = this.id3Data.readSynchSafeInt();
        int i = synchSafeInt + 10;
        if (i > this.id3Data.capacity()) {
            byte[] bArr = this.id3Data.data;
            this.id3Data.reset(i);
            System.arraycopy(bArr, 0, this.id3Data.data, 0, 10);
        }
        if (!extractorInput.peekFully(this.id3Data.data, 10, synchSafeInt, true) || (metadataDecode = this.id3Decoder.decode(this.id3Data.data, synchSafeInt)) == null) {
            return C.TIME_UNSET;
        }
        int length = metadataDecode.length();
        for (int i2 = 0; i2 < length; i2++) {
            Metadata.Entry entry = metadataDecode.get(i2);
            if (entry instanceof PrivFrame) {
                PrivFrame privFrame = (PrivFrame) entry;
                if (PRIV_TIMESTAMP_FRAME_OWNER.equals(privFrame.owner)) {
                    System.arraycopy(privFrame.privateData, 0, this.id3Data.data, 0, 8);
                    this.id3Data.reset(8);
                    return this.id3Data.readLong() & 8589934591L;
                }
            }
        }
        return C.TIME_UNSET;
    }

    private static DataSource buildDataSource(DataSource dataSource, byte[] bArr, byte[] bArr2) {
        return bArr != null ? new Aes128DataSource(dataSource, bArr, bArr2) : dataSource;
    }
}
