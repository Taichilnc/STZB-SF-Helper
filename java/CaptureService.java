package com.stzbmumu.helper;

import android.R;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.VpnService;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.util.Log;
import com.stzbmumu.helper.Proto;
import com.stzbmumu.helper.TcpRelay;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/* loaded from: classes.dex */
public class CaptureService extends VpnService implements Runnable {
    static final String ADDR = "10.8.66.2";
    private static final String CH = "stzb_helper";
    static final String[][] GAME_NETS = {new String[]{"103.101.191.0", "24"}, new String[]{"222.167.34.0", "24"}, new String[]{"0.0.0.00", "24"}, new String[]{"0.0.0.00", "24"}};
    public static volatile CaptureService INST = null;
    private static final int NOTI_ID = 20737;
    private static final String TAG = "STZB";
    public static volatile CaptureService inst;
    public static volatile Listener listener;
    private ParcelFileDescriptor pfd;
    private TcpRelay relay;
    private Thread worker;
    private final AtomicBoolean running = new AtomicBoolean(false);
    private long frames = 0;
    private long bytes = 0;
    private long lastEmit = 0;
    private int dbgDown = 0;

    public interface Listener {
        void onLog(String str);

        void onStats(long j, long j2);

        void onTunDown(String str);

        void onTunUp(String str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void log(String str) {
        Log.i(TAG, str);
        Listener listener2 = listener;
        if (listener2 != null) {
            listener2.onLog(str);
        }
    }

    private void logRead(int i) {
        int i2 = this.dbgDown;
        if (i2 < 20) {
            this.dbgDown = i2 + 1;
            log("read返回 " + i + "（tun 无数据）running=" + this.running.get());
        }
    }

    static /* synthetic */ int access$108(CaptureService captureService) {
        int i = captureService.dbgDown;
        captureService.dbgDown = i + 1;
        return i;
    }

    static /* synthetic */ long access$214(CaptureService captureService, long j) {
        long j2 = captureService.frames + j;
        captureService.frames = j2;
        return j2;
    }

    @Override // android.app.Service
    public void onCreate() {
        INST = this;
        super.onCreate();
        inst = this;
        try {
            Store.get().setSkew(getSharedPreferences("stzb", 0).getLong("skew", 0L));
        } catch (Throwable unused) {
        }
        startForegroundCompat();
    }

    @Override // android.app.Service
    public int onStartCommand(Intent intent, int i, int i2) {
        int i3;
        ParcelFileDescriptor establish;
        AppInit.init(this);
        if (intent != null && "stop".equals(intent.getAction())) {
            shutdown("用户停止");
            return 2;
        }
        Zone.liveRoleJson = "";
        Zone.liveUnionJson = "";
        Zone.sessionReady = false;
        Zone.resetReportCount();
        if (this.running.get()) {
            return 1;
        }
        try {
            VpnService.Builder builder = new VpnService.Builder(this);
            builder.setSession("率土助手");
            builder.addAddress(ADDR, 24);
            i3 = 0;
            for (String[] strArr : GAME_NETS) {
                try {
                    builder.addRoute(strArr[0], Integer.parseInt(strArr[1]));
                    i3++;
                } catch (Throwable unused) {
                }
            }
            if (i3 == 0) {
                builder.addRoute("0.0.0.0", 0);
                builder.addDnsServer("8.8.8.8");
                builder.addDnsServer("114.114.114.114");
            }
            builder.setBlocking(true);
            if (Build.VERSION.SDK_INT >= 29) {
                builder.setMetered(false);
            }
            builder.addDisallowedApplication(getPackageName());
            establish = builder.establish();
            this.pfd = establish;
        } catch (Throwable th) {
            log("建立 tun 失败：" + th);
            stopSelf();
        }
        if (establish == null) {
            log("establish() 返回 null（授权可能被撤销）");
            stopSelf();
            return 2;
        }
        this.running.set(true);
        log("tun 已建立 fd=" + this.pfd.getFd() + "，已路由 " + i3 + " 个游戏网段");
        notifyTun(ADDR);
        FloatWin.start(this);
        Thread thread = new Thread(this, "tun-reader");
        this.worker = thread;
        thread.start();
        return 1;
    }

    @Override // java.lang.Runnable
    public void run() {
        byte[] bArr = new byte[65535];
        final HashMap hashMap = new HashMap();
        final HashSet hashSet = new HashSet();
        try {
            FileInputStream fileInputStream = new FileInputStream(this.pfd.getFileDescriptor());
            FileOutputStream fileOutputStream = new FileOutputStream(this.pfd.getFileDescriptor());
            TcpRelay tcpRelay = new TcpRelay(this, new TcpRelay.Sink() { // from class: com.stzbmumu.helper.CaptureService.1
                @Override // com.stzbmumu.helper.TcpRelay.Sink
                public void onPayload(int i, int i2, int i3, byte[] bArr2, int i4, int i5) {
                    String str;
                    String str2 = i + ":" + i2 + ">" + i3;
                    if (!hashSet.contains(str2)) {
                        hashSet.add(str2);
                        int min = Math.min(i5, 48);
                        StringBuilder sb = new StringBuilder();
                        for (int i6 = 0; i6 < min; i6++) {
                            sb.append(String.format("%02x", Byte.valueOf(bArr2[i4 + i6])));
                        }
                        try {
                            str = new String(Proto.xor98(bArr2, i4, min), "UTF-8").replace('\n', ' ').replace('\r', ' ');
                        } catch (Throwable unused) {
                            str = "?";
                        }
                        CaptureService captureService = CaptureService.this;
                        StringBuilder sb2 = new StringBuilder();
                        sb2.append(i == 1 ? "down" : "up");
                        sb2.append(i2);
                        sb2.append(">");
                        sb2.append(i3);
                        sb2.append(" first");
                        sb2.append(i5);
                        sb2.append("B hex=");
                        sb2.append((Object) sb);
                        sb2.append(" x98=");
                        sb2.append(str);
                        captureService.log(sb2.toString());
                    }
                    Proto.ByteBuf byteBuf = (Proto.ByteBuf) hashMap.get(str2);
                    if (byteBuf == null) {
                        byteBuf = new Proto.ByteBuf();
                        hashMap.put(str2, byteBuf);
                    }
                    byteBuf.append(bArr2, i4, i5);
                    if (i == 1 && CaptureService.this.dbgDown < 10) {
                        CaptureService.access$108(CaptureService.this);
                        CaptureService.this.log("acc " + str2 + " = " + byteBuf.size());
                    }
                    try {
                        List<Proto.Frame> extract = Proto.extract(byteBuf);
                        if (extract.isEmpty()) {
                            return;
                        }
                        CaptureService.access$214(CaptureService.this, extract.size());
                        for (int i7 = 0; i7 < extract.size(); i7++) {
                            Proto.Frame frame = extract.get(i7);
                            Store store = Store.get();
                            int i8 = frame.cmd;
                            byte[] bArr3 = frame.body;
                            if (i == 0) {
                                Store.dumpRequest(i8, bArr3);
                            } else {
                                Store.dumpUp(i8, bArr3);
                            }
                            store.onFrame(i8, bArr3);
                            if (Store.get().skewDirty) {
                                Store.get().skewDirty = false;
                                try {
                                    CaptureService.this.getSharedPreferences("stzb", 0).edit().putLong("skew", Store.get().skew).apply();
                                } catch (Throwable unused2) {
                                }
                            }
                            if ((CaptureService.this.frames - extract.size()) + i7 < 12) {
                                CaptureService captureService2 = CaptureService.this;
                                StringBuilder sb3 = new StringBuilder();
                                sb3.append(i == 1 ? "↓" : "↑");
                                sb3.append(" ");
                                sb3.append(Proto.cmdName(frame.cmd));
                                sb3.append("(");
                                sb3.append(frame.cmd);
                                sb3.append(") ");
                                sb3.append(frame.body.length);
                                sb3.append("B");
                                captureService2.log(sb3.toString());
                            }
                        }
                    } catch (Throwable th) {
                        CaptureService.this.log("extract 异常 " + th);
                        hashMap.put(str2, new Proto.ByteBuf());
                    }
                }
            }, ADDR);
            this.relay = tcpRelay;
            tcpRelay.setTunOut(fileOutputStream);
            RemoteProbe.run("0.0.0.0", 58608);
            while (this.running.get()) {
                int read = fileInputStream.read(bArr);
                if (read <= 0) {
                    logRead(read);
                } else {
                    this.bytes += read;
                    this.relay.onPacket(bArr, read);
                    long currentTimeMillis = System.currentTimeMillis();
                    if (currentTimeMillis - this.lastEmit > 400) {
                        this.lastEmit = currentTimeMillis;
                        notifyStats(this.frames, this.bytes);
                    }
                }
            }
            closeQuietly();
            this.running.set(false);
            notifyStats(this.frames, this.bytes);
            notifyDown("读取结束");
        } catch (Throwable th) {
            try {
                String valueOf = String.valueOf(th);
                closeQuietly();
                this.running.set(false);
                notifyStats(this.frames, this.bytes);
                notifyDown(valueOf);
            } catch (Throwable th2) {
                closeQuietly();
                this.running.set(false);
                notifyStats(this.frames, this.bytes);
                notifyDown("读取结束");
                stopSelf();
                throw th2;
            }
        }
        stopSelf();
    }

    public void shutdown(String str) {
        log("正在停止：" + str);
        this.running.set(false);
        closeQuietly();
        if (this.relay != null) {
            this.relay = null;
        }
        notifyDown(str);
        stopSelf();
    }

    public static void requestStop(Context context) {
        CaptureService captureService = inst;
        if (captureService != null) {
            captureService.shutdown("用户点击停止");
        } else {
            context.stopService(new Intent(context, (Class<?>) CaptureService.class));
        }
    }

    private void closeQuietly() {
        try {
            ParcelFileDescriptor parcelFileDescriptor = this.pfd;
            if (parcelFileDescriptor != null) {
                parcelFileDescriptor.close();
            }
        } catch (Throwable unused) {
        }
        this.pfd = null;
        Thread thread = this.worker;
        if (thread == null || thread == Thread.currentThread()) {
            return;
        }
        this.worker.interrupt();
    }

    @Override // android.app.Service
    public void onDestroy() {
        INST = null;
        this.running.set(false);
        closeQuietly();
        inst = null;
        super.onDestroy();
    }

    @Override // android.net.VpnService
    public void onRevoke() {
        log("VPN 授权被撤销");
        shutdown("授权撤销");
        super.onRevoke();
    }

    private void startForegroundCompat() {
        try {
            NotificationManager notificationManager = (NotificationManager) getSystemService("notification");
            if (Build.VERSION.SDK_INT >= 26) {
                notificationManager.createNotificationChannel(new NotificationChannel(CH, "采集服务", 2));
            }
            PendingIntent activity = PendingIntent.getActivity(this, 0, new Intent(this, (Class<?>) MainActivity.class), 67108864);
            Notification.Builder builder = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, CH) : new Notification.Builder(this);
            builder.setContentTitle("率土助手").setContentText("正在旁听采集").setSmallIcon(R.drawable.stat_sys_download_done).setContentIntent(activity).setOngoing(true);
            startForeground(NOTI_ID, builder.build());
        } catch (Throwable th) {
            log("前台通知失败：" + th);
        }
    }

    private void notifyTun(String str) {
        Listener listener2 = listener;
        if (listener2 != null) {
            listener2.onTunUp(str);
        }
    }

    private void notifyDown(String str) {
        Listener listener2 = listener;
        if (listener2 != null) {
            listener2.onTunDown(str);
        }
    }

    private void notifyStats(long j, long j2) {
        Log.i(TAG, "stats frames=" + j + " bytes=" + j2 + " armies=" + Store.get().armyCount() + " objects=" + Store.get().objectCount() + " tiles=" + Store.get().tileCount() + " me=" + Store.get().me);
        Listener listener2 = listener;
        if (listener2 != null) {
            listener2.onStats(j, j2);
        }
    }

    public void logToUi(String str) {
        log(str);
    }
}
