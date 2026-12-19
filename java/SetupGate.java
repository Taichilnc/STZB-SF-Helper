package com.stzbmumu.helper;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.view.View;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.File;
import java.lang.reflect.Method;

/* loaded from: classes.dex */
public class SetupGate {
    public static final int REQ_TREE = 23064;
    private static AlertDialog dlg;

    public static boolean ready(Activity activity) {
        try {
            if (AppInit.ready(activity) && AppInit.hasOverlay(activity) && AppInit.hasAllFiles(activity)) {
                return AppInit.canWriteDir(activity);
            }
            return false;
        } catch (Throwable unused) {
            return false;
        }
    }

    public static boolean gate(Activity activity) {
        if (ready(activity)) {
            AppInit.init(activity);
            return true;
        }
        show(activity);
        return false;
    }

    private static int dp(Context context, int i) {
        return (int) ((i * context.getResources().getDisplayMetrics().density) + 0.5f);
    }

    public static void show(final Activity activity) {
        try {
            AlertDialog alertDialog = dlg;
            if (alertDialog != null && alertDialog.isShowing()) {
                dlg.dismiss();
            }
        } catch (Throwable unused) {
        }
        LinearLayout linearLayout = new LinearLayout(activity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(activity, 20), dp(activity, 16), dp(activity, 20), dp(activity, 8));
        TextView textView = new TextView(activity);
        textView.setText("首次使用 · 完成配置");
        textView.setTextSize(17.0f);
        textView.setTextColor(-14999511);
        textView.setGravity(17);
        textView.setPadding(0, 0, 0, dp(activity, 4));
        linearLayout.addView(textView);
        TextView textView2 = new TextView(activity);
        textView2.setText("工具需要以下权限和一个数据目录，才能正常使用");
        textView2.setTextSize(11.5f);
        textView2.setTextColor(-9734784);
        textView2.setGravity(17);
        textView2.setPadding(0, 0, 0, dp(activity, 14));
        linearLayout.addView(textView2);
        addRow(activity, linearLayout, "悬浮窗权限", "部分功能需要悬浮窗权限，用于显示在应用上层", AppInit.hasOverlay(activity), new View.OnClickListener() { // from class: com.stzbmumu.helper.SetupGate.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppInit.gotoOverlay(activity);
            }
        });
        addRow(activity, linearLayout, "所有文件管理权限", "读写数据存储目录", AppInit.hasAllFiles(activity), new View.OnClickListener() { // from class: com.stzbmumu.helper.SetupGate.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                AppInit.gotoAllFiles(activity);
            }
        });
        addRow(activity, linearLayout, "数据存储目录", "部分文件需要在数据目录中导出", AppInit.canWriteDir(activity) && AppInit.ready(activity), new View.OnClickListener() { // from class: com.stzbmumu.helper.SetupGate.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SetupGate.pickDir(activity);
            }
        });
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setPadding(0, dp(activity, 14), 0, 0);
        TextView mkBtn = mkBtn(activity, "刷新状态", -11890732, false);
        mkBtn.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.SetupGate.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                SetupGate.show(activity);
            }
        });
        linearLayout2.addView(mkBtn, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView mkBtn2 = mkBtn(activity, "进入工具", -13733960, true);
        mkBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.SetupGate.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (!SetupGate.ready(activity)) {
                    Toast.makeText(activity, "还有项目未完成，请按提示配置", 0).show();
                    SetupGate.show(activity);
                    return;
                }
                AppInit.init(activity);
                try {
                    if (SetupGate.dlg != null) {
                        SetupGate.dlg.dismiss();
                    }
                } catch (Throwable unused2) {
                }
                SetupGate.dlg = null;
                SetupGate.onReady(activity);
            }
        });
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(activity, 10);
        linearLayout2.addView(mkBtn2, layoutParams);
        linearLayout.addView(linearLayout2);
        ScrollView scrollView = new ScrollView(activity);
        scrollView.setFillViewport(false);
        scrollView.addView(linearLayout, new FrameLayout.LayoutParams(-1, -2));
        AlertDialog create = new AlertDialog.Builder(activity).setView(scrollView).setCancelable(false).create();
        dlg = create;
        create.show();
        try {
            Window window = dlg.getWindow();
            if (window != null) {
                GradientDrawable gradientDrawable = new GradientDrawable();
                gradientDrawable.setColor(-1512718);
                gradientDrawable.setCornerRadius((int) (activity.getResources().getDisplayMetrics().density * 28.0f));
                window.setBackgroundDrawable(gradientDrawable);
            }
        } catch (Throwable unused2) {
        }
        try {
            DisplayMetrics displayMetrics = activity.getResources().getDisplayMetrics();
            if (dlg.getWindow() != null) {
                dlg.getWindow().setLayout((int) (displayMetrics.widthPixels * 0.92f), -2);
            }
        } catch (Throwable unused3) {
        }
    }

    /* renamed from: com.stzbmumu.helper.SetupGate$6, reason: invalid class name */
    class AnonymousClass6 implements View.OnClickListener {
        final /* synthetic */ Activity val$a;

        AnonymousClass6(Activity activity) {
            this.val$a = activity;
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            if (!SetupGate.ready(this.val$a)) {
                Toast.makeText(this.val$a, "还有项目未完成，请按提示配置", 0).show();
                SetupGate.show(this.val$a);
                return;
            }
            AppInit.init(this.val$a);
            try {
                if (SetupGate.dlg != null) {
                    SetupGate.dlg.dismiss();
                }
            } catch (Throwable unused) {
            }
            SetupGate.dlg = null;
            SetupGate.onReady(this.val$a);
        }
    }

    private static void addRow(Activity activity, LinearLayout linearLayout, String str, String str2, boolean z, View.OnClickListener onClickListener) {
        LinearLayout linearLayout2 = new LinearLayout(activity);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        linearLayout2.setPadding(dp(activity, 12), dp(activity, 11), dp(activity, 12), dp(activity, 11));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(z ? -1116417 : -591879);
        gradientDrawable.setCornerRadius(dp(activity, 14));
        linearLayout2.setBackground(gradientDrawable);
        linearLayout2.setClickable(true);
        linearLayout2.setOnClickListener(onClickListener);
        LinearLayout linearLayout3 = new LinearLayout(activity);
        linearLayout3.setOrientation(1);
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(13.0f);
        textView.setTextColor(-14999511);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        TextView textView2 = new TextView(activity);
        textView2.setText(str2);
        textView2.setTextSize(10.5f);
        textView2.setTextColor(-9734784);
        textView2.setMaxLines(2);
        textView2.setEllipsize(TextUtils.TruncateAt.MIDDLE);
        linearLayout3.addView(textView);
        linearLayout3.addView(textView2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView textView3 = new TextView(activity);
        textView3.setText(z ? "已开启" : "去设置");
        textView3.setTextSize(11.5f);
        textView3.setTypeface(Typeface.DEFAULT_BOLD);
        textView3.setTextColor(z ? -15305905 : -4046580);
        linearLayout2.addView(textView3);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.bottomMargin = dp(activity, 8);
        linearLayout.addView(linearLayout2, layoutParams);
    }

    private static TextView mkBtn(Activity activity, String str, int i, boolean z) {
        TextView textView = new TextView(activity);
        textView.setText(str);
        textView.setTextSize(13.5f);
        textView.setGravity(17);
        textView.setTypeface(Typeface.create("sans-serif-medium", z ? 1 : 0));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(z ? i : -985605);
        gradientDrawable.setCornerRadius(dp(activity, 13));
        textView.setBackground(gradientDrawable);
        if (z) {
            i = -1;
        }
        textView.setTextColor(i);
        textView.setPadding(0, dp(activity, 12), 0, dp(activity, 12));
        textView.setClickable(true);
        textView.setFocusable(true);
        textView.setElevation(0.0f);
        return textView;
    }

    public static void pickDir(Activity activity) {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT_TREE");
            intent.addFlags(195);
            activity.startActivityForResult(intent, REQ_TREE);
        } catch (Throwable th) {
            Toast.makeText(activity, "无法打开目录选择器：" + String.valueOf(th), 1).show();
        }
    }

    public static boolean onActivityResult(Activity activity, int i, int i2, Intent intent) {
        if (i != 23064) {
            return false;
        }
        if (i2 == -1 && intent != null && intent.getData() != null) {
            Uri data = intent.getData();
            try {
                activity.getContentResolver().takePersistableUriPermission(data, 3);
            } catch (Throwable unused) {
            }
            String treeToPath = AppInit.treeToPath(activity, data);
            if (treeToPath == null || treeToPath.length() == 0) {
                treeToPath = AppInit.defaultDir(activity);
            }
            try {
                File file = new File(treeToPath);
                if (!file.exists()) {
                    file.mkdirs();
                }
            } catch (Throwable unused2) {
            }
            AppInit.saveDir(activity, treeToPath, data.toString());
            Toast.makeText(activity, "数据目录：" + treeToPath, 1).show();
            show(activity);
        }
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void onReady(Activity activity) {
        try {
            try {
                Method declaredMethod = activity.getClass().getDeclaredMethod("onSetupDone", null);
                declaredMethod.setAccessible(true);
                declaredMethod.invoke(activity, null);
            } catch (Throwable unused) {
                activity.recreate();
            }
        } catch (Throwable unused2) {
        }
    }
}
