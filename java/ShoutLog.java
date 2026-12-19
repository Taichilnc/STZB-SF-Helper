package com.stzbmumu.helper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONObject;

/* loaded from: classes.dex */
public final class ShoutLog {
    public static final String FILE_NAME = "叫阵.jsonl";
    private static final int MAX_KEEP = 3000;
    public static final String NO_UNION = "无同盟";
    private static final Comparator<Shout> BY_TIME = new Comparator<Shout>() { // from class: com.stzbmumu.helper.ShoutLog.1
        @Override // java.util.Comparator
        public int compare(Shout shout, Shout shout2) {
            if (shout.sec != shout2.sec) {
                return shout.sec < shout2.sec ? -1 : 1;
            }
            return 0;
        }
    };
    private static final Object LOCK = new Object();
    private static final Set<String> SEEN = new HashSet();
    private static final List<Shout> LIST = new ArrayList();
    private static volatile int version = 0;
    private static long loadedLen = -1;
    private static final LinkedBlockingQueue<byte[]> QUEUE = new LinkedBlockingQueue<>(16);
    private static volatile Thread worker = null;
    private static final Pattern ROW = Pattern.compile("\\[(\\d{13}),\\[\\d+,\\d+,(\\d+),\"([^\"]*)\",\"([^\"]*)\",(\\d{10}),(\\d+),\"([^\"]*)\",(\\d+)");
    private static volatile long scene5026Len = -1;
    private static volatile Thread histThread = null;
    private static volatile String histDir = null;

    public static final class Shout {
        public int force;
        public long ms;
        public int rid;
        public long sec;
        public int uid;
        public String name = "";
        public String text = "";
        public String uname = "";

        public String unionKey() {
            String str = this.uname;
            String trim = str == null ? "" : str.trim();
            return trim.length() == 0 ? ShoutLog.NO_UNION : trim;
        }
    }

    public static int version() {
        return version;
    }

    public static int count() {
        int size;
        synchronized (LOCK) {
            size = LIST.size();
        }
        return size;
    }

    public static void consume(byte[] bArr) {
        if (bArr == null || bArr.length < 64 || bArr.length > 2097152) {
            return;
        }
        try {
            QUEUE.offer(bArr);
            startWorker();
        } catch (Throwable unused) {
        }
    }

    private static void startWorker() {
        if (worker != null) {
            return;
        }
        synchronized (ShoutLog.class) {
            if (worker != null) {
                return;
            }
            Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.ShoutLog.2
                @Override // java.lang.Runnable
                public void run() {
                    while (true) {
                        try {
                            try {
                                ShoutLog.parseFrame((byte[]) ShoutLog.QUEUE.take());
                            } catch (Throwable unused) {
                            }
                        } catch (InterruptedException unused2) {
                            return;
                        }
                    }
                }
            }, "shout-parse");
            thread.setDaemon(true);
            thread.start();
            worker = thread;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void parseFrame(byte[] bArr) {
        if (bArr == null || bArr.length < 64) {
            return;
        }
        try {
            byte[] bArr2 = new byte[bArr.length];
            for (int i = 0; i < bArr.length; i++) {
                bArr2[i] = (byte) (bArr[i] ^ 152);
            }
            parseInto(new String(bArr2, "UTF-8"));
        } catch (Throwable unused) {
        }
    }

    private static void parseInto(String str) {
        boolean add;
        try {
            Matcher matcher = ROW.matcher(str);
            ArrayList arrayList = null;
            while (matcher.find()) {
                Shout shout = new Shout();
                try {
                    shout.ms = Long.parseLong(matcher.group(1));
                    shout.rid = Integer.parseInt(matcher.group(2));
                    shout.name = matcher.group(3);
                    shout.text = matcher.group(4);
                    shout.sec = Long.parseLong(matcher.group(5));
                    shout.uid = Integer.parseInt(matcher.group(6));
                    shout.uname = matcher.group(7);
                    shout.force = Integer.parseInt(matcher.group(8));
                    if (shout.text != null && shout.text.length() != 0 && shout.name != null && shout.name.length() != 0 && shout.sec >= 1500000000) {
                        String str2 = shout.rid + "|" + shout.sec + "|" + shout.text;
                        synchronized (LOCK) {
                            add = SEEN.add(str2);
                        }
                        if (add) {
                            if (arrayList == null) {
                                arrayList = new ArrayList();
                            }
                            arrayList.add(shout);
                        }
                    }
                } catch (Throwable unused) {
                }
            }
            if (arrayList == null || arrayList.isEmpty()) {
                return;
            }
            synchronized (LOCK) {
                List<Shout> list = LIST;
                list.addAll(arrayList);
                Collections.sort(list, BY_TIME);
                if (list.size() > MAX_KEEP) {
                    int size = list.size() - MAX_KEEP;
                    for (int i = 0; i < size; i++) {
                        Shout shout2 = LIST.get(i);
                        if (shout2 != null) {
                            SEEN.remove(shout2.rid + "|" + shout2.sec + "|" + shout2.text);
                        }
                    }
                    LIST.subList(0, size).clear();
                }
                version++;
            }
            appendToFile(arrayList);
        } catch (Throwable unused2) {
        }
    }

