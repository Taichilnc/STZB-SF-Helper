package com.stzbmumu.helper;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* loaded from: classes.dex */
public final class Zone {
    private static volatile String dirName = "";
    private static volatile String rawName = "";
    private static volatile String root;
    private static volatile int serverId;
    private static final List<int[]> IDS = new ArrayList();
    private static final List<String> NAMES = new ArrayList();
    private static final String[] DATA_FILES = {"report_raw.jsonl", "report_zip.jsonl", "scene5026.jsonl", "scene5028.jsonl", "cmd_log.txt", "req_log.txt", "wire_log.txt", "role_info.jsonl", "role_union.jsonl", "player_index.json", "格子.jsonl", ShoutLog.FILE_NAME, "战报可视化.html", "injector.log"};
    private static final Pattern SRV_ROW = Pattern.compile("\\[(\\d{3,6}),(\\d{3,6}),\"([^\"]{0,32})\",\"(\\d{1,3}(?:\\.\\d{1,3}){3})\",(\\d{2,5}),(\\d{2,5}),[\\d,\\-]{0,120}?(\\d{1,6}),(\\d{1,3}),(\\d{1,3}),(\\d{9,11}),(\\d{9,11}),\"([^\"]{2,40})\"");
    private static final HashMap<String, Long> SCANNED = new HashMap<>();
    private static volatile Thread watcher = null;
    public static volatile boolean sessionReady = false;
    public static volatile String liveRoleJson = "";
    public static volatile String liveUnionJson = "";
    private static volatile long reportCountLen = -1;
    private static volatile long reportCountPos = 0;
    private static volatile int reportCount = 0;

    public static synchronized String rootDir() {
        synchronized (Zone.class) {
            if (root != null && root.length() > 0) {
                return root;
            }
            String currentDir = currentDir();
            root = currentDir;
            return currentDir;
        }
    }

    public static String rawName() {
        return rawName;
    }

    public static String dirName() {
        return dirName;
    }

    public static int serverId() {
        return serverId;
    }

    public static boolean ready() {
        return dirName.length() > 0;
    }

    public static List<String> allNames() {
        ArrayList arrayList;
        List<String> list = NAMES;
        synchronized (list) {
            arrayList = new ArrayList(list);
        }
        return arrayList;
    }

    public static String sanitize(String str) {
        if (str == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < str.length() && sb.length() < 60; i++) {
            char charAt = str.charAt(i);
            if (charAt == '/' || charAt == '\\') {
                sb.append('-');
            } else if (charAt == ':' || charAt == '*' || charAt == '?' || charAt == '\"' || charAt == '<' || charAt == '>' || charAt == '|') {
                sb.append('_');
            } else if (charAt == '(' || charAt == ')') {
                sb.append('_');
            } else if (charAt < ' ') {
                sb.append('_');
            } else {
                sb.append(charAt);
            }
        }
        String trim = sb.toString().trim();
        while (trim.length() > 0 && (trim.endsWith(".") || trim.endsWith(" "))) {
            trim = trim.substring(0, trim.length() - 1);
        }
        return trim.length() > 0 ? trim : "unknown";
    }

    public static void remember(int i, String str) {
        if (i <= 0 || str == null || str.length() == 0) {
            return;
        }
        synchronized (NAMES) {
            int i2 = 0;
            while (true) {
                List<int[]> list = IDS;
                if (i2 < list.size()) {
                    if (list.get(i2)[0] == i) {
                        NAMES.set(i2, str);
                        return;
                    }
                    i2++;
                } else {
                    list.add(new int[]{i});
                    NAMES.add(str);
                    return;
                }
            }
        }
    }

    public static String nameOf(int i) {
        synchronized (NAMES) {
            int i2 = 0;
            while (true) {
                List<int[]> list = IDS;
                if (i2 < list.size()) {
                    if (list.get(i2)[0] == i) {
                        return NAMES.get(i2);
                    }
                    i2++;
                } else {
                    return "";
                }
            }
        }
    }

