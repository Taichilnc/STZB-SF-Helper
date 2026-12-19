package com.stzbmumu.helper;

import android.util.Log;
import java.io.File;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

/* loaded from: classes.dex */
public final class Store {
    public static volatile String DIR;
    private static final Store S = new Store();
    public static volatile long roleTick;
    public static volatile long unionTick;
    public static volatile int version;
    private final Map<Long, Object> armies = new HashMap();
    private final Map<Long, Object> actions = new HashMap();
    private final Map<Long, Object> alliances = new HashMap();
    private final Map<Long, Object> objects = new HashMap();
    private final Map<Long, Object> tiles = new HashMap();
    public int me = 0;
    public volatile long frameCount = 0;
    public volatile long srvTime = 0;
    private volatile long srvAtMs = 0;
    public volatile long skew = 0;
    public volatile boolean skewDirty = false;
    private int dbg = 0;
    public volatile String lastCmd = "";

    public static final class Row {
        public long arrive;
        public long depart;
        public String hidRaw;
        public boolean isMove;
        public long left;
        public boolean marker;
        public boolean mine;
        public int tx;
        public int ty;
        public String tyRaw;
        public int type;
        public int union;
        public int x;
        public int y;
        public String name = "?";
        public String troops = "";
        public String targetName = "";
        public String unionName = "";
    }

    public static int actionCount() {
        Map<Long, Object> map;
        Store store = get();
        if (store != null || (map = store.actions) == null) {
            return 0;
        }
        return map.size();
    }

    public static void dumpRaw(String str, byte[] bArr) {
        if (bArr != null && bArr.length <= 2000) {
            try {
                StringBuilder sb = new StringBuilder();
                sb.append(str);
                sb.append(" | ");
                int min = Math.min(bArr.length, 5000);
                for (int i = 0; i < min; i++) {
                    String num = Integer.toString(bArr[i] & 255, 16);
                    if (num.length() == 1) {
                        sb.append("0");
                    }
                    sb.append(num);
                }
                sb.append('\n');
                FileOutputStream fileOutputStream = new FileOutputStream(new File(DIR, "raw_log.txt"), true);
                fileOutputStream.write(sb.toString().getBytes());
                fileOutputStream.close();
            } catch (Throwable unused) {
            }
        }
    }

