package com.jxw.scanpen;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.Parcelable;
import android.os.RemoteException;
import com.jxw.scanpen.OcrCallback;

/* loaded from: classes.dex */
public interface IOcrAidlInterface extends IInterface {
    public static final String DESCRIPTOR = "com.jxw.scanpen.IOcrAidlInterface";

    void SPOCREngineStart() throws RemoteException;

    void SPOCREngineStop() throws RemoteException;

    void getOCREngineResult() throws RemoteException;

    void getTranslateRes(int i, int i2, String str) throws RemoteException;

    void initAEEEngine() throws RemoteException;

    void initOcrConfig(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, boolean z, boolean z2) throws RemoteException;

    void initOcrSdk(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) throws RemoteException;

    boolean isSpeaking() throws RemoteException;

    void playGoogleTTS(int i, String str) throws RemoteException;

    void playSound(int i, String str) throws RemoteException;

    void pushOcr(byte[] bArr, int i) throws RemoteException;

    void pushOcr2(OcrData ocrData, int i) throws RemoteException;

    void registerOcrCallback(OcrCallback ocrCallback) throws RemoteException;

    void setTTSSpeed(int i) throws RemoteException;

    void startCamera() throws RemoteException;

    void stopCamera() throws RemoteException;

    void stopSound() throws RemoteException;

    void unregisterOcrCallback(OcrCallback ocrCallback) throws RemoteException;

