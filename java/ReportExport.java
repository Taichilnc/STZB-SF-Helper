package com.stzbmumu.helper;

import android.content.Context;
import android.database.Cursor;
import android.util.Base64;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

/* loaded from: classes.dex */
public class ReportExport {
    private static Map<String, JSONObject> FEAT;
    private static Map<String, String> GEAR;
    private static Map<String, String[]> HERO;
    private static Map<String, String> HTYPE;
    private static Map<String, String> SKILL;
    private static Map<String, String> SKILL_OWNER;
    private static final String[] POS = {"大营", "中军", "前锋"};
    private static final Map<String, String> SOLDIER_MAIN = new ConcurrentHashMap();
    private static final String[] COUNTRY = {"", "汉", "魏", "蜀", "吴", "群", "晋"};
    private static boolean loaded = false;
    public static volatile String lastStats = "";
    public static volatile JSONArray lastPlayers = null;
    private static final Map<String, String> IMG = new HashMap();
    private static volatile boolean assetsReady = false;
    private static volatile Context appCtxRef = null;
    private static final ThreadLocal<Boolean> LIGHT = new ThreadLocal<>();
    public static volatile boolean lastOverwrote = false;

    private static String dir(Context context) {
        try {
            if (Store.DIR != null && Store.DIR.length() > 0) {
                return Store.DIR;
            }
        } catch (Throwable unused) {
        }
        try {
            return AppInit.getDir(context);
        } catch (Throwable unused2) {
            return "/sdcard/STZB_helper";
        }
    }

