package com.stzbmumu.helper;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes.dex */
public final class ReportSink {
    private static volatile Thread worker;
    private static final Object LOCK = new Object();
    private static final Set<String> SEEN = new HashSet();
    private static boolean loaded = false;
    private static final LinkedBlockingQueue<byte[]> QUEUE = new LinkedBlockingQueue<>(64);

    public static void handle(byte[] bArr) {
        if (bArr == null || bArr.length < 20) {
            return;
        }
        if (worker == null) {
            synchronized (ReportSink.class) {
                if (worker == null) {
                    Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.ReportSink.1
                        @Override // java.lang.Runnable
                        public void run() {
                            while (true) {
                                try {
                                    ReportSink.parseAndWrite((byte[]) ReportSink.QUEUE.take());
                                } catch (Throwable unused) {
                                }
                            }
                        }
                    }, "report-sink");
                    thread.setDaemon(true);
                    thread.start();
                    worker = thread;
                }
            }
        }
        QUEUE.offer(bArr);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void parseAndWrite(byte[] bArr) {
        if (bArr == null || bArr.length < 20) {
            return;
        }
        try {
            int length = bArr.length;
            byte[] bArr2 = new byte[length];
            for (int i = 0; i < bArr.length; i++) {
                bArr2[i] = (byte) (bArr[i] ^ 152);
            }
            int i2 = 0;
            while (true) {
                if (i2 >= length) {
                    i2 = -1;
                    break;
                }
                byte b = bArr2[i2];
                if (b == 91 || b == 123) {
                    break;
                } else {
                    i2++;
                }
            }
            if (i2 < 0) {
                return;
            }
            Object nextValue = new JSONTokener(new String(bArr2, i2, length - i2, "UTF-8")).nextValue();
            ArrayList<JSONObject> arrayList = new ArrayList();
            walk(nextValue, arrayList);
            if (arrayList.isEmpty()) {
                return;
            }
            synchronized (LOCK) {
                if (!loaded) {
                    loadSeen();
                    loaded = true;
                }
                File file = new File(Store.DIR);
                if (!file.exists()) {
                    file.mkdirs();
                }
                FileOutputStream fileOutputStream = null;
                try {
                    FileOutputStream fileOutputStream2 = new FileOutputStream(new File(file, "report_raw.jsonl"), true);
                    try {
                        for (JSONObject jSONObject : arrayList) {
                            String valueOf = String.valueOf(jSONObject.optLong("battle_id", 0L));
                            if (!"0".equals(valueOf)) {
                                Set<String> set = SEEN;
                                if (!set.contains(valueOf)) {
                                    set.add(valueOf);
                                    JSONArray jSONArray = new JSONArray();
                                    jSONArray.put(0);
                                    jSONArray.put(jSONObject);
                                    fileOutputStream2.write(jSONArray.toString().getBytes("UTF-8"));
                                    fileOutputStream2.write(10);
                                }
                            }
                        }
                        fileOutputStream2.flush();
                        try {
                            fileOutputStream2.close();
                        } catch (Throwable unused) {
                        }
                    } catch (Throwable th) {
                        th = th;
                        fileOutputStream = fileOutputStream2;
                        if (fileOutputStream != null) {
                            try {
                                fileOutputStream.close();
                            } catch (Throwable unused2) {
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th2) {
                    th = th2;
                }
            }
        } catch (Throwable unused3) {
        }
    }

    /* renamed from: com.stzbmumu.helper.ReportSink$2, reason: invalid class name */
    class AnonymousClass2 implements Runnable {
        AnonymousClass2() {
        }

        @Override // java.lang.Runnable
        public void run() {
            while (true) {
                try {
                    ReportSink.parseAndWrite((byte[]) ReportSink.QUEUE.take());
                } catch (Throwable unused) {
                }
            }
        }
    }

    private static void loadSeen() {
        File file;
        BufferedReader bufferedReader = null;
        try {
            try {
                file = new File(Store.DIR, "report_raw.jsonl");
            } catch (Throwable unused) {
            }
            if (file.exists()) {
                BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                try {
                    Pattern compile = Pattern.compile("\"battle_id\":(\\d+)");
                    while (true) {
                        String readLine = bufferedReader2.readLine();
                        if (readLine == null) {
                            break;
                        }
                        Matcher matcher = compile.matcher(readLine);
                        while (matcher.find()) {
                            SEEN.add(matcher.group(1));
                        }
                    }
                    bufferedReader2.close();
                } catch (Throwable unused2) {
                    bufferedReader = bufferedReader2;
                    if (bufferedReader != null) {
                        bufferedReader.close();
                    }
                }
            }
        } catch (Throwable unused3) {
        }
    }

    private static void walk(Object obj, List<JSONObject> list) {
        if (obj instanceof JSONObject) {
            JSONObject jSONObject = (JSONObject) obj;
            if (jSONObject.has("attack_name") || jSONObject.has("defend_name")) {
                list.add(jSONObject);
                return;
            }
            Iterator<String> keys = jSONObject.keys();
            while (keys.hasNext()) {
                walk(jSONObject.opt(keys.next()), list);
            }
            return;
        }
        if (obj instanceof JSONArray) {
            JSONArray jSONArray = (JSONArray) obj;
            for (int i = 0; i < jSONArray.length(); i++) {
                walk(jSONArray.opt(i), list);
            }
        }
    }
}