    public static class Default implements IOcrAidlInterface {
        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void initOcrSdk(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void SPOCREngineStart() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void SPOCREngineStop() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void pushOcr(byte[] bArr, int i) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void registerOcrCallback(OcrCallback ocrCallback) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void unregisterOcrCallback(OcrCallback ocrCallback) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void getOCREngineResult() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void playSound(int i, String str) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void stopSound() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public boolean isSpeaking() throws RemoteException {
            return false;
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void setTTSSpeed(int i) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void getTranslateRes(int i, int i2, String str) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void initAEEEngine() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void pushOcr2(OcrData ocrData, int i) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void initOcrConfig(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, boolean z, boolean z2) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void playGoogleTTS(int i, String str) throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void startCamera() throws RemoteException {
        }

        @Override // com.jxw.scanpen.IOcrAidlInterface
        public void stopCamera() throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IOcrAidlInterface {
        static final int TRANSACTION_SPOCREngineStart = 2;
        static final int TRANSACTION_SPOCREngineStop = 3;
        static final int TRANSACTION_getOCREngineResult = 7;
        static final int TRANSACTION_getTranslateRes = 12;
        static final int TRANSACTION_initAEEEngine = 13;
        static final int TRANSACTION_initOcrConfig = 15;
        static final int TRANSACTION_initOcrSdk = 1;
        static final int TRANSACTION_isSpeaking = 10;
        static final int TRANSACTION_playGoogleTTS = 16;
        static final int TRANSACTION_playSound = 8;
        static final int TRANSACTION_pushOcr = 4;
        static final int TRANSACTION_pushOcr2 = 14;
        static final int TRANSACTION_registerOcrCallback = 5;
        static final int TRANSACTION_setTTSSpeed = 11;
        static final int TRANSACTION_startCamera = 17;
        static final int TRANSACTION_stopCamera = 18;
        static final int TRANSACTION_stopSound = 9;
        static final int TRANSACTION_unregisterOcrCallback = 6;

        public Stub() {
            attachInterface(this, IOcrAidlInterface.DESCRIPTOR);
        }

        public static IOcrAidlInterface asInterface(IBinder iBinder) {
            if (iBinder == null) {
                return null;
            }
            IInterface iInterfaceQueryLocalInterface = iBinder.queryLocalInterface(IOcrAidlInterface.DESCRIPTOR);
            if (iInterfaceQueryLocalInterface != null && (iInterfaceQueryLocalInterface instanceof IOcrAidlInterface)) {
                return (IOcrAidlInterface) iInterfaceQueryLocalInterface;
            }
            return new Proxy(iBinder);
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return this;
        }

        @Override // android.os.Binder
        public boolean onTransact(int i, Parcel parcel, Parcel parcel2, int i2) throws RemoteException {
            if (i >= TRANSACTION_initOcrSdk && i <= 16777215) {
                parcel.enforceInterface(IOcrAidlInterface.DESCRIPTOR);
            }
            if (i == 1598968902) {
                parcel2.writeString(IOcrAidlInterface.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_initOcrSdk /* 1 */:
                    initOcrSdk(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_SPOCREngineStart /* 2 */:
                    SPOCREngineStart();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_SPOCREngineStop /* 3 */:
                    SPOCREngineStop();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_pushOcr /* 4 */:
                    pushOcr(parcel.createByteArray(), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_registerOcrCallback /* 5 */:
                    registerOcrCallback(OcrCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_unregisterOcrCallback /* 6 */:
                    unregisterOcrCallback(OcrCallback.Stub.asInterface(parcel.readStrongBinder()));
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getOCREngineResult /* 7 */:
                    getOCREngineResult();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_playSound /* 8 */:
                    playSound(parcel.readInt(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_stopSound /* 9 */:
                    stopSound();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_isSpeaking /* 10 */:
                    boolean zIsSpeaking = isSpeaking();
                    parcel2.writeNoException();
                    parcel2.writeInt(zIsSpeaking ? 1 : 0);
                    return true;
                case TRANSACTION_setTTSSpeed /* 11 */:
                    setTTSSpeed(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getTranslateRes /* 12 */:
                    getTranslateRes(parcel.readInt(), parcel.readInt(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_initAEEEngine /* 13 */:
                    initAEEEngine();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_pushOcr2 /* 14 */:
                    pushOcr2((OcrData) _Parcel.readTypedObject(parcel, OcrData.CREATOR), parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_initOcrConfig /* 15 */:
                    initOcrConfig(parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt(), parcel.readInt() != 0, parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_playGoogleTTS /* 16 */:
                    playGoogleTTS(parcel.readInt(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_startCamera /* 17 */:
                    startCamera();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_stopCamera /* 18 */:
                    stopCamera();
                    parcel2.writeNoException();
                    return true;
                default:
                    return super.onTransact(i, parcel, parcel2, i2);
            }
        }

        private static class Proxy implements IOcrAidlInterface {
            private IBinder mRemote;

            Proxy(IBinder iBinder) {
                this.mRemote = iBinder;
            }

            @Override // android.os.IInterface
            public IBinder asBinder() {
                return this.mRemote;
            }

            public String getInterfaceDescriptor() {
                return IOcrAidlInterface.DESCRIPTOR;
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void initOcrSdk(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    parcelObtain.writeInt(i4);
                    parcelObtain.writeInt(i5);
                    parcelObtain.writeInt(i6);
                    parcelObtain.writeInt(i7);
                    parcelObtain.writeInt(i8);
                    this.mRemote.transact(Stub.TRANSACTION_initOcrSdk, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void SPOCREngineStart() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_SPOCREngineStart, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void SPOCREngineStop() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_SPOCREngineStop, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void pushOcr(byte[] bArr, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeByteArray(bArr);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(Stub.TRANSACTION_pushOcr, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void registerOcrCallback(OcrCallback ocrCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(ocrCallback);
                    this.mRemote.transact(Stub.TRANSACTION_registerOcrCallback, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void unregisterOcrCallback(OcrCallback ocrCallback) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeStrongInterface(ocrCallback);
                    this.mRemote.transact(Stub.TRANSACTION_unregisterOcrCallback, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void getOCREngineResult() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_getOCREngineResult, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void playSound(int i, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_playSound, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void stopSound() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_stopSound, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public boolean isSpeaking() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_isSpeaking, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void setTTSSpeed(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(Stub.TRANSACTION_setTTSSpeed, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void getTranslateRes(int i, int i2, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_getTranslateRes, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void initAEEEngine() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_initAEEEngine, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void pushOcr2(OcrData ocrData, int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    _Parcel.writeTypedObject(parcelObtain, ocrData, 0);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(Stub.TRANSACTION_pushOcr2, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void initOcrConfig(int i, int i2, int i3, int i4, int i5, int i6, int i7, int i8, boolean z, boolean z2) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeInt(i2);
                    parcelObtain.writeInt(i3);
                    parcelObtain.writeInt(i4);
                    parcelObtain.writeInt(i5);
                    parcelObtain.writeInt(i6);
                    parcelObtain.writeInt(i7);
                    parcelObtain.writeInt(i8);
                    int i9 = Stub.TRANSACTION_initOcrSdk;
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_initOcrSdk : 0);
                    if (!z2) {
                        i9 = 0;
                    }
                    parcelObtain.writeInt(i9);
                    this.mRemote.transact(Stub.TRANSACTION_initOcrConfig, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void playGoogleTTS(int i, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_playGoogleTTS, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void startCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_startCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.jxw.scanpen.IOcrAidlInterface
            public void stopCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_stopCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }

    public static class _Parcel {
        /* JADX INFO: Access modifiers changed from: private */
        public static <T> T readTypedObject(Parcel parcel, Parcelable.Creator<T> creator) {
            if (parcel.readInt() != 0) {
                return creator.createFromParcel(parcel);
            }
            return null;
        }

        /* JADX INFO: Access modifiers changed from: private */
        public static <T extends Parcelable> void writeTypedObject(Parcel parcel, T t, int i) {
            if (t != null) {
                parcel.writeInt(1);
                t.writeToParcel(parcel, i);
            } else {
                parcel.writeInt(0);
            }
        }
    }
}
