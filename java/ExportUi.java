package com.stzbmumu.helper;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import com.stzbmumu.helper.Md3Dialog;
import java.io.File;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;

/* loaded from: classes.dex */
public class ExportUi {
    private static final String[] DATA_MARKERS = {"report_raw.jsonl", "scene5026.jsonl", "scene5028.jsonl", "cmd_log.txt", "role_info.jsonl", "role_union.jsonl"};
    private static final String HTML_NAME = "战报可视化.html";
    private static final String PREF = "stzb_export";
    private static final int REQ_CREATE = 23063;
    private static Activity act = null;
    private static Button exportBtn = null;
    private static File lastExportFile = null;
    private static String lastExportPath = "";
    private static Uri lastExportUri;
    private static Button openBtn;
    private static String pendingHtml;

    public static void install(final Activity activity) {
        String str;
        act = activity;
        loadExportUri(activity);
        try {
            String emulatorName = EnvDetect.emulatorName();
            if (emulatorName.length() > 0) {
                String sharedDir = EnvDetect.sharedDir();
                if (sharedDir != null) {
                    str = "，共享目录 " + sharedDir;
                } else {
                    str = "，未找到共享目录";
                }
                log(activity, "运行环境：模拟器（" + emulatorName + "）" + str);
            } else {
                log(activity, "运行环境：手机");
            }
            log(activity, "设备信息：" + EnvDetect.describe());
        } catch (Throwable unused) {
        }
        Button button = exportBtn;
        if (button != null) {
            try {
                if (button.getContext() == activity) {
                    if (exportBtn.getParent() != null) {
                        return;
                    }
                }
            } catch (Throwable unused2) {
            }
            exportBtn = null;
            openBtn = null;
        }
        try {
            Field declaredField = activity.getClass().getDeclaredField("btnStop");
            declaredField.setAccessible(true);
            View view = (View) declaredField.get(activity);
            if (view == null) {
                return;
            }
            ViewGroup viewGroup = (ViewGroup) view.getParent();
            ViewGroup viewGroup2 = (ViewGroup) viewGroup.getParent();
            if (viewGroup2 == null) {
                return;
            }
            Button button2 = new Button(activity);
            button2.setText("导出可视化战报 HTML");
            button2.setTextSize(13.5f);
            button2.setTextColor(-1);
            button2.setAllCaps(false);
            button2.setGravity(17);
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(-14326872);
            gradientDrawable.setCornerRadius(dp(activity, 11));
            button2.setBackground(gradientDrawable);
            button2.setPadding(0, dp(activity, 11), 0, dp(activity, 11));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(activity, 12);
            layoutParams.bottomMargin = dp(activity, 14);
            button2.setLayoutParams(layoutParams);
            button2.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.ExportUi.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ExportUi.pickZone(activity, false);
                }
            });
            int indexOfChild = viewGroup2.indexOfChild(viewGroup);
            viewGroup2.addView(button2, indexOfChild + 1);
            exportBtn = button2;
            Button button3 = new Button(activity);
            button3.setText("用浏览器打开战报");
            button3.setTextSize(13.5f);
            button3.setTextColor(-14326872);
            button3.setAllCaps(false);
            button3.setGravity(17);
            GradientDrawable gradientDrawable2 = new GradientDrawable();
            gradientDrawable2.setColor(-1511174);
            gradientDrawable2.setCornerRadius(dp(activity, 11));
            button3.setStateListAnimator(null);
            button3.setBackground(gradientDrawable2);
            button3.setPadding(0, dp(activity, 11), 0, dp(activity, 11));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams2.topMargin = dp(activity, 8);
            layoutParams2.bottomMargin = dp(activity, 14);
            button3.setLayoutParams(layoutParams2);
            button3.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.ExportUi.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view2) {
                    ExportUi.pickZone(activity, true);
                }
            });
            viewGroup2.addView(button3, indexOfChild + 2);
            openBtn = button3;
        } catch (Throwable unused3) {
        }
    }

    private static int dp(Activity activity, int i) {
        return (int) ((i * activity.getResources().getDisplayMetrics().density) + 0.5f);
    }

    private static void exportToDataDir(Activity activity, String str) {
        try {
            String dir = AppInit.getDir(activity);
            if (dir != null && dir.length() != 0) {
                File file = new File(dir);
                if (!file.exists()) {
                    file.mkdirs();
                }
                File file2 = new File(file, HTML_NAME);
                boolean exists = file2.exists();
                FileOutputStream fileOutputStream = null;
                try {
                    FileOutputStream fileOutputStream2 = new FileOutputStream(file2, false);
                    try {
                        fileOutputStream2.write(str.getBytes("UTF-8"));
                        fileOutputStream2.flush();
                        try {
                            fileOutputStream2.close();
                        } catch (Throwable unused) {
                        }
                        String absolutePath = file2.getAbsolutePath();
                        lastExportPath = absolutePath;
                        lastExportFile = file2;
                        lastExportUri = null;
                        String str2 = (exists ? "已覆盖导出：" : "已导出：") + absolutePath;
                        log(activity, str2);
                        String emulatorName = EnvDetect.emulatorName();
                        if (emulatorName.length() > 0) {
                            List<String> allSharedDirs = EnvDetect.allSharedDirs();
                            ArrayList<String> arrayList = new ArrayList();
                            if (allSharedDirs != null) {
                                Iterator<String> it = allSharedDirs.iterator();
                                while (it.hasNext()) {
                                    try {
                                        File file3 = new File(new File(it.next()), HTML_NAME);
                                        FileOutputStream fileOutputStream3 = new FileOutputStream(file3, false);
                                        try {
                                            fileOutputStream3.write(str.getBytes("UTF-8"));
                                            fileOutputStream3.flush();
                                            try {
                                                fileOutputStream3.close();
                                            } catch (Throwable unused2) {
                                            }
                                            arrayList.add(file3.getAbsolutePath());
                                        } catch (Throwable th) {
                                            try {
                                                fileOutputStream3.close();
                                            } catch (Throwable unused3) {
                                            }
                                            throw th;
                                        }
                                    } catch (Throwable unused4) {
                                        continue;
                                    }
                                }
                            }
                            if (!arrayList.isEmpty()) {
                                Iterator it2 = arrayList.iterator();
                                while (it2.hasNext()) {
                                    log(activity, "[" + emulatorName + "] 已同步到：" + ((String) it2.next()));
                                }
                                log(activity, EnvDetect.windowsHint(emulatorName, (String) arrayList.get(0)));
                                StringBuilder sb = new StringBuilder("已导出到 " + arrayList.size() + " 个位置：");
                                for (String str3 : arrayList) {
                                    sb.append("\n");
                                    sb.append(str3);
                                }
                                toast(activity, sb.toString());
                                return;
                            }
                            log(activity, "[" + emulatorName + "] 未找到可写的共享目录，文件仅存在数据目录");
                            log(activity, EnvDetect.enableHint(emulatorName));
                            toast(activity, "已导出：" + lastExportPath + "\n" + EnvDetect.enableHint(emulatorName));
                            return;
                        }
                        toast(activity, str2);
                        return;
                    } catch (Throwable th2) {
                        th = th2;
                        fileOutputStream = fileOutputStream2;
                        if (fileOutputStream != null) {
                            try {
                                fileOutputStream.close();
                            } catch (Throwable unused5) {
                            }
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    th = th3;
                }
            }
            toast(activity, "还没设置数据目录，请先到设置里选择");
            log(activity, "导出失败：数据目录未配置");
        } catch (Throwable th4) {
            log(activity, "导出失败：" + String.valueOf(th4));
            toast(activity, "导出失败：" + String.valueOf(th4));
        }
    }

    /* JADX WARN: Can't wrap try/catch for region: R(5:(2:21|19)|15|16|18|19) */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static boolean writeTo(android.app.Activity r7, android.net.Uri r8, java.lang.String r9) {
        /*
            r0 = 0
            if (r8 != 0) goto L4
            return r0
        L4:
            java.lang.String r1 = "UTF-8"
            byte[] r9 = r9.getBytes(r1)     // Catch: java.lang.Throwable -> L80
            java.lang.String r1 = "rwt"
            java.lang.String r2 = "w"
            java.lang.String r3 = "wt"
            java.lang.String[] r1 = new java.lang.String[]{r3, r1, r2}
            r2 = r0
        L15:
            r3 = 0
            r4 = 1
            r5 = 3
            if (r2 >= r5) goto L3e
            r5 = r1[r2]
            android.content.ContentResolver r6 = r7.getContentResolver()     // Catch: java.lang.Throwable -> L38
            java.io.OutputStream r3 = r6.openOutputStream(r8, r5)     // Catch: java.lang.Throwable -> L38
            if (r3 != 0) goto L2c
            if (r3 == 0) goto L3b
        L28:
            r3.close()     // Catch: java.lang.Throwable -> L3b
            goto L3b
        L2c:
            r3.write(r9)     // Catch: java.lang.Throwable -> L38
            r3.flush()     // Catch: java.lang.Throwable -> L38
            if (r3 == 0) goto L37
            r3.close()     // Catch: java.lang.Throwable -> L37
        L37:
            return r4
        L38:
            if (r3 == 0) goto L3b
            goto L28
        L3b:
            int r2 = r2 + 1
            goto L15
        L3e:
            android.content.ContentResolver r1 = r7.getContentResolver()     // Catch: java.lang.Throwable -> L5a
            java.io.OutputStream r3 = r1.openOutputStream(r8)     // Catch: java.lang.Throwable -> L5a
            if (r3 != 0) goto L4e
            if (r3 == 0) goto L4d
            r3.close()     // Catch: java.lang.Throwable -> L4d
        L4d:
            return r0
        L4e:
            r3.write(r9)     // Catch: java.lang.Throwable -> L5a
            r3.flush()     // Catch: java.lang.Throwable -> L5a
            if (r3 == 0) goto L59
            r3.close()     // Catch: java.lang.Throwable -> L59
        L59:
            return r4
        L5a:
            r8 = move-exception
            java.lang.String r8 = java.lang.String.valueOf(r8)     // Catch: java.lang.Throwable -> L79
            java.lang.StringBuilder r9 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L79
            r9.<init>()     // Catch: java.lang.Throwable -> L79
            java.lang.String r1 = "覆盖写入失败："
            r9.append(r1)     // Catch: java.lang.Throwable -> L79
            r9.append(r8)     // Catch: java.lang.Throwable -> L79
            java.lang.String r8 = r9.toString()     // Catch: java.lang.Throwable -> L79
            log(r7, r8)     // Catch: java.lang.Throwable -> L79
            if (r3 == 0) goto L78
            r3.close()     // Catch: java.lang.Throwable -> L78
        L78:
            return r0
        L79:
            r7 = move-exception
            if (r3 == 0) goto L7f
            r3.close()     // Catch: java.lang.Throwable -> L7f
        L7f:
            throw r7
        L80:
            return r0
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ExportUi.writeTo(android.app.Activity, android.net.Uri, java.lang.String):boolean");
    }

    private static void saveExportUri(Activity activity, Uri uri, String str) {
        try {
            SharedPreferences.Editor edit = activity.getSharedPreferences(PREF, 0).edit();
            edit.putString("uri", uri.toString());
            edit.putString("path", str);
            edit.apply();
        } catch (Throwable unused) {
        }
    }

    private static void loadExportUri(Activity activity) {
        try {
            SharedPreferences sharedPreferences = activity.getSharedPreferences(PREF, 0);
            String string = sharedPreferences.getString("uri", "");
            String string2 = sharedPreferences.getString("path", "");
            if (string != null && string.length() != 0) {
                Uri parse = Uri.parse(string);
                try {
                    try {
                        activity.getContentResolver().takePersistableUriPermission(parse, 3);
                    } catch (Throwable unused) {
                    }
                } catch (Throwable unused2) {
                    activity.getContentResolver().takePersistableUriPermission(parse, 1);
                }
                lastExportUri = parse;
                lastExportPath = string2 != null ? string2 : "";
            }
        } catch (Throwable unused3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showLogDialog(final Activity activity, final String str) {
        if (str == null) {
            str = "";
        }
        try {
            ScrollView scrollView = new ScrollView(activity);
            TextView textView = new TextView(activity);
            textView.setText(str);
            textView.setTextSize(11.0f);
            textView.setTypeface(Typeface.MONOSPACE);
            textView.setTextColor(-15066598);
            textView.setTextIsSelectable(true);
            int i = (int) (activity.getResources().getDisplayMetrics().density * 12.0f);
            textView.setPadding(i, i, i, i);
            scrollView.addView(textView);
            Md3Dialog.scroll(activity, "运行日志", scrollView, "关闭", null, "复制全部", new Runnable() { // from class: com.stzbmumu.helper.ExportUi.3
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        ((ClipboardManager) activity.getSystemService("clipboard")).setPrimaryClip(ClipData.newPlainText("日志", str));
                        ExportUi.toast(activity, "已复制 " + str.length() + " 字");
                    } catch (Throwable th) {
                        ExportUi.toast(activity, "复制失败：" + String.valueOf(th));
                    }
                }
            });
        } catch (Throwable th) {
            toast(activity, "打开日志失败：" + String.valueOf(th));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void log(final Activity activity, String str) {
        try {
            Method declaredMethod = activity.getClass().getDeclaredMethod("logLine", String.class);
            declaredMethod.setAccessible(true);
            declaredMethod.invoke(activity, str);
        } catch (Throwable unused) {
        }
        try {
            Field declaredField = activity.getClass().getDeclaredField("tvLog");
            declaredField.setAccessible(true);
            View view = (View) declaredField.get(activity);
            if (view instanceof TextView) {
                final TextView textView = (TextView) view;
                textView.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.stzbmumu.helper.ExportUi.4
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View view2) {
                        ExportUi.showLogDialog(activity, textView.getText().toString());
                        return true;
                    }
                });
            }
            if (view != null) {
                ViewParent parent = view.getParent();
                if (parent instanceof ScrollView) {
                    ((ScrollView) parent).fullScroll(130);
                }
            }
        } catch (Throwable unused2) {
        }
    }

    private static String prettyPath(Activity activity, Uri uri) {
        String str;
        int i;
        if (uri == null) {
            return "";
        }
        String str2 = null;
        try {
            str = DocumentsContract.getDocumentId(uri);
        } catch (Throwable unused) {
            str = null;
        }
        if (str != null) {
            if (str.startsWith("primary:")) {
                return "/storage/emulated/0/" + str.substring(8);
            }
            if (str.matches("^[0-9A-Fa-f]{4}-[0-9A-Fa-f]{4}:.*")) {
                int indexOf = str.indexOf(58);
                return "/storage/" + str.substring(0, indexOf) + "/" + str.substring(indexOf + 1);
            }
            if (str.startsWith("msf:")) {
                try {
                    Cursor query = activity.getContentResolver().query(Uri.parse("content://media/external/file"), new String[]{"_data"}, "_id=?", new String[]{String.valueOf(Long.parseLong(str.substring(4)))}, null);
                    if (query != null) {
                        if (query.moveToFirst()) {
                            String string = query.getString(0);
                            query.close();
                            if (string != null && string.length() > 0) {
                                return string;
                            }
                        }
                        query.close();
                    }
                } catch (Throwable unused2) {
                }
            }
            int indexOf2 = str.indexOf(58);
            if (indexOf2 >= 0 && (i = indexOf2 + 1) < str.length()) {
                String substring = str.substring(i);
                if (substring.indexOf(47) >= 0) {
                    return "/storage/emulated/0/" + substring;
                }
            }
        }
        try {
            Cursor query2 = activity.getContentResolver().query(uri, null, null, null, null);
            if (query2 != null) {
                int columnIndex = query2.getColumnIndex("_display_name");
                if (query2.moveToFirst() && columnIndex >= 0) {
                    str2 = query2.getString(columnIndex);
                }
                query2.close();
            }
        } catch (Throwable unused3) {
        }
        if (str2 != null && str2.length() > 0) {
            String str3 = "/storage/emulated/0/Download/" + str2;
            return new File(str3).exists() ? str3 : str2;
        }
        return uri.toString();
    }

    private static void startExport(final Activity activity) {
        Button button = exportBtn;
        if (button != null) {
            button.setEnabled(false);
            exportBtn.setText("正在解析战报…");
        }
        log(activity, "开始解析战报数据…");
        new Thread(new Runnable() { // from class: com.stzbmumu.helper.ExportUi.5
            /* JADX WARN: Multi-variable type inference failed */
            /* JADX WARN: Type inference failed for: r3v10, types: [java.io.File] */
            /* JADX WARN: Type inference failed for: r3v7 */
            /* JADX WARN: Type inference failed for: r3v8 */
            /* JADX WARN: Type inference failed for: r9v0 */
            /* JADX WARN: Type inference failed for: r9v1, types: [java.io.File] */
            /* JADX WARN: Type inference failed for: r9v2 */
            @Override // java.lang.Runnable
            public void run() {
                final ?? r9;
                final long j;
                final String str;
                String dir;
                ?? r3;
                String str2 = null;
                long j2 = 0;
                try {
                    dir = AppInit.getDir(activity);
                } catch (Throwable th) {
                    th = th;
                }
                if (dir != null && dir.length() != 0) {
                    File file = new File(dir);
                    if (!file.exists()) {
                        file.mkdirs();
                    }
                    r3 = new File(file, ExportUi.HTML_NAME);
                    try {
                        if (!ReportExport.buildHtmlTo(activity, r3)) {
                            str2 = "没有可导出的战报数据";
                            if (r3.exists()) {
                                r3.delete();
                            }
                        } else {
                            j2 = r3.length() / 1024;
                        }
                        str = str2;
                        j = j2;
                        r9 = r3;
                    } catch (Throwable th2) {
                        th = th2;
                        str2 = r3;
                        r9 = str2;
                        j = j2;
                        str = "解析失败：" + String.valueOf(th);
                        new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.stzbmumu.helper.ExportUi.5.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (ExportUi.exportBtn != null) {
                                    ExportUi.exportBtn.setEnabled(true);
                                    ExportUi.exportBtn.setText("导出可视化战报 HTML");
                                }
                                if (str != null) {
                                    ExportUi.log(activity, "导出失败：" + str);
                                    ExportUi.toast(activity, str);
                                    return;
                                }
                                String str3 = ReportExport.lastStats;
                                ExportUi.log(activity, "解析完成，HTML " + j + " KB（" + str3 + "）");
                                ExportUi.lastExportPath = r9.getAbsolutePath();
                                ExportUi.lastExportFile = r9;
                                ExportUi.lastExportUri = null;
                                String str4 = (ReportExport.lastOverwrote ? "已覆盖导出：" : "已导出：") + ExportUi.lastExportPath;
                                ExportUi.log(activity, str4);
                                ExportUi.toast(activity, str4);
                            }
                        });
                    }
                    new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.stzbmumu.helper.ExportUi.5.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (ExportUi.exportBtn != null) {
                                ExportUi.exportBtn.setEnabled(true);
                                ExportUi.exportBtn.setText("导出可视化战报 HTML");
                            }
                            if (str != null) {
                                ExportUi.log(activity, "导出失败：" + str);
                                ExportUi.toast(activity, str);
                                return;
                            }
                            String str3 = ReportExport.lastStats;
                            ExportUi.log(activity, "解析完成，HTML " + j + " KB（" + str3 + "）");
                            ExportUi.lastExportPath = r9.getAbsolutePath();
                            ExportUi.lastExportFile = r9;
                            ExportUi.lastExportUri = null;
                            String str4 = (ReportExport.lastOverwrote ? "已覆盖导出：" : "已导出：") + ExportUi.lastExportPath;
                            ExportUi.log(activity, str4);
                            ExportUi.toast(activity, str4);
                        }
                    });
                }
                r3 = 0;
                str2 = "还没设置数据目录，请先到设置里选择";
                str = str2;
                j = j2;
                r9 = r3;
                new Handler(Looper.getMainLooper()).post(new Runnable() { // from class: com.stzbmumu.helper.ExportUi.5.1
                    @Override // java.lang.Runnable
                    public void run() {
                        if (ExportUi.exportBtn != null) {
                            ExportUi.exportBtn.setEnabled(true);
                            ExportUi.exportBtn.setText("导出可视化战报 HTML");
                        }
                        if (str != null) {
                            ExportUi.log(activity, "导出失败：" + str);
                            ExportUi.toast(activity, str);
                            return;
                        }
                        String str3 = ReportExport.lastStats;
                        ExportUi.log(activity, "解析完成，HTML " + j + " KB（" + str3 + "）");
                        ExportUi.lastExportPath = r9.getAbsolutePath();
                        ExportUi.lastExportFile = r9;
                        ExportUi.lastExportUri = null;
                        String str4 = (ReportExport.lastOverwrote ? "已覆盖导出：" : "已导出：") + ExportUi.lastExportPath;
                        ExportUi.log(activity, str4);
                        ExportUi.toast(activity, str4);
                    }
                });
            }
        }, "report-export").start();
    }

    public static boolean onActivityResult(Activity activity, int i, int i2, Intent intent) {
        if (i != REQ_CREATE) {
            return false;
        }
        if (i2 != -1 || intent == null || intent.getData() == null) {
            log(activity, "已取消导出");
            return true;
        }
        Uri data = intent.getData();
        try {
        } finally {
            try {
                return true;
            } finally {
            }
        }
        if (!writeTo(activity, data, pendingHtml)) {
            toast(activity, "无法写入目标文件");
            return true;
        }
        try {
            try {
                activity.getContentResolver().takePersistableUriPermission(data, 3);
            } catch (Throwable unused) {
                activity.getContentResolver().takePersistableUriPermission(data, 1);
            }
        } catch (Throwable unused2) {
        }
        String prettyPath = prettyPath(activity, data);
        lastExportUri = data;
        lastExportPath = prettyPath;
        saveExportUri(activity, data, prettyPath);
        log(activity, "已导出：" + prettyPath);
        toast(activity, "已导出：" + prettyPath + "\n下次导出会直接覆盖这个文件");
        return true;
    }

    private static void openLastHtml(Activity activity) {
        File file = lastExportFile;
        if (file == null || !file.exists()) {
            try {
                String dir = AppInit.getDir(activity);
                if (dir != null && dir.length() > 0) {
                    File file2 = new File(dir, HTML_NAME);
                    if (file2.exists()) {
                        file = file2;
                    }
                }
            } catch (Throwable unused) {
            }
        }
        if (file != null && file.exists() && openFile(activity, file)) {
            return;
        }
        if (lastExportUri == null) {
            toast(activity, "还没有导出过，请先点上面的「导出可视化战报 HTML」");
            return;
        }
        try {
            try {
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setDataAndType(lastExportUri, "text/html");
                intent.addFlags(1);
                intent.addFlags(268435456);
                activity.startActivity(intent);
                log(activity, "已用浏览器打开：" + lastExportPath);
            } catch (Throwable th) {
                toast(activity, "没有找到可打开 HTML 的应用");
                log(activity, "打开失败：" + String.valueOf(th));
            }
        } catch (Throwable unused2) {
            Intent intent2 = new Intent("android.intent.action.VIEW");
            intent2.setDataAndType(lastExportUri, "*/*");
            intent2.addFlags(1);
            intent2.addFlags(268435456);
            activity.startActivity(intent2);
            log(activity, "已打开：" + lastExportPath);
        }
    }

    private static List<String> zonesWithHtml(Activity activity) {
        String rootDir;
        File[] listFiles;
        ArrayList arrayList = new ArrayList();
        try {
            rootDir = Zone.rootDir();
        } catch (Throwable unused) {
        }
        if (rootDir == null || rootDir.length() == 0 || (listFiles = new File(rootDir).listFiles()) == null) {
            return arrayList;
        }
        for (File file : listFiles) {
            if (file.isDirectory() && new File(file, HTML_NAME).exists()) {
                arrayList.add(file.getName());
            }
        }
        Collections.sort(arrayList);
        return arrayList;
    }

    private static List<String> allZones(Activity activity) {
        File[] listFiles;
        ArrayList arrayList = new ArrayList();
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        try {
            String dirName = Zone.ready() ? Zone.dirName() : "";
            if (dirName.length() > 0) {
                arrayList.add(dirName);
                linkedHashSet.add(dirName);
            }
            String rootDir = Zone.rootDir();
            if (rootDir != null && rootDir.length() > 0 && (listFiles = new File(rootDir).listFiles()) != null) {
                ArrayList arrayList2 = new ArrayList();
                for (File file : listFiles) {
                    if (file.isDirectory()) {
                        String name = file.getName();
                        if (!"wire".equals(name) && !linkedHashSet.contains(name) && hasAnyData(file)) {
                            arrayList2.add(name);
                        }
                    }
                }
                Collections.sort(arrayList2);
                arrayList.addAll(arrayList2);
            }
        } catch (Throwable unused) {
        }
        return arrayList;
    }

    private static boolean hasAnyData(File file) {
        File[] listFiles;
        for (String str : DATA_MARKERS) {
            if (new File(file, str).exists()) {
                return true;
            }
        }
        File file2 = new File(file, "wire");
        return file2.isDirectory() && (listFiles = file2.listFiles()) != null && listFiles.length > 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void pickZone(final Activity activity, final boolean z) {
        final List<String> allZones = allZones(activity);
        if (allZones.isEmpty()) {
            toast(activity, "还没有识别到区服，请先进游戏抓一会儿数据");
            return;
        }
        String rootDir = Zone.rootDir();
        File file = (rootDir == null || rootDir.length() == 0) ? null : new File(rootDir);
        String[] strArr = new String[allZones.size()];
        for (int i = 0; i < allZones.size(); i++) {
            String str = allZones.get(i);
            strArr[i] = str + "\n" + ((file == null || !new File(new File(file, str), HTML_NAME).exists()) ? "未导出" : "已导出");
        }
        Md3Dialog.choose(activity, z ? "选择要打开的区服" : "选择要导出的区服", strArr, new Md3Dialog.OnPick() { // from class: com.stzbmumu.helper.ExportUi.6
            @Override // com.stzbmumu.helper.Md3Dialog.OnPick
            public void onPick(int i2) {
                String str2 = (String) allZones.get(i2);
                if (z) {
                    ExportUi.openZoneHtml(activity, str2);
                } else {
                    ExportUi.exportZoneHtml(activity, str2);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0018 A[Catch: all -> 0x0067, TryCatch #0 {all -> 0x0067, blocks: (B:3:0x0002, B:5:0x0008, B:8:0x000f, B:10:0x0018, B:13:0x001e, B:15:0x0029, B:16:0x002c), top: B:2:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:13:0x001e A[Catch: all -> 0x0067, TryCatch #0 {all -> 0x0067, blocks: (B:3:0x0002, B:5:0x0008, B:8:0x000f, B:10:0x0018, B:13:0x001e, B:15:0x0029, B:16:0x002c), top: B:2:0x0002 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void exportZoneHtml(final android.app.Activity r3, final java.lang.String r4) {
        /*
            java.lang.String r0 = com.stzbmumu.helper.Store.DIR
            java.lang.String r1 = com.stzbmumu.helper.Zone.rootDir()     // Catch: java.lang.Throwable -> L67
            if (r1 == 0) goto L15
            int r2 = r1.length()     // Catch: java.lang.Throwable -> L67
            if (r2 != 0) goto Lf
            goto L15
        Lf:
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L67
            r2.<init>(r1)     // Catch: java.lang.Throwable -> L67
            goto L16
        L15:
            r2 = 0
        L16:
            if (r2 != 0) goto L1e
            java.lang.String r4 = "数据目录未配置"
            toast(r3, r4)     // Catch: java.lang.Throwable -> L67
            return
        L1e:
            java.io.File r1 = new java.io.File     // Catch: java.lang.Throwable -> L67
            r1.<init>(r2, r4)     // Catch: java.lang.Throwable -> L67
            boolean r2 = r1.exists()     // Catch: java.lang.Throwable -> L67
            if (r2 != 0) goto L2c
            r1.mkdirs()     // Catch: java.lang.Throwable -> L67
        L2c:
            java.lang.String r1 = r1.getAbsolutePath()     // Catch: java.lang.Throwable -> L67
            com.stzbmumu.helper.Store.DIR = r1     // Catch: java.lang.Throwable -> L67
            android.widget.Button r1 = com.stzbmumu.helper.ExportUi.exportBtn
            if (r1 == 0) goto L41
            r2 = 0
            r1.setEnabled(r2)
            android.widget.Button r1 = com.stzbmumu.helper.ExportUi.exportBtn
            java.lang.String r2 = "正在解析战报…"
            r1.setText(r2)
        L41:
            java.lang.StringBuilder r1 = new java.lang.StringBuilder
            java.lang.String r2 = "开始解析区服「"
            r1.<init>(r2)
            r1.append(r4)
            java.lang.String r2 = "」的战报…"
            r1.append(r2)
            java.lang.String r1 = r1.toString()
            log(r3, r1)
            java.lang.Thread r1 = new java.lang.Thread
            com.stzbmumu.helper.ExportUi$7 r2 = new com.stzbmumu.helper.ExportUi$7
            r2.<init>()
            java.lang.String r3 = "report-export-zone"
            r1.<init>(r2, r3)
            r1.start()
            return
        L67:
            r4 = move-exception
            java.lang.String r4 = java.lang.String.valueOf(r4)
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            java.lang.String r1 = "切换区服失败："
            r0.<init>(r1)
            r0.append(r4)
            java.lang.String r4 = r0.toString()
            toast(r3, r4)
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ExportUi.exportZoneHtml(android.app.Activity, java.lang.String):void");
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x001d A[Catch: all -> 0x0076, TryCatch #1 {all -> 0x0076, blocks: (B:2:0x0000, B:4:0x0007, B:7:0x000e, B:9:0x0017, B:12:0x001d, B:14:0x0028, B:15:0x002b, B:24:0x0052, B:33:0x0075), top: B:1:0x0000 }] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0017 A[Catch: all -> 0x0076, TryCatch #1 {all -> 0x0076, blocks: (B:2:0x0000, B:4:0x0007, B:7:0x000e, B:9:0x0017, B:12:0x001d, B:14:0x0028, B:15:0x002b, B:24:0x0052, B:33:0x0075), top: B:1:0x0000 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static void writeZoneHtml(android.app.Activity r4, java.lang.String r5, java.lang.String r6) {
        /*
            java.lang.String r0 = com.stzbmumu.helper.Zone.rootDir()     // Catch: java.lang.Throwable -> L76
            r1 = 0
            if (r0 == 0) goto L14
            int r2 = r0.length()     // Catch: java.lang.Throwable -> L76
            if (r2 != 0) goto Le
            goto L14
        Le:
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L76
            r2.<init>(r0)     // Catch: java.lang.Throwable -> L76
            goto L15
        L14:
            r2 = r1
        L15:
            if (r2 != 0) goto L1d
            java.lang.String r5 = "数据目录未配置"
            toast(r4, r5)     // Catch: java.lang.Throwable -> L76
            return
        L1d:
            java.io.File r0 = new java.io.File     // Catch: java.lang.Throwable -> L76
            r0.<init>(r2, r5)     // Catch: java.lang.Throwable -> L76
            boolean r5 = r0.exists()     // Catch: java.lang.Throwable -> L76
            if (r5 != 0) goto L2b
            r0.mkdirs()     // Catch: java.lang.Throwable -> L76
        L2b:
            java.io.File r5 = new java.io.File     // Catch: java.lang.Throwable -> L76
            java.lang.String r2 = "战报可视化.html"
            r5.<init>(r0, r2)     // Catch: java.lang.Throwable -> L76
            boolean r0 = r5.exists()     // Catch: java.lang.Throwable -> L76
            java.io.FileOutputStream r2 = new java.io.FileOutputStream     // Catch: java.lang.Throwable -> L6f
            r3 = 0
            r2.<init>(r5, r3)     // Catch: java.lang.Throwable -> L6f
            java.lang.String r1 = "UTF-8"
            byte[] r6 = r6.getBytes(r1)     // Catch: java.lang.Throwable -> L6c
            r2.write(r6)     // Catch: java.lang.Throwable -> L6c
            r2.flush()     // Catch: java.lang.Throwable -> L6c
            r2.close()     // Catch: java.lang.Throwable -> L4b
        L4b:
            if (r0 == 0) goto L50
            java.lang.String r6 = "已覆盖导出："
            goto L52
        L50:
            java.lang.String r6 = "已导出："
        L52:
            java.lang.String r5 = r5.getAbsolutePath()     // Catch: java.lang.Throwable -> L76
            java.lang.StringBuilder r0 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L76
            r0.<init>()     // Catch: java.lang.Throwable -> L76
            r0.append(r6)     // Catch: java.lang.Throwable -> L76
            r0.append(r5)     // Catch: java.lang.Throwable -> L76
            java.lang.String r5 = r0.toString()     // Catch: java.lang.Throwable -> L76
            log(r4, r5)     // Catch: java.lang.Throwable -> L76
            toast(r4, r5)     // Catch: java.lang.Throwable -> L76
            goto L9f
        L6c:
            r5 = move-exception
            r1 = r2
            goto L70
        L6f:
            r5 = move-exception
        L70:
            if (r1 == 0) goto L75
            r1.close()     // Catch: java.lang.Throwable -> L75
        L75:
            throw r5     // Catch: java.lang.Throwable -> L76
        L76:
            r5 = move-exception
            java.lang.String r6 = java.lang.String.valueOf(r5)
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            java.lang.String r1 = "写入失败："
            r0.<init>(r1)
            r0.append(r6)
            java.lang.String r6 = r0.toString()
            toast(r4, r6)
            java.lang.String r5 = java.lang.String.valueOf(r5)
            java.lang.StringBuilder r6 = new java.lang.StringBuilder
            r6.<init>(r1)
            r6.append(r5)
            java.lang.String r5 = r6.toString()
            log(r4, r5)
        L9f:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ExportUi.writeZoneHtml(android.app.Activity, java.lang.String, java.lang.String):void");
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:10:0x0018 A[Catch: all -> 0x0051, TryCatch #0 {all -> 0x0051, blocks: (B:3:0x0002, B:5:0x0008, B:8:0x000f, B:10:0x0018, B:13:0x001e, B:15:0x0030, B:17:0x0045, B:19:0x004b), top: B:2:0x0002 }] */
    /* JADX WARN: Removed duplicated region for block: B:13:0x001e A[Catch: all -> 0x0051, TryCatch #0 {all -> 0x0051, blocks: (B:3:0x0002, B:5:0x0008, B:8:0x000f, B:10:0x0018, B:13:0x001e, B:15:0x0030, B:17:0x0045, B:19:0x004b), top: B:2:0x0002 }] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void openZoneHtml(android.app.Activity r4, java.lang.String r5) {
        /*
            java.lang.String r0 = "「"
            java.lang.String r1 = com.stzbmumu.helper.Zone.rootDir()     // Catch: java.lang.Throwable -> L51
            if (r1 == 0) goto L15
            int r2 = r1.length()     // Catch: java.lang.Throwable -> L51
            if (r2 != 0) goto Lf
            goto L15
        Lf:
            java.io.File r2 = new java.io.File     // Catch: java.lang.Throwable -> L51
            r2.<init>(r1)     // Catch: java.lang.Throwable -> L51
            goto L16
        L15:
            r2 = 0
        L16:
            if (r2 != 0) goto L1e
            java.lang.String r5 = "数据目录未配置"
            toast(r4, r5)     // Catch: java.lang.Throwable -> L51
            return
        L1e:
            java.io.File r1 = new java.io.File     // Catch: java.lang.Throwable -> L51
            java.io.File r3 = new java.io.File     // Catch: java.lang.Throwable -> L51
            r3.<init>(r2, r5)     // Catch: java.lang.Throwable -> L51
            java.lang.String r2 = "战报可视化.html"
            r1.<init>(r3, r2)     // Catch: java.lang.Throwable -> L51
            boolean r2 = r1.exists()     // Catch: java.lang.Throwable -> L51
            if (r2 != 0) goto L45
            java.lang.StringBuilder r1 = new java.lang.StringBuilder     // Catch: java.lang.Throwable -> L51
            r1.<init>(r0)     // Catch: java.lang.Throwable -> L51
            r1.append(r5)     // Catch: java.lang.Throwable -> L51
            java.lang.String r5 = "」还没有导出过，请先用「导出可视化战报 HTML」"
            r1.append(r5)     // Catch: java.lang.Throwable -> L51
            java.lang.String r5 = r1.toString()     // Catch: java.lang.Throwable -> L51
            toast(r4, r5)     // Catch: java.lang.Throwable -> L51
            return
        L45:
            boolean r5 = openZoned(r4, r5, r1)     // Catch: java.lang.Throwable -> L51
            if (r5 != 0) goto L67
            java.lang.String r5 = "没有找到可打开 HTML 的应用"
            toast(r4, r5)     // Catch: java.lang.Throwable -> L51
            goto L67
        L51:
            r5 = move-exception
            java.lang.String r5 = java.lang.String.valueOf(r5)
            java.lang.StringBuilder r0 = new java.lang.StringBuilder
            java.lang.String r1 = "打开失败："
            r0.<init>(r1)
            r0.append(r5)
            java.lang.String r5 = r0.toString()
            toast(r4, r5)
        L67:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.ExportUi.openZoneHtml(android.app.Activity, java.lang.String):void");
    }

    private static boolean openZoned(Activity activity, String str, File file) {
        try {
            try {
                Uri parse = Uri.parse("content://com.stzbmumu.helper.html/" + Uri.encode(str) + "/" + Uri.encode(file.getName()));
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setDataAndType(parse, "text/html");
                intent.addFlags(1);
                intent.addFlags(268435456);
                intent.addFlags(524288);
                intent.addFlags(134217728);
                activity.startActivity(intent);
                log(activity, "已用浏览器打开：" + file.getAbsolutePath());
                return true;
            } catch (Throwable unused) {
                return false;
            }
        } catch (Throwable unused2) {
            Uri parse2 = Uri.parse("content://com.stzbmumu.helper.html/" + Uri.encode(str) + "/" + Uri.encode(file.getName()));
            Intent intent2 = new Intent("android.intent.action.VIEW");
            intent2.setDataAndType(parse2, "*/*");
            intent2.addFlags(1);
            intent2.addFlags(268435456);
            intent2.addFlags(524288);
            intent2.addFlags(134217728);
            activity.startActivity(intent2);
            return true;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void toast(Activity activity, String str) {
        try {
            Toast.makeText(activity, str, 1).show();
        } catch (Throwable unused) {
        }
    }

    private static boolean openFile(Activity activity, File file) {
        if (file != null && file.exists()) {
            try {
                Uri parse = Uri.parse("content://com.stzbmumu.helper.html/" + Uri.encode(file.getName()));
                Intent intent = new Intent("android.intent.action.VIEW");
                intent.setDataAndType(parse, "text/html");
                intent.addFlags(1);
                intent.addFlags(268435456);
                activity.startActivity(intent);
                log(activity, "已用浏览器打开：" + file.getAbsolutePath());
                return true;
            } catch (Throwable th) {
                log(activity, "浏览器打开失败：" + String.valueOf(th));
                try {
                    Uri parse2 = Uri.parse("content://com.stzbmumu.helper.html/" + Uri.encode(file.getName()));
                    Intent intent2 = new Intent("android.intent.action.VIEW");
                    intent2.setDataAndType(parse2, "*/*");
                    intent2.addFlags(1);
                    intent2.addFlags(268435456);
                    activity.startActivity(intent2);
                    log(activity, "已打开：" + file.getAbsolutePath());
                    return true;
                } catch (Throwable th2) {
                    log(activity, "没有能打开 HTML 的应用：" + String.valueOf(th2));
                    toast(activity, "没有找到能打开网页的应用，文件在：" + file.getAbsolutePath());
                }
            }
        }
        return false;
    }
}
