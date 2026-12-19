package com.stzbmumu.helper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.io.File;

/* loaded from: classes.dex */
public final class ReportDb {
    private static final int DB_VER = 4;
    private static SQLiteDatabase db;
    private static String dbPath;

    private ReportDb() {
    }

    public static synchronized SQLiteDatabase get() {
        synchronized (ReportDb.class) {
            String str = Store.DIR;
            if (str != null && str.length() != 0) {
                if (!Zone.ready() && !new File(str, "report_raw.jsonl").isFile()) {
                    return null;
                }
                String str2 = str + "/reports.db";
                SQLiteDatabase sQLiteDatabase = db;
                if (sQLiteDatabase != null && sQLiteDatabase.isOpen() && str2.equals(dbPath)) {
                    return db;
                }
                SQLiteDatabase sQLiteDatabase2 = db;
                if (sQLiteDatabase2 != null) {
                    try {
                        sQLiteDatabase2.close();
                    } catch (Throwable unused) {
                    }
                    db = null;
                }
                try {
                    File file = new File(str2);
                    File parentFile = file.getParentFile();
                    if (parentFile != null && !parentFile.exists()) {
                        parentFile.mkdirs();
                    }
                    SQLiteDatabase openOrCreateDatabase = SQLiteDatabase.openOrCreateDatabase(file, (SQLiteDatabase.CursorFactory) null);
                    db = openOrCreateDatabase;
                    openOrCreateDatabase.execSQL("CREATE TABLE IF NOT EXISTS r(_id INTEGER PRIMARY KEY AUTOINCREMENT, bid TEXT, sig TEXT UNIQUE, t INTEGER, j TEXT)");
                    db.execSQL("CREATE INDEX IF NOT EXISTS i_bid ON r(bid)");
                    db.execSQL("CREATE INDEX IF NOT EXISTS i_t ON r(t)");
                    db.execSQL("CREATE TABLE IF NOT EXISTS meta(k TEXT PRIMARY KEY, v TEXT)");
                    db.execSQL("CREATE TABLE IF NOT EXISTS img(k TEXT PRIMARY KEY, v TEXT)");
                    dbPath = str2;
                    return db;
                } catch (Throwable unused2) {
                    db = null;
                    dbPath = null;
                    return null;
                }
            }
            return null;
        }
    }

    public static synchronized void close() {
        synchronized (ReportDb.class) {
            try {
                SQLiteDatabase sQLiteDatabase = db;
                if (sQLiteDatabase != null) {
                    sQLiteDatabase.close();
                }
            } catch (Throwable unused) {
            }
            db = null;
            dbPath = null;
        }
    }