    private static void appendToFile(List<Shout> list) {
        String str = Store.DIR;
        if (str == null || str.length() == 0) {
            return;
        }
        FileOutputStream fileOutputStream = null;
        try {
            try {
                File file = new File(str);
                if (!file.exists()) {
                    file.mkdirs();
                }
                FileOutputStream fileOutputStream2 = new FileOutputStream(new File(file, FILE_NAME), true);
                try {
                    StringBuilder sb = new StringBuilder();
                    for (int i = 0; i < list.size(); i++) {
                        sb.append(toJson(list.get(i)));
                        sb.append('\n');
                    }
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

    private static String toJson(Shout shout) {
        try {
            JSONObject jSONObject = new JSONObject();
            jSONObject.put("ms", shout.ms);
            jSONObject.put("sec", shout.sec);
            jSONObject.put("rid", shout.rid);
            jSONObject.put("name", shout.name);
            jSONObject.put("text", shout.text);
            jSONObject.put("uid", shout.uid);
            jSONObject.put("union", shout.uname);
            jSONObject.put("force", shout.force);
            return jSONObject.toString();
        } catch (Throwable unused) {
            return "{}";
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:53:0x00d0  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static synchronized void ensureLoaded() {
        /*
            Method dump skipped, instructions count: 322
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ShoutLog.ensureLoaded():void");
    }

    private static void scheduleHistoryScan(final String str) {
        if (str == null || str.length() == 0) {
            return;
        }
        if (histThread == null || !str.equals(histDir)) {
            try {
                File file = new File(str, "scene5026.jsonl");
                long length = file.exists() ? file.length() : 0L;
                if (length > 0) {
                    if (length == scene5026Len) {
                        return;
                    }
                }
            } catch (Throwable unused) {
            }
            synchronized (ShoutLog.class) {
                if (histThread == null || !str.equals(histDir)) {
                    histDir = str;
                    Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.ShoutLog.3
                        @Override // java.lang.Runnable
                        public void run() {
                            try {
                                ShoutLog.scanScene5026(str);
                                synchronized (ShoutLog.class) {
                                    ShoutLog.histThread = null;
                                }
                            } finally {
                            }
                        }
                    }, "shout-history");
                    thread.setDaemon(true);
                    thread.start();
                    histThread = thread;
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x0093, code lost:
    
        java.lang.Thread.sleep(8);
     */
    /* JADX WARN: Removed duplicated region for block: B:56:0x00ad A[EXC_TOP_SPLITTER, LOOP:3: B:56:0x00ad->B:63:0x00e8, LOOP_START, PHI: r7
      0x00ad: PHI (r7v1 int) = (r7v0 int), (r7v2 int) binds: [B:55:0x00ac, B:63:0x00e8] A[DONT_GENERATE, DONT_INLINE], SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void scanScene5026(java.lang.String r11) {
        /*
            Method dump skipped, instructions count: 261
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ShoutLog.scanScene5026(java.lang.String):void");
    }

    private static void collectFrom(CharSequence charSequence, List<Shout> list) {
        if (charSequence == null || charSequence.length() == 0) {
            return;
        }
        Matcher matcher = ROW.matcher(charSequence);
        while (matcher.find()) {
            Shout shout = new Shout();
            try {
                shout.ms = Long.parseLong(matcher.group(1));
                shout.rid = Integer.parseInt(matcher.group(2));
                shout.name = matcher.group(3);
                shout.text = matcher.group(4);
                shout.sec = Long.parseLong(matcher.group(5));
                shout.uid = Integer.parseInt(matcher.group(6));
                shout.uname = matcher.group(7);
                shout.force = Integer.parseInt(matcher.group(8));
                if (shout.text != null && shout.text.length() != 0 && shout.name != null && shout.name.length() != 0 && shout.sec >= 1500000000) {
                    list.add(shout);
                }
            } catch (Throwable unused) {
            }
        }
    }

    public static List<String> unions() {
        ensureLoaded();
        final HashMap hashMap = new HashMap();
        synchronized (LOCK) {
            int i = 0;
            while (true) {
                List<Shout> list = LIST;
                if (i < list.size()) {
                    String unionKey = list.get(i).unionKey();
                    Integer num = (Integer) hashMap.get(unionKey);
                    int i2 = 1;
                    if (num != null) {
                        i2 = 1 + num.intValue();
                    }
                    hashMap.put(unionKey, Integer.valueOf(i2));
                    i++;
                }
            }
        }
        ArrayList arrayList = new ArrayList(hashMap.keySet());
        Collections.sort(arrayList, new Comparator<String>() { // from class: com.stzbmumu.helper.ShoutLog.4
            @Override // java.util.Comparator
            public int compare(String str, String str2) {
                int intValue = hashMap.get(str) == null ? 0 : ((Integer) hashMap.get(str)).intValue();
                int intValue2 = hashMap.get(str2) != null ? ((Integer) hashMap.get(str2)).intValue() : 0;
                return intValue != intValue2 ? intValue2 - intValue : str.compareTo(str2);
            }
        });
        return arrayList;
    }

    public static int countOf(String str) {
        int i;
        ensureLoaded();
        synchronized (LOCK) {
            int i2 = 0;
            i = 0;
            while (true) {
                List<Shout> list = LIST;
                if (i2 < list.size()) {
                    if (list.get(i2).unionKey().equals(str)) {
                        i++;
                    }
                    i2++;
                }
            }
        }
        return i;
    }

    public static List<Shout> byUnion(String str, int i) {
        ensureLoaded();
        ArrayList arrayList = new ArrayList();
        synchronized (LOCK) {
            for (int size = LIST.size() - 1; size >= 0 && arrayList.size() < i; size--) {
                Shout shout = LIST.get(size);
                if (shout != null && (str == null || str.length() <= 0 || str.equals(shout.unionKey()))) {
                    arrayList.add(shout);
                }
            }
        }
        return arrayList;
    }

    public static List<Shout> recent(int i) {
        return byUnion(null, i);
    }

    public static void clearMemory() {
        synchronized (LOCK) {
            LIST.clear();
            SEEN.clear();
            version++;
        }
    }
}
