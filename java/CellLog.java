package com.stzbmumu.helper;

import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class CellLog {
    public static final String FILTER = "@standby";
    private static final String[] STATE_NAMES = {"待命", "进攻", "调动", "驻守", "撤回", "待命", "驻守", "打平"};
    private static final Object LOCK = new Object();
    private static final Map<Long, Army> BY_ID = new LinkedHashMap();
    private static final Map<Integer, String> BY_NAME = new HashMap();
    private static volatile int version = 0;
    private static long nameLoadedLen = -1;
    private static final Map<Integer, String> nameDirty = new HashMap();
    private static boolean nameChanged = false;
    private static final LinkedBlockingQueue<byte[]> SCENE_QUEUE = new LinkedBlockingQueue<>(8);
    private static volatile Thread sceneWorker = null;
    private static final LinkedBlockingQueue<byte[]> QUEUE = new LinkedBlockingQueue<>(16);
    private static volatile Thread worker = null;
    private static final Pattern ROW_ARMY = Pattern.compile("(\\d{6,9}):\\[(\\d+),(\\d+),(\\d+),(\\d+),(\\d+),(\\d+),[^\\]]*?\"(\\d{1,3},\\d{1,3}(?:;\\d{1,3},\\d{1,3})*;)\".{0,80}?\\},\\d+,\\d+,(\\d{10}),");
    private static final Pattern ROW_UNION = Pattern.compile("(\\d{5,8}):\\[\"([^\"]*)\",\\d+,(\\d+),.*?\\[(\\d+),\\d+,\"([^\"]*)\"\\]");
    private static final Pattern ROW_PLAYER = Pattern.compile("(\\d{5,8}):\\[\"([^\"]*)\",\\d+,(\\d+)");
    private static final Pattern BUILDING = Pattern.compile("(\\d{5,9}):\\{0:\\[\\d+,\\d+,\\d*,\\d*,[^,]*,[^,]*,\"([^\"]*)\"");

    public static final class Army {
        public long at;
        public int fromId;
        public long id;
        public int pid;
        public int state;
        public int toId;
        public String name = "";
        public String union = "";
        public String tyRaw = "";

        public String stateName() {
            int i = this.state;
            if (i >= 0 && i < CellLog.STATE_NAMES.length) {
                return CellLog.STATE_NAMES[this.state];
            }
            return "状态" + this.state;
        }

        public boolean isStandby() {
            int i = this.state;
            return i == 0 || i == 5;
        }

        public String xy(int i) {
            if (i <= 0) {
                return "?";
            }
            return "(" + (i / 10000) + "," + (i % 10000) + ")";
        }
    }

    public static int version() {
        return version;
    }

    public static String cellName(int i) {
        String str;
        synchronized (LOCK) {
            str = BY_NAME.get(Integer.valueOf(i));
        }
        return str == null ? "" : str;
    }

    public static List<Army> allStandby() {
        ArrayList arrayList = new ArrayList();
        synchronized (LOCK) {
            for (Army army : BY_ID.values()) {
                if (army != null && army.isStandby()) {
                    arrayList.add(army);
                }
            }
        }
        Collections.sort(arrayList, new Comparator<Army>() { // from class: com.stzbmumu.helper.CellLog.1
            @Override // java.util.Comparator
            public int compare(Army army2, Army army3) {
                if (army2.at != army3.at) {
                    return army2.at > army3.at ? -1 : 1;
                }
                return Long.compare(army3.id, army2.id);
            }
        });
        return arrayList;
    }

    public static int standbyCount() {
        int i;
        synchronized (LOCK) {
            i = 0;
            for (Army army : BY_ID.values()) {
                if (army != null && army.isStandby()) {
                    i++;
                }
            }
        }
        return i;
    }

    /* JADX WARN: Removed duplicated region for block: B:34:0x006a  */
    /* JADX WARN: Removed duplicated region for block: B:45:? A[RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void ensureNames() {
        /*
            java.lang.String r0 = com.stzbmumu.helper.Store.DIR
            if (r0 == 0) goto L7b
            int r1 = r0.length()
            if (r1 != 0) goto Lc
            goto L7b
        Lc:
            java.io.File r1 = new java.io.File
            java.lang.String r2 = "格子.jsonl"
            r1.<init>(r0, r2)
            boolean r0 = r1.exists()
            if (r0 == 0) goto L7b
            long r2 = r1.length()
            r4 = 0
            int r0 = (r2 > r4 ? 1 : (r2 == r4 ? 0 : -1))
            if (r0 != 0) goto L24
            goto L7b
        L24:
            long r2 = r1.length()
            long r4 = com.stzbmumu.helper.CellLog.nameLoadedLen
            int r0 = (r2 > r4 ? 1 : (r2 == r4 ? 0 : -1))
            if (r0 != 0) goto L2f
            return
        L2f:
            r0 = 0
            java.io.BufferedReader r2 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L5b
            java.io.InputStreamReader r3 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L5b
            java.io.FileInputStream r4 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L5b
            r4.<init>(r1)     // Catch: java.lang.Throwable -> L5b
            java.lang.String r5 = "UTF-8"
            r3.<init>(r4, r5)     // Catch: java.lang.Throwable -> L5b
            r4 = 65536(0x10000, float:9.1835E-41)
            r2.<init>(r3, r4)     // Catch: java.lang.Throwable -> L5b
        L43:
            java.lang.String r0 = r2.readLine()     // Catch: java.lang.Throwable -> L5a
            if (r0 == 0) goto L56
            int r3 = r0.length()     // Catch: java.lang.Throwable -> L5a
            r4 = 32
            if (r3 >= r4) goto L52
            goto L43
        L52:
            parseNamesOnly(r0)     // Catch: java.lang.Throwable -> L43
            goto L43
        L56:
            r2.close()     // Catch: java.lang.Throwable -> L60
            goto L60
        L5a:
            r0 = r2
        L5b:
            if (r0 == 0) goto L60
            r0.close()     // Catch: java.lang.Throwable -> L60
        L60:
            long r0 = r1.length()
            com.stzbmumu.helper.CellLog.nameLoadedLen = r0
            boolean r0 = com.stzbmumu.helper.CellLog.nameChanged
            if (r0 == 0) goto L7b
            java.lang.Object r0 = com.stzbmumu.helper.CellLog.LOCK
            monitor-enter(r0)
            int r1 = com.stzbmumu.helper.CellLog.version     // Catch: java.lang.Throwable -> L78
            int r1 = r1 + 1
            com.stzbmumu.helper.CellLog.version = r1     // Catch: java.lang.Throwable -> L78
            r1 = 0
            com.stzbmumu.helper.CellLog.nameChanged = r1     // Catch: java.lang.Throwable -> L78
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L78
            goto L7b
        L78:
            r1 = move-exception
            monitor-exit(r0)     // Catch: java.lang.Throwable -> L78
            throw r1
        L7b:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.CellLog.ensureNames():void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void parseNamesOnly(String str) {
        if (str.indexOf("\"names\":") >= 0) {
            Matcher matcher = Pattern.compile("\"(\\d{5,9})\":\"([^\"]*)\"").matcher(str);
            while (matcher.find()) {
                try {
                    int parseInt = Integer.parseInt(matcher.group(1));
                    String unescape = unescape(matcher.group(2));
                    if (unescape.length() > 0) {
                        synchronized (LOCK) {
                            BY_NAME.put(Integer.valueOf(parseInt), unescape);
                        }
                    } else {
                        continue;
                    }
                } catch (Throwable unused) {
                }
            }
            return;
        }
        List<String> split = split(str);
        for (int i = 0; i < split.size(); i++) {
            String str2 = split.get(i);
            if (str2.indexOf(":{0:[") >= 0) {
                Matcher matcher2 = BUILDING.matcher(str2);
                while (matcher2.find()) {
                    try {
                        int parseInt2 = Integer.parseInt(matcher2.group(1));
                        String unescape2 = unescape(matcher2.group(2));
                        if (unescape2.length() > 0) {
                            synchronized (LOCK) {
                                BY_NAME.put(Integer.valueOf(parseInt2), unescape2);
                            }
                        } else {
                            continue;
                        }
                    } catch (Throwable unused2) {
                    }
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void appendNames() {
        File file;
        FileOutputStream fileOutputStream;
        String str = Store.DIR;
        if (str == null || str.length() == 0) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        synchronized (LOCK) {
            Map<Integer, String> map = nameDirty;
            if (map.isEmpty()) {
                return;
            }
            sb.append("{\"names\":{");
            boolean z = true;
            for (Map.Entry<Integer, String> entry : map.entrySet()) {
                String value = entry.getValue();
                if (value != null && value.length() != 0) {
                    if (!z) {
                        sb.append(',');
                    }
                    sb.append('\"');
                    sb.append(entry.getKey());
                    sb.append("\":\"");
                    sb.append(value.replace("\"", "").replace("\\", ""));
                    sb.append('\"');
                    z = false;
                }
            }
            sb.append("}}\n");
            FileOutputStream fileOutputStream2 = null;
            try {
                try {
                    File file2 = new File(str);
                    if (!file2.exists()) {
                        file2.mkdirs();
                    }
                    file = new File(file2, "格子.jsonl");
                    fileOutputStream = new FileOutputStream(file, true);
                } catch (Throwable unused) {
                }
                try {
                    fileOutputStream.write(sb.toString().getBytes("UTF-8"));
                    fileOutputStream.flush();
                    nameLoadedLen = file.length();
                    synchronized (LOCK) {
                        nameDirty.clear();
                    }
                    fileOutputStream.close();
                } catch (Throwable unused2) {
                    fileOutputStream2 = fileOutputStream;
                    if (fileOutputStream2 != null) {
                        fileOutputStream2.close();
                    }
                }
            } catch (Throwable unused3) {
            }
        }
    }

    public static void reset() {
        synchronized (LOCK) {
            BY_ID.clear();
            BY_NAME.clear();
            version++;
        }
    }

    public static void consumeScene(byte[] bArr) {
        if (bArr == null || bArr.length < 8 || bArr.length > 4194304) {
            return;
        }
        try {
            SCENE_QUEUE.offer(bArr);
            startSceneWorker();
        } catch (Throwable unused) {
        }
    }

    private static synchronized void startSceneWorker() {
        synchronized (CellLog.class) {
            if (sceneWorker != null) {
                return;
            }
            Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.CellLog.2
                @Override // java.lang.Runnable
                public void run() {
                    while (true) {
                        try {
                            byte[] bArr = (byte[]) CellLog.SCENE_QUEUE.take();
                            try {
                                byte[] bArr2 = new byte[bArr.length];
                                for (int i = 0; i < bArr.length; i++) {
                                    bArr2[i] = (byte) (bArr[i] ^ 152);
                                }
                                CellLog.parseNamesOnly(new String(bArr2, "UTF-8"));
                                CellLog.appendNames();
                                if (CellLog.nameChanged) {
                                    synchronized (CellLog.LOCK) {
                                        CellLog.version++;
                                        CellLog.nameChanged = false;
                                    }
                                } else {
                                    continue;
                                }
                            } catch (Throwable unused) {
                            }
                        } catch (InterruptedException unused2) {
                            return;
                        }
                    }
                }
            }, "cell-scene");
            thread.setDaemon(true);
            thread.start();
            sceneWorker = thread;
        }
    }

    public static void consume(byte[] bArr) {
        if (bArr == null || bArr.length < 8 || bArr.length > 2097152) {
            return;
        }
        try {
            QUEUE.offer(bArr);
            startWorker();
        } catch (Throwable unused) {
        }
    }

    private static synchronized void startWorker() {
        synchronized (CellLog.class) {
            if (worker != null) {
                return;
            }
            Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.CellLog.3
                @Override // java.lang.Runnable
                public void run() {
                    while (true) {
                        try {
                            try {
                                CellLog.parseFrame((byte[]) CellLog.QUEUE.take());
                            } catch (Throwable unused) {
                            }
                        } catch (InterruptedException unused2) {
                            return;
                        }
                    }
                }
            }, "cell-parse");
            thread.setDaemon(true);
            thread.start();
            worker = thread;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void parseFrame(byte[] bArr) {
        try {
            byte[] bArr2 = new byte[bArr.length];
            for (int i = 0; i < bArr.length; i++) {
                bArr2[i] = (byte) (bArr[i] ^ 152);
            }
            parseLine(new String(bArr2, "UTF-8"));
        } catch (Throwable unused) {
        }
    }

    private static void parseLine(String str) {
        List<String> split = split(str);
        if (split.size() < 7) {
            return;
        }
        HashMap hashMap = new HashMap();
        Matcher matcher = ROW_UNION.matcher(split.get(1));
        while (matcher.find()) {
            hashMap.put(matcher.group(1), new String[]{matcher.group(2), matcher.group(5)});
        }
        if (hashMap.isEmpty()) {
            Matcher matcher2 = ROW_PLAYER.matcher(split.get(1));
            while (matcher2.find()) {
                hashMap.put(matcher2.group(1), new String[]{matcher2.group(2), ""});
            }
        }
        for (int i = 0; i < split.size(); i++) {
            String str2 = split.get(i);
            if (str2.indexOf(":{0:[") >= 0) {
                Matcher matcher3 = BUILDING.matcher(str2);
                while (matcher3.find()) {
                    try {
                        int parseInt = Integer.parseInt(matcher3.group(1));
                        String unescape = unescape(matcher3.group(2));
                        if (unescape.length() > 0) {
                            synchronized (LOCK) {
                                String put = BY_NAME.put(Integer.valueOf(parseInt), unescape);
                                nameDirty.put(Integer.valueOf(parseInt), unescape);
                                if (put == null || !put.equals(unescape)) {
                                    nameChanged = true;
                                }
                            }
                        } else {
                            continue;
                        }
                    } catch (Throwable unused) {
                        continue;
                    }
                }
            }
        }
        try {
            appendNames();
        } catch (Throwable unused2) {
        }
        Matcher matcher4 = ROW_ARMY.matcher(split.get(6));
        boolean z = false;
        while (matcher4.find()) {
            try {
                Army army = new Army();
                army.id = Long.parseLong(matcher4.group(1));
                army.state = Integer.parseInt(matcher4.group(2));
                army.pid = Integer.parseInt(matcher4.group(3));
                army.fromId = Integer.parseInt(matcher4.group(4));
                army.toId = Integer.parseInt(matcher4.group(5));
                army.tyRaw = matcher4.group(8);
                try {
                    army.at = Long.parseLong(matcher4.group(9));
                } catch (Throwable unused3) {
                    army.at = 0L;
                }
                String[] strArr = (String[]) hashMap.get(String.valueOf(army.pid));
                if (strArr != null) {
                    army.name = strArr[0];
                    army.union = strArr[1];
                }
                synchronized (LOCK) {
                    Map<Long, Army> map = BY_ID;
                    Army army2 = map.get(Long.valueOf(army.id));
                    if (army.at <= 0) {
                        army.at = (army2 == null || army2.at <= 0) ? System.currentTimeMillis() : army2.at;
                    }
                    if (army2 != null && army2.state == army.state && army2.toId == army.toId && army.tyRaw.equals(army2.tyRaw)) {
                        army2.at = army.at;
                    }
                    map.put(Long.valueOf(army.id), army);
                    z = true;
                }
            } catch (Throwable unused4) {
            }
        }
        if (z || nameChanged) {
            synchronized (LOCK) {
                version++;
                nameChanged = false;
            }
        }
    }

    private static String unescape(String str) {
        int i;
        if (str == null) {
            return "";
        }
        if (str.indexOf("\\u") < 0) {
            return str;
        }
        StringBuilder sb = new StringBuilder(str.length());
        int i2 = 0;
        while (i2 < str.length()) {
            char charAt = str.charAt(i2);
            if (charAt == '\\' && (i = i2 + 5) < str.length() && str.charAt(i2 + 1) == 'u') {
                try {
                    sb.append((char) Integer.parseInt(str.substring(i2 + 2, i2 + 6), 16));
                    i2 = i;
                } catch (Throwable unused) {
                }
                i2++;
            }
            sb.append(charAt);
            i2++;
        }
        return sb.toString();
    }

    private static List<String> split(String str) {
        ArrayList arrayList = new ArrayList();
        int indexOf = str.indexOf(91);
        if (indexOf < 0) {
            return arrayList;
        }
        StringBuilder sb = new StringBuilder();
        int i = 0;
        int i2 = 0;
        boolean z = false;
        while (true) {
            if (indexOf >= str.length()) {
                break;
            }
            char charAt = str.charAt(indexOf);
            if (charAt == '[') {
                i++;
                if (i == 1) {
                    z = true;
                    indexOf++;
                }
            } else if (charAt == ']') {
                i--;
                if (i == 0) {
                    arrayList.add(sb.toString());
                    break;
                }
            } else if (charAt == '{') {
                i2++;
            } else if (charAt == '}') {
                i2--;
            }
            if (z) {
                if (i == 1 && i2 == 0 && charAt == ',') {
                    arrayList.add(sb.toString());
                    sb.setLength(0);
                } else {
                    sb.append(charAt);
                }
            }
            indexOf++;
        }
        return arrayList;
    }
}