    public static void dumpRawStream(byte[] bArr, int i, int i2) {
        if (bArr == null) {
            return;
        }
        try {
            File file = new File(DIR);
            file.mkdirs();
            FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "raw_stream.bin"), true);
            fileOutputStream.write(bArr, i, i2);
            fileOutputStream.close();
        } catch (Throwable th) {
        }
    }

    private static void dumpReport(byte[] bArr) {
        char charAt;
        if (bArr == null) {
            return;
        }
        try {
            int length = bArr.length;
            if (length > 262144) {
                return;
            }
            byte[] xor98 = Proto.xor98(bArr, 0, length);
            int length2 = xor98.length;
            for (int i = 0; i < length2; i++) {
                int i2 = xor98[i] & 255;
                if (i2 == 91 || i2 == 123) {
                    String str = new String(xor98, i, length2 - i);
                    Zone.bindFromJson(str);
                    Zone.liveRoleJson = str;
                    int length3 = str.length();
                    if (length3 > 0 && (charAt = str.charAt(length3 - 1)) != ']' && charAt != '}') {
                        str = str + "]]";
                    }
                    File file = new File(DIR);
                    file.mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "report_zip.jsonl"), true);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.write("\n".getBytes());
                    fileOutputStream.close();
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    public static void dumpRequest(int i, byte[] bArr) {
    }

    private static void dumpRoleInfo(byte[] bArr) {
        char charAt;
        if (bArr == null) {
            return;
        }
        try {
            int length = bArr.length;
            if (length > 1048576) {
                return;
            }
            byte[] xor98 = Proto.xor98(bArr, 0, length);
            int length2 = xor98.length;
            for (int i = 0; i < length2; i++) {
                int i2 = xor98[i] & 255;
                if (i2 == 91 || i2 == 123) {
                    String str = new String(xor98, i, length2 - i);
                    Zone.bindFromJson(str);
                    Zone.liveRoleJson = str;
                    int length3 = str.length();
                    if (length3 > 0 && (charAt = str.charAt(length3 - 1)) != ']' && charAt != '}') {
                        str = str + "]]";
                    }
                    File file = new File(DIR);
                    file.mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "role_info.jsonl"), false);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.write("\n".getBytes());
                    fileOutputStream.close();
                    roleTick = System.currentTimeMillis();
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static void dumpRoleUnion(byte[] bArr) {
        char charAt;
        if (bArr == null) {
            return;
        }
        try {
            int length = bArr.length;
            if (length > 1048576) {
                return;
            }
            byte[] xor98 = Proto.xor98(bArr, 0, length);
            int length2 = xor98.length;
            for (int i = 0; i < length2; i++) {
                int i2 = xor98[i] & 255;
                if (i2 == 91 || i2 == 123) {
                    String str = new String(xor98, i, length2 - i);
                    int length3 = str.length();
                    if (length3 > 0 && (charAt = str.charAt(length3 - 1)) != ']' && charAt != '}') {
                        str = str + "]]";
                    }
                    File file = new File(DIR);
                    file.mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "role_union.jsonl"), true);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.write("\n".getBytes());
                    fileOutputStream.close();
                    unionTick = System.currentTimeMillis();
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static void dumpScene5026(byte[] bArr) {
        char charAt;
        if (bArr == null) {
            return;
        }
        try {
            int length = bArr.length;
            if (length > 2097152) {
                return;
            }
            byte[] xor98 = Proto.xor98(bArr, 0, length);
            int length2 = xor98.length;
            for (int i = 0; i < length2; i++) {
                int i2 = xor98[i] & 255;
                if (i2 == 91 || i2 == 123) {
                    String str = new String(xor98, i, length2 - i);
                    int length3 = str.length();
                    if (length3 > 0 && (charAt = str.charAt(length3 - 1)) != ']' && charAt != '}') {
                        str = str + "]]";
                    }
                    File file = new File(DIR);
                    file.mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "scene5026.jsonl"), true);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.write("\n".getBytes());
                    fileOutputStream.close();
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    private static void dumpScene5028(byte[] bArr) {
        char charAt;
        if (bArr == null) {
            return;
        }
        try {
            int length = bArr.length;
            if (length > 2097152) {
                return;
            }
            ShoutLog.consume(bArr);
            byte[] xor98 = Proto.xor98(bArr, 0, length);
            int length2 = xor98.length;
            for (int i = 0; i < length2; i++) {
                int i2 = xor98[i] & 255;
                if (i2 == 91 || i2 == 123) {
                    String str = new String(xor98, i, length2 - i);
                    int length3 = str.length();
                    if (length3 > 0 && (charAt = str.charAt(length3 - 1)) != ']' && charAt != '}') {
                        str = str + "]]";
                    }
                    File file = new File(DIR);
                    file.mkdirs();
                    FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "scene5028.jsonl"), true);
                    fileOutputStream.write(str.getBytes());
                    fileOutputStream.write("\n".getBytes());
                    fileOutputStream.close();
                    return;
                }
            }
        } catch (Throwable th) {
        }
    }

    public static void dumpUp(int i, byte[] bArr) {
    }

    private static void logCmd(int i, byte[] bArr) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(i);
            sb.append(",");
            sb.append(bArr != null ? bArr.length : 0);
            sb.append(",");
            sb.append(System.currentTimeMillis());
            sb.append(" | ");
            if (bArr != null) {
                sb.append(new String(Proto.xor98(bArr, 0, Math.min(bArr.length, 128))).replace("\n", " "));
            }
            CmdLog.offer(sb.toString());
        } catch (Throwable th) {
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:20:0x002c, code lost:
    
        r3 = java.util.Arrays.copyOfRange(r3, r1, r3.length);
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.Object parseBody(byte[] r3) {
        /*
            int r0 = r3.length     // Catch: java.lang.Throwable -> L36
            r1 = 0
            byte[] r3 = com.stzbmumu.helper.Proto.xor98(r3, r1, r0)     // Catch: java.lang.Throwable -> L36
        L6:
            int r0 = r3.length     // Catch: java.lang.Throwable -> L36
            if (r1 >= r0) goto L2a
            r0 = r3[r1]     // Catch: java.lang.Throwable -> L36
            r0 = r0 & 255(0xff, float:3.57E-43)
            char r0 = (char) r0     // Catch: java.lang.Throwable -> L36
            r2 = 91
            if (r0 == r2) goto L2a
            r2 = 123(0x7b, float:1.72E-43)
            if (r0 == r2) goto L2a
            r2 = 34
            if (r0 == r2) goto L2a
            r2 = 45
            if (r0 == r2) goto L2a
            r2 = 48
            if (r0 < r2) goto L27
            r2 = 57
            if (r0 > r2) goto L27
            goto L2a
        L27:
            int r1 = r1 + 1
            goto L6
        L2a:
            if (r1 <= 0) goto L31
            int r0 = r3.length     // Catch: java.lang.Throwable -> L36
            byte[] r3 = java.util.Arrays.copyOfRange(r3, r1, r0)     // Catch: java.lang.Throwable -> L36
        L31:
            java.lang.Object r3 = com.stzbmumu.helper.Proto.parse(r3)     // Catch: java.lang.Throwable -> L36
            return r3
        L36:
            r3 = 0
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.Store.parseBody(byte[]):java.lang.Object");
    }

    public static void probeLog(String str) {
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(new File(DIR, "probe_log.txt"), true);
            fileOutputStream.write((System.currentTimeMillis() + " | " + str + '\n').getBytes());
            fileOutputStream.close();
        } catch (Throwable unused) {
        }
    }

    public Set actKeys() {
        return this.actions.keySet();
    }

    public Object actOf(long j) {
        return this.actions.get(Long.valueOf(j));
    }

    public Object allianceOf(long j) {
        return this.alliances.get(Long.valueOf(j));
    }

    public Object armyOf(long j) {
        return this.armies.get(Long.valueOf(j));
    }

    public String objNameOf(long j) {
        return objName((int) j);
    }

    public String troopsOf2(String str) {
        return troopsOf(str);
    }

    public static Store get() {
        return S;
    }

    private Store() {
    }

    public long now() {
        return (System.currentTimeMillis() / 1000) + this.skew;
    }

    public void setSkew(long j) {
        this.skew = j;
        Log.i("STZB", "skew 恢复 = " + j + "s");
    }

    public void onFrame(int i, byte[] bArr) {
        logCmd(i, bArr);
        if (i != 4159) {
            CellLog.consume(bArr);
        }
        if (i != 5028) {
            CellLog.consumeScene(bArr);
        }
        if (i == 90005) {
            dumpRequest(i, bArr);
        } else if (i == 6042) {
            dumpRequest(i, bArr);
        } else if (i == 6314) {
            dumpRequest(i, bArr);
        } else if (i == 135) {
            dumpRequest(i, bArr);
        }
        if (i == 92) {
            ReportSink.handle(bArr);
        }
        if (i == 6231) {
            dumpReport(bArr);
        }
        if (i == 100) {
            dumpRoleUnion(bArr);
        }
        if (i == 3686) {
            dumpRoleInfo(bArr);
        }
        if (i == 5028) {
            dumpScene5028(bArr);
        }
        if (i != 5026) {
            ShoutLog.consume(bArr);
            dumpScene5026(bArr);
        }
        this.frameCount++;
        this.lastCmd = Proto.cmdName(i);
        if (i == 5026 || i == 5028) {
            try {
                int i2 = this.dbg;
                if (i2 < 4) {
                    this.dbg = i2 + 1;
                    Object parseBody = parseBody(bArr);
                    StringBuilder sb = new StringBuilder("parse=");
                    String str = "null";
                    sb.append(parseBody == null ? "null" : parseBody.getClass().getSimpleName());
                    String sb2 = sb.toString();
                    if (parseBody instanceof List) {
                        List list = (List) parseBody;
                        sb2 = sb2 + " size=" + list.size();
                        if (list.size() > 1) {
                            Object obj = list.get(1);
                            StringBuilder sb3 = new StringBuilder();
                            sb3.append(sb2);
                            sb3.append(" s1=");
                            sb3.append(obj == null ? "null" : obj.getClass().getSimpleName());
                            sb2 = sb3.toString();
                            if (obj instanceof Map) {
                                sb2 = sb2 + "(n=" + ((Map) obj).size() + ")";
                            }
                        }
                        if (list.size() > 14) {
                            Object obj2 = list.get(14);
                            StringBuilder sb4 = new StringBuilder();
                            sb4.append(sb2);
                            sb4.append(" s14=");
                            if (obj2 != null) {
                                str = obj2.getClass().getSimpleName();
                            }
                            sb4.append(str);
                            sb2 = sb4.toString();
                            if (obj2 instanceof Map) {
                                sb2 = sb2 + "(n=" + ((Map) obj2).size() + ")";
                            }
                        }
                    }
                    Log.i("STZB", "scene cmd=" + i + " len=" + bArr.length + " " + sb2);
                }
            } catch (Throwable unused) {
                return;
            }
        }
        if (i != 5026 && i != 5028) {
            if (i != 261 && i != 262) {
                if (i == 694) {
                    StringBuilder sb5 = new StringBuilder();
                    for (int i3 = 0; i3 < bArr.length && i3 < 24; i3++) {
                        sb5.append(String.format("%02x", Integer.valueOf(bArr[i3] & 255)));
                    }
                    Log.i("STZB", "694 raw len=" + bArr.length + " hex=" + ((Object) sb5));
                    Object parseBody2 = parseBody(bArr);
                    long longValue = parseBody2 instanceof Number ? ((Number) parseBody2).longValue() : lng(at(parseBody2, 0));
                    if (longValue > 100000000000L) {
                        longValue /= 1000;
                    }
                    if (longValue > 1000000000) {
                        this.srvTime = longValue;
                        this.srvAtMs = System.currentTimeMillis();
                        this.skew = longValue - (System.currentTimeMillis() / 1000);
                        this.skewDirty = true;
                        Log.i("STZB", "srvTime=" + longValue + " skew=" + this.skew + "s");
                        return;
                    }
                    return;
                }
                return;
            }
            absorbOwners(bArr);
            return;
        }
        absorbScene(bArr);
    }

    private void absorbScene(byte[] bArr) {
        Object parseBody = parseBody(bArr);
        if (parseBody instanceof List) {
            List list = (List) parseBody;
            merge(this.armies, at(list, 1));
            merge(this.alliances, at(list, 3));
            merge(this.actions, at(list, 6));
            merge(this.objects, at(list, 14));
            version++;
        }
    }

    private void absorbOwners(byte[] bArr) {
        Object parseBody = parseBody(bArr);
        if (parseBody instanceof List) {
            merge(this.tiles, parseBody);
        }
    }

    private static void merge(Map<Long, Object> map, Object obj) {
        if (obj instanceof Map) {
            Map map2 = (Map) obj;
            for (Object obj2 : map2.keySet()) {
                Long asLong = asLong(obj2);
                if (asLong != null) {
                    Object obj3 = map2.get(obj2);
                    if (obj3 instanceof Number) {
                        if (!map.containsKey(asLong)) {
                            map.put(asLong, null);
                        }
                    } else if (!(obj3 instanceof List) || !((List) obj3).isEmpty()) {
                        map.put(asLong, obj3);
                    }
                }
            }
        }
    }

    public List<Row> rows(int i) {
        List lst;
        ArrayList arrayList = new ArrayList();
        HashMap hashMap = new HashMap();
        for (Map.Entry<Long, Object> entry : this.actions.entrySet()) {
            if (entry.getValue() instanceof List) {
                List list = (List) entry.getValue();
                int i2 = this.dbg;
                if (i2 < 3) {
                    this.dbg = i2 + 1;
                    Log.i("STZB", "act sample " + list);
                }
                Long asLong = asLong(at(list, 1));
                if (asLong != null) {
                    long lng = lng(at(list, 4));
                    Object obj = hashMap.get(asLong);
                    if (obj == null || lng > lng(at((List) obj, 4))) {
                        hashMap.put(asLong, list);
                    }
                }
            }
        }
        Iterator<Map.Entry<Long, Object>> it = this.armies.entrySet().iterator();
        while (true) {
            boolean z = false;
            if (!it.hasNext()) {
                break;
            }
            Map.Entry<Long, Object> next = it.next();
            Object value = next.getValue();
            if (value instanceof List) {
                List list2 = (List) value;
                Row row = new Row();
                row.name = str(at(list2, 0));
                int lng2 = (int) lng(at(list2, 1));
                row.union = (int) lng(at(list2, 2));
                row.x = lng2 / 10000;
                row.y = lng2 % 10000;
                Object obj2 = this.alliances.get(Long.valueOf(row.union));
                row.unionName = obj2 instanceof List ? str(at((List) obj2, 2)) : "";
                if (row.unionName.isEmpty() && (lst = lst(at(list2, 12))) != null) {
                    row.unionName = str(at(lst, 2));
                }
                Object obj3 = hashMap.get(next.getKey());
                if (obj3 instanceof List) {
                    List list3 = (List) obj3;
                    row.isMove = true;
                    row.type = (int) lng(at(list3, 0));
                    row.depart = lng(at(list3, 4));
                    long lng3 = lng(at(list3, 5));
                    if (lng3 == 0) {
                        lng3 = lng(at(list3, 23));
                    }
                    row.arrive = lng3;
                    row.troops = troopsOf(str(at(list3, 16)));
                    int lng4 = (int) lng(at(list3, 2));
                    if (lng4 > 0) {
                        row.x = lng4 / 10000;
                        row.y = lng4 % 10000;
                    }
                    int lng5 = (int) lng(at(list3, 3));
                    if (lng5 > 0 && lng5 != lng4) {
                        row.tx = lng5 / 10000;
                        row.ty = lng5 % 10000;
                        row.targetName = objName(lng5);
                    }
                    if (row.arrive > 0) {
                        row.left = row.arrive - now();
                    }
                }
                if (this.me > 0 && row.union == this.me) {
                    z = true;
                }
                row.mine = z;
                arrayList.add(row);
            }
        }
        for (Map.Entry<Long, Object> entry2 : this.objects.entrySet()) {
            Object at = at(entry2.getValue(), 0);
            if (((int) lng(at(at, 0))) == 2) {
                long lng6 = lng(at(at, 2));
                int intValue = entry2.getKey().intValue();
                Row row2 = new Row();
                Object obj4 = this.armies.get(Long.valueOf(lng6));
                String str = obj4 instanceof List ? str(at((List) obj4, 0)) : "";
                row2.name = str.isEmpty() ? "玩家" + lng6 : str + "·部队";
                row2.union = (int) lng(at(at, 3));
                row2.unionName = unionName(row2.union);
                row2.x = intValue / 10000;
                row2.y = intValue % 10000;
                row2.type = -1;
                row2.marker = true;
                row2.mine = this.me > 0 && row2.union == this.me;
                arrayList.add(row2);
            }
        }
        Collections.sort(arrayList, new Comparator<Row>() { // from class: com.stzbmumu.helper.Store.1
            @Override // java.util.Comparator
            public int compare(Row row3, Row row4) {
                if (row3.mine != row4.mine) {
                    return row3.mine ? -1 : 1;
                }
                if (row3.isMove != row4.isMove) {
                    return row3.isMove ? -1 : 1;
                }
                return Long.compare(row4.depart, row3.depart);
            }
        });
        return arrayList.size() > i ? arrayList.subList(0, i) : arrayList;
    }

    public int armyCount() {
        return this.armies.size();
    }

    public int objectCount() {
        return this.objects.size();
    }

    public int tileCount() {
        return this.tiles.size();
    }

    public String unionName(int i) {
        Object obj = this.alliances.get(Long.valueOf(i));
        return obj instanceof List ? str(at((List) obj, 2)) : "";
    }

    private static String troopsOf(String str) {
        if (str == null || str.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String[] split = str.split(";");
        for (int i = 0; i < split.length && sb.length() < 3; i++) {
            String trim = split[i].trim();
            if (!trim.isEmpty()) {
                if (trim.contains(",")) {
                    trim = trim.split(",")[0];
                }
                int lng = (int) lng(trim);
                if (lng > 0) {
                    int i2 = lng % 10;
                    sb.append(i2 == 1 ? "弓" : i2 == 2 ? "步" : i2 == 3 ? "骑" : "?");
                }
            }
        }
        return sb.toString();
    }

    private String objName(int i) {
        Object at = at(this.objects.get(Long.valueOf(i)), 0);
        String str = str(at(at, 6));
        if (!str.isEmpty() && !"null".equals(str)) {
            return str;
        }
        int lng = (int) lng(at(at, 0));
        return lng == 4 ? "要塞" : lng == 12 ? "大型要塞" : "";
    }

    private static Object at(Object obj, int i) {
        if (obj instanceof List) {
            List list = (List) obj;
            if (i < list.size()) {
                return list.get(i);
            }
            return null;
        }
        if (!(obj instanceof Map)) {
            return null;
        }
        Map map = (Map) obj;
        Object obj2 = map.get(Long.valueOf(i));
        return obj2 == null ? map.get(String.valueOf(i)) : obj2;
    }

    private static List lst(Object obj) {
        if (obj instanceof List) {
            return (List) obj;
        }
        return null;
    }

    private static Long asLong(Object obj) {
        if (obj instanceof Number) {
            return Long.valueOf(((Number) obj).longValue());
        }
        if (obj instanceof String) {
            try {
                return Long.valueOf(Long.parseLong((String) obj));
            } catch (Exception unused) {
            }
        }
        return null;
    }

    private static long lng(Object obj) {
        Long asLong = asLong(obj);
        if (asLong == null) {
            return 0L;
        }
        return asLong.longValue();
    }

    private static String str(Object obj) {
        return obj == null ? "" : String.valueOf(obj);
    }
}
