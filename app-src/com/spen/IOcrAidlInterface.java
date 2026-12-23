package com.spen;

import android.os.Binder;
import android.os.IBinder;
import android.os.IInterface;
import android.os.Parcel;
import android.os.RemoteException;

/* loaded from: classes.dex */
public interface IOcrAidlInterface extends IInterface {
    public static final String DESCRIPTOR = "com.spen.IOcrAidlInterface";

    void basicTypes(int i, long j, boolean z, float f, double d, String str) throws RemoteException;

    void controlCameraOnScreenOnOff(int i) throws RemoteException;

    void forceStopOcrThreads() throws RemoteException;

    int getCameraStatus() throws RemoteException;

    int getHandMode() throws RemoteException;

    boolean getMultiLineMode() throws RemoteException;

    int getOcrEngineStatus() throws RemoteException;

    void loadOcrEngine() throws RemoteException;

    void openCamera() throws RemoteException;

    void releaseCamera() throws RemoteException;

    void saveOcrImage(boolean z) throws RemoteException;

    void setHandMode(int i) throws RemoteException;

    void setMultiLineMode(boolean z) throws RemoteException;

    void setSaveOcrImageDebugMode(boolean z) throws RemoteException;

    void setWorkStateOcr(boolean z) throws RemoteException;

    void startSpenCamera() throws RemoteException;

    void startSpenOcr() throws RemoteException;

    void stopSpenCamera() throws RemoteException;

    void stopSpenOcr() throws RemoteException;

    public static class Default implements IOcrAidlInterface {
        @Override // com.spen.IOcrAidlInterface
        public void basicTypes(int i, long j, boolean z, float f, double d, String str) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void startSpenOcr() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void stopSpenOcr() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void setMultiLineMode(boolean z) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public boolean getMultiLineMode() throws RemoteException {
            return false;
        }

        @Override // com.spen.IOcrAidlInterface
        public void loadOcrEngine() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public int getOcrEngineStatus() throws RemoteException {
            return 0;
        }

        @Override // com.spen.IOcrAidlInterface
        public void openCamera() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void releaseCamera() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void startSpenCamera() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void stopSpenCamera() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void setWorkStateOcr(boolean z) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void forceStopOcrThreads() throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void saveOcrImage(boolean z) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public int getCameraStatus() throws RemoteException {
            return 0;
        }

        @Override // com.spen.IOcrAidlInterface
        public void setSaveOcrImageDebugMode(boolean z) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public int getHandMode() throws RemoteException {
            return 0;
        }

        @Override // com.spen.IOcrAidlInterface
        public void setHandMode(int i) throws RemoteException {
        }

        @Override // com.spen.IOcrAidlInterface
        public void controlCameraOnScreenOnOff(int i) throws RemoteException {
        }

        @Override // android.os.IInterface
        public IBinder asBinder() {
            return null;
        }
    }

