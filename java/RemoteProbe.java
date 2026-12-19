package com.stzbmumu.helper;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.Socket;
import java.util.Random;

/* loaded from: classes.dex */
public final class RemoteProbe {
    private static volatile long lastSeq;
    private static volatile String lastToken;
    private static volatile boolean started;

    private RemoteProbe() {
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void protect(Socket socket) {
        try {
            Method declaredMethod = ReqReplay.class.getDeclaredMethod("getRelay", null);
            declaredMethod.setAccessible(true);
            Object invoke = declaredMethod.invoke(null, null);
            if (invoke == null) {
                return;
            }
            Field declaredField = invoke.getClass().getDeclaredField("vpn");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(invoke);
            if (obj == null) {
                return;
            }
            obj.getClass().getMethod("protect", Socket.class).invoke(obj, socket);
        } catch (Throwable th) {
            Zone.log("rp protect: " + String.valueOf(th));
        }
    }

    private static long rd32(byte[] bArr, int i) {
        return (bArr[i + 3] & 255) | ((bArr[i] & 255) << 24) | ((bArr[i + 1] & 255) << 16) | ((bArr[i + 2] & 255) << 8);
    }

    private static void wr32(byte[] bArr, int i, long j) {
        bArr[i] = (byte) (j >>> 24);
        bArr[i + 1] = (byte) (j >>> 16);
        bArr[i + 2] = (byte) (j >>> 8);
        bArr[i + 3] = (byte) j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x00b7, code lost:
    
        if (r8 != null) goto L64;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static long[] readCred() {
        /*
            Method dump skipped, instructions count: 214
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.RemoteProbe.readCred():long[]");
    }

    private static byte[] hexBytes(String str) {
        int length = str.length() / 2;
        byte[] bArr = new byte[length];
        for (int i = 0; i < length; i++) {
            int i2 = i * 2;
            bArr[i] = (byte) Integer.parseInt(str.substring(i2, i2 + 2), 16);
        }
        return bArr;
    }

    /* JADX WARN: Code restructure failed: missing block: B:11:0x0013, code lost:
    
        r1 = r1 + 1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static int indexOf(byte[] r5, byte[] r6) {
        /*
            r0 = 0
            r1 = r0
        L2:
            int r2 = r6.length
            int r2 = r2 + r1
            int r3 = r5.length
            if (r2 > r3) goto L1a
            r2 = r0
        L8:
            int r3 = r6.length
            if (r2 >= r3) goto L19
            int r3 = r1 + r2
            r3 = r5[r3]
            r4 = r6[r2]
            if (r3 == r4) goto L16
            int r1 = r1 + 1
            goto L2
        L16:
            int r2 = r2 + 1
            goto L8
        L19:
            return r1
        L1a:
            r5 = -1
            return r5
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.RemoteProbe.indexOf(byte[], byte[]):int");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static long lastBid() {
        File file;
        long j = 0;
        BufferedReader bufferedReader = null;
        try {
            try {
                file = new File(Store.DIR, "report_zip.jsonl");
            } catch (Throwable unused) {
            }
        } catch (Throwable unused2) {
        }
        if (!file.isFile()) {
            return 0L;
        }
        BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
        while (true) {
            try {
                String readLine = bufferedReader2.readLine();
                if (readLine == null) {
                    break;
                }
                int indexOf = readLine.indexOf("\"battle_id\":");
                if (indexOf >= 0) {
                    int i = indexOf + 12;
                    int i2 = i;
                    while (i2 < readLine.length() && Character.isDigit(readLine.charAt(i2))) {
                        i2++;
                    }
                    if (i2 > i) {
                        try {
                            j = Long.parseLong(readLine.substring(i, i2));
                        } catch (Throwable unused3) {
                        }
                    }
                }
            } catch (Throwable unused4) {
                bufferedReader = bufferedReader2;
                if (bufferedReader != null) {
                    bufferedReader.close();
                }
                return j;
            }
        }
        bufferedReader2.close();
        return j;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static byte[] frame(long j, String str, int i, long j2, String str2) throws Exception {
        byte[] bytes = str2.getBytes("UTF-8");
        Random random = new Random();
        byte nextInt = (byte) (random.nextInt(255) + 1);
        int length = bytes.length;
        byte[] bArr = new byte[length];
        for (int i2 = 0; i2 < bytes.length; i2++) {
            bArr[i2] = (byte) (bytes[i2] ^ nextInt);
        }
        byte[] bArr2 = new byte[length + 57];
        wr32(bArr2, 0, length + 53);
        wr32(bArr2, 4, 3608L);
        wr32(bArr2, 8, j);
        byte[] bytes2 = str.getBytes("UTF-8");
        System.arraycopy(bytes2, 0, bArr2, 12, Math.min(32, bytes2.length));
        wr32(bArr2, 44, i);
        wr32(bArr2, 48, j2);
        bArr2[52] = 3;
        bArr2[53] = 109;
        bArr2[54] = (byte) (random.nextInt(94) + 34);
        bArr2[55] = nextInt;
        bArr2[56] = 5;
        System.arraycopy(bArr, 0, bArr2, 57, length);
        return bArr2;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String hex(byte[] bArr, int i) {
        StringBuilder sb = new StringBuilder();
        for (int i2 = 0; i2 < i && i2 < 200; i2++) {
            sb.append(String.format("%02x", Byte.valueOf(bArr[i2])));
        }
        return sb.toString();
    }

    public static synchronized void run(final String str, final int i) {
        synchronized (RemoteProbe.class) {
            if (started) {
                return;
            }
            started = true;
            new Thread(new Runnable() { // from class: com.stzbmumu.helper.RemoteProbe.1
                /* JADX WARN: Removed duplicated region for block: B:79:0x01c2 A[Catch: all -> 0x01c5, TRY_ENTER, TRY_LEAVE, TryCatch #3 {all -> 0x01c5, blocks: (B:79:0x01c2, B:63:0x01a0), top: B:3:0x0008 }] */
                /* JADX WARN: Removed duplicated region for block: B:80:? A[RETURN, SYNTHETIC] */
                @Override // java.lang.Runnable
                /*
                    Code decompiled incorrectly, please refer to instructions dump.
                    To view partially-correct add '--show-bad-code' argument
                */
                public void run() {
                    /*
                        Method dump skipped, instructions count: 461
                        To view this dump add '--comments-level debug' option
                    */
                    throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.RemoteProbe.AnonymousClass1.run():void");
                }
            }, "remote-reuse").start();
        }
    }
}
