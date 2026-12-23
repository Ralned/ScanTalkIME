package com.jxw.scanpen;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface OcrCallback extends IInterface {
    public static final String DESCRIPTOR = "com.jxw.scanpen.OcrCallback";

    void onJpgResult(String str) throws RemoteException;

    void onResult(String str, boolean z) throws RemoteException;

    void onSpeakTTSEnd() throws RemoteException;

    void onSpeakTTSError() throws RemoteException;

    void onSpeakTTSStart() throws RemoteException;

    void onTranslateResult(String str) throws RemoteException;

    public static class Default implements OcrCallback {
        @Override // com.jxw.scanpen.OcrCallback
        public void onResult(String str, boolean z) throws RemoteException {
        }

        @Override // com.jxw.scanpen.OcrCallback
        public void onSpeakTTSStart() throws RemoteException {
        }

        @Override // com.jxw.scanpen.OcrCallback
        public void onSpeakTTSEnd() throws RemoteException {
        }

        @Override // com.jxw.scanpen.OcrCallback
        public void onSpeakTTSError() throws RemoteException {
        }

        @Override // com.jxw.scanpen.OcrCallback
        public void onTranslateResult(String str) throws RemoteException {
        }

        @Override // com.jxw.scanpen.OcrCallback
        public void onJpgResult(String str) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements OcrCallback {
        static final int TRANSACTION_onJpgResult = 6;
        static final int TRANSACTION_onResult = 1;
        static final int TRANSACTION_onSpeakTTSEnd = 3;
        static final int TRANSACTION_onSpeakTTSError = 4;
        static final int TRANSACTION_onSpeakTTSStart = 2;
        static final int TRANSACTION_onTranslateResult = 5;

        public Stub() {
            attachInterface(this, OcrCallback.DESCRIPTOR);
        }

        public static OcrCallback asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(OcrCallback.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof OcrCallback)) {
                return (OcrCallback) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= TRANSACTION_onResult && i <= 16777215) {
                parcel.enforceInterface(OcrCallback.DESCRIPTOR);
            }
            if (i == 1598968902) {
                parcel2.writeString(OcrCallback.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_onResult /* 1 */:
                    onResult(parcel.readString(), parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onSpeakTTSStart /* 2 */:
                    onSpeakTTSStart();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onSpeakTTSEnd /* 3 */:
                    onSpeakTTSEnd();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onSpeakTTSError /* 4 */:
                    onSpeakTTSError();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onTranslateResult /* 5 */:
                    onTranslateResult(parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_onJpgResult /* 6 */:
                    onJpgResult(parcel.readString());
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements OcrCallback {
            private IBinder mRemote;

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return OcrCallback.DESCRIPTOR;
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onResult(String str, boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_onResult : 0);
                    this.mRemote.transact(Stub.TRANSACTION_onResult, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onSpeakTTSStart() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_onSpeakTTSStart, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onSpeakTTSEnd() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_onSpeakTTSEnd, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onSpeakTTSError() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_onSpeakTTSError, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onTranslateResult(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_onTranslateResult, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.OcrCallback
            public void onJpgResult(String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(OcrCallback.DESCRIPTOR);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_onJpgResult, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
