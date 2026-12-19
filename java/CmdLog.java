package com.stzbmumu.helper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public final class CmdLog {
    private static final int BATCH = 128;
    private static final long FLUSH_MS = 200;
    private static final int CAP = 4096;
    private static final LinkedBlockingQueue<String> QUEUE = new LinkedBlockingQueue<>(CAP);
    private static volatile Thread worker = null;
    private static volatile long dropped = 0;

    public static void offer(String str) {
    }

    public static long droppedCount() {
        return dropped;
    }

    private static synchronized void startWorker() {
        synchronized (CmdLog.class) {
            if (worker != null) {
                return;
            }
            Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.CmdLog.1
                @Override // java.lang.Runnable
                public void run() {
                    CmdLog.loop();
                }
            }, "cmd-log");
            thread.setDaemon(true);
            thread.start();
            worker = thread;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void loop() {
        ArrayList arrayList = new ArrayList(BATCH);
        while (true) {
            try {
                LinkedBlockingQueue<String> linkedBlockingQueue = QUEUE;
                String poll = linkedBlockingQueue.poll(FLUSH_MS, TimeUnit.MILLISECONDS);
                if (poll != null) {
                    arrayList.clear();
                    arrayList.add(poll);
                    linkedBlockingQueue.drainTo(arrayList, 127);
                    flush(arrayList);
                }
            } catch (InterruptedException unused) {
                return;
            } catch (Throwable unused2) {
            }
        }
    }

    private static void flush(List<String> list) {
        String str;
        if (list.isEmpty() || (str = Store.DIR) == null || str.length() == 0) {
            return;
        }
        FileOutputStream fileOutputStream = null;
        try {
            try {
                File file = new File(str);
                if (!file.exists()) {
                    file.mkdirs();
                }
                File file2 = new File(file, "cmd_log.txt");
                StringBuilder sb = new StringBuilder(list.size() * 96);
                for (int i = 0; i < list.size(); i++) {
                    sb.append(list.get(i));
                    sb.append('\n');
                }
                FileOutputStream fileOutputStream2 = new FileOutputStream(file2, true);
                try {
                    fileOutputStream2.write(sb.toString().getBytes("UTF-8"));
                    fileOutputStream2.flush();
                    fileOutputStream2.close();
                } catch (Throwable unused) {
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream != null) {
                        fileOutputStream.close();
                    }
                }
            } catch (Throwable unused2) {
            }
        } catch (Throwable unused3) {
        }
    }
}
