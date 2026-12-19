package com.stzbmumu.helper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.DocumentsContract;
import android.provider.Settings;
import java.io.File;
import java.io.FileOutputStream;

/* loaded from: classes.dex */
public class AppInit {
    public static final String K_DIR = "dataDir";
    public static final String K_DIR_URI = "dataDirUri";
    public static final String K_READY = "ready";
    public static final String PREF = "stzb_setup";
    private static boolean inited;

    public static synchronized void init(Context context) {
        synchronized (AppInit.class) {
            if (context == null) {
                return;
            }
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            String str = null;
            try {
                str = context.getSharedPreferences(PREF, 0).getString(K_DIR, null);
            } catch (Throwable unused) {
            }
            if (str == null || str.length() == 0) {
                str = defaultDir(context);
                try {
                    new File(str).mkdirs();
                } catch (Throwable unused2) {
                }
            }
            try {
                if (!Zone.ready()) {
                    Store.DIR = str;
                }
            } catch (Throwable unused3) {
            }
            inited = true;
        }
    }

    public static String defaultDir(Context context) {
        String str = null;
        try {
            File externalStorageDirectory = Environment.getExternalStorageDirectory();
            if (externalStorageDirectory != null) {
                str = externalStorageDirectory.getAbsolutePath();
            }
        } catch (Throwable unused) {
        }
        if (str == null || str.length() == 0) {
            try {
                str = context.getFilesDir().getAbsolutePath();
            } catch (Throwable unused2) {
                str = "/sdcard";
            }
        }
        return str + "/STZB_helper";
    }

    public static String getDir(Context context) {
        if (!inited) {
            init(context);
        }
        try {
            if (Store.DIR != null && Store.DIR.length() > 0) {
                return Store.DIR;
            }
        } catch (Throwable unused) {
        }
        return defaultDir(context);
    }

    public static void saveDir(Context context, String str, String str2) {
        try {
            SharedPreferences.Editor edit = context.getSharedPreferences(PREF, 0).edit();
            edit.putString(K_DIR, str);
            if (str2 != null) {
                edit.putString(K_DIR_URI, str2);
            }
            edit.putBoolean(K_READY, true);
            edit.apply();
        } catch (Throwable unused) {
        }
        try {
            Store.DIR = str;
        } catch (Throwable unused2) {
        }
    }

    public static boolean ready(Context context) {
        try {
            String string = context.getSharedPreferences(PREF, 0).getString(K_DIR, null);
            if (string != null) {
                return string.length() > 0;
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean hasOverlay(Context context) {
        try {
            return Settings.canDrawOverlays(context);
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean hasAllFiles(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 30) {
                return Environment.isExternalStorageManager();
            }
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean hasNotify(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= 33) {
                return context.checkSelfPermission("android.permission.POST_NOTIFICATIONS") == 0;
            }
            return true;
        } catch (Throwable unused) {
            return true;
        }
    }

    public static boolean canWriteDir(Context context) {
        try {
            File file = new File(getDir(context));
            if (!file.exists()) {
                file.mkdirs();
            }
            File file2 = new File(file, ".probe");
            FileOutputStream fileOutputStream = new FileOutputStream(file2);
            fileOutputStream.write(1);
            fileOutputStream.close();
            file2.delete();
            return true;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static void gotoOverlay(Activity activity) {
        try {
            activity.startActivity(new Intent("android.settings.action.MANAGE_OVERLAY_PERMISSION", Uri.parse("package:" + activity.getPackageName())));
        } catch (Throwable unused) {
        }
    }

    public static void gotoAllFiles(Activity activity) {
        try {
            try {
                if (Build.VERSION.SDK_INT >= 30) {
                    activity.startActivity(new Intent("android.settings.MANAGE_APP_ALL_FILES_ACCESS_PERMISSION", Uri.parse("package:" + activity.getPackageName())));
                }
            } catch (Throwable unused) {
            }
        } catch (Throwable unused2) {
            activity.startActivity(new Intent("android.settings.MANAGE_ALL_FILES_ACCESS_PERMISSION"));
        }
    }

    public static void gotoAppDetail(Activity activity) {
        try {
            activity.startActivity(new Intent("android.settings.APPLICATION_DETAILS_SETTINGS", Uri.parse("package:" + activity.getPackageName())));
        } catch (Throwable unused) {
        }
    }

    public static String treeToPath(Context context, Uri uri) {
        int i;
        if (uri == null) {
            return null;
        }
        try {
            String treeDocumentId = DocumentsContract.getTreeDocumentId(uri);
            if (treeDocumentId == null) {
                return null;
            }
            if (treeDocumentId.startsWith("primary:")) {
                return "/storage/emulated/0/" + treeDocumentId.substring(8);
            }
            if (treeDocumentId.matches("^[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}:.*")) {
                int indexOf = treeDocumentId.indexOf(58);
                return "/storage/" + treeDocumentId.substring(0, indexOf) + "/" + treeDocumentId.substring(indexOf + 1);
            }
            int indexOf2 = treeDocumentId.indexOf(58);
            if (indexOf2 < 0 || (i = indexOf2 + 1) >= treeDocumentId.length()) {
                return treeDocumentId;
            }
            return "/storage/emulated/0/" + treeDocumentId.substring(i);
        } catch (Throwable unused) {
            return null;
        }
    }
}
