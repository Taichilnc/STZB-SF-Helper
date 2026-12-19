package com.stzbmumu.helper;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.stzbmumu.helper.CellLog;
import java.lang.reflect.Field;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public final class StandbyUI {
    private static final int C_COORD = -11905688;
    private static final int C_FORT = -13733960;
    private static final int C_NAME = -14998478;
    private static final int C_OTHER = -5213176;
    private static final int C_PRED = -14717016;
    private static final int C_STANDBY = -15435428;
    private static final int C_TIME = -15829872;
    private static final int C_TROOP = -7459494;
    private static final int C_UNION = -7714048;
    private static final int C_UNION_BG = -3876;
    private static final int PRIMARY = -13733960;
    private static final int STROKE = -2695960;
    private static final int SURFACE = -854791;
    private static boolean boxIsStandby = false;
    private static float density = 0.0f;
    private static Field kwField = null;
    private static boolean kwFieldTried = false;
    private static String lastKw = "";
    private static int lastVer = -1;

    private static int dp(Context context, float f) {
        if (density <= 0.0f && context != null) {
            density = context.getResources().getDisplayMetrics().density;
        }
        if (density <= 0.0f) {
            density = 3.0f;
        }
        return (int) ((f * density) + 0.5f);
    }

    private static GradientDrawable bg(int i, int i2, int i3, Context context) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(0);
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(context, i3));
        if (i2 != 0) {
            gradientDrawable.setStroke(Math.max(1, dp(context, 1.0f)), i2);
        }
        return gradientDrawable;
    }

    public static void markRealList() {
        boxIsStandby = false;
    }

    private static String keyword() {
        Object obj;
        try {
            if (!kwFieldTried) {
                kwFieldTried = true;
                try {
                    Field declaredField = Class.forName("com.stzbmumu.helper.FloatWin").getDeclaredField("fKeyword");
                    declaredField.setAccessible(true);
                    kwField = declaredField;
                } catch (Throwable unused) {
                    kwField = null;
                }
            }
            Field field = kwField;
            if (field == null || (obj = field.get(null)) == null) {
                return "";
            }
            return obj.toString().trim();
        } catch (Throwable unused2) {
            return "";
        }
    }

    public static void build(Context context, LinearLayout linearLayout) {
        int i;
        List<CellLog.Army> list;
        if (context == null || linearLayout == null) {
            return;
        }
        try {
            i = CellLog.version();
        } catch (Throwable unused) {
            i = -1;
        }
        String keyword = keyword();
        if (i == lastVer && boxIsStandby && keyword.equals(lastKw) && linearLayout.getChildCount() > 0) {
            return;
        }
        lastVer = i;
        lastKw = keyword;
        boolean z = true;
        boxIsStandby = true;
        linearLayout.removeAllViews();
        try {
            list = CellLog.allStandby();
        } catch (Throwable unused2) {
            list = null;
        }
        if (list == null) {
            list = new ArrayList<>();
        }
        if (keyword.length() > 0) {
            int i2 = 0;
            while (true) {
                if (i2 >= list.size()) {
                    z = false;
                    break;
                }
                CellLog.Army army = list.get(i2);
                if (army != null && army.union != null && army.union.equals(keyword)) {
                    break;
                } else {
                    i2++;
                }
            }
            ArrayList arrayList = new ArrayList();
            for (int i3 = 0; i3 < list.size(); i3++) {
                CellLog.Army army2 = list.get(i3);
                if (army2 != null && (!z ? !(army2.name == null || army2.name.indexOf(keyword) < 0) : !(army2.union == null || !army2.union.equals(keyword)))) {
                    arrayList.add(army2);
                }
            }
            list = arrayList;
        }
        if (list == null || list.isEmpty()) {
            TextView textView = new TextView(context);
            textView.setText("暂无要塞待命队伍\n（先在游戏里点开要塞）");
            textView.setTextColor(C_COORD);
            textView.setTextSize(11.5f);
            textView.setGravity(17);
            textView.setLineSpacing(dp(context, 4.0f), 1.0f);
            textView.setPadding(0, dp(context, 26.0f), 0, dp(context, 26.0f));
            linearLayout.addView(textView, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        for (int i4 = 0; i4 < list.size(); i4++) {
            CellLog.Army army3 = list.get(i4);
            if (army3 != null) {
                linearLayout.addView(card(context, army3, i4 + 1), lp(context, i4));
            }
        }
    }

    private static LinearLayout.LayoutParams lp(Context context, int i) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
        layoutParams.topMargin = i == 0 ? 0 : dp(context, 6.0f);
        return layoutParams;
    }

    private static View card(Context context, CellLog.Army army, int i) {
        String str;
        String str2;
        String str3;
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(context, 11.0f), dp(context, 9.0f), dp(context, 11.0f), dp(context, 9.0f));
        linearLayout.setBackground(bg(SURFACE, STROKE, 13, context));
        linearLayout.setClickable(true);
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(context);
        textView.setText(String.valueOf(i));
        textView.setTextColor(-1);
        textView.setTextSize(9.5f);
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        textView.setBackground(bg(-13733960, 0, 9, context));
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(dp(context, 17.0f), dp(context, 17.0f)));
        TextView textView2 = new TextView(context);
        if (army.name == null || army.name.length() == 0) {
            str = "#" + army.pid;
        } else {
            str = army.name;
        }
        textView2.setText(str);
        textView2.setTextColor(C_NAME);
        textView2.setTextSize(12.0f);
        textView2.setTypeface(Typeface.DEFAULT_BOLD);
        textView2.setSingleLine(true);
        textView2.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams.leftMargin = dp(context, 7.0f);
        linearLayout2.addView(textView2, layoutParams);
        String trim = army.union == null ? "" : army.union.trim();
        if (trim.length() > 0) {
            TextView textView3 = new TextView(context);
            textView3.setText(trim);
            textView3.setTextColor(C_UNION);
            textView3.setTextSize(11.0f);
            textView3.setTypeface(Typeface.DEFAULT_BOLD);
            textView3.setPadding(dp(context, 7.0f), dp(context, 2.0f), dp(context, 7.0f), dp(context, 2.0f));
            textView3.setBackground(bg(C_UNION_BG, -1521766, 8, context));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-2, -2);
            layoutParams2.rightMargin = dp(context, 6.0f);
            linearLayout2.addView(textView3, layoutParams2);
        }
        TextView textView4 = new TextView(context);
        textView4.setText(army.stateName());
        textView4.setTextColor(army.isStandby() ? C_STANDBY : C_OTHER);
        textView4.setTextSize(10.5f);
        textView4.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout2.addView(textView4, new LinearLayout.LayoutParams(-2, -2));
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        TextView textView5 = new TextView(context);
        textView5.setText(routeSpan(context, army));
        textView5.setTextSize(10.5f);
        textView5.setLineSpacing(dp(context, 2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams3.topMargin = dp(context, 4.0f);
        linearLayout.addView(textView5, layoutParams3);
        try {
            str2 = Predictor.tyNames(army.tyRaw);
        } catch (Throwable unused) {
            str2 = "";
        }
        if (str2 != null && str2.length() > 0) {
            TextView textView6 = new TextView(context);
            textView6.setText(str2);
            textView6.setTextColor(C_TROOP);
            textView6.setTextSize(10.5f);
            textView6.setLineSpacing(dp(context, 2.0f), 1.0f);
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams4.topMargin = dp(context, 4.0f);
            linearLayout.addView(textView6, layoutParams4);
        }
        if (army.at > 0) {
            TextView textView7 = new TextView(context);
            long j = army.at;
            long j2 = army.at;
            if (j < 100000000000L) {
                j2 *= 1000;
            }
            StringBuilder sb = new StringBuilder(new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US).format(new Date(j2)));
            String agoText = agoText(j2);
            if (agoText.length() > 0) {
                sb.append(" · ");
                sb.append(agoText);
            }
            textView7.setText(sb.toString());
            textView7.setTextColor(C_TIME);
            textView7.setTextSize(10.0f);
            textView7.setTypeface(Typeface.DEFAULT_BOLD);
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams5.topMargin = dp(context, 4.0f);
            linearLayout.addView(textView7, layoutParams5);
        }
        TextView textView8 = new TextView(context);
        try {
            str3 = Predictor.summary(army.name, army.union, army.tyRaw);
        } catch (Throwable unused2) {
            str3 = "";
        }
        if (str3 != null && str3.length() > 0) {
            textView8.setText("预测：" + str3);
        } else {
            textView8.setText("预测：暂无战报数据");
        }
        textView8.setTextColor(C_PRED);
        textView8.setTextSize(10.5f);
        textView8.setLineSpacing(dp(context, 2.0f), 1.0f);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
        layoutParams6.topMargin = dp(context, 4.0f);
        linearLayout.addView(textView8, layoutParams6);
        final String str4 = army.name == null ? "" : army.name;
        final String str5 = army.union == null ? "" : army.union;
        final String str6 = army.tyRaw != null ? army.tyRaw : "";
        linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.StandbyUI.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                try {
                    Class.forName("com.stzbmumu.helper.FloatWin").getMethod("openGuessSide", String.class, String.class, String.class).invoke(null, str4, str5, str6);
                } catch (Throwable unused3) {
                }
            }
        });
        return linearLayout;
    }

    private static String agoText(long j) {
        StringBuilder sb;
        String str;
        long currentTimeMillis = System.currentTimeMillis() - j;
        if (currentTimeMillis < 0) {
            return "";
        }
        long j2 = currentTimeMillis / 60000;
        if (j2 < 1) {
            return "刚刚";
        }
        if (j2 < 60) {
            return j2 + "分钟前";
        }
        long j3 = j2 / 60;
        if (j3 < 24) {
            long j4 = j2 % 60;
            if (j4 > 0) {
                sb = new StringBuilder();
                sb.append(j3);
                sb.append("小时");
                sb.append(j4);
                str = "分前";
            } else {
                sb = new StringBuilder();
                sb.append(j3);
                str = "小时前";
            }
            sb.append(str);
            return sb.toString();
        }
        return (j3 / 24) + "天前";
    }

    private static CharSequence routeSpan(Context context, CellLog.Army army) {
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        if (army.fromId > 0 && army.fromId != army.toId) {
            appendPart(context, spannableStringBuilder, army.xy(army.fromId), C_COORD, false);
            String cellName = CellLog.cellName(army.fromId);
            if (cellName.length() > 0) {
                appendPart(context, spannableStringBuilder, cellName, -13733960, true);
            }
            appendPart(context, spannableStringBuilder, " → ", C_COORD, false);
        }
        appendPart(context, spannableStringBuilder, army.xy(army.toId), C_COORD, false);
        String cellName2 = CellLog.cellName(army.toId);
        if (cellName2.length() > 0) {
            appendPart(context, spannableStringBuilder, cellName2, -13733960, true);
        }
        return spannableStringBuilder;
    }

    private static void appendPart(Context context, SpannableStringBuilder spannableStringBuilder, String str, int i, boolean z) {
        if (str == null || str.length() == 0) {
            return;
        }
        int length = spannableStringBuilder.length();
        spannableStringBuilder.append((CharSequence) str);
        int length2 = spannableStringBuilder.length();
        spannableStringBuilder.setSpan(new ForegroundColorSpan(i), length, length2, 33);
        if (z) {
            spannableStringBuilder.setSpan(new StyleSpan(1), length, length2, 33);
        }
    }
}