    public static abstract class Stub extends Binder implements IOcrAidlInterface {
        static final int TRANSACTION_basicTypes = 1;
        static final int TRANSACTION_controlCameraOnScreenOnOff = 19;
        static final int TRANSACTION_forceStopOcrThreads = 13;
        static final int TRANSACTION_getCameraStatus = 15;
        static final int TRANSACTION_getHandMode = 17;
        static final int TRANSACTION_getMultiLineMode = 5;
        static final int TRANSACTION_getOcrEngineStatus = 7;
        static final int TRANSACTION_loadOcrEngine = 6;
        static final int TRANSACTION_openCamera = 8;
        static final int TRANSACTION_releaseCamera = 9;
        static final int TRANSACTION_saveOcrImage = 14;
        static final int TRANSACTION_setHandMode = 18;
        static final int TRANSACTION_setMultiLineMode = 4;
        static final int TRANSACTION_setSaveOcrImageDebugMode = 16;
        static final int TRANSACTION_setWorkStateOcr = 12;
        static final int TRANSACTION_startSpenCamera = 10;
        static final int TRANSACTION_startSpenOcr = 2;
        static final int TRANSACTION_stopSpenCamera = 11;
        static final int TRANSACTION_stopSpenOcr = 3;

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
            if (i >= TRANSACTION_basicTypes && i <= 16777215) {
                parcel.enforceInterface(IOcrAidlInterface.DESCRIPTOR);
            }
            if (i == 1598968902) {
                parcel2.writeString(IOcrAidlInterface.DESCRIPTOR);
                return true;
            }
            switch (i) {
                case TRANSACTION_basicTypes /* 1 */:
                    basicTypes(parcel.readInt(), parcel.readLong(), parcel.readInt() != 0, parcel.readFloat(), parcel.readDouble(), parcel.readString());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_startSpenOcr /* 2 */:
                    startSpenOcr();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_stopSpenOcr /* 3 */:
                    stopSpenOcr();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_setMultiLineMode /* 4 */:
                    setMultiLineMode(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getMultiLineMode /* 5 */:
                    boolean multiLineMode = getMultiLineMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(multiLineMode ? 1 : 0);
                    return true;
                case TRANSACTION_loadOcrEngine /* 6 */:
                    loadOcrEngine();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getOcrEngineStatus /* 7 */:
                    int ocrEngineStatus = getOcrEngineStatus();
                    parcel2.writeNoException();
                    parcel2.writeInt(ocrEngineStatus);
                    return true;
                case TRANSACTION_openCamera /* 8 */:
                    openCamera();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_releaseCamera /* 9 */:
                    releaseCamera();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_startSpenCamera /* 10 */:
                    startSpenCamera();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_stopSpenCamera /* 11 */:
                    stopSpenCamera();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_setWorkStateOcr /* 12 */:
                    setWorkStateOcr(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_forceStopOcrThreads /* 13 */:
                    forceStopOcrThreads();
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_saveOcrImage /* 14 */:
                    saveOcrImage(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getCameraStatus /* 15 */:
                    int cameraStatus = getCameraStatus();
                    parcel2.writeNoException();
                    parcel2.writeInt(cameraStatus);
                    return true;
                case TRANSACTION_setSaveOcrImageDebugMode /* 16 */:
                    setSaveOcrImageDebugMode(parcel.readInt() != 0);
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_getHandMode /* 17 */:
                    int handMode = getHandMode();
                    parcel2.writeNoException();
                    parcel2.writeInt(handMode);
                    return true;
                case TRANSACTION_setHandMode /* 18 */:
                    setHandMode(parcel.readInt());
                    parcel2.writeNoException();
                    return true;
                case TRANSACTION_controlCameraOnScreenOnOff /* 19 */:
                    controlCameraOnScreenOnOff(parcel.readInt());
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

            @Override // com.spen.IOcrAidlInterface
            public void basicTypes(int i, long j, boolean z, float f, double d, String str) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    parcelObtain.writeLong(j);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_basicTypes : 0);
                    parcelObtain.writeFloat(f);
                    parcelObtain.writeDouble(d);
                    parcelObtain.writeString(str);
                    this.mRemote.transact(Stub.TRANSACTION_basicTypes, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void startSpenOcr() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_startSpenOcr, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void stopSpenOcr() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_stopSpenOcr, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void setMultiLineMode(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_basicTypes : 0);
                    this.mRemote.transact(Stub.TRANSACTION_setMultiLineMode, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public boolean getMultiLineMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_getMultiLineMode, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt() != 0;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void loadOcrEngine() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_loadOcrEngine, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public int getOcrEngineStatus() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_getOcrEngineStatus, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void openCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_openCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void releaseCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_releaseCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void startSpenCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_startSpenCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void stopSpenCamera() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_stopSpenCamera, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void setWorkStateOcr(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_basicTypes : 0);
                    this.mRemote.transact(Stub.TRANSACTION_setWorkStateOcr, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void forceStopOcrThreads() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_forceStopOcrThreads, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void saveOcrImage(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_basicTypes : 0);
                    this.mRemote.transact(Stub.TRANSACTION_saveOcrImage, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public int getCameraStatus() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_getCameraStatus, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void setSaveOcrImageDebugMode(boolean z) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(z ? Stub.TRANSACTION_basicTypes : 0);
                    this.mRemote.transact(Stub.TRANSACTION_setSaveOcrImageDebugMode, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public int getHandMode() throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    this.mRemote.transact(Stub.TRANSACTION_getHandMode, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                    return parcelObtain2.readInt();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void setHandMode(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(Stub.TRANSACTION_setHandMode, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }

            @Override // com.spen.IOcrAidlInterface
            public void controlCameraOnScreenOnOff(int i) throws RemoteException {
                Parcel parcelObtain = Parcel.obtain();
                Parcel parcelObtain2 = Parcel.obtain();
                try {
                    parcelObtain.writeInterfaceToken(IOcrAidlInterface.DESCRIPTOR);
                    parcelObtain.writeInt(i);
                    this.mRemote.transact(Stub.TRANSACTION_controlCameraOnScreenOnOff, parcelObtain, parcelObtain2, 0);
                    parcelObtain2.readException();
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }
}