    static void log(String str) {
        try {
            String currentDir = (root == null || root.length() <= 0) ? currentDir() : root;
            if (currentDir != null && currentDir.length() != 0) {
                File file = new File(currentDir);
                if (!file.exists()) {
                    file.mkdirs();
                }
                FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "zone.log"), true);
                fileOutputStream.write((new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date()) + "  " + str + "\n").getBytes("UTF-8"));
                fileOutputStream.flush();
                fileOutputStream.close();
            }
        } catch (Throwable unused) {
        }
    }

    private static void fixLegacyNumericDirs(String str, int i, String str2) {
        try {
            File file = new File(str);
            File[] listFiles = file.listFiles();
            if (listFiles == null) {
                return;
            }
            for (File file2 : listFiles) {
                if (file2.isDirectory()) {
                    String name = file2.getName();
                    if (name.length() >= 8) {
                        int i2 = 0;
                        while (true) {
                            if (i2 < name.length()) {
                                if (!Character.isDigit(name.charAt(i2))) {
                                    break;
                                } else {
                                    i2++;
                                }
                            } else {
                                File file3 = new File(file, str2);
                                if (!file3.exists()) {
                                    if (file2.renameTo(file3)) {
                                        log("fixLegacy: 数字目录 " + name + " → " + str2);
                                    }
                                } else {
                                    File[] listFiles2 = file2.listFiles();
                                    if (listFiles2 != null) {
                                        for (File file4 : listFiles2) {
                                            if (file4.isFile()) {
                                                File file5 = new File(file3, file4.getName());
                                                if ((file5.exists() || !file4.renameTo(file5)) && appendFile(file4, file5)) {
                                                    file4.delete();
                                                }
                                            }
                                        }
                                        if (file2.listFiles() != null && file2.listFiles().length == 0) {
                                            file2.delete();
                                        }
                                        log("fixLegacy: 合并数字目录 " + name + " → " + str2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static void cleanupEmptyZones(String str, String str2) {
        File[] listFiles;
        try {
            File[] listFiles2 = new File(str).listFiles();
            if (listFiles2 == null) {
                return;
            }
            for (File file : listFiles2) {
                if (file.isDirectory()) {
                    String name = file.getName();
                    if (!"wire".equals(name) && !name.equals(str2) && (((listFiles = file.listFiles()) == null || listFiles.length <= 0) && file.delete())) {
                        log("cleanup: 删除空目录 " + name);
                    }
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static synchronized boolean bind(int i, String str) {
        synchronized (Zone.class) {
            try {
                String currentDir = currentDir();
                if (root == null) {
                    root = currentDir;
                }
                if (str == null || str.length() <= 0) {
                    str = "";
                }
                if (str.length() == 0) {
                    log("bind: 名字为空，拒绝绑定（不接受服务器表兜底）");
                    return false;
                }
                String sanitize = sanitize(str);
                if (sanitize.equals(dirName) && serverId == i) {
                    return true;
                }
                log("bind: 根=" + root + " 目录名=" + sanitize);
                fixLegacyNumericDirs(root, i, sanitize);
                cleanupEmptyZones(root, sanitize);
                File file = new File(root, sanitize);
                if (!file.exists()) {
                    file.mkdirs();
                }
                if (!file.isDirectory()) {
                    return false;
                }
                migrate(root, file);
                mergeMisnamedZones(root, file, i);
                setStoreDir(file.getAbsolutePath());
                liveRoleJson = "";
                liveUnionJson = "";
                resetReportCount();
                clearAllCaches();
                log("bind: 已切换 Store.DIR → " + file.getAbsolutePath() + "（已清空跨区缓存）");
                rawName = str;
                dirName = sanitize;
                serverId = i;
                return true;
            } catch (Throwable unused) {
                return false;
            }
        }
    }

    private static String currentDir() {
        try {
            Field declaredField = Class.forName("com.stzbmumu.helper.Store").getDeclaredField("DIR");
            declaredField.setAccessible(true);
            Object obj = declaredField.get(null);
            if (obj == null) {
                return "";
            }
            return String.valueOf(obj);
        } catch (Throwable unused) {
            return "";
        }
    }

    private static void setStoreDir(String str) {
        try {
            Field declaredField = Class.forName("com.stzbmumu.helper.Store").getDeclaredField("DIR");
            declaredField.setAccessible(true);
            declaredField.set(null, str);
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:33:0x00ad  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static void mergeMisnamedZones(java.lang.String r10, java.io.File r11, int r12) {
        /*
            Method dump skipped, instructions count: 301
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.Zone.mergeMisnamedZones(java.lang.String, java.io.File, int):void");
    }

    private static void migrate(String str, File file) {
        if (str == null || str.length() == 0) {
            return;
        }
        File file2 = new File(str);
        if (!file2.isDirectory() || file2.equals(file)) {
            return;
        }
        for (String str2 : DATA_FILES) {
            File file3 = new File(file2, str2);
            if (file3.exists() && file3.isFile()) {
                File file4 = new File(file, str2);
                try {
                    if ((file4.exists() || !file3.renameTo(file4)) && appendFile(file3, file4)) {
                        file3.delete();
                    }
                } catch (Throwable unused) {
                }
            }
        }
        File file5 = new File(file2, "wire");
        if (file5.isDirectory()) {
            File file6 = new File(file, "wire");
            if (!file6.exists()) {
                file6.mkdirs();
            }
            File[] listFiles = file5.listFiles();
            if (listFiles != null) {
                for (File file7 : listFiles) {
                    if (file7.isFile()) {
                        File file8 = new File(file6, file7.getName());
                        try {
                            if ((file8.exists() || !file7.renameTo(file8)) && appendFile(file7, file8)) {
                                file7.delete();
                            }
                        } catch (Throwable unused2) {
                        }
                    }
                }
            }
        }
    }

    private static boolean appendFile(File file, File file2) {
        FileOutputStream fileOutputStream;
        FileInputStream fileInputStream = null;
        try {
            FileInputStream fileInputStream2 = new FileInputStream(file);
            try {
                fileOutputStream = new FileOutputStream(file2, true);
            } catch (Throwable unused) {
                fileOutputStream = null;
            }
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int read = fileInputStream2.read(bArr);
                    if (read <= 0) {
                        break;
                    }
                    fileOutputStream.write(bArr, 0, read);
                }
                fileOutputStream.flush();
                try {
                    fileInputStream2.close();
                } catch (Throwable unused2) {
                }
                try {
                    fileOutputStream.close();
                } catch (Throwable unused3) {
                }
                return true;
            } catch (Throwable unused4) {
                fileInputStream = fileInputStream2;
                if (fileInputStream != null) {
                    try {
                        fileInputStream.close();
                    } catch (Throwable unused5) {
                    }
                }
                if (fileOutputStream != null) {
                    try {
                        fileOutputStream.close();
                    } catch (Throwable unused6) {
                    }
                }
                return false;
            }
        } catch (Throwable unused7) {
            fileOutputStream = null;
        }
    }

    public static void scanServerTable(String str) {
        int read;
        if (str == null || str.length() == 0) {
            return;
        }
        File file = new File(str, "scene5026.jsonl");
        if (file.exists()) {
            long length = file.length();
            HashMap<String, Long> hashMap = SCANNED;
            synchronized (hashMap) {
                Long l = hashMap.get(file.getAbsolutePath());
                if (l == null || l.longValue() != length) {
                    hashMap.put(file.getAbsolutePath(), Long.valueOf(length));
                    BufferedReader bufferedReader = null;
                    try {
                        try {
                            BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"), 65536);
                            try {
                                char[] cArr = new char[1048576];
                                StringBuilder sb = new StringBuilder();
                                long j = 0;
                                while (j < 4194304 && (read = bufferedReader2.read(cArr)) > 0) {
                                    sb.append(cArr, 0, read);
                                    j += read;
                                }
                                Matcher matcher = SRV_ROW.matcher(sb);
                                while (matcher.find()) {
                                    try {
                                        int parseInt = Integer.parseInt(matcher.group(1));
                                        String group = matcher.group(12);
                                        if (group.indexOf(10) < 0 && group.length() >= 2 && group.length() <= 40) {
                                            int i = 0;
                                            while (true) {
                                                if (i >= group.length()) {
                                                    break;
                                                }
                                                if (!Character.isDigit(group.charAt(i))) {
                                                    remember(parseInt, group);
                                                    break;
                                                }
                                                i++;
                                            }
                                        }
                                    } catch (Throwable unused) {
                                    }
                                }
                                bufferedReader2.close();
                            } catch (Throwable unused2) {
                                bufferedReader = bufferedReader2;
                                if (bufferedReader != null) {
                                    bufferedReader.close();
                                }
                            }
                        } catch (Throwable unused3) {
                        }
                    } catch (Throwable unused4) {
                    }
                }
            }
        }
    }

    public static int detectCurrentServerId(String str) {
        BufferedReader bufferedReader;
        String readLine;
        if (str != null && str.length() != 0) {
            File file = new File(str, "role_info.jsonl");
            if (!file.exists()) {
                return 0;
            }
            BufferedReader bufferedReader2 = null;
            try {
                try {
                    bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
                    try {
                        readLine = bufferedReader.readLine();
                    } catch (Throwable unused) {
                        bufferedReader2 = bufferedReader;
                        if (bufferedReader2 != null) {
                            bufferedReader2.close();
                        }
                        return 0;
                    }
                } catch (Throwable unused2) {
                }
                if (readLine != null) {
                    Matcher matcher = Pattern.compile("\"server\":(\\d{3,6})").matcher(readLine);
                    if (matcher.find()) {
                        int parseInt = Integer.parseInt(matcher.group(1));
                        try {
                            bufferedReader.close();
                        } catch (Throwable unused3) {
                        }
                        return parseInt;
                    }
                    bufferedReader.close();
                } else {
                    try {
                        bufferedReader.close();
                    } catch (Throwable unused4) {
                    }
                    return 0;
                }
            } catch (Throwable unused5) {
            }
        }
        return 0;
    }

    public static int countReports() {
        RandomAccessFile randomAccessFile;
        Throwable th;
        try {
            String str = Store.DIR;
            if (str != null && str.length() != 0) {
                File file = new File(new File(str), "report_raw.jsonl");
                if (!file.isFile()) {
                    resetReportCount();
                    return 0;
                }
                long length = file.length();
                if (length == reportCountLen) {
                    return reportCount;
                }
                if (length < reportCountPos) {
                    reportCountPos = 0L;
                    reportCount = 0;
                }
                try {
                    randomAccessFile = new RandomAccessFile(file, "r");
                    try {
                        long j = reportCountPos;
                        byte[] bArr = new byte[1048576];
                        int i = 0;
                        while (j < length) {
                            randomAccessFile.seek(j);
                            int read = randomAccessFile.read(bArr, 0, (int) Math.min(1048576, length - j));
                            if (read <= 0) {
                                break;
                            }
                            for (int i2 = 0; i2 + 9 <= read; i2++) {
                                if (bArr[i2] == 98 && bArr[i2 + 1] == 97 && bArr[i2 + 2] == 116 && bArr[i2 + 3] == 116 && bArr[i2 + 4] == 108 && bArr[i2 + 5] == 101 && bArr[i2 + 6] == 95 && bArr[i2 + 7] == 105 && bArr[i2 + 8] == 100) {
                                    i++;
                                }
                            }
                            j += read;
                        }
                        reportCount += i;
                        reportCountPos = length;
                        reportCountLen = length;
                        try {
                            randomAccessFile.close();
                        } catch (Throwable unused) {
                        }
                        return reportCount;
                    } catch (Throwable th2) {
                        th = th2;
                        if (randomAccessFile != null) {
                            try {
                                randomAccessFile.close();
                            } catch (Throwable unused2) {
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    randomAccessFile = null;
                    th = th3;
                }
            }
            return 0;
        } catch (Throwable unused3) {
            return reportCount;
        }
    }

    public static int[] parseCoord(String str) {
        if (str == null) {
            return null;
        }
        String trim = str.trim();
        if (trim.length() >= 3 && trim.length() <= 16) {
            if (trim.length() >= 5) {
                char charAt = trim.charAt(0);
                char charAt2 = trim.charAt(trim.length() - 1);
                if ((charAt == '(' && charAt2 == ')') || (charAt == 65288 && charAt2 == 65289)) {
                    trim = trim.substring(1, trim.length() - 1).trim();
                }
            }
            StringBuilder sb = new StringBuilder(trim.length());
            int i = 0;
            while (true) {
                if (i >= trim.length()) {
                    break;
                }
                char charAt3 = trim.charAt(i);
                char c = charAt3 != 65292 ? charAt3 : ',';
                if (c != ' ' && c != '\t') {
                    sb.append(c);
                }
                i++;
            }
            String sb2 = sb.toString();
            int indexOf = sb2.indexOf(44);
            if (indexOf > 0 && indexOf < sb2.length() - 1) {
                int i2 = indexOf + 1;
                if (sb2.indexOf(44, i2) >= 0) {
                    return null;
                }
                String substring = sb2.substring(0, indexOf);
                String substring2 = sb2.substring(i2);
                for (int i3 = 0; i3 < substring.length(); i3++) {
                    if (!Character.isDigit(substring.charAt(i3))) {
                        return null;
                    }
                }
                for (int i4 = 0; i4 < substring2.length(); i4++) {
                    if (!Character.isDigit(substring2.charAt(i4))) {
                        return null;
                    }
                }
                try {
                    return new int[]{Integer.parseInt(substring), Integer.parseInt(substring2)};
                } catch (Throwable unused) {
                }
            }
        }
        return null;
    }

    public static EditText findSearchBox(ViewGroup viewGroup) {
        EditText findSearchBox;
        if (viewGroup == null) {
            return null;
        }
        int childCount = viewGroup.getChildCount();
        for (int i = 0; i < childCount; i++) {
            View childAt = viewGroup.getChildAt(i);
            if (childAt != null) {
                if (childAt instanceof EditText) {
                    return (EditText) childAt;
                }
                if ((childAt instanceof ViewGroup) && (findSearchBox = findSearchBox((ViewGroup) childAt)) != null) {
                    return findSearchBox;
                }
            }
        }
        return null;
    }

    public static void resetReportCount() {
        reportCountLen = -1L;
        reportCountPos = 0L;
        reportCount = 0;
    }

    public static void startWatch() {
        if (watcher != null) {
            return;
        }
        synchronized (Zone.class) {
            if (watcher != null) {
                return;
            }
            Thread thread = new Thread(new Runnable() { // from class: com.stzbmumu.helper.Zone.1
                @Override // java.lang.Runnable
                public void run() {
                    for (int i = 0; i < 720; i++) {
                        try {
                            if (Zone.ready() || Zone.autoDetect()) {
                                return;
                            }
                        } catch (Throwable unused) {
                        }
                        try {
                            Thread.sleep(5000L);
                        } catch (InterruptedException unused2) {
                            return;
                        }
                    }
                }
            }, "zone-watch");
            thread.setDaemon(true);
            thread.start();
            watcher = thread;
        }
    }

    static String seasonFromDesc(String str) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return "";
        }
        int lastIndexOf = trim.lastIndexOf(40);
        if (lastIndexOf > 0) {
            String trim2 = trim.substring(0, lastIndexOf).trim();
            if (trim2.length() > 0) {
                return trim2;
            }
        }
        int lastIndexOf2 = trim.lastIndexOf(65288);
        if (lastIndexOf2 > 0) {
            String trim3 = trim.substring(0, lastIndexOf2).trim();
            if (trim3.length() > 0) {
                return trim3;
            }
        }
        return trim;
    }

    static boolean hasParen(String str) {
        if (str == null) {
            return false;
        }
        return str.indexOf(40) > 0 || str.indexOf(65288) > 0;
    }

    static String seasonName(String str) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return "";
        }
        int lastIndexOf = trim.lastIndexOf(40);
        int lastIndexOf2 = trim.lastIndexOf(41);
        if (lastIndexOf >= 0 && lastIndexOf2 > lastIndexOf) {
            String trim2 = trim.substring(lastIndexOf + 1, lastIndexOf2).trim();
            if (trim2.length() > 0) {
                return trim2;
            }
        }
        int lastIndexOf3 = trim.lastIndexOf(65288);
        int lastIndexOf4 = trim.lastIndexOf(65289);
        if (lastIndexOf3 >= 0 && lastIndexOf4 > lastIndexOf3) {
            String trim3 = trim.substring(lastIndexOf3 + 1, lastIndexOf4).trim();
            if (trim3.length() > 0) {
                return trim3;
            }
        }
        return trim;
    }

    private static void clearAllCaches() {
        Field declaredField;
        Class<?> type;
        try {
            Class<?> cls = Class.forName("com.stzbmumu.helper.Store");
            Object invoke = cls.getMethod("get", null).invoke(null, null);
            if (invoke != null) {
                String[] strArr = {"actions", "alliances", "armies", "objects", "tiles"};
                for (int i = 0; i < 5; i++) {
                    try {
                        Field declaredField2 = cls.getDeclaredField(strArr[i]);
                        declaredField2.setAccessible(true);
                        Object obj = declaredField2.get(invoke);
                        if (obj instanceof Map) {
                            ((Map) obj).clear();
                        }
                    } catch (Throwable unused) {
                    }
                }
                Field declaredField3 = cls.getDeclaredField("lastCmd");
                declaredField3.setAccessible(true);
                declaredField3.set(invoke, "");
            }
        } catch (Throwable unused2) {
        }
        try {
            Class<?> cls2 = Class.forName("com.stzbmumu.helper.ReportExport");
            String[] strArr2 = {"lastPlayers", "lastStats"};
            for (int i2 = 0; i2 < 2; i2++) {
                String str = strArr2[i2];
                try {
                    Field declaredField4 = cls2.getDeclaredField(str);
                    declaredField4.setAccessible(true);
                    declaredField4.set(null, str.endsWith("Stats") ? "" : null);
                } catch (Throwable unused3) {
                }
            }
            Field declaredField5 = cls2.getDeclaredField("loaded");
            declaredField5.setAccessible(true);
            declaredField5.set(null, Boolean.FALSE);
        } catch (Throwable unused4) {
        }
        try {
            Class<?> cls3 = Class.forName("com.stzbmumu.helper.Predictor");
            String[][] strArr3 = {new String[]{"building", "false"}, new String[]{"dataVersion", "0"}, new String[]{"lastIndexedLen", "0"}, new String[]{"lastRebuildMs", "0"}};
            for (int i3 = 0; i3 < 4; i3++) {
                String[] strArr4 = strArr3[i3];
                try {
                    Field declaredField6 = cls3.getDeclaredField(strArr4[0]);
                    declaredField6.setAccessible(true);
                    Class<?> type2 = declaredField6.getType();
                    if (type2 == Boolean.TYPE) {
                        declaredField6.set(null, Boolean.valueOf("true".equals(strArr4[1])));
                    } else if (type2 == Integer.TYPE) {
                        declaredField6.set(null, Integer.valueOf(Integer.parseInt(strArr4[1])));
                    } else if (type2 == Long.TYPE) {
                        declaredField6.set(null, Long.valueOf(Long.parseLong(strArr4[1])));
                    }
                } catch (Throwable unused5) {
                }
            }
        } catch (Throwable unused6) {
        }
        try {
            Class<?> cls4 = Class.forName("com.stzbmumu.helper.FloatWin");
            String[] strArr5 = {"curPredName", "curPredUnion", "curPredTroops", "curPredHids", "fUnion", "lastBadge", "lastFilterSig", "lastSig", "shoutUnionSel"};
            for (int i4 = 0; i4 < 9; i4++) {
                try {
                    Field declaredField7 = cls4.getDeclaredField(strArr5[i4]);
                    declaredField7.setAccessible(true);
                    declaredField7.set(null, "");
                } catch (Throwable unused7) {
                }
            }
            String[] strArr6 = {"lastRows", "shoutUnions"};
            for (int i5 = 0; i5 < 2; i5++) {
                try {
                    Field declaredField8 = cls4.getDeclaredField(strArr6[i5]);
                    declaredField8.setAccessible(true);
                    declaredField8.set(null, null);
                } catch (Throwable unused8) {
                }
            }
            try {
                Field declaredField9 = cls4.getDeclaredField("unionCache");
                declaredField9.setAccessible(true);
                Object obj2 = declaredField9.get(null);
                if (obj2 instanceof Map) {
                    ((Map) obj2).clear();
                }
            } catch (Throwable unused9) {
            }
            try {
                Class<?> cls5 = Class.forName("com.stzbmumu.helper.CellLog");
                String[] strArr7 = {"nameLoadedLen", "version", "nameChanged"};
                int i6 = 0;
                for (int i7 = 3; i6 < i7; i7 = 3) {
                    try {
                        Field declaredField10 = cls5.getDeclaredField(strArr7[i6]);
                        declaredField10.setAccessible(true);
                        Class<?> type3 = declaredField10.getType();
                        if (type3 == Long.TYPE) {
                            declaredField10.set(null, -1L);
                        } else if (type3 == Integer.TYPE) {
                            declaredField10.set(null, 0);
                        } else if (type3 == Boolean.TYPE) {
                            declaredField10.set(null, Boolean.FALSE);
                        }
                    } catch (Throwable unused10) {
                    }
                    i6++;
                }
            } catch (Throwable unused11) {
            }
            try {
                Class<?> cls6 = Class.forName("com.stzbmumu.helper.ShoutLog");
                String[] strArr8 = {"loadedLen", "scene5026Len"};
                for (int i8 = 0; i8 < 2; i8++) {
                    try {
                        Field declaredField11 = cls6.getDeclaredField(strArr8[i8]);
                        declaredField11.setAccessible(true);
                        Class<?> type4 = declaredField11.getType();
                        if (type4 == Long.TYPE) {
                            declaredField11.set(null, -1L);
                        } else if (type4 == Integer.TYPE) {
                            declaredField11.set(null, 0);
                        }
                    } catch (Throwable unused12) {
                    }
                }
                String[] strArr9 = {"histDir", "shoutUnionSel"};
                for (int i9 = 0; i9 < 2; i9++) {
                    try {
                        Field declaredField12 = cls6.getDeclaredField(strArr9[i9]);
                        declaredField12.setAccessible(true);
                        declaredField12.set(null, null);
                    } catch (Throwable unused13) {
                    }
                }
                Field declaredField13 = cls6.getDeclaredField("version");
                declaredField13.setAccessible(true);
                declaredField13.set(null, 0);
            } catch (Throwable unused14) {
            }
            try {
                Field declaredField14 = Class.forName("com.stzbmumu.helper.ReportSink").getDeclaredField("loaded");
                declaredField14.setAccessible(true);
                declaredField14.set(null, Boolean.FALSE);
            } catch (Throwable unused15) {
            }
            try {
                Class<?> cls7 = Class.forName("com.stzbmumu.helper.Predictor");
                String[] strArr10 = {"indexedArr", "byExact", "allNames"};
                int i10 = 0;
                for (int i11 = 3; i10 < i11; i11 = 3) {
                    try {
                        Field declaredField15 = cls7.getDeclaredField(strArr10[i10]);
                        declaredField15.setAccessible(true);
                        declaredField15.set(null, null);
                    } catch (Throwable unused16) {
                    }
                    i10++;
                }
                Field declaredField16 = cls7.getDeclaredField("lastIndexedLen");
                declaredField16.setAccessible(true);
                declaredField16.set(null, -1L);
            } catch (Throwable unused17) {
            }
            Class<?> cls8 = Class.forName("com.stzbmumu.helper.FloatWin");
            String[] strArr11 = {"reportFilePos", "reportBattlesBase", "reportBattles"};
            for (int i12 = 0; i12 < 3; i12++) {
                try {
                    declaredField = cls8.getDeclaredField(strArr11[i12]);
                    declaredField.setAccessible(true);
                    type = declaredField.getType();
                } catch (Throwable unused18) {
                }
                if (type == Long.TYPE) {
                    declaredField.set(null, 0L);
                } else if (type == Integer.TYPE) {
                    try {
                        declaredField.set(null, 0);
                    } catch (Throwable unused19) {
                    }
                }
            }
        } catch (Throwable unused20) {
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:48:0x0098 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:49:0x0099 A[Catch: all -> 0x00fc, TryCatch #0 {all -> 0x00fc, blocks: (B:7:0x0007, B:10:0x0010, B:12:0x0018, B:15:0x0022, B:18:0x002b, B:20:0x0039, B:23:0x0043, B:25:0x004d, B:27:0x0056, B:29:0x005e, B:31:0x006d, B:36:0x007a, B:38:0x0080, B:42:0x008b, B:46:0x0090, B:49:0x0099, B:51:0x009f, B:52:0x00b2, B:55:0x00b9, B:58:0x00c4, B:60:0x00cc, B:62:0x00d0, B:64:0x00d3, B:66:0x00f8, B:68:0x00a4, B:70:0x00ae), top: B:6:0x0007 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static boolean bindFromJson(java.lang.String r6) {
        /*
            Method dump skipped, instructions count: 275
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.Zone.bindFromJson(java.lang.String):boolean");
    }

    /* JADX WARN: Code restructure failed: missing block: B:40:0x007a, code lost:
    
        r4 = true;
        r5 = r3.indexOf(44, r5 + 1);
        r7 = -1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:41:0x0083, code lost:
    
        if (r5 <= 0) goto L36;
     */
    /* JADX WARN: Code restructure failed: missing block: B:42:0x0085, code lost:
    
        r5 = r3.indexOf(44, r5 + 1);
     */
    /* JADX WARN: Code restructure failed: missing block: B:43:0x008c, code lost:
    
        if (r5 <= 0) goto L39;
     */
    /* JADX WARN: Code restructure failed: missing block: B:44:0x008e, code lost:
    
        r7 = r3.indexOf(44, r5 + 1);
     */
    /* JADX WARN: Code restructure failed: missing block: B:45:0x0094, code lost:
    
        if (r7 <= r5) goto L56;
     */
    /* JADX WARN: Code restructure failed: missing block: B:46:0x0096, code lost:
    
        r3 = r3.substring(r5 + 1, r7).trim();
     */
    /* JADX WARN: Code restructure failed: missing block: B:47:0x00a3, code lost:
    
        if (r3.length() <= 0) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:49:0x00aa, code lost:
    
        if (r3.length() > 6) goto L45;
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x00ae, code lost:
    
        r5 = 0;
     */
    /* JADX WARN: Code restructure failed: missing block: B:52:0x00af, code lost:
    
        if (r4 == false) goto L86;
     */
    /* JADX WARN: Code restructure failed: missing block: B:54:0x00b5, code lost:
    
        if (r5 >= r3.length()) goto L85;
     */
    /* JADX WARN: Code restructure failed: missing block: B:56:0x00bf, code lost:
    
        if (java.lang.Character.isDigit(r3.charAt(r5)) != false) goto L88;
     */
    /* JADX WARN: Code restructure failed: missing block: B:57:0x00c1, code lost:
    
        r4 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:59:0x00c2, code lost:
    
        r5 = r5 + 1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:62:0x00c5, code lost:
    
        if (r4 == false) goto L56;
     */
    /* JADX WARN: Code restructure failed: missing block: B:63:0x00c7, code lost:
    
        r8 = java.lang.Integer.parseInt(r3);
     */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x00ad, code lost:
    
        r4 = false;
     */
    /* JADX WARN: Code restructure failed: missing block: B:66:0x00cb, code lost:
    
        r8 = r8 + "\t" + r1;
     */
    /* JADX WARN: Code restructure failed: missing block: B:68:0x00df, code lost:
    
        r2.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:73:0x008b, code lost:
    
        r5 = -1;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    static java.lang.String nameFromRoleInfo(java.lang.String r8) {
        /*
            Method dump skipped, instructions count: 241
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.Zone.nameFromRoleInfo(java.lang.String):java.lang.String");
    }

    public static synchronized boolean autoDetect() {
        int i;
        long j;
        int size;
        String seasonFromDesc;
        int detectCurrentServerId;
        synchronized (Zone.class) {
            try {
                if (ready()) {
                    return true;
                }
                if (root == null) {
                    root = currentDir();
                }
                String str = root;
                if (str != null && str.length() != 0) {
                    File file = new File(str);
                    if (!file.exists()) {
                        log("autoDetect: 数据目录不存在 " + str);
                        return false;
                    }
                    scanServerTable(str);
                    File file2 = new File(file, "role_info.jsonl");
                    long j2 = -1;
                    if (!file2.exists() || (i = detectCurrentServerId(str)) <= 0) {
                        i = 0;
                        j = -1;
                    } else {
                        j = file2.lastModified();
                    }
                    File[] listFiles = file.listFiles();
                    if (listFiles != null) {
                        for (File file3 : listFiles) {
                            if (file3.isDirectory() && !"wire".equals(file3.getName())) {
                                scanServerTable(file3.getAbsolutePath());
                                File file4 = new File(file3, "role_info.jsonl");
                                if (file4.exists()) {
                                    long lastModified = file4.lastModified();
                                    if (lastModified > j && (detectCurrentServerId = detectCurrentServerId(file3.getAbsolutePath())) > 0) {
                                        i = detectCurrentServerId;
                                        j = lastModified;
                                    }
                                }
                            }
                        }
                    }
                    if (i == 0) {
                        log("autoDetect: 还没读到 server_id  base=" + str);
                        return false;
                    }
                    String str2 = "";
                    String nameFromRoleInfo = nameFromRoleInfo(str);
                    if (nameFromRoleInfo.length() == 0 && listFiles != null) {
                        for (File file5 : listFiles) {
                            if (file5.isDirectory() && !"wire".equals(file5.getName())) {
                                File file6 = new File(file5, "role_info.jsonl");
                                if (file6.exists() && file6.lastModified() > j2) {
                                    String nameFromRoleInfo2 = nameFromRoleInfo(file5.getAbsolutePath());
                                    if (nameFromRoleInfo2.length() > 0) {
                                        j2 = file6.lastModified();
                                        nameFromRoleInfo = nameFromRoleInfo2;
                                    }
                                }
                            }
                        }
                    }
                    if (nameFromRoleInfo.length() > 0) {
                        int indexOf = nameFromRoleInfo.indexOf(9);
                        String substring = indexOf >= 0 ? nameFromRoleInfo.substring(indexOf + 1) : nameFromRoleInfo;
                        if (indexOf > 0) {
                            try {
                                int parseInt = Integer.parseInt(nameFromRoleInfo.substring(0, indexOf).trim());
                                if (parseInt > 0 && parseInt != i) {
                                    log("autoDetect: role_info 的 server_id=" + parseInt + " 与推断的 " + i + " 不符，采用 " + parseInt);
                                    i = parseInt;
                                }
                            } catch (Throwable unused) {
                            }
                        }
                        if (hasParen(substring)) {
                            seasonFromDesc = seasonName(substring);
                        } else {
                            String nameOf = nameOf(i);
                            seasonFromDesc = nameOf.length() > 0 ? seasonFromDesc(nameOf) : substring;
                        }
                        log("autoDetect: role_info 名字=" + substring + " → 赛季=" + seasonFromDesc + " server_id=" + i);
                        remember(i, seasonFromDesc);
                        str2 = seasonFromDesc;
                    }
                    if (str2.length() == 0) {
                        List<String> list = NAMES;
                        synchronized (list) {
                            size = list.size();
                        }
                        log("autoDetect: 等 role_info 的区服名（server_id=" + i + "，服务器表已知 " + size + " 条，不参与取名）");
                        return false;
                    }
                    log("autoDetect: 匹配到 server_id=" + i + " 区服名=" + str2);
                    boolean bind = bind(i, str2);
                    log("autoDetect: bind " + (bind ? "成功 → " + dirName : "失败"));
                    return bind;
                }
                log("autoDetect: 数据目录为空，AppInit 还没跑");
                return false;
            } catch (Throwable th) {
                log("autoDetect 异常: " + String.valueOf(th));
                return false;
            }
        }
    }
}