    public static boolean ensureVersion() {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return false;
            }
            String str = null;
            Cursor rawQuery = sQLiteDatabase.rawQuery("SELECT v FROM meta WHERE k='ver'", null);
            if (rawQuery != null && rawQuery.moveToFirst()) {
                str = rawQuery.getString(0);
            }
            if (rawQuery != null) {
                try {
                    rawQuery.close();
                } catch (Throwable unused) {
                }
            }
            if (str != null && String.valueOf(DB_VER).equals(str)) {
                return false;
            }
            sQLiteDatabase.execSQL("DELETE FROM r");
            sQLiteDatabase.execSQL("DELETE FROM img");
            sQLiteDatabase.execSQL("DELETE FROM meta");
            sQLiteDatabase.execSQL("INSERT OR REPLACE INTO meta(k,v) VALUES('ver',?)", new Object[]{String.valueOf(DB_VER)});
            return true;
        } catch (Throwable unused2) {
            return false;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:28:0x002d, code lost:
    
        if (r2 != null) goto L29;
     */
    /* JADX WARN: Code restructure failed: missing block: B:31:0x002f, code lost:
    
        r2.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:34:0x0033, code lost:
    
        if (r2 != null) goto L29;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static long getPos() {
        /*
            r0 = -1
            r2 = 0
            android.database.sqlite.SQLiteDatabase r3 = get()     // Catch: java.lang.Throwable -> L33
            if (r3 != 0) goto La
            return r0
        La:
            java.lang.String r4 = "SELECT v FROM meta WHERE k='pos'"
            android.database.Cursor r2 = r3.rawQuery(r4, r2)     // Catch: java.lang.Throwable -> L33
            if (r2 == 0) goto L2d
            boolean r3 = r2.moveToFirst()     // Catch: java.lang.Throwable -> L33
            if (r3 == 0) goto L2d
            r3 = 0
            java.lang.String r3 = r2.getString(r3)     // Catch: java.lang.Throwable -> L27
            long r0 = java.lang.Long.parseLong(r3)     // Catch: java.lang.Throwable -> L27
            if (r2 == 0) goto L26
            r2.close()     // Catch: java.lang.Throwable -> L26
        L26:
            return r0
        L27:
            if (r2 == 0) goto L2c
            r2.close()     // Catch: java.lang.Throwable -> L2c
        L2c:
            return r0
        L2d:
            if (r2 == 0) goto L36
        L2f:
            r2.close()     // Catch: java.lang.Throwable -> L36
            goto L36
        L33:
            if (r2 == 0) goto L36
            goto L2f
        L36:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportDb.getPos():long");
    }

    public static void setPos(long j) {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return;
            }
            sQLiteDatabase.execSQL("INSERT OR REPLACE INTO meta(k,v) VALUES('pos',?)", new Object[]{String.valueOf(j)});
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:19:0x0021, code lost:
    
        if (r1 != null) goto L26;
     */
    /* JADX WARN: Code restructure failed: missing block: B:22:0x0023, code lost:
    
        r1.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:25:0x0027, code lost:
    
        if (r1 != null) goto L26;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static int count() {
        /*
            r0 = 0
            r1 = 0
            android.database.sqlite.SQLiteDatabase r2 = get()     // Catch: java.lang.Throwable -> L27
            if (r2 != 0) goto L9
            return r0
        L9:
            java.lang.String r3 = "SELECT COUNT(*) FROM r"
            android.database.Cursor r1 = r2.rawQuery(r3, r1)     // Catch: java.lang.Throwable -> L27
            if (r1 == 0) goto L21
            boolean r2 = r1.moveToFirst()     // Catch: java.lang.Throwable -> L27
            if (r2 == 0) goto L21
            int r0 = r1.getInt(r0)     // Catch: java.lang.Throwable -> L27
            if (r1 == 0) goto L20
            r1.close()     // Catch: java.lang.Throwable -> L20
        L20:
            return r0
        L21:
            if (r1 == 0) goto L2a
        L23:
            r1.close()     // Catch: java.lang.Throwable -> L2a
            goto L2a
        L27:
            if (r1 == 0) goto L2a
            goto L23
        L2a:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportDb.count():int");
    }

    public static Cursor rowsDesc() {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return null;
            }
            return sQLiteDatabase.rawQuery("SELECT j FROM r ORDER BY t DESC", null);
        } catch (Throwable unused) {
            return null;
        }
    }

    public static void put(String str, String str2, long j, String str3) {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return;
            }
            sQLiteDatabase.execSQL("INSERT OR IGNORE INTO r(bid,sig,t,j) VALUES(?,?,?,?)", new Object[]{str, str2, Long.valueOf(j), str3});
        } catch (Throwable unused) {
        }
    }

    public static void putImg(String str, String str2) {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return;
            }
            sQLiteDatabase.execSQL("INSERT OR REPLACE INTO img(k,v) VALUES(?,?)", new Object[]{str, str2});
        } catch (Throwable unused) {
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:13:0x0029, code lost:
    
        if (r1 != null) goto L19;
     */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x002b, code lost:
    
        r1.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x002f, code lost:
    
        if (r1 != null) goto L19;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.util.Map<java.lang.String, java.lang.String> allImg() {
        /*
            java.util.LinkedHashMap r0 = new java.util.LinkedHashMap
            r0.<init>()
            r1 = 0
            android.database.sqlite.SQLiteDatabase r2 = get()     // Catch: java.lang.Throwable -> L2f
            if (r2 != 0) goto Ld
            return r0
        Ld:
            java.lang.String r3 = "SELECT k,v FROM img"
            android.database.Cursor r1 = r2.rawQuery(r3, r1)     // Catch: java.lang.Throwable -> L2f
        L13:
            if (r1 == 0) goto L29
            boolean r2 = r1.moveToNext()     // Catch: java.lang.Throwable -> L2f
            if (r2 == 0) goto L29
            r2 = 0
            java.lang.String r2 = r1.getString(r2)     // Catch: java.lang.Throwable -> L2f
            r3 = 1
            java.lang.String r3 = r1.getString(r3)     // Catch: java.lang.Throwable -> L2f
            r0.put(r2, r3)     // Catch: java.lang.Throwable -> L2f
            goto L13
        L29:
            if (r1 == 0) goto L32
        L2b:
            r1.close()     // Catch: java.lang.Throwable -> L32
            goto L32
        L2f:
            if (r1 == 0) goto L32
            goto L2b
        L32:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportDb.allImg():java.util.Map");
    }

    /* JADX WARN: Code restructure failed: missing block: B:13:0x002d, code lost:
    
        if (r1 != null) goto L21;
     */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x002f, code lost:
    
        r1.close();
     */
    /* JADX WARN: Code restructure failed: missing block: B:21:0x0033, code lost:
    
        if (r1 != null) goto L21;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static java.util.Map<java.lang.String, java.lang.Integer> dupCounts() {
        /*
            java.util.HashMap r0 = new java.util.HashMap
            r0.<init>()
            r1 = 0
            android.database.sqlite.SQLiteDatabase r2 = get()     // Catch: java.lang.Throwable -> L33
            if (r2 != 0) goto Ld
            return r0
        Ld:
            java.lang.String r3 = "SELECT sig, COUNT(*) FROM r GROUP BY sig HAVING COUNT(*) > 1"
            android.database.Cursor r1 = r2.rawQuery(r3, r1)     // Catch: java.lang.Throwable -> L33
        L13:
            if (r1 == 0) goto L2d
            boolean r2 = r1.moveToNext()     // Catch: java.lang.Throwable -> L33
            if (r2 == 0) goto L2d
            r2 = 0
            java.lang.String r2 = r1.getString(r2)     // Catch: java.lang.Throwable -> L33
            r3 = 1
            int r3 = r1.getInt(r3)     // Catch: java.lang.Throwable -> L33
            java.lang.Integer r3 = java.lang.Integer.valueOf(r3)     // Catch: java.lang.Throwable -> L33
            r0.put(r2, r3)     // Catch: java.lang.Throwable -> L33
            goto L13
        L2d:
            if (r1 == 0) goto L36
        L2f:
            r1.close()     // Catch: java.lang.Throwable -> L36
            goto L36
        L33:
            if (r1 == 0) goto L36
            goto L2f
        L36:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ReportDb.dupCounts():java.util.Map");
    }

    public static void clearAll() {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase == null) {
                return;
            }
            sQLiteDatabase.execSQL("DELETE FROM r");
            sQLiteDatabase.execSQL("DELETE FROM img");
            sQLiteDatabase.execSQL("DELETE FROM meta");
        } catch (Throwable unused) {
        }
    }

    public static void begin() {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase != null) {
                sQLiteDatabase.beginTransaction();
            }
        } catch (Throwable unused) {
        }
    }

    public static void commit() {
        try {
            SQLiteDatabase sQLiteDatabase = get();
            if (sQLiteDatabase != null) {
                sQLiteDatabase.setTransactionSuccessful();
            }
        } catch (Throwable unused) {
        }
        try {
            SQLiteDatabase sQLiteDatabase2 = get();
            if (sQLiteDatabase2 != null) {
                sQLiteDatabase2.endTransaction();
            }
        } catch (Throwable unused2) {
        }
    }
}