    private static String readAsset(Context context, String str) {
        InputStream inputStream;
        try {
            inputStream = context.getAssets().open(str);
        } catch (Throwable unused) {
            inputStream = null;
        }
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int read = inputStream.read(bArr);
                if (read <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
            String str2 = new String(byteArrayOutputStream.toByteArray(), "UTF-8");
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable unused2) {
                }
            }
            return str2;
        } catch (Throwable unused3) {
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (Throwable unused4) {
                }
            }
            return null;
        }
    }

    public static void ensureAssets(Context context) {
        if (assetsReady) {
            return;
        }
        loadAssets(context);
    }

    private static synchronized void loadAssets(Context context) {
        synchronized (ReportExport.class) {
            if (context != null) {
                appCtxRef = context;
            }
            if (loaded) {
                return;
            }
            loaded = true;
            HERO = new HashMap();
            GEAR = new HashMap();
            HTYPE = new HashMap();
            SKILL = new HashMap();
            SKILL_OWNER = new HashMap();
            FEAT = new HashMap();
            try {
                JSONArray jSONArray = new JSONArray(readAsset(context, "stzb/hero.json"));
                for (int i = 0; i < jSONArray.length(); i++) {
                    JSONObject jSONObject = jSONArray.getJSONObject(i);
                    String valueOf = String.valueOf(jSONObject.optInt("hero_id", 0));
                    HERO.put(valueOf, new String[]{jSONObject.optString("name", ""), String.valueOf(jSONObject.optInt("quality", 0)), String.valueOf(jSONObject.optInt("icon_hero_id", jSONObject.optInt("hero_id", 0)))});
                    int optInt = jSONObject.optInt("skill_init", 0);
                    if (optInt > 0) {
                        String valueOf2 = String.valueOf(optInt);
                        if (!SKILL_OWNER.containsKey(valueOf2)) {
                            SKILL_OWNER.put(valueOf2, valueOf + "\u0001" + jSONObject.optInt("country", 0));
                        }
                    }
                }
                JSONArray jSONArray2 = new JSONArray(readAsset(context, "stzb/gear.json"));
                for (int i2 = 0; i2 < jSONArray2.length(); i2++) {
                    JSONObject jSONObject2 = jSONArray2.getJSONObject(i2);
                    GEAR.put(String.valueOf(jSONObject2.optInt("gear_id", 0)), jSONObject2.optString("name", ""));
                }
                JSONArray jSONArray3 = new JSONArray(readAsset(context, "stzb/gear_feature.json"));
                for (int i3 = 0; i3 < jSONArray3.length(); i3++) {
                    JSONObject jSONObject3 = jSONArray3.getJSONObject(i3);
                    FEAT.put(String.valueOf(jSONObject3.optInt("id", 0)), jSONObject3);
                }
                JSONArray jSONArray4 = new JSONArray(readAsset(context, "stzb/hero_type.json"));
                for (int i4 = 0; i4 < jSONArray4.length(); i4++) {
                    JSONObject jSONObject4 = jSONArray4.getJSONObject(i4);
                    HTYPE.put(String.valueOf(jSONObject4.optInt("hero_type_id", 0)), jSONObject4.optString("name", "").trim());
                }
                JSONArray jSONArray5 = new JSONArray(readAsset(context, "stzb/skill.json"));
                for (int i5 = 0; i5 < jSONArray5.length(); i5++) {
                    JSONObject jSONObject5 = jSONArray5.getJSONObject(i5);
                    SKILL.put(String.valueOf(jSONObject5.optInt("skill_id", 0)), jSONObject5.optString("name", ""));
                }
            } catch (Throwable unused) {
            }
            assetsReady = true;
        }
    }

    public static String avatarOf(String str, String str2) {
        if (appCtxRef == null) {
            return "";
        }
        try {
            String avatarB64 = avatarB64(appCtxRef, str);
            return (avatarB64.length() != 0 || str2 == null || str2.length() <= 0 || str2.equals(str)) ? avatarB64 : avatarB64(appCtxRef, str2);
        } catch (Throwable unused) {
            return "";
        }
    }

    public static String avatarOf(String str) {
        return avatarOf(str, null);
    }

    private static String avatarB64(Context context, String str) {
        String str2;
        Map<String, String> map = IMG;
        if (map.containsKey(str)) {
            return map.get(str);
        }
        try {
            InputStream open = context.getAssets().open("stzb/img/hero/card_small_" + str + ".jpg");
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
            byte[] bArr = new byte[8192];
            while (true) {
                int read = open.read(bArr);
                if (read <= 0) {
                    break;
                }
                byteArrayOutputStream.write(bArr, 0, read);
            }
            open.close();
            str2 = "data:image/jpeg;base64," + Base64.encodeToString(byteArrayOutputStream.toByteArray(), 2);
        } catch (Throwable unused) {
            str2 = "";
        }
        IMG.put(str, str2);
        return str2;
    }

    private static void grabReports(String str, List<JSONObject> list) {
        int indexOf = str.indexOf(91);
        if (indexOf < 0) {
            indexOf = str.indexOf(123);
        }
        if (indexOf < 0) {
            return;
        }
        String substring = str.substring(indexOf);
        int i = 0;
        try {
            if (substring.charAt(0) == '[') {
                JSONArray jSONArray = new JSONArray(substring);
                ArrayList arrayList = new ArrayList();
                walk(jSONArray, arrayList);
                if (!arrayList.isEmpty()) {
                    list.addAll(arrayList);
                    return;
                }
            } else {
                JSONObject jSONObject = new JSONObject(substring);
                ArrayList arrayList2 = new ArrayList();
                walk(jSONObject, arrayList2);
                if (!arrayList2.isEmpty()) {
                    list.addAll(arrayList2);
                    return;
                }
            }
        } catch (Throwable unused) {
        }
        try {
            Object nextValue = new JSONTokener(substring).nextValue();
            ArrayList arrayList3 = new ArrayList();
            walk(nextValue, arrayList3);
            if (!arrayList3.isEmpty()) {
                list.addAll(arrayList3);
                return;
            }
        } catch (Throwable unused2) {
        }
        int length = substring.length();
        int i2 = 0;
        while (length > 0 && i2 < 60) {
            char charAt = substring.charAt(length - 1);
            if (charAt == ']' || charAt == '}') {
                i2++;
                String[] strArr = {"]]", "]"};
                int i3 = i;
                while (i3 < 2) {
                    String str2 = strArr[i3];
                    String str3 = substring.substring(i, length) + str2;
                    int i4 = i;
                    int i5 = i4;
                    int i6 = i5;
                    int i7 = i6;
                    while (i4 < str3.length()) {
                        char charAt2 = str3.charAt(i4);
                        if (i6 != 0) {
                            i6 = 0;
                        } else if (charAt2 == '\\') {
                            i6 = 1;
                        } else if (charAt2 == '\"') {
                            i7 ^= 1;
                        } else if (i7 == 0) {
                            if (charAt2 == '[' || charAt2 == '{') {
                                i5++;
                            } else if (charAt2 == ']' || charAt2 == '}') {
                                i5--;
                            }
                        }
                        i4++;
                    }
                    if (i5 == 0) {
                        try {
                            Object nextValue2 = new JSONTokener(str3).nextValue();
                            ArrayList arrayList4 = new ArrayList();
                            walk(nextValue2, arrayList4);
                            if (!arrayList4.isEmpty()) {
                                list.addAll(arrayList4);
                                return;
                            }
                            continue;
                        } catch (Throwable unused3) {
                            continue;
                        }
                    }
                    i3++;
                    i = 0;
                }
            }
            length--;
            i = 0;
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

    public static String nameOfHero(String str) {
        String str2;
        if (str == null || str.length() == 0) {
            return "?";
        }
        String[] strArr = HERO.get(str);
        return (strArr == null || (str2 = strArr[0]) == null || str2.length() <= 0) ? soldierName(str) : strArr[0];
    }

    /* JADX WARN: Removed duplicated region for block: B:26:0x0057  */
    /* JADX WARN: Removed duplicated region for block: B:31:0x0076  */
    /* JADX WARN: Removed duplicated region for block: B:33:0x0085 A[ORIG_RETURN, RETURN] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.lang.String soldierName(java.lang.String r4) {
        /*
            int r0 = r4.length()
            r1 = 7
            if (r0 == r1) goto L12
            int r0 = r4.length()
            r1 = 8
            if (r0 < r1) goto L11
            java.lang.String r4 = "守军"
        L11:
            return r4
        L12:
            java.util.Map<java.lang.String, java.lang.String> r0 = com.stzbmumu.helper.ReportExport.SOLDIER_MAIN
            java.lang.Object r4 = r0.get(r4)
            java.lang.String r4 = (java.lang.String) r4
            if (r4 == 0) goto L73
            java.util.Map<java.lang.String, java.lang.String> r0 = com.stzbmumu.helper.ReportExport.SKILL_OWNER
            java.lang.Object r4 = r0.get(r4)
            java.lang.String r4 = (java.lang.String) r4
            if (r4 == 0) goto L73
            r0 = 1
            int r1 = r4.indexOf(r0)
            r2 = 0
            if (r1 <= 0) goto L33
            java.lang.String r3 = r4.substring(r2, r1)
            goto L34
        L33:
            r3 = r4
        L34:
            if (r1 <= 0) goto L40
            int r1 = r1 + r0
            java.lang.String r4 = r4.substring(r1)     // Catch: java.lang.Throwable -> L40
            int r4 = java.lang.Integer.parseInt(r4)     // Catch: java.lang.Throwable -> L40
            goto L41
        L40:
            r4 = r2
        L41:
            java.util.Map<java.lang.String, java.lang.String[]> r0 = com.stzbmumu.helper.ReportExport.HERO
            java.lang.Object r0 = r0.get(r3)
            java.lang.String[] r0 = (java.lang.String[]) r0
            if (r0 == 0) goto L73
            r1 = r0[r2]
            if (r1 == 0) goto L73
            int r1 = r1.length()
            if (r1 <= 0) goto L73
            if (r4 <= 0) goto L5f
            java.lang.String[] r1 = com.stzbmumu.helper.ReportExport.COUNTRY
            int r3 = r1.length
            if (r4 >= r3) goto L5f
            r4 = r1[r4]
            goto L61
        L5f:
            java.lang.String r4 = ""
        L61:
            r0 = r0[r2]
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            r1.<init>()
            r1.append(r4)
            r1.append(r0)
            java.lang.String r4 = r1.toString()
            goto L74
        L73:
            r4 = 0
        L74:
            if (r4 == 0) goto L85
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            java.lang.String r1 = "军士·"
            r0.<init>(r1)
            r0.append(r4)
            java.lang.String r4 = r0.toString()
            goto L87
        L85:
            java.lang.String r4 = "军士"
        L87:
            return r4
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportExport.soldierName(java.lang.String):java.lang.String");
    }

    public static String mainSkillOfSoldier(String str) {
        String str2;
        String str3;
        return (str == null || str.length() != 7 || (str2 = SOLDIER_MAIN.get(str)) == null || (str3 = SKILL.get(str2)) == null) ? "" : str3;
    }

    public static boolean isSoldier(String str) {
        Map<String, String[]> map;
        if (str == null || str.length() != 7 || (map = HERO) == null) {
            return false;
        }
        return !map.containsKey(str);
    }

    public static String nameOfHeroType(String str) {
        if (str == null) {
            return "";
        }
        String str2 = HTYPE.get(str);
        return str2 != null ? str2 : str;
    }

    public static int qualityOfHero(String str) {
        String[] strArr = HERO.get(str);
        if (strArr != null && strArr.length >= 2) {
            try {
                return Integer.parseInt(strArr[1]);
            } catch (Throwable unused) {
            }
        }
        return 0;
    }

    public static String iconOfHero(String str) {
        String str2;
        String[] strArr = HERO.get(str);
        return (strArr == null || strArr.length < 3 || (str2 = strArr[2]) == null || str2.length() <= 0) ? str : strArr[2];
    }

    public static String nameOfGear(String str) {
        String str2 = GEAR.get(str);
        return str2 != null ? str2 : "";
    }

    public static String nameOfFeature(String str) {
        JSONObject jSONObject = FEAT.get(str);
        return jSONObject != null ? jSONObject.optString("name", "") : "";
    }

    public static int[] qualityOfFeature(String str) {
        JSONObject jSONObject = FEAT.get(str);
        if (jSONObject == null) {
            return new int[]{0, 0};
        }
        return new int[]{jSONObject.optInt("quality", 0), jSONObject.optInt("advance", 0)};
    }

    public static String nameOfSkill(String str) {
        String str2 = SKILL.get(str);
        if (str2 != null) {
            return str2;
        }
        return "战法" + str;
    }

    private static List<JSONObject> readAll(Context context) {
        ArrayList arrayList = new ArrayList();
        BufferedReader bufferedReader = null;
        try {
            try {
                BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(new File(dir(context), "report_raw.jsonl")), "UTF-8"));
                while (true) {
                    try {
                        String readLine = bufferedReader2.readLine();
                        if (readLine == null) {
                            break;
                        }
                        if (readLine.length() >= 8) {
                            grabReports(readLine, arrayList);
                        }
                    } catch (Throwable unused) {
                        bufferedReader = bufferedReader2;
                        if (bufferedReader != null) {
                            bufferedReader.close();
                        }
                        return arrayList;
                    }
                }
                bufferedReader2.close();
            } catch (Throwable unused2) {
            }
        } catch (Throwable unused3) {
        }
        return arrayList;
    }

    private static String contentSig(JSONObject jSONObject) {
        StringBuilder sb = new StringBuilder();
        sb.append(jSONObject.optString("arid", ""));
        sb.append('|');
        sb.append(jSONObject.optString("drid", ""));
        sb.append('|');
        sb.append(jSONObject.optLong("t", 0L));
        sb.append('|');
        sb.append(jSONObject.optInt("x", 0));
        sb.append(',');
        sb.append(jSONObject.optInt("y", 0));
        sb.append('|');
        sb.append(jSONObject.optInt("res", -1));
        sb.append('|');
        JSONArray optJSONArray = jSONObject.optJSONArray("a");
        if (optJSONArray != null) {
            for (int i = 0; i < optJSONArray.length(); i++) {
                JSONObject optJSONObject = optJSONArray.optJSONObject(i);
                if (optJSONObject != null) {
                    sb.append(optJSONObject.optString("id", ""));
                    sb.append(',');
                }
            }
        }
        sb.append('|');
        JSONArray optJSONArray2 = jSONObject.optJSONArray("d");
        if (optJSONArray2 != null) {
            for (int i2 = 0; i2 < optJSONArray2.length(); i2++) {
                JSONObject optJSONObject2 = optJSONArray2.optJSONObject(i2);
                if (optJSONObject2 != null) {
                    sb.append(optJSONObject2.optString("id", ""));
                    sb.append(',');
                }
            }
        }
        return sb.toString();
    }

    private static String contentSigRaw(JSONObject jSONObject) {
        return contentSig(jSONObject);
    }

    private static List<JSONObject> markDuplicates(List<JSONObject> list) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        for (JSONObject jSONObject : list) {
            String optString = jSONObject.optString("_sig", null);
            if (optString == null || optString.length() == 0) {
                optString = contentSig(jSONObject) + "\u0002" + jSONObject.optLong("t", 0L);
            }
            List list2 = (List) linkedHashMap.get(optString);
            if (list2 == null) {
                list2 = new ArrayList();
                linkedHashMap.put(optString, list2);
            }
            list2.add(jSONObject);
        }
        ArrayList arrayList = new ArrayList();
        for (List list3 : linkedHashMap.values()) {
            int size = list3.size();
            for (int i = 0; i < size; i++) {
                JSONObject jSONObject2 = (JSONObject) list3.get(i);
                try {
                    jSONObject2.put("dup", size);
                    jSONObject2.put("dupIdx", i + 1);
                } catch (Throwable unused) {
                }
                arrayList.add(jSONObject2);
            }
        }
        return arrayList;
    }

    private static String[] sp(String str, String str2) {
        if (str == null || str.length() == 0) {
            return new String[0];
        }
        return str.split(Pattern.quote(str2), -1);
    }

    /* JADX WARN: Removed duplicated region for block: B:106:0x01ca A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:109:0x01db A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:111:0x01e1 A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:127:0x022b A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:130:0x0245  */
    /* JADX WARN: Removed duplicated region for block: B:154:0x0294 A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:156:0x029f A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:159:0x02b2 A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:164:0x035a A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:167:0x0369 A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:170:0x0379 A[Catch: all -> 0x03a7, TryCatch #1 {all -> 0x03a7, blocks: (B:139:0x027b, B:148:0x026f, B:152:0x028e, B:154:0x0294, B:156:0x029f, B:157:0x02a4, B:159:0x02b2, B:161:0x02be, B:162:0x02c6, B:164:0x035a, B:165:0x0362, B:167:0x0369, B:168:0x0372, B:170:0x0379, B:171:0x0383), top: B:147:0x026f }] */
    /* JADX WARN: Removed duplicated region for block: B:179:0x0381  */
    /* JADX WARN: Removed duplicated region for block: B:180:0x0371  */
    /* JADX WARN: Removed duplicated region for block: B:181:0x0361  */
    /* JADX WARN: Removed duplicated region for block: B:183:0x02a3  */
    /* JADX WARN: Removed duplicated region for block: B:184:0x029c  */
    /* JADX WARN: Removed duplicated region for block: B:186:0x0288  */
    /* JADX WARN: Removed duplicated region for block: B:187:0x022e A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:193:0x0222  */
    /* JADX WARN: Removed duplicated region for block: B:194:0x01de  */
    /* JADX WARN: Removed duplicated region for block: B:195:0x01d5  */
    /* JADX WARN: Removed duplicated region for block: B:197:0x01b1  */
    /* JADX WARN: Removed duplicated region for block: B:37:0x00c7 A[Catch: all -> 0x03aa, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /* JADX WARN: Removed duplicated region for block: B:99:0x01a9 A[Catch: all -> 0x03aa, TRY_ENTER, TryCatch #4 {all -> 0x03aa, blocks: (B:3:0x000f, B:7:0x0040, B:9:0x0048, B:11:0x004e, B:13:0x0051, B:17:0x0054, B:19:0x005b, B:20:0x0068, B:23:0x0081, B:25:0x008a, B:29:0x009a, B:31:0x00a9, B:33:0x00b3, B:35:0x00c4, B:37:0x00c7, B:39:0x00cf, B:41:0x00d7, B:43:0x00dc, B:47:0x00df, B:49:0x00eb, B:59:0x00f6, B:60:0x0101, B:62:0x010a, B:64:0x0118, B:66:0x0121, B:68:0x0129, B:69:0x012c, B:71:0x0134, B:75:0x013d, B:79:0x0146, B:81:0x015d, B:82:0x0162, B:84:0x016e, B:87:0x017b, B:89:0x0187, B:91:0x018e, B:93:0x0191, B:99:0x01a9, B:101:0x01b4, B:103:0x01ba, B:104:0x01c2, B:106:0x01ca, B:107:0x01d8, B:109:0x01db, B:111:0x01e1, B:113:0x01e6, B:115:0x01f2, B:117:0x01fb, B:119:0x0201, B:125:0x021c, B:127:0x022b, B:128:0x0230, B:131:0x024a, B:135:0x0253, B:145:0x0268, B:187:0x022e, B:201:0x018a, B:203:0x0160, B:210:0x00fc), top: B:2:0x000f }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static org.json.JSONArray buildSide(org.json.JSONObject r27, java.lang.String r28, java.lang.String r29, java.lang.String r30, java.lang.String r31, boolean r32, android.content.Context r33, java.util.Map<java.lang.String, java.lang.String> r34) {
        /*
            Method dump skipped, instructions count: 940
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportExport.buildSide(org.json.JSONObject, java.lang.String, java.lang.String, java.lang.String, java.lang.String, boolean, android.content.Context, java.util.Map):org.json.JSONArray");
    }

    private static String fullname(String str, long j) {
        if (str == null) {
            str = "";
        }
        String trim = str.trim();
        if (trim.indexOf(35) >= 0 || j <= 0) {
            return trim;
        }
        return trim + "#" + j;
    }

    private static int parseInt(String str) {
        try {
            return Integer.parseInt(str.trim());
        } catch (Throwable unused) {
            return 0;
        }
    }

    private static JSONObject transform(JSONObject jSONObject, Map<String, String> map, Context context) {
        JSONObject jSONObject2 = new JSONObject();
        try {
            long optLong = jSONObject.optLong("wid", jSONObject.optLong("block_id", 0L));
            jSONObject2.put("id", jSONObject.optLong("battle_id", 0L));
            jSONObject2.put("t", jSONObject.optLong("time", 0L));
            jSONObject2.put("res", jSONObject.optInt("result", -1));
            jSONObject2.put("x", optLong > 0 ? (int) (optLong / 10000) : 0);
            jSONObject2.put("y", optLong > 0 ? (int) (optLong % 10000) : 0);
            jSONObject2.put("arid", String.valueOf(jSONObject.optLong("attack_role_id", 0L)));
            jSONObject2.put("drid", String.valueOf(jSONObject.optLong("defend_role_id", 0L)));
            jSONObject2.put("an", fullname(jSONObject.optString("attack_name", ""), jSONObject.optLong("attack_role_id", 0L)));
            jSONObject2.put("au", jSONObject.optString("attack_union_name", ShoutLog.NO_UNION));
            jSONObject2.put("dn", fullname(jSONObject.optString("defend_name", ""), jSONObject.optLong("defend_role_id", 0L)));
            jSONObject2.put("du", jSONObject.optString("defend_union_name", ShoutLog.NO_UNION));
            jSONObject2.put("a", buildSide(jSONObject, "attack_all_hero_info", "attacker_gear_info", "attack_hero_type", "attack_advance", false, context, map));
            jSONObject2.put("d", buildSide(jSONObject, "defend_all_hero_info", "defender_gear_info", "defend_hero_type", "defend_advance", true, context, map));
            jSONObject2.put("dup", 1);
            jSONObject2.put("dupIdx", 1);
            jSONObject2.put("_sig", contentSig(jSONObject2) + "\u0002" + jSONObject2.optLong("t", 0L));
        } catch (Throwable unused) {
        }
        return jSONObject2;
    }

    private static String teamSig(JSONArray jSONArray) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < jSONArray.length(); i++) {
            JSONObject optJSONObject = jSONArray.optJSONObject(i);
            if (optJSONObject != null) {
                JSONArray optJSONArray = optJSONObject.optJSONArray("sk");
                String optString = (optJSONArray == null || optJSONArray.length() <= 0) ? "" : optJSONArray.optString(0, "");
                String optString2 = (optJSONArray == null || optJSONArray.length() <= 1) ? "" : optJSONArray.optString(1, "");
                arrayList.add(optJSONObject.optString("id", "") + "|" + optJSONObject.optString("ty", "") + "|" + optJSONObject.optString("gn", "") + "|" + optJSONObject.optString("fn", "") + "|" + optString + "/" + optString2);
            }
        }
        Collections.sort(arrayList);
        StringBuilder sb = new StringBuilder();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            sb.append((String) it.next());
            sb.append("\u0001");
        }
        return sb.toString();
    }

    private static JSONArray briefTeam(JSONArray jSONArray) {
        JSONArray jSONArray2 = new JSONArray();
        for (int i = 0; i < jSONArray.length(); i++) {
            try {
                JSONObject optJSONObject = jSONArray.optJSONObject(i);
                if (optJSONObject != null) {
                    JSONObject jSONObject = new JSONObject();
                    String[] strArr = {"id", "n", "p", "q", "red", "lv", "hp", "ty", "gn", "gl", "fn", "fq", "fa", "sk"};
                    for (int i2 = 0; i2 < 14; i2++) {
                        String str = strArr[i2];
                        if (optJSONObject.has(str)) {
                            jSONObject.put(str, optJSONObject.opt(str));
                        }
                    }
                    jSONObject.put("ic", optJSONObject.optString("ic", optJSONObject.optString("id", "")));
                    jSONObject.put("ty_id", optJSONObject.optString("tyid", ""));
                    jSONArray2.put(jSONObject);
                }
            } catch (Throwable unused) {
            }
        }
        return jSONArray2;
    }

    private static JSONArray buildPlayers(List<JSONObject> list) {
        boolean z;
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        HashMap hashMap = new HashMap();
        HashMap hashMap2 = new HashMap();
        for (JSONObject jSONObject : list) {
            try {
                if (jSONObject.optInt("dupIdx", 1) == 1) {
                    int optInt = jSONObject.optInt("res", -1);
                    if (optInt != 1 && optInt != 2) {
                        z = false;
                        boolean z2 = z && optInt == 0;
                        long optLong = jSONObject.optLong("t", 0L);
                        addSide(linkedHashMap, hashMap, hashMap2, jSONObject.optString("arid", ""), jSONObject.optString("an", ""), jSONObject.optJSONArray("a"), z, optLong);
                        addSide(linkedHashMap, hashMap, hashMap2, jSONObject.optString("drid", ""), jSONObject.optString("dn", ""), jSONObject.optJSONArray("d"), z2, optLong);
                    }
                    z = true;
                    if (z) {
                    }
                    long optLong2 = jSONObject.optLong("t", 0L);
                    addSide(linkedHashMap, hashMap, hashMap2, jSONObject.optString("arid", ""), jSONObject.optString("an", ""), jSONObject.optJSONArray("a"), z, optLong2);
                    addSide(linkedHashMap, hashMap, hashMap2, jSONObject.optString("drid", ""), jSONObject.optString("dn", ""), jSONObject.optJSONArray("d"), z2, optLong2);
                }
            } catch (Throwable unused) {
            }
        }
        ArrayList arrayList = new ArrayList();
        for (Map.Entry entry : hashMap.entrySet()) {
            String str = (String) entry.getKey();
            ArrayList arrayList2 = new ArrayList(((Map) entry.getValue()).values());
            Collections.sort(arrayList2, new Comparator<JSONObject>() { // from class: com.stzbmumu.helper.ReportExport.1
                @Override // java.util.Comparator
                public int compare(JSONObject jSONObject2, JSONObject jSONObject3) {
                    return jSONObject3.optInt("c", 0) - jSONObject2.optInt("c", 0);
                }
            });
            JSONObject jSONObject2 = new JSONObject();
            try {
                jSONObject2.put("id", str);
                jSONObject2.put("rid", str);
                jSONObject2.put("n", hashMap2.containsKey(str) ? hashMap2.get(str) : "");
                jSONObject2.put("t", new JSONArray((Collection) arrayList2));
                arrayList.add(jSONObject2);
            } catch (Throwable unused2) {
            }
        }
        Collections.sort(arrayList, new Comparator<JSONObject>() { // from class: com.stzbmumu.helper.ReportExport.2
            @Override // java.util.Comparator
            public int compare(JSONObject jSONObject3, JSONObject jSONObject4) {
                return ReportExport.totalGames(jSONObject4) - ReportExport.totalGames(jSONObject3);
            }
        });
        return new JSONArray((Collection) arrayList);
    }

    /* JADX WARN: Code restructure failed: missing block: B:26:0x0081, code lost:
    
        if (r18 != null) goto L44;
     */
    /* JADX WARN: Code restructure failed: missing block: B:47:0x007d, code lost:
    
        r18.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:51:0x007b, code lost:
    
        if (r18 != null) goto L44;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static org.json.JSONArray buildPlayersFromCursor(android.database.Cursor r18) {
        /*
            Method dump skipped, instructions count: 244
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportExport.buildPlayersFromCursor(android.database.Cursor):org.json.JSONArray");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int totalGames(JSONObject jSONObject) {
        JSONArray optJSONArray = jSONObject.optJSONArray("t");
        if (optJSONArray == null) {
            return 0;
        }
        int i = 0;
        for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
            JSONObject optJSONObject = optJSONArray.optJSONObject(i2);
            if (optJSONObject != null) {
                i += optJSONObject.optInt("c", 0);
            }
        }
        return i;
    }

    private static boolean isGuardTeam(JSONArray jSONArray) {
        int i;
        int i2;
        if (jSONArray != null && jSONArray.length() != 0) {
            int i3 = 0;
            int i4 = 0;
            int i5 = 0;
            int i6 = 0;
            int i7 = 0;
            boolean z = true;
            for (int i8 = 0; i8 < jSONArray.length(); i8++) {
                JSONObject optJSONObject = jSONArray.optJSONObject(i8);
                if (optJSONObject != null) {
                    i4++;
                    String optString = optJSONObject.optString("n", "");
                    if (optString.indexOf("守城") >= 0 || optString.indexOf("守军") >= 0 || optString.indexOf("守将") >= 0) {
                        i3++;
                    }
                    JSONArray optJSONArray = optJSONObject.optJSONArray("sk");
                    if (optJSONArray != null) {
                        i2 = 0;
                        for (int i9 = 0; i9 < optJSONArray.length(); i9++) {
                            String optString2 = optJSONArray.optString(i9, "");
                            if (optString2.length() > 0 && !"-".equals(optString2)) {
                                i2++;
                            }
                        }
                    } else {
                        i2 = 0;
                    }
                    if (i2 == 0) {
                        i5++;
                    }
                    i7 += optJSONObject.optInt("lv", 0);
                    int optInt = optJSONObject.optInt("hp", 0);
                    if (optInt > 0) {
                        i6++;
                        if (optInt % 100 != 0) {
                            z = false;
                        }
                    }
                }
            }
            if (i3 >= 2) {
                return true;
            }
            if (i4 >= 2 && i5 == i4 && i6 > 0 && z && (i = i7 / i4) >= 5 && i <= 25) {
                return true;
            }
        }
        return false;
    }

    private static void addSide(Map<String, JSONObject> map, Map<String, Map<String, JSONObject>> map2, Map<String, String> map3, String str, String str2, JSONArray jSONArray, boolean z, long j) {
        if (str == null) {
            return;
        }
        String trim = str.trim();
        if (trim.length() == 0 || "0".equals(trim) || "null".equals(trim) || jSONArray == null || jSONArray.length() == 0 || isGuardTeam(jSONArray)) {
            return;
        }
        if (str2 != null && str2.length() > 0) {
            map3.put(trim, str2);
        }
        Map<String, JSONObject> map4 = map2.get(trim);
        if (map4 == null) {
            map4 = new LinkedHashMap<>();
            map2.put(trim, map4);
        }
        String teamSig = teamSig(jSONArray);
        JSONObject jSONObject = map4.get(teamSig);
        try {
            if (jSONObject == null) {
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("h", briefTeam(jSONArray));
                jSONObject2.put("c", 1);
                jSONObject2.put("w", z ? 1 : 0);
                jSONObject2.put("ft", j);
                jSONObject2.put("lt", j);
                map4.put(teamSig, jSONObject2);
                return;
            }
            jSONObject.put("c", jSONObject.optInt("c", 0) + 1);
            if (z) {
                jSONObject.put("w", jSONObject.optInt("w", 0) + 1);
            }
            if (j > 0) {
                if (jSONObject.optLong("ft", 0L) == 0 || j < jSONObject.optLong("ft", 0L)) {
                    jSONObject.put("ft", j);
                }
                if (j > jSONObject.optLong("lt", 0L)) {
                    jSONObject.put("lt", j);
                }
            }
        } catch (Throwable unused) {
        }
    }

    public static String buildHtml(Context context) {
        loadAssets(context);
        IMG.clear();
        List<JSONObject> readAll = readAll(context);
        if (readAll.isEmpty()) {
            return null;
        }
        ArrayList arrayList = new ArrayList();
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<JSONObject> it = readAll.iterator();
        while (it.hasNext()) {
            arrayList.add(transform(it.next(), linkedHashMap, context));
        }
        List<JSONObject> markDuplicates = markDuplicates(arrayList);
        Collections.sort(markDuplicates, new Comparator<JSONObject>() { // from class: com.stzbmumu.helper.ReportExport.5
            @Override // java.util.Comparator
            public int compare(JSONObject jSONObject, JSONObject jSONObject2) {
                long optLong = jSONObject.optLong("t", 0L);
                long optLong2 = jSONObject2.optLong("t", 0L);
                if (optLong2 > optLong) {
                    return 1;
                }
                return optLong2 < optLong ? -1 : 0;
            }
        });
        JSONObject jSONObject = new JSONObject();
        try {
            jSONObject.put("reports", new JSONArray((Collection) markDuplicates));
            JSONObject jSONObject2 = new JSONObject();
            for (Map.Entry entry : linkedHashMap.entrySet()) {
                jSONObject2.put((String) entry.getKey(), entry.getValue());
            }
            jSONObject.put("img", jSONObject2);
            JSONArray buildPlayers = buildPlayers(markDuplicates);
            jSONObject.put("players", buildPlayers);
            lastPlayers = buildPlayers;
        } catch (Throwable unused) {
        }
        try {
            JSONArray optJSONArray = jSONObject.optJSONArray("players");
            int i = 0;
            int length = optJSONArray == null ? 0 : optJSONArray.length();
            if (optJSONArray != null) {
                int i2 = 0;
                while (i < optJSONArray.length()) {
                    JSONObject optJSONObject = optJSONArray.optJSONObject(i);
                    if (optJSONObject != null && optJSONObject.optJSONArray("t") != null) {
                        i2 += optJSONObject.optJSONArray("t").length();
                    }
                    i++;
                }
                i = i2;
            }
            lastStats = "战报 " + markDuplicates.size() + " 条 / 玩家 " + length + " 名 / 队伍 " + i + " 支";
        } catch (Throwable unused2) {
            lastStats = "战报 " + markDuplicates.size() + " 条";
        }
        String readAsset = readAsset(context, "tpl.html");
        if (readAsset == null) {
            return null;
        }
        return readAsset.replace("__DATA__", jSONObject.toString());
    }

    public static void syncToDb(Context context) {
        File file;
        long j;
        ThreadLocal<Boolean> threadLocal = LIGHT;
        Boolean bool = threadLocal.get();
        threadLocal.remove();
        RandomAccessFile randomAccessFile = null;
        try {
            file = new File(dir(context), "report_raw.jsonl");
        } catch (Throwable unused) {
        }
        if (!file.isFile()) {
            if (bool != null) {
                threadLocal.set(bool);
                return;
            }
            return;
        }
        ReportDb.ensureVersion();
        long length = file.length();
        long pos = ReportDb.getPos();
        if (pos > length) {
            ReportDb.clearAll();
            ReportDb.ensureVersion();
            pos = 0;
        }
        if (pos < 0) {
            pos = 0;
        }
        if (length == pos) {
            if (bool != null) {
                threadLocal.set(bool);
                return;
            }
            return;
        }
        loadAssets(context);
        RandomAccessFile randomAccessFile2 = new RandomAccessFile(file, "r");
        try {
            randomAccessFile2.seek(pos);
            LinkedHashMap linkedHashMap = new LinkedHashMap();
            ArrayList arrayList = new ArrayList();
            ReportDb.begin();
            int i = 0;
            while (true) {
                String readLine = randomAccessFile2.readLine();
                if (readLine == null) {
                    break;
                }
                int i2 = 1;
                pos += r9.length + 1;
                String str = new String(readLine.getBytes("ISO-8859-1"), "UTF-8");
                if (str.length() >= 8) {
                    arrayList.clear();
                    grabReports(str, arrayList);
                    int i3 = 0;
                    while (i3 < arrayList.size()) {
                        JSONObject jSONObject = (JSONObject) arrayList.get(i3);
                        JSONObject transform = transform(jSONObject, linkedHashMap, context);
                        if (transform == null) {
                            j = pos;
                        } else {
                            transform.put("dup", i2);
                            transform.put("dupIdx", i2);
                            j = pos;
                            ReportDb.put(jSONObject.optString("battle_id", ""), transform.optString("_sig", ""), transform.optLong("t", 0L), transform.toString());
                        }
                        i3++;
                        pos = j;
                        i2 = 1;
                    }
                    long j2 = pos;
                    i++;
                    if (i % 500 == 0) {
                        ReportDb.commit();
                        ReportDb.begin();
                    }
                    pos = j2;
                }
            }
            ReportDb.commit();
            ReportDb.setPos(pos);
            for (Map.Entry entry : linkedHashMap.entrySet()) {
                ReportDb.putImg((String) entry.getKey(), (String) entry.getValue());
            }
            try {
                randomAccessFile2.close();
            } catch (Throwable unused2) {
            }
            if (bool == null) {
                return;
            }
        } catch (Throwable unused3) {
            randomAccessFile = randomAccessFile2;
            try {
                ReportDb.commit();
            } catch (Throwable unused4) {
            }
            if (randomAccessFile != null) {
                try {
                    randomAccessFile.close();
                } catch (Throwable unused5) {
                }
            }
            if (bool == null) {
                return;
            }
            LIGHT.set(bool);
        }
        LIGHT.set(bool);
    }

    public static boolean buildHtmlTo(Context context, File file) {
        int length;
        int indexOf;
        BufferedWriter bufferedWriter;
        int i;
        lastOverwrote = file != null && file.exists();
        loadAssets(context);
        IMG.clear();
        syncToDb(context);
        int count = ReportDb.count();
        if (count <= 0) {
            return false;
        }
        JSONArray buildPlayersFromCursor = buildPlayersFromCursor(ReportDb.rowsDesc());
        lastPlayers = buildPlayersFromCursor;
        if (buildPlayersFromCursor == null) {
            length = 0;
        } else {
            try {
                length = buildPlayersFromCursor.length();
            } catch (Throwable unused) {
                lastStats = "战报 " + count + " 条";
            }
        }
        if (buildPlayersFromCursor != null) {
            i = 0;
            for (int i2 = 0; i2 < buildPlayersFromCursor.length(); i2++) {
                JSONObject optJSONObject = buildPlayersFromCursor.optJSONObject(i2);
                if (optJSONObject != null && optJSONObject.optJSONArray("t") != null) {
                    i += optJSONObject.optJSONArray("t").length();
                }
            }
        } else {
            i = 0;
        }
        lastStats = "战报 " + count + " 条 / 玩家 " + length + " 名 / 队伍 " + i + " 支";
        String readAsset = readAsset(context, "tpl.html");
        if (readAsset == null || (indexOf = readAsset.indexOf("__DATA__")) < 0) {
            return false;
        }
        Map<String, String> allImg = ReportDb.allImg();
        Cursor cursor = null;
        try {
            bufferedWriter = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(file), "UTF-8"), 65536);
        } catch (Throwable unused2) {
            bufferedWriter = null;
        }
        try {
            bufferedWriter.write(readAsset.substring(0, indexOf));
            Cursor rowsDesc = ReportDb.rowsDesc();
            if (rowsDesc != null) {
                bufferedWriter.write("{\"reports\":[");
                int i3 = 0;
                while (rowsDesc.moveToNext()) {
                    int i4 = i3 + 1;
                    if (i3 > 0) {
                        bufferedWriter.write(",");
                    }
                    bufferedWriter.write(rowsDesc.getString(0));
                    i3 = i4;
                }
                bufferedWriter.write("],\"img\":{");
                boolean z = true;
                for (Map.Entry<String, String> entry : allImg.entrySet()) {
                    if (!z) {
                        bufferedWriter.write(",");
                    }
                    bufferedWriter.write(JSONObject.quote(entry.getKey()));
                    bufferedWriter.write(":");
                    bufferedWriter.write(JSONObject.quote(entry.getValue()));
                    z = false;
                }
                bufferedWriter.write("},\"players\":");
                bufferedWriter.write(buildPlayersFromCursor == null ? "[]" : buildPlayersFromCursor.toString());
                bufferedWriter.write("}");
                bufferedWriter.write(readAsset.substring(indexOf + 8));
                bufferedWriter.flush();
                if (rowsDesc != null) {
                    try {
                        rowsDesc.close();
                    } catch (Throwable unused3) {
                    }
                }
                try {
                    bufferedWriter.close();
                } catch (Throwable unused4) {
                }
                return true;
            }
            if (rowsDesc != null) {
                try {
                    rowsDesc.close();
                } catch (Throwable unused5) {
                }
            }
            try {
                bufferedWriter.close();
            } catch (Throwable unused6) {
            }
            return false;
        } catch (Throwable unused7) {
            if (0 != 0) {
                try {
                    cursor.close();
                } catch (Throwable unused8) {
                }
            }
            if (bufferedWriter != null) {
                try {
                    bufferedWriter.close();
                } catch (Throwable unused9) {
                }
            }
            return false;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:41:0x0065, code lost:
    
        if (r7 == null) goto L31;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.util.List<org.json.JSONObject> readSince(android.content.Context r7, long r8) {
        /*
            java.util.ArrayList r0 = new java.util.ArrayList
            r0.<init>()
            r1 = 0
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L5f
            java.lang.String r7 = dir(r7)     // Catch: java.lang.Throwable -> L5f
            java.lang.String r3 = "report_raw.jsonl"
            r2.<init>(r7, r3)     // Catch: java.lang.Throwable -> L5f
            boolean r7 = r2.exists()     // Catch: java.lang.Throwable -> L5f
            if (r7 != 0) goto L18
            return r0
        L18:
            long r3 = r2.length()     // Catch: java.lang.Throwable -> L5f
            r5 = 0
            int r7 = (r8 > r5 ? 1 : (r8 == r5 ? 0 : -1))
            if (r7 < 0) goto L5e
            int r7 = (r8 > r3 ? 1 : (r8 == r3 ? 0 : -1))
            if (r7 < 0) goto L27
            goto L5e
        L27:
            java.io.FileInputStream r7 = new java.io.FileInputStream     // Catch: java.lang.Throwable -> L5f
            r7.<init>(r2)     // Catch: java.lang.Throwable -> L5f
            java.nio.channels.FileChannel r2 = r7.getChannel()     // Catch: java.lang.Throwable -> L60
            r2.position(r8)     // Catch: java.lang.Throwable -> L60
            java.io.BufferedReader r8 = new java.io.BufferedReader     // Catch: java.lang.Throwable -> L60
            java.io.InputStreamReader r9 = new java.io.InputStreamReader     // Catch: java.lang.Throwable -> L60
            java.lang.String r2 = "UTF-8"
            r9.<init>(r7, r2)     // Catch: java.lang.Throwable -> L60
            r2 = 32768(0x8000, float:4.5918E-41)
            r8.<init>(r9, r2)     // Catch: java.lang.Throwable -> L60
        L42:
            java.lang.String r9 = r8.readLine()     // Catch: java.lang.Throwable -> L5c
            if (r9 == 0) goto L55
            int r1 = r9.length()     // Catch: java.lang.Throwable -> L5c
            r2 = 8
            if (r1 >= r2) goto L51
            goto L42
        L51:
            grabReports(r9, r0)     // Catch: java.lang.Throwable -> L42
            goto L42
        L55:
            r8.close()     // Catch: java.lang.Throwable -> L58
        L58:
            r7.close()     // Catch: java.lang.Throwable -> L68
            goto L68
        L5c:
            r1 = r8
            goto L60
        L5e:
            return r0
        L5f:
            r7 = r1
        L60:
            if (r1 == 0) goto L65
            r1.close()     // Catch: java.lang.Throwable -> L65
        L65:
            if (r7 == 0) goto L68
            goto L58
        L68:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportExport.readSince(android.content.Context, long):java.util.List");
    }

    /* JADX WARN: Removed duplicated region for block: B:72:0x013d  */
    /* JADX WARN: Removed duplicated region for block: B:76:0x0140  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void appendToIndex(android.content.Context r17, java.util.List<org.json.JSONObject> r18) {
        /*
            Method dump skipped, instructions count: 345
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportExport.appendToIndex(android.content.Context, java.util.List):void");
    }

    private static void mergeSideInto(Map<String, Map<String, JSONObject>> map, Map<String, String> map2, String str, String str2, JSONArray jSONArray, boolean z) {
        if (str == null) {
            return;
        }
        String trim = str.trim();
        if (trim.length() == 0 || "0".equals(trim) || "null".equals(trim) || jSONArray == null || jSONArray.length() == 0 || isGuardTeam(jSONArray)) {
            return;
        }
        if (str2 != null && str2.length() > 0) {
            map2.put(trim, str2);
        }
        Map<String, JSONObject> map3 = map.get(trim);
        if (map3 == null) {
            map3 = new LinkedHashMap<>();
            map.put(trim, map3);
        }
        String teamSig = teamSig(jSONArray);
        JSONObject jSONObject = map3.get(teamSig);
        try {
            if (jSONObject == null) {
                JSONObject jSONObject2 = new JSONObject();
                jSONObject2.put("h", briefTeam(jSONArray));
                jSONObject2.put("c", 1);
                jSONObject2.put("w", z ? 1 : 0);
                map3.put(teamSig, jSONObject2);
            } else {
                jSONObject.put("c", jSONObject.optInt("c", 0) + 1);
                if (z) {
                    jSONObject.put("w", jSONObject.optInt("w", 0) + 1);
                }
            }
        } catch (Throwable unused) {
        }
    }

    private static JSONArray buildPlayersFromMap(Map<String, Map<String, JSONObject>> map, Map<String, String> map2) {
        ArrayList arrayList = new ArrayList();
        for (Map.Entry<String, Map<String, JSONObject>> entry : map.entrySet()) {
            try {
                JSONObject jSONObject = new JSONObject();
                jSONObject.put("rid", entry.getKey());
                jSONObject.put("n", map2.containsKey(entry.getKey()) ? map2.get(entry.getKey()) : "");
                ArrayList arrayList2 = new ArrayList(entry.getValue().values());
                Collections.sort(arrayList2, new Comparator<JSONObject>() { // from class: com.stzbmumu.helper.ReportExport.6
                    @Override // java.util.Comparator
                    public int compare(JSONObject jSONObject2, JSONObject jSONObject3) {
                        return jSONObject3.optInt("c", 0) - jSONObject2.optInt("c", 0);
                    }
                });
                jSONObject.put("t", new JSONArray((Collection) arrayList2));
                arrayList.add(jSONObject);
            } catch (Throwable unused) {
            }
        }
        Collections.sort(arrayList, new Comparator<JSONObject>() { // from class: com.stzbmumu.helper.ReportExport.7
            @Override // java.util.Comparator
            public int compare(JSONObject jSONObject2, JSONObject jSONObject3) {
                return ReportExport.totalGames(jSONObject3) - ReportExport.totalGames(jSONObject2);
            }
        });
        return new JSONArray((Collection) arrayList);
    }

    public static JSONArray buildPlayerIndex(Context context) {
        loadAssets(context);
        ThreadLocal<Boolean> threadLocal = LIGHT;
        threadLocal.set(Boolean.TRUE);
        try {
            syncToDb(context);
            int count = ReportDb.count();
            if (count > 0) {
                JSONArray buildPlayersFromCursor = buildPlayersFromCursor(ReportDb.rowsDesc());
                lastPlayers = buildPlayersFromCursor;
                lastStats = "索引: 战报 " + count + " 条 / 玩家 " + (buildPlayersFromCursor == null ? 0 : buildPlayersFromCursor.length()) + " 名";
                threadLocal.remove();
                return buildPlayersFromCursor;
            }
            threadLocal.remove();
            return null;
        } catch (Throwable unused) {
            LIGHT.remove();
            return null;
        }
    }

    public static String summary() {
        return "";
    }
}
