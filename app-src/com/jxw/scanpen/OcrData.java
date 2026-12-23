package com.jxw.scanpen;

import android.os.Parcel;
import android.os.Parcelable;

/* loaded from: classes.dex */
public class OcrData implements Parcelable {
    public static final Parcelable.Creator<OcrData> CREATOR = new Parcelable.Creator<OcrData>() { // from class: com.jxw.scanpen.OcrData.1
        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public OcrData createFromParcel(Parcel parcel) {
            return new OcrData(parcel);
        }

        /* JADX WARN: Can't rename method to resolve collision */
        @Override // android.os.Parcelable.Creator
        public OcrData[] newArray(int i) {
            return new OcrData[i];
        }
    };
    public Boolean finishStatus;
    public byte[] mData;

    public OcrData() {
    }

    protected OcrData(Parcel parcel) {
        this.mData = parcel.createByteArray();
        this.finishStatus = parcel.readByte() != 0 ? Boolean.TRUE : Boolean.FALSE;
    }

    public byte[] getData() {
        return this.mData;
    }

    public void setData(byte[] bArr) {
        this.mData = bArr;
    }

    public Boolean getFinishStatus() {
        return this.finishStatus;
    }

    public void setFinishStatus(Boolean bool) {
        this.finishStatus = bool;
    }

    @Override // android.os.Parcelable
    public int describeContents() {
        return 0;
    }

    @Override // android.os.Parcelable
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeByteArray(this.mData);
        parcel.writeByte((byte) ((this.finishStatus == null || !this.finishStatus.booleanValue()) ? 0 : 1));
    }
}
