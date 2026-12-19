package com.stzbmumu.helper;

import android.content.Context;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class Predictor {
    private static volatile List<String> allNames = null;
    private static volatile boolean building = false;
    private static volatile Map<String, JSONObject> byExact = null;
    private static volatile int dataVersion = 0;
    private static volatile JSONArray indexedArr = null;
    private static volatile long lastIndexedLen = -1;
    public static volatile boolean lastMismatch;
    private static long lastRebuildMs;
    private static final Object IDX_LOCK = new Object();
    static final String[] TIER_NAME = {"5档", "6档", "7档", "8档", "9档", "10档", "11档", "12档", "13档", "14档", "15档"};
    private static final int[] T9 = {0, 0, 0, 3, 4, 5, 6, 7, 8, 9, 9};
    private static final int[] T15 = {5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15};
    private static final int[] T20 = {10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20};
    private static final int[] T30 = {10, 12, 14, 16, 18, 20, 22, 24, 26, 28, 30};

    public static class Guess {
        public String conflict;
        public int games;
        public String heroes;
        public long lastT;
        public boolean latest;
        public int pct;
        public JSONArray team;
        public int tyLoose;
        public int tyMatch;
        public int wins;

        public String rateText() {
            int i = this.games;
            return (i > 0 ? (this.wins * 100) / i : 0) + "%";
        }
    }

    public static void warmUp(final Context context) {
        if (context == null || ReportExport.lastPlayers != null || building) {
            return;
        }
        building = true;
        new Thread(new Runnable() { // from class: com.stzbmumu.helper.Predictor.1
            @Override // java.lang.Runnable
            public void run() {
                try {
                    ReportExport.buildPlayerIndex(context.getApplicationContext());
                    Predictor.lastIndexedLen = new File(Store.DIR, "report_raw.jsonl").length();
                } catch (Throwable unused) {
                }
                Predictor.building = false;
                Predictor.lastRebuildMs = System.currentTimeMillis();
            }
        }, "predict-index").start();
    }

    public static void refreshIfNeeded(final Context context) {
        long j;
        if (building || context == null) {
            return;
        }
        if (ReportExport.lastPlayers == null) {
            warmUp(context);
            return;
        }
        if (System.currentTimeMillis() - lastRebuildMs < 800) {
            return;
        }
        try {
            j = new File(Store.DIR, "report_raw.jsonl").length();
        } catch (Throwable unused) {
            j = 0;
        }
        if (j > 0 && j > lastIndexedLen) {
            final long j2 = lastIndexedLen;
            building = true;
            new Thread(new Runnable() { // from class: com.stzbmumu.helper.Predictor.2
                @Override // java.lang.Runnable
                public void run() {
                    long j3 = j2;
                    try {
                        try {
                            List<JSONObject> readSince = ReportExport.readSince(context.getApplicationContext(), j2);
                            if (readSince != null && !readSince.isEmpty()) {
                                ReportExport.appendToIndex(context.getApplicationContext(), readSince);
                            }
                            try {
                                j3 = new File(Store.DIR, "report_raw.jsonl").length();
                            } catch (Throwable unused2) {
                                j3 = j2;
                            }
                        } catch (Throwable unused3) {
                            if (j3 > j2) {
                                Predictor.lastIndexedLen = j3;
                                ReportDb.setPos(j3);
                            }
                        }
                    } catch (Throwable unused4) {
                    }
                    if (j3 > j2) {
                        Predictor.lastIndexedLen = j3;
                        ReportDb.setPos(j3);
                        Predictor.dataVersion++;
                    }
                    Predictor.building = false;
                    Predictor.lastRebuildMs = System.currentTimeMillis();
                }
            }, "predict-append").start();
        }
    }

    private static void rebuild(final Context context) {
        if (building) {
            return;
        }
        building = true;
        new Thread(new Runnable() { // from class: com.stzbmumu.helper.Predictor.3
            @Override // java.lang.Runnable
            public void run() {
                try {
                    if (ReportExport.buildPlayerIndex(context.getApplicationContext()) != null) {
                        Predictor.lastIndexedLen = new File(Store.DIR, "report_raw.jsonl").length();
                    }
                } catch (Throwable unused) {
                }
                Predictor.building = false;
                Predictor.lastRebuildMs = System.currentTimeMillis();
            }
        }, "predict-rebuild").start();
    }

    public static boolean hasPlayer(String str) {
        return findPlayer(str) != null;
    }

    public static int playerCount() {
        JSONArray jSONArray = ReportExport.lastPlayers;
        if (jSONArray == null) {
            return 0;
        }
        return jSONArray.length();
    }

    public static boolean ready() {
        JSONArray jSONArray = ReportExport.lastPlayers;
        return jSONArray != null && jSONArray.length() > 0;
    }

    private static String norm(String str) {
        if (str == null) {
            return "";
        }
        int indexOf = str.indexOf(35);
        if (indexOf > 0) {
            str = str.substring(0, indexOf);
        }
        return str.trim();
    }

    public static int version() {
        return dataVersion;
    }

    static void bumpVersion() {
        dataVersion++;
    }

    private static Map<String, JSONObject> exactIndex() {
        JSONArray jSONArray = ReportExport.lastPlayers;
        if (jSONArray == null) {
            return null;
        }
        Map<String, JSONObject> map = byExact;
        if (jSONArray == indexedArr && map != null) {
            return map;
        }
        synchronized (IDX_LOCK) {
            JSONArray jSONArray2 = ReportExport.lastPlayers;
            if (jSONArray2 == null) {
                return null;
            }
            if (jSONArray2 == indexedArr && byExact != null) {
                return byExact;
            }
            HashMap hashMap = new HashMap(Math.max(16, jSONArray2.length() * 2));
            ArrayList arrayList = new ArrayList(jSONArray2.length());
            for (int i = 0; i < jSONArray2.length(); i++) {
                JSONObject optJSONObject = jSONArray2.optJSONObject(i);
                if (optJSONObject != null) {
                    String norm = norm(optJSONObject.optString("n", ""));
                    if (norm.length() != 0 && !hashMap.containsKey(norm)) {
                        hashMap.put(norm, optJSONObject);
                        arrayList.add(norm);
                    }
                }
            }
            allNames = arrayList;
            byExact = hashMap;
            indexedArr = jSONArray2;
            dataVersion++;
            return hashMap;
        }
    }

    private static JSONObject findPlayer(String str) {
        Map<String, JSONObject> exactIndex;
        JSONObject jSONObject;
        if (str == null || (exactIndex = exactIndex()) == null) {
            return null;
        }
        String norm = norm(str);
        if (norm.length() == 0) {
            return null;
        }
        JSONObject jSONObject2 = exactIndex.get(norm);
        if (jSONObject2 != null) {
            return jSONObject2;
        }
        List<String> list = allNames;
        if (list == null) {
            return null;
        }
        for (int i = 0; i < list.size(); i++) {
            String str2 = list.get(i);
            if (str2.length() != 0 && ((str2.contains(norm) || norm.contains(str2)) && (jSONObject = exactIndex.get(str2)) != null)) {
                return jSONObject;
            }
        }
        return null;
    }

    public static String tyNames(String str) {
        if (str == null || str.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        String normTroops = normTroops(str);
        if (normTroops.length() == 0) {
            return "";
        }
        for (String str2 : normTroops.split(",")) {
            String trim = str2.trim();
            if (trim.length() != 0 && !"0".equals(trim) && !"-1".equals(trim)) {
                String nameOfHeroType = ReportExport.nameOfHeroType(trim);
                if (nameOfHeroType != null && nameOfHeroType.length() != 0) {
                    trim = nameOfHeroType;
                }
                if (sb.length() > 0) {
                    sb.append((char) 183);
                }
                sb.append(trim.trim());
            }
        }
        return sb.toString();
    }

    static List<String> tyIdList(String str) {
        ArrayList arrayList = new ArrayList();
        String normTroops = normTroops(str);
        if (normTroops.length() == 0) {
            return arrayList;
        }
        for (String str2 : normTroops.split(",")) {
            String trim = str2.trim();
            if (trim.length() > 0 && !"0".equals(trim) && !"-1".equals(trim)) {
                arrayList.add(trim);
            }
        }
        return arrayList;
    }

    private static String bigClass(String str) {
        try {
            return String.valueOf(Integer.parseInt(str.trim()) % 10);
        } catch (Throwable unused) {
            return "";
        }
    }

    static String bigName(String str) {
        String bigClass = bigClass(str);
        return "1".equals(bigClass) ? "弓" : "2".equals(bigClass) ? "步" : "3".equals(bigClass) ? "骑" : "";
    }

    private static String cnToId(char c) {
        if (c == 24339) {
            return "11";
        }
        if (c == 27493) {
            return "12";
        }
        if (c == 39569) {
            return "13";
        }
        return "";
    }

    static String normTroops(String str) {
        if (str == null || str.length() == 0) {
            return "";
        }
        int i = 0;
        if (str.indexOf(24339) >= 0 || str.indexOf(27493) >= 0 || str.indexOf(39569) >= 0) {
            StringBuilder sb = new StringBuilder();
            while (i < str.length()) {
                String cnToId = cnToId(str.charAt(i));
                if (cnToId.length() > 0) {
                    sb.append(cnToId);
                    sb.append(',');
                }
                i++;
            }
            return sb.toString();
        }
        ArrayList arrayList = new ArrayList();
        if (str.indexOf(59) >= 0) {
            for (String str2 : str.split(";")) {
                String trim = str2.trim();
                if (trim.length() != 0) {
                    int indexOf = trim.indexOf(44);
                    if (indexOf > 0) {
                        trim = trim.substring(0, indexOf);
                    }
                    String trim2 = trim.trim();
                    if (trim2.length() > 0 && !"0".equals(trim2)) {
                        arrayList.add(trim2);
                    }
                }
            }
        } else {
            String[] split = str.split(",");
            int length = split.length;
            while (i < length) {
                String trim3 = split[i].trim();
                if (trim3.length() > 0 && !"0".equals(trim3)) {
                    arrayList.add(trim3);
                }
                i++;
            }
        }
        StringBuilder sb2 = new StringBuilder();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            sb2.append((String) it.next());
            sb2.append(',');
        }
        return sb2.toString();
    }

    public static List<Guess> predictExact(String str, String str2) {
        Map<String, JSONObject> exactIndex;
        int i;
        JSONArray optJSONArray;
        JSONObject jSONObject;
        ArrayList arrayList = new ArrayList();
        if (str2 != null && str2.length() != 0) {
            String[] split = str2.split(",");
            if (split.length < 3 || (exactIndex = exactIndex()) == null) {
                return arrayList;
            }
            String norm = norm(str == null ? "" : str);
            ArrayList arrayList2 = new ArrayList();
            JSONObject jSONObject2 = norm.length() > 0 ? exactIndex.get(norm) : null;
            if (jSONObject2 != null) {
                arrayList2.add(jSONObject2);
            }
            List<String> list = allNames;
            int i2 = 0;
            if (list != null && norm.length() > 0) {
                for (int i3 = 0; i3 < list.size(); i3++) {
                    String str3 = list.get(i3);
                    if (!str3.equals(norm) && ((str3.contains(norm) || norm.contains(str3)) && (jSONObject = exactIndex.get(str3)) != null)) {
                        arrayList2.add(jSONObject);
                    }
                }
            }
            int i4 = 0;
            while (i4 < arrayList2.size()) {
                JSONArray optJSONArray2 = ((JSONObject) arrayList2.get(i4)).optJSONArray("t");
                if (optJSONArray2 != null) {
                    int i5 = i2;
                    int i6 = i5;
                    while (i5 < optJSONArray2.length()) {
                        JSONObject optJSONObject = optJSONArray2.optJSONObject(i5);
                        if (optJSONObject != null) {
                            i6 += optJSONObject.optInt("c", i2);
                        }
                        i5++;
                    }
                    if (i6 <= 0) {
                        i6 = optJSONArray2.length();
                    }
                    int i7 = i2;
                    while (i7 < optJSONArray2.length()) {
                        JSONObject optJSONObject2 = optJSONArray2.optJSONObject(i7);
                        if (optJSONObject2 != null && (optJSONArray = optJSONObject2.optJSONArray("h")) != null && optJSONArray.length() == 3) {
                            for (int i8 = i2; i8 < 3; i8++) {
                                JSONObject optJSONObject3 = optJSONArray.optJSONObject(i8);
                                if ((optJSONObject3 != null ? optJSONObject3.optString("id", "") : "").equals(split[i8].trim())) {
                                }
                            }
                            Guess guess = new Guess();
                            guess.games = optJSONObject2.optInt("c", i2);
                            guess.wins = optJSONObject2.optInt("w", i2);
                            guess.pct = i6 > 0 ? (guess.games * 100) / i6 : i2;
                            guess.team = optJSONArray;
                            i = i6;
                            guess.lastT = optJSONObject2.optLong("lt", 0L);
                            guess.tyMatch = 3;
                            StringBuilder sb = new StringBuilder();
                            for (int i9 = 0; i9 < optJSONArray.length(); i9++) {
                                JSONObject optJSONObject4 = optJSONArray.optJSONObject(i9);
                                if (optJSONObject4 != null) {
                                    if (sb.length() > 0) {
                                        sb.append(" / ");
                                    }
                                    sb.append(optJSONObject4.optString("n", "?"));
                                }
                            }
                            guess.heroes = sb.length() > 0 ? sb.toString() : "";
                            arrayList.add(guess);
                            i7++;
                            i6 = i;
                            i2 = 0;
                        }
                        i = i6;
                        i7++;
                        i6 = i;
                        i2 = 0;
                    }
                    if (!arrayList.isEmpty()) {
                        return arrayList;
                    }
                }
                i4++;
                i2 = 0;
            }
        }
        return arrayList;
    }

    public static void markSuperseded(List<Guess> list) {
        int find;
        int find2;
        if (list == null || list.size() < 2) {
            return;
        }
        int size = list.size();
        String[] strArr = new String[size];
        String[] strArr2 = new String[size];
        String[] strArr3 = new String[size];
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < size; i++) {
            JSONArray jSONArray = list.get(i).team;
            ArrayList arrayList2 = new ArrayList();
            ArrayList arrayList3 = new ArrayList();
            StringBuilder sb = new StringBuilder();
            if (jSONArray != null) {
                for (int i2 = 0; i2 < jSONArray.length(); i2++) {
                    JSONObject optJSONObject = jSONArray.optJSONObject(i2);
                    if (optJSONObject != null) {
                        String optString = optJSONObject.optString("id", "0");
                        arrayList2.add(optString);
                        try {
                            arrayList3.add(Integer.valueOf(Integer.parseInt(optString)));
                        } catch (Throwable unused) {
                            arrayList3.add(0);
                        }
                        JSONArray optJSONArray = optJSONObject.optJSONArray("sk");
                        if (optJSONArray != null) {
                            for (int i3 = 0; i3 < optJSONArray.length(); i3++) {
                                sb.append(optJSONArray.optString(i3, ""));
                                sb.append('/');
                            }
                        }
                        sb.append('|');
                    }
                }
            }
            strArr2[i] = join(arrayList2, ",");
            ArrayList arrayList4 = new ArrayList(arrayList3);
            Collections.sort(arrayList4);
            ArrayList arrayList5 = new ArrayList();
            Iterator it = arrayList4.iterator();
            while (it.hasNext()) {
                arrayList5.add(String.valueOf((Integer) it.next()));
            }
            strArr[i] = join(arrayList5, ",");
            strArr3[i] = sb.toString();
            arrayList.add(new HashSet(arrayList3));
        }
        HashMap hashMap = new HashMap();
        for (int i4 = 0; i4 < size; i4++) {
            if (strArr[i4].length() != 0) {
                List list2 = (List) hashMap.get(strArr[i4]);
                if (list2 == null) {
                    list2 = new ArrayList();
                    hashMap.put(strArr[i4], list2);
                }
                list2.add(Integer.valueOf(i4));
            }
        }
        Iterator it2 = hashMap.entrySet().iterator();
        while (it2.hasNext()) {
            List list3 = (List) ((Map.Entry) it2.next()).getValue();
            if (list3.size() >= 2) {
                int newestOf = newestOf(list, list3);
                Iterator it3 = list3.iterator();
                while (it3.hasNext()) {
                    int intValue = ((Integer) it3.next()).intValue();
                    if (intValue == newestOf) {
                        list.get(intValue).latest = true;
                        list.get(intValue).conflict = "";
                    } else {
                        list.get(intValue).conflict = diffText(strArr2[intValue], strArr2[newestOf], strArr3[intValue], strArr3[newestOf]);
                    }
                }
            }
        }
        int[] iArr = new int[size];
        for (int i5 = 0; i5 < size; i5++) {
            iArr[i5] = i5;
        }
        int i6 = 0;
        while (i6 < size) {
            int i7 = i6 + 1;
            for (int i8 = i7; i8 < size; i8++) {
                if (!strArr[i6].equals(strArr[i8]) && shareAny((Set) arrayList.get(i6), (Set) arrayList.get(i8)) && (find = find(iArr, i6)) != (find2 = find(iArr, i8))) {
                    iArr[find2] = find;
                }
            }
            i6 = i7;
        }
        HashMap hashMap2 = new HashMap();
        for (int i9 = 0; i9 < size; i9++) {
            int find3 = find(iArr, i9);
            List list4 = (List) hashMap2.get(Integer.valueOf(find3));
            if (list4 == null) {
                list4 = new ArrayList();
                hashMap2.put(Integer.valueOf(find3), list4);
            }
            list4.add(Integer.valueOf(i9));
        }
        Iterator it4 = hashMap2.entrySet().iterator();
        while (it4.hasNext()) {
            List list5 = (List) ((Map.Entry) it4.next()).getValue();
            if (list5.size() >= 2) {
                Iterator it5 = list5.iterator();
                while (true) {
                    if (it5.hasNext()) {
                        if (list.get(((Integer) it5.next()).intValue()).latest) {
                            break;
                        }
                    } else {
                        int newestOf2 = newestOf(list, list5);
                        list.get(newestOf2).latest = true;
                        Iterator it6 = list5.iterator();
                        while (it6.hasNext()) {
                            int intValue2 = ((Integer) it6.next()).intValue();
                            if (intValue2 != newestOf2 && (list.get(intValue2).conflict == null || list.get(intValue2).conflict.length() == 0)) {
                                list.get(intValue2).conflict = "武将重复：" + sharedWith((Set) arrayList.get(intValue2), (Set) arrayList.get(newestOf2));
                            }
                        }
                    }
                }
            }
        }
        Iterator<Guess> it7 = list.iterator();
        while (it7.hasNext()) {
            if (it7.next().lastT > 0) {
                Collections.sort(list, new Comparator<Guess>() { // from class: com.stzbmumu.helper.Predictor.4
                    @Override // java.util.Comparator
                    public int compare(Guess guess, Guess guess2) {
                        if (guess.latest != guess2.latest) {
                            return guess.latest ? -1 : 1;
                        }
                        if (guess.lastT != guess2.lastT) {
                            return guess.lastT > guess2.lastT ? -1 : 1;
                        }
                        return guess2.games - guess.games;
                    }
                });
                return;
            }
        }
        for (Guess guess : list) {
            guess.latest = false;
            guess.conflict = "";
        }
    }

    private static int newestOf(List<Guess> list, List<Integer> list2) {
        int intValue = list2.get(0).intValue();
        Iterator<Integer> it = list2.iterator();
        while (it.hasNext()) {
            int intValue2 = it.next().intValue();
            if (list.get(intValue2).lastT > list.get(intValue).lastT) {
                intValue = intValue2;
            }
        }
        return intValue;
    }

    private static String diffText(String str, String str2, String str3, String str4) {
        boolean z = !str.equals(str2);
        boolean z2 = !str3.equals(str4);
        if (z && z2) {
            return "站位与战法均已变更";
        }
        if (z) {
            return "站位已变更";
        }
        if (z2) {
            return "战法已变更";
        }
        return "已更新";
    }

    private static String join(List<String> list, String str) {
        StringBuilder sb = new StringBuilder();
        for (String str2 : list) {
            if (sb.length() > 0) {
                sb.append(str);
            }
            sb.append(str2);
        }
        return sb.toString();
    }

    private static String sharedWith(Set<Integer> set, Set<Integer> set2) {
        StringBuilder sb = new StringBuilder();
        for (Integer num : set) {
            if (set2.contains(num)) {
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(ReportExport.nameOfHero(String.valueOf(num)));
            }
        }
        return sb.toString();
    }

    private static boolean shareAny(Set<Integer> set, Set<Integer> set2) {
        if (!set.isEmpty() && !set2.isEmpty()) {
            Iterator<Integer> it = set.iterator();
            while (it.hasNext()) {
                if (set2.contains(it.next())) {
                    return true;
                }
            }
        }
        return false;
    }

    private static int find(int[] iArr, int i) {
        while (true) {
            int i2 = iArr[i];
            if (i2 == i) {
                return i;
            }
            int i3 = iArr[i2];
            iArr[i] = i3;
            i = i3;
        }
    }

    private static String sharedNames(Set<Integer> set, Set<Integer> set2, List<Guess> list) {
        StringBuilder sb = new StringBuilder();
        for (Integer num : set) {
            if (set2.contains(num)) {
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(ReportExport.nameOfHero(String.valueOf(num)));
            }
        }
        return sb.toString();
    }

    private static String tyIdAt(String str, int i) {
        if (str == null) {
            return "";
        }
        String trim = str.trim();
        if (trim.length() == 0) {
            return "";
        }
        if (trim.indexOf(44) < 0 && trim.indexOf(59) < 0) {
            return trim;
        }
        String normTroops = normTroops(str);
        if (normTroops.length() == 0) {
            return "";
        }
        String[] split = normTroops.split(",");
        if (split.length == 1) {
            return split[0].trim();
        }
        if (i < 0 || i >= split.length) {
            return "";
        }
        return split[i].trim();
    }

    public static List<Guess> predict(String str, String str2, String str3) {
        char c;
        ArrayList arrayList;
        ArrayList arrayList2;
        JSONArray jSONArray;
        char c2;
        int i = 0;
        lastMismatch = false;
        ArrayList arrayList3 = new ArrayList();
        if (ReportExport.lastPlayers == null || str == null) {
            return arrayList3;
        }
        JSONObject findPlayer = findPlayer(str);
        if (findPlayer == null) {
            return arrayList3;
        }
        JSONArray optJSONArray = findPlayer.optJSONArray("t");
        if (optJSONArray == null || optJSONArray.length() == 0) {
            return arrayList3;
        }
        String normTroops = normTroops(str3);
        ArrayList arrayList4 = new ArrayList();
        String[] split = normTroops.split(",");
        int length = split.length;
        int i2 = 0;
        while (true) {
            c = 3;
            if (i2 >= length) {
                break;
            }
            String trim = split[i2].trim();
            if (arrayList4.size() >= 3) {
                break;
            }
            arrayList4.add(trim);
            i2++;
        }
        ArrayList arrayList5 = new ArrayList();
        for (String str4 : (str3 == null ? "" : str3).split(";")) {
            String trim2 = str4.trim();
            if (trim2.length() != 0) {
                int indexOf = trim2.indexOf(44);
                if (indexOf > 0) {
                    trim2 = trim2.substring(0, indexOf);
                }
                String trim3 = trim2.trim();
                if ("0".equals(trim3) || "-1".equals(trim3)) {
                    trim3 = "";
                }
                if (arrayList5.size() < 3) {
                    arrayList5.add(trim3);
                }
            }
        }
        if (arrayList5.size() == 3) {
            arrayList4 = arrayList5;
        }
        int i3 = 0;
        for (int i4 = 0; i4 < optJSONArray.length(); i4++) {
            JSONObject optJSONObject = optJSONArray.optJSONObject(i4);
            if (optJSONObject != null) {
                i3 += optJSONObject.optInt("c", 0);
            }
        }
        if (i3 <= 0) {
            i3 = optJSONArray.length();
        }
        ArrayList<Guess> arrayList6 = new ArrayList();
        int i5 = 0;
        while (i5 < optJSONArray.length()) {
            JSONObject optJSONObject2 = optJSONArray.optJSONObject(i5);
            if (optJSONObject2 == null) {
                arrayList2 = arrayList3;
                jSONArray = optJSONArray;
                c2 = c;
            } else {
                Guess guess = new Guess();
                guess.games = optJSONObject2.optInt("c", i);
                guess.wins = optJSONObject2.optInt("w", i);
                arrayList2 = arrayList3;
                guess.lastT = optJSONObject2.optLong("lt", 0L);
                guess.pct = i3 > 0 ? (guess.games * 100) / i3 : 0;
                guess.team = optJSONObject2.optJSONArray("h");
                StringBuilder sb = new StringBuilder();
                JSONArray jSONArray2 = guess.team;
                if (jSONArray2 != null) {
                    for (int i6 = 0; i6 < jSONArray2.length(); i6++) {
                        JSONObject optJSONObject3 = jSONArray2.optJSONObject(i6);
                        if (optJSONObject3 != null) {
                            if (sb.length() > 0) {
                                sb.append(" / ");
                            }
                            sb.append(optJSONObject3.optString("n", "?"));
                        }
                    }
                }
                guess.heroes = sb.length() > 0 ? sb.toString() : "未知阵容";
                if (arrayList4.size() <= 0 || jSONArray2 == null) {
                    jSONArray = optJSONArray;
                    c2 = 3;
                } else {
                    int min = Math.min(arrayList4.size(), jSONArray2.length());
                    int i7 = 0;
                    int i8 = 0;
                    int i9 = 0;
                    while (i7 < min) {
                        JSONArray jSONArray3 = optJSONArray;
                        JSONObject optJSONObject4 = jSONArray2.optJSONObject(i7);
                        if (optJSONObject4 != null) {
                            String optString = optJSONObject4.optString("ty_id", "");
                            if (optString.length() == 0) {
                                optString = optJSONObject4.optString("ty", "");
                            }
                            String trim4 = ((String) arrayList4.get(i7)).trim();
                            if (trim4.length() != 0) {
                                i8++;
                                if (trim4.equals(tyIdAt(optString, i7))) {
                                    i9++;
                                }
                            }
                        }
                        i7++;
                        optJSONArray = jSONArray3;
                    }
                    jSONArray = optJSONArray;
                    guess.tyMatch = (i8 <= 0 || i9 < i8) ? i9 >= 2 ? 1 : 0 : 2;
                    int i10 = 0;
                    for (int i11 = 0; i11 < min; i11++) {
                        JSONObject optJSONObject5 = jSONArray2.optJSONObject(i11);
                        if (optJSONObject5 != null) {
                            String optString2 = optJSONObject5.optString("ty_id", "");
                            if (optString2.length() == 0) {
                                optString2 = optJSONObject5.optString("ty", "");
                            }
                            String tyIdAt = tyIdAt(optString2, i11);
                            if (tyIdAt.length() > 0 && bigClass((String) arrayList4.get(i11)).equals(bigClass(tyIdAt))) {
                                i10++;
                            }
                        }
                    }
                    c2 = 3;
                    guess.tyLoose = i10 >= 3 ? 2 : i10 >= 2 ? 1 : 0;
                }
                arrayList6.add(guess);
            }
            i5++;
            c = c2;
            arrayList3 = arrayList2;
            optJSONArray = jSONArray;
            i = 0;
        }
        ArrayList arrayList7 = arrayList3;
        Collections.sort(arrayList6, new Comparator<Guess>() { // from class: com.stzbmumu.helper.Predictor.5
            @Override // java.util.Comparator
            public int compare(Guess guess2, Guess guess3) {
                int i12;
                int i13;
                if (guess2.tyMatch != guess3.tyMatch) {
                    i12 = guess3.tyMatch;
                    i13 = guess2.tyMatch;
                } else if (guess2.tyLoose != guess3.tyLoose) {
                    i12 = guess3.tyLoose;
                    i13 = guess2.tyLoose;
                } else {
                    i12 = guess3.games;
                    i13 = guess2.games;
                }
                return i12 - i13;
            }
        });
        if (normTroops.length() <= 0) {
            return arrayList6;
        }
        for (Guess guess2 : arrayList6) {
            if (guess2.tyMatch >= 2) {
                arrayList = arrayList7;
                arrayList.add(guess2);
            } else {
                arrayList = arrayList7;
            }
            arrayList7 = arrayList;
        }
        ArrayList arrayList8 = arrayList7;
        if (arrayList8.isEmpty()) {
            lastMismatch = true;
        }
        return arrayList8;
    }

    public static String summary(String str, String str2) {
        return summary(str, str2, null);
    }

    public static String summary(String str, String str2, String str3) {
        List<Guess> predict = predict(str, str2, str3);
        if (predict.isEmpty()) {
            return "";
        }
        Guess guess = predict.get(0);
        StringBuilder sb = new StringBuilder();
        sb.append(guess.heroes);
        if (predict.size() == 1 && guess.pct >= 95) {
            sb.append("  确定");
        } else if (predict.size() > 1) {
            sb.append("  共");
            sb.append(predict.size());
            sb.append("支候选");
        } else if (guess.pct >= 60) {
            sb.append("  ");
            sb.append(guess.pct);
            sb.append("%");
        } else {
            sb.append("  约");
            sb.append(guess.pct);
            sb.append("%");
        }
        return sb.toString();
    }

    static int qToIdx(int i, int i2) {
        if (i < 9) {
            return Math.max(0, Math.min(7, i - 1));
        }
        return i2 != 0 ? 10 : 8;
    }

    private static int featGroup(String str) {
        if (str == null) {
            return 0;
        }
        if (str.equals("不待") || str.equals("机敏") || str.equals("击虚") || str.equals("不屈") || str.equals("奔袭")) {
            return 9;
        }
        if (str.equals("骁锐") || str.equals("英勇") || str.equals("筹算") || str.equals("天资") || str.equals("济世") || str.equals("蓄锐") || str.equals("仁心")) {
            return 15;
        }
        if (str.equals("至策") || str.equals("破敌") || str.equals("颖悟") || str.equals("强韧") || str.equals("稳固") || str.equals("沉稳") || str.equals("坚韧") || str.equals("威势") || str.equals("熟虑")) {
            return 20;
        }
        return (str.equals("戒备") || str.equals("灵动") || str.equals("陷阵") || str.equals("亢厉") || str.equals("驱火") || str.equals("炫惑") || str.equals("艮止") || str.equals("选锋") || str.equals("善谋") || str.equals("无畏")) ? 30 : 0;
    }

    public static String featVal(String str, int i, int i2) {
        int qToIdx;
        int[] iArr;
        int i3;
        if (str == null || str.length() == 0 || (qToIdx = qToIdx(i, i2)) < 0 || qToIdx > 10) {
            return null;
        }
        if (str.equals("熟虑")) {
            return String.valueOf(Math.min((qToIdx * 2) + 6, 20));
        }
        int featGroup = featGroup(str);
        if (featGroup == 0) {
            return null;
        }
        if (featGroup == 9) {
            iArr = T9;
        } else {
            iArr = featGroup == 15 ? T15 : featGroup == 20 ? T20 : T30;
        }
        if (qToIdx < iArr.length && (i3 = iArr[qToIdx]) != 0) {
            return String.valueOf(i3);
        }
        return null;
    }
}
