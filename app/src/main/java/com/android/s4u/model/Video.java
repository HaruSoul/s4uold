package com.android.s4u.model;

import android.media.MediaDescription;
import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public final class Video implements Parcelable {
    public static final Parcelable.Creator<Video> CREATOR = new Parcelable.Creator<Video>() { // from class: com.android.s4u.model.Video.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Video createFromParcel(Parcel parcel) {
            return new Video(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public Video[] newArray(int i) {
            return new Video[i];
        }
    };
    public final String bgImageUrl;
    public final String cardImageUrl;
    public final String category;
    public final String description;
    public final long id;
    public final String studio;
    public final String title;
    public final String videoUrl;

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    private Video(long j, String str, String str2, String str3, String str4, String str5, String str6, String str7) {
        this.id = j;
        this.category = str;
        this.title = str2;
        this.description = str3;
        this.videoUrl = str4;
        this.bgImageUrl = str5;
        this.cardImageUrl = str6;
        this.studio = str7;
    }

    protected Video(Parcel parcel) {
        this.id = parcel.readLong();
        this.category = parcel.readString();
        this.title = parcel.readString();
        this.description = parcel.readString();
        this.bgImageUrl = parcel.readString();
        this.cardImageUrl = parcel.readString();
        this.videoUrl = parcel.readString();
        this.studio = parcel.readString();
    }

    public boolean equals(Object obj) {
        return (obj instanceof Video) && this.id == ((Video) obj).id;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(this.id);
        parcel.writeString(this.category);
        parcel.writeString(this.title);
        parcel.writeString(this.description);
        parcel.writeString(this.bgImageUrl);
        parcel.writeString(this.cardImageUrl);
        parcel.writeString(this.videoUrl);
        parcel.writeString(this.studio);
    }

    public String toString() {
        return ((((((("Video{id=" + this.id) + ", category='" + this.category + "'") + ", title='" + this.title + "'") + ", videoUrl='" + this.videoUrl + "'") + ", bgImageUrl='" + this.bgImageUrl + "'") + ", cardImageUrl='" + this.cardImageUrl + "'") + ", studio='" + this.cardImageUrl + "'") + "}";
    }

    public static class VideoBuilder {
        private String bgImageUrl;
        private String cardImageUrl;
        private String category;
        private String desc;
        private long id;
        private String studio;
        private String title;
        private String videoUrl;

        public VideoBuilder id(long j) {
            this.id = j;
            return this;
        }

        public VideoBuilder category(String str) {
            this.category = str;
            return this;
        }

        public VideoBuilder title(String str) {
            this.title = str;
            return this;
        }

        public VideoBuilder description(String str) {
            this.desc = str;
            return this;
        }

        public VideoBuilder videoUrl(String str) {
            this.videoUrl = str;
            return this;
        }

        public VideoBuilder bgImageUrl(String str) {
            this.bgImageUrl = str;
            return this;
        }

        public VideoBuilder cardImageUrl(String str) {
            this.cardImageUrl = str;
            return this;
        }

        public VideoBuilder studio(String str) {
            this.studio = str;
            return this;
        }

        public Video buildFromMediaDesc(MediaDescription mediaDescription) {
            return new Video(Long.parseLong(mediaDescription.getMediaId()), "", String.valueOf(mediaDescription.getTitle()), String.valueOf(mediaDescription.getDescription()), "", "", String.valueOf(mediaDescription.getIconUri()), String.valueOf(mediaDescription.getSubtitle()));
        }

        public Video build() {
            return new Video(this.id, this.category, this.title, this.desc, this.videoUrl, this.bgImageUrl, this.cardImageUrl, this.studio);
        }
    }
}
