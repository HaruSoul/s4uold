package com.google.android.exoplayer2.text;

import com.google.android.exoplayer2.Format;
import com.google.android.exoplayer2.util.MimeTypes;

/* loaded from: classes.dex */
public interface SubtitleDecoderFactory {
    public static final SubtitleDecoderFactory DEFAULT = new SubtitleDecoderFactory() { // from class: com.google.android.exoplayer2.text.SubtitleDecoderFactory.1
        @Override // com.google.android.exoplayer2.text.SubtitleDecoderFactory
        public boolean supportsFormat(Format format) {
            String str = format.sampleMimeType;
            return MimeTypes.TEXT_VTT.equals(str) || MimeTypes.TEXT_SSA.equals(str) || MimeTypes.APPLICATION_TTML.equals(str) || MimeTypes.APPLICATION_MP4VTT.equals(str) || MimeTypes.APPLICATION_SUBRIP.equals(str) || MimeTypes.APPLICATION_TX3G.equals(str) || MimeTypes.APPLICATION_CEA608.equals(str) || MimeTypes.APPLICATION_MP4CEA608.equals(str) || MimeTypes.APPLICATION_CEA708.equals(str) || MimeTypes.APPLICATION_DVBSUBS.equals(str);
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Removed duplicated region for block: B:35:0x0071  */
        @Override // com.google.android.exoplayer2.text.SubtitleDecoderFactory
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct code enable 'Show inconsistent code' option in preferences
        */
        public com.google.android.exoplayer2.text.SubtitleDecoder createDecoder(com.google.android.exoplayer2.Format r3) {
            /*
                r2 = this;
                java.lang.String r0 = r3.sampleMimeType
                int r1 = r0.hashCode()
                switch(r1) {
                    case -1351681404: goto L66;
                    case -1026075066: goto L5c;
                    case -1004728940: goto L52;
                    case 691401887: goto L48;
                    case 822864842: goto L3e;
                    case 930165504: goto L34;
                    case 1566015601: goto L2a;
                    case 1566016562: goto L1f;
                    case 1668750253: goto L15;
                    case 1693976202: goto Lb;
                    default: goto L9;
                }
            L9:
                goto L71
            Lb:
                java.lang.String r1 = "application/ttml+xml"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 3
                goto L72
            L15:
                java.lang.String r1 = "application/x-subrip"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 4
                goto L72
            L1f:
                java.lang.String r1 = "application/cea-708"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 8
                goto L72
            L2a:
                java.lang.String r1 = "application/cea-608"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 6
                goto L72
            L34:
                java.lang.String r1 = "application/x-mp4-cea-608"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 7
                goto L72
            L3e:
                java.lang.String r1 = "text/x-ssa"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 1
                goto L72
            L48:
                java.lang.String r1 = "application/x-quicktime-tx3g"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 5
                goto L72
            L52:
                java.lang.String r1 = "text/vtt"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 0
                goto L72
            L5c:
                java.lang.String r1 = "application/x-mp4-vtt"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 2
                goto L72
            L66:
                java.lang.String r1 = "application/dvbsubs"
                boolean r0 = r0.equals(r1)
                if (r0 == 0) goto L71
                r0 = 9
                goto L72
            L71:
                r0 = -1
            L72:
                switch(r0) {
                    case 0: goto Lb9;
                    case 1: goto Lb1;
                    case 2: goto Lab;
                    case 3: goto La5;
                    case 4: goto L9f;
                    case 5: goto L97;
                    case 6: goto L8d;
                    case 7: goto L8d;
                    case 8: goto L85;
                    case 9: goto L7d;
                    default: goto L75;
                }
            L75:
                java.lang.IllegalArgumentException r3 = new java.lang.IllegalArgumentException
                java.lang.String r0 = "Attempted to create decoder for unsupported format"
                r3.<init>(r0)
                throw r3
            L7d:
                com.google.android.exoplayer2.text.dvb.DvbDecoder r0 = new com.google.android.exoplayer2.text.dvb.DvbDecoder
                java.util.List<byte[]> r3 = r3.initializationData
                r0.<init>(r3)
                return r0
            L85:
                com.google.android.exoplayer2.text.cea.Cea708Decoder r0 = new com.google.android.exoplayer2.text.cea.Cea708Decoder
                int r3 = r3.accessibilityChannel
                r0.<init>(r3)
                return r0
            L8d:
                com.google.android.exoplayer2.text.cea.Cea608Decoder r0 = new com.google.android.exoplayer2.text.cea.Cea608Decoder
                java.lang.String r1 = r3.sampleMimeType
                int r3 = r3.accessibilityChannel
                r0.<init>(r1, r3)
                return r0
            L97:
                com.google.android.exoplayer2.text.tx3g.Tx3gDecoder r0 = new com.google.android.exoplayer2.text.tx3g.Tx3gDecoder
                java.util.List<byte[]> r3 = r3.initializationData
                r0.<init>(r3)
                return r0
            L9f:
                com.google.android.exoplayer2.text.subrip.SubripDecoder r3 = new com.google.android.exoplayer2.text.subrip.SubripDecoder
                r3.<init>()
                return r3
            La5:
                com.google.android.exoplayer2.text.ttml.TtmlDecoder r3 = new com.google.android.exoplayer2.text.ttml.TtmlDecoder
                r3.<init>()
                return r3
            Lab:
                com.google.android.exoplayer2.text.webvtt.Mp4WebvttDecoder r3 = new com.google.android.exoplayer2.text.webvtt.Mp4WebvttDecoder
                r3.<init>()
                return r3
            Lb1:
                com.google.android.exoplayer2.text.ssa.SsaDecoder r0 = new com.google.android.exoplayer2.text.ssa.SsaDecoder
                java.util.List<byte[]> r3 = r3.initializationData
                r0.<init>(r3)
                return r0
            Lb9:
                com.google.android.exoplayer2.text.webvtt.WebvttDecoder r3 = new com.google.android.exoplayer2.text.webvtt.WebvttDecoder
                r3.<init>()
                return r3
            */
            throw new UnsupportedOperationException("Method not decompiled: com.google.android.exoplayer2.text.SubtitleDecoderFactory.AnonymousClass1.createDecoder(com.google.android.exoplayer2.Format):com.google.android.exoplayer2.text.SubtitleDecoder");
        }
    };

    SubtitleDecoder createDecoder(Format format);

    boolean supportsFormat(Format format);
}
