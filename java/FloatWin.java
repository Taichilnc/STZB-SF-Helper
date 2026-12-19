package com.stzbmumu.helper;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.SpannableString;
import android.text.SpannableStringBuilder;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.util.Base64;
import android.util.DisplayMetrics;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import com.stzbmumu.helper.FocusAwareLayout;
import com.stzbmumu.helper.Predictor;
import com.stzbmumu.helper.ShoutLog;
import com.stzbmumu.helper.Store;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStreamReader;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX WARN: Incorrect field signature: Ljava/util/List<Lcom/stzbmumu/helper/Store$Row;>; */
/* loaded from: classes.dex */
public final class FloatWin {
    private static final int BASE_W_DP = 344;
    private static final int ERROR = -4179669;
    private static final String NO_UNION = "无同盟";
    private static final int ON_SURFACE = -14999511;
    private static final int ON_VARIANT = -10721675;
    private static final int OUTLINE = -4011306;
    private static final int PAGE_SIZE = 8;
    private static final String PREF = "stzb_float";
    private static final String PREF_UI = "stzb_ui";
    private static final int PRIMARY = -14326872;
    private static final float SCALE_MIN = 0.5f;
    private static final float SCALE_STEP = 0.25f;
    private static final int SECONDARY = -5213176;
    private static final int SHOUT_NAME = -14326872;
    private static final int SHOUT_TEXT = -7459494;
    private static final int SURFACE = -1051913;
    private static final int SURF_DARK = -1643791;
    private static final int SURF_LIGHT = -131329;
    private static final int TERTIARY = -15305905;
    private static TextView alphaBtn = null;
    private static View alphaPanel = null;
    private static Context appCtx = null;
    private static ScrollView bodySv = null;
    private static List cachedAllRows = null;
    private static long cachedAtMs = 0;
    private static int cachedStoreVersion = 0;
    private static LinearLayout content = null;
    private static String fKeyword = "";
    private static String fUnion = "";
    private static LinearLayout filterBox = null;
    private static LinearLayout filterRow = null;
    private static TextView foldBtn = null;
    private static TextView headBadge = null;
    private static FrameLayout inner = null;
    private static int lastActCount = -1;
    private static String lastBadge = "";
    private static String lastFilterSig = "";
    private static long lastRoleMtime = -1;
    private static long lastRoleTickSeen = -1;
    private static List lastRows = null;
    private static String lastSig = "";
    private static long lastUnionMtime = -1;
    private static long lastUnionTickSeen = -1;
    private static LinearLayout listBox = null;
    private static WindowManager.LayoutParams lp = null;
    private static TextView minBtn = null;
    private static LinearLayout miniView = null;
    private static LinearLayout roleBox = null;
    private static boolean roleFilled = false;
    private static FocusAwareLayout root = null;
    private static volatile boolean running = false;
    private static EditText searchBox = null;
    private static int shownCount = 8;
    private static boolean suppressFilter;
    private static WindowManager wm;
    private static final HashMap<Integer, Object[]> cdViews = new HashMap<>();
    private static long lastScaleApplyMs = 0;
    private static final float SCALE_MAX = 1.0f;
    private static float UI_SCALE = SCALE_MAX;
    private static volatile boolean expanded = true;
    private static volatile String myName = "";
    private static volatile int reportBattles = 0;
    private static long reportFilePos = 0;
    private static int reportBattlesBase = 0;
    private static int alphaPct = 100;
    private static final HashMap<Long, long[]> actCache = new HashMap<>();
    private static final HashMap<Long, String> nameCache = new HashMap<>();
    private static final HashMap<Long, String> unionCache = new HashMap<>();
    private static View searchPanel = null;
    private static View predPanel = null;
    private static View shoutPanel = null;
    private static TextView shoutBtn = null;
    private static String shoutUnionSel = "";
    private static LinearLayout shoutListBox = null;
    private static TextView shoutCountTv = null;
    private static LinearLayout shoutTabsBox = null;
    private static List<String> shoutUnions = null;
    private static String curPredName = null;
    private static String curPredUnion = null;
    private static String curPredTroops = null;
    private static String curPredHids = null;
    private static int curPredX = 0;
    private static int curPredY = 0;
    private static int curPredVersion = -1;
    private static View scalePanel = null;
    private static int shoutVersion = -1;
    private static final String[] TYPE_NAME = {"待命", "进攻", "调动", "驻守", "撤回", "待命", "驻守", "打平", "未知8", "未知9", "未知10", "未知11", "进攻", "未知13", "未知14", "未知15", "未知16", "未知17", "未知18", "驻守", "调动", "待命", "待命", "待命", "待命", "驻守", "待命", "待命", "待命", "待命", "待命", "待命"};

    class ScaleDone implements View.OnClickListener {
        ScaleDone() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            FloatWin.closeScalePanel();
            FloatWin.saveScale();
        }
    }

    class SearchWatcher implements TextWatcher {
        SearchWatcher() {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            String trim = editable.toString().trim();
            FloatWin.fKeyword = trim;
            EditText editText = FloatWin.searchBox;
            if (editText != null && !editText.getText().toString().equals(trim)) {
                editText.setText(trim);
            }
            FloatWin.lastSig = "";
        }

        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
        }
    }

    private static void countBattles() {
        if (Zone.sessionReady) {
            reportBattles = Zone.countReports();
        } else {
            reportBattles = 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int dp(int i) {
        return (int) ((i * 2.75f) + SCALE_MIN);
    }

    private static List ensureRows() {
        List list;
        List list2 = cachedAllRows;
        if (list2 == null && Store.version == cachedStoreVersion && System.currentTimeMillis() - cachedAtMs < 1000) {
            return list2;
        }
        try {
            list = buildAllRows();
        } catch (Throwable th) {
            Zone.log("ensureRows 异常: " + String.valueOf(th));
            list = cachedAllRows;
            if (list == null) {
                list = new ArrayList();
            }
        }
        cachedAllRows = list;
        cachedStoreVersion = Store.version;
        cachedAtMs = System.currentTimeMillis();
        return list;
    }

    /* JADX WARN: Code restructure failed: missing block: B:27:0x0055, code lost:
    
        if (r5.ty == r9) goto L50;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static java.util.List<com.stzbmumu.helper.Store.Row> filterRows(java.util.List<com.stzbmumu.helper.Store.Row> r11) {
        /*
            if (r11 != 0) goto L8
            java.util.ArrayList r11 = new java.util.ArrayList
            r11.<init>()
            return r11
        L8:
            java.lang.String r0 = com.stzbmumu.helper.FloatWin.fKeyword
            java.lang.String r1 = ""
            if (r0 != 0) goto L10
            r0 = r1
            goto L14
        L10:
            java.lang.String r0 = r0.toLowerCase()
        L14:
            java.lang.String r2 = com.stzbmumu.helper.FloatWin.fUnion
            if (r2 != 0) goto L19
            r2 = r1
        L19:
            int r3 = r0.length()
            if (r3 != 0) goto L26
            int r3 = r2.length()
            if (r3 != 0) goto L26
            return r11
        L26:
            java.lang.String r7 = com.stzbmumu.helper.FloatWin.fKeyword
            int[] r7 = com.stzbmumu.helper.Zone.parseCoord(r7)
            java.util.ArrayList r3 = new java.util.ArrayList
            r3.<init>()
            r4 = 0
        L32:
            int r5 = r11.size()
            if (r4 >= r5) goto L9e
            java.lang.Object r5 = r11.get(r4)
            com.stzbmumu.helper.Store$Row r5 = (com.stzbmumu.helper.Store.Row) r5
            if (r5 != 0) goto L41
            goto L9b
        L41:
            int r6 = r0.length()
            if (r6 <= 0) goto L87
            if (r7 == 0) goto L61
            r6 = 0
            r8 = r7[r6]
            r6 = 1
            r9 = r7[r6]
            int r6 = r5.tx
            if (r6 != r8) goto L58
            int r6 = r5.ty
            if (r6 != r9) goto L58
            goto L87
        L58:
            int r6 = r5.x
            if (r6 != r8) goto L9b
            int r6 = r5.y
            if (r6 != r9) goto L9b
            goto L87
        L61:
            java.lang.String r6 = r5.name
            if (r6 != 0) goto L67
            r6 = r1
            goto L6d
        L67:
            java.lang.String r6 = r5.name
            java.lang.String r6 = r6.toLowerCase()
        L6d:
            int r6 = r6.indexOf(r0)
            if (r6 < 0) goto L74
            goto L87
        L74:
            java.lang.String r6 = unionKey(r5)
            if (r6 != 0) goto L7c
            r6 = r1
            goto L80
        L7c:
            java.lang.String r6 = r6.toLowerCase()
        L80:
            int r6 = r6.indexOf(r0)
            if (r6 >= 0) goto L87
            goto L9b
        L87:
            int r6 = r2.length()
            if (r6 <= 0) goto L98
            java.lang.String r6 = unionKey(r5)
            boolean r6 = r2.equals(r6)
            if (r6 != 0) goto L98
            goto L9b
        L98:
            r3.add(r5)
        L9b:
            int r4 = r4 + 1
            goto L32
        L9e:
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.FloatWin.filterRows(java.util.List):java.util.List");
    }

    public static void openGuess(String str, String str2, String str3) {
        if (appCtx == null) {
            return;
        }
        try {
            showPredictPanel(str, str2, str3, null, 120, 200);
        } catch (Throwable unused) {
        }
    }

    public static void openGuessSide(String str, String str2, String str3) {
        if (appCtx == null || wm == null) {
            return;
        }
        int dp = dp(20);
        int dp2 = dp(120);
        try {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) root.getLayoutParams();
            if (layoutParams != null) {
                int dp3 = dp(BASE_W_DP);
                try {
                    FocusAwareLayout focusAwareLayout = root;
                    if (focusAwareLayout != null) {
                        int width = focusAwareLayout.getWidth();
                        if (width > 0) {
                            dp3 = width;
                        }
                    }
                } catch (Throwable unused) {
                }
                dp = dp(8) + layoutParams.x + dp3;
                dp2 = layoutParams.y;
            }
        } catch (Throwable unused2) {
        }
        try {
            showPredictPanel(str, str2, str3, null, dp, dp2);
        } catch (Throwable unused3) {
        }
    }

    private static int qualityColor(int i) {
        switch (i) {
            case Proto.MAGIC_LEN /* 5 */:
                return -11887012;
            case 6:
                return -11890732;
            case 7:
                return -4883488;
            case 8:
                return -2073508;
            case 9:
                return -1531075;
            default:
                return ON_SURFACE;
        }
    }

    private static float sp(float f) {
        return f;
    }

    private static String dir() {
        try {
            if (Store.DIR != null && Store.DIR.length() > 0) {
                return Store.DIR;
            }
        } catch (Throwable unused) {
        }
        try {
            Context context = appCtx;
            return context != null ? AppInit.getDir(context) : "/sdcard/STZB_helper";
        } catch (Throwable unused2) {
            return "/sdcard/STZB_helper";
        }
    }

    public static void start(final Context context) {
        int i;
        if (running) {
            return;
        }
        running = true;
        appCtx = context.getApplicationContext();
        loadAlpha();
        loadScale();
        closeSearchPanel();
        try {
            ReportExport.ensureAssets(appCtx);
        } catch (Throwable unused) {
        }
        try {
            Zone.startWatch();
        } catch (Throwable unused2) {
        }
        try {
            Predictor.warmUp(appCtx);
        } catch (Throwable unused3) {
        }
        try {
            new File(dir(), "role_info.jsonl").delete();
        } catch (Throwable unused4) {
        }
        try {
            new File(dir(), "role_union.jsonl").delete();
        } catch (Throwable unused5) {
        }
        lastRoleMtime = -1L;
        lastUnionMtime = -1L;
        try {
            wm = (WindowManager) context.getSystemService("window");
            FocusAwareLayout focusAwareLayout = new FocusAwareLayout(context);
            root = focusAwareLayout;
            focusAwareLayout.setOnWindowFocusLost(new FocusAwareLayout.OnWindowFocusLost() { // from class: com.stzbmumu.helper.FloatWin.1
                @Override // com.stzbmumu.helper.FocusAwareLayout.OnWindowFocusLost
                public void onWindowFocusLost() {
                    FloatWin.setWinFocusable(false);
                }
            });
            root.setBackground(neu(SURFACE, 26, true));
            int dp = (int) ((dp(6) * UI_SCALE) + SCALE_MIN);
            if (dp < 1) {
                dp = 1;
            }
            root.setPadding(dp, dp, dp, dp);
            LinearLayout linearLayout = new LinearLayout(context);
            linearLayout.setOrientation(0);
            linearLayout.setGravity(16);
            linearLayout.setBackground(neu(SURF_LIGHT, 22, true));
            linearLayout.setPadding(dp(14), dp(11), dp(11), dp(11));
            TextView textView = new TextView(context);
            textView.setText("●");
            textView.setTextSize(sp(11.5f));
            textView.setTextColor(-14326872);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.leftMargin = dp(2);
            layoutParams.rightMargin = dp(8);
            linearLayout.addView(textView, layoutParams);
            TextView textView2 = new TextView(context);
            headBadge = textView2;
            textView2.setText("0");
            headBadge.setTextColor(-14326872);
            headBadge.setTextSize(sp(11.0f));
            headBadge.setSingleLine(true);
            headBadge.setEllipsize(TextUtils.TruncateAt.END);
            headBadge.setMaxWidth(dp(210));
            headBadge.setTypeface(Typeface.DEFAULT_BOLD);
            headBadge.setGravity(17);
            headBadge.setPadding(dp(9), dp(4), dp(9), dp(4));
            headBadge.setBackground(neu(SURF_DARK, 10, false));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, SCALE_MAX);
            layoutParams2.leftMargin = 0;
            linearLayout.addView(headBadge, layoutParams2);
            TextView textView3 = new TextView(context);
            alphaBtn = textView3;
            textView3.setText("◑");
            alphaBtn.setTextColor(-14326872);
            alphaBtn.setTextSize(sp(12.5f));
            alphaBtn.setTypeface(Typeface.DEFAULT_BOLD);
            alphaBtn.setGravity(17);
            alphaBtn.setBackground(neu(SURF_DARK, 13, false));
            LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(dp(28), dp(28));
            layoutParams3.leftMargin = dp(6);
            linearLayout.addView(alphaBtn, layoutParams3);
            alphaBtn.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.openAlphaPanel();
                }
            });
            TextView textView4 = new TextView(context);
            minBtn = textView4;
            textView4.setText("◧");
            minBtn.setTextColor(-14326872);
            minBtn.setTextSize(sp(12.5f));
            minBtn.setTypeface(Typeface.DEFAULT_BOLD);
            minBtn.setGravity(17);
            minBtn.setBackground(neu(SURF_DARK, 13, false));
            LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(dp(28), dp(28));
            layoutParams4.leftMargin = dp(6);
            linearLayout.addView(minBtn, layoutParams4);
            minBtn.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.3

                /* renamed from: com.stzbmumu.helper.FloatWin$3$1, reason: invalid class name */
                class AnonymousClass1 implements Runnable {
                    AnonymousClass1() {
                    }

                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            FloatWin.searchBox.requestFocus();
                            InputMethodManager inputMethodManager = (InputMethodManager) AnonymousClass3.this.val$ctx.getSystemService("input_method");
                            if (inputMethodManager != null) {
                                inputMethodManager.showSoftInput(FloatWin.searchBox, 1);
                            }
                        } catch (Throwable unused) {
                        }
                    }
                }

                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.minimize();
                }
            });
            TextView textView5 = new TextView(context);
            foldBtn = textView5;
            textView5.setText(scaleLabel());
            foldBtn.setTextColor(-14326872);
            foldBtn.setTextSize(sp(9.5f));
            foldBtn.setTypeface(Typeface.DEFAULT_BOLD);
            foldBtn.setGravity(17);
            foldBtn.setBackground(neu(SURF_DARK, 13, false));
            LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(dp(32), dp(28));
            layoutParams5.leftMargin = dp(6);
            linearLayout.addView(foldBtn, layoutParams5);
            inner = new FrameLayout(context);
            LinearLayout linearLayout2 = new LinearLayout(context);
            content = linearLayout2;
            linearLayout2.setOrientation(1);
            inner.addView(content, new FrameLayout.LayoutParams(dp(BASE_W_DP), -2));
            root.addView(inner, new FrameLayout.LayoutParams(dp(BASE_W_DP), -2));
            content.addView(linearLayout, new LinearLayout.LayoutParams(-1, -2));
            EditText editText = new EditText(context);
            searchBox = editText;
            editText.setHint("搜索玩家昵称 或坐标 123,456");
            searchBox.setSingleLine(true);
            searchBox.setTextSize(sp(11.5f));
            searchBox.setTextColor(ON_SURFACE);
            searchBox.setHintTextColor(ON_VARIANT);
            searchBox.setBackground(neu(SURF_DARK, 12, false));
            searchBox.setPadding(dp(12), dp(7), dp(12), dp(7));
            searchBox.setFocusable(false);
            searchBox.setFocusableInTouchMode(false);
            searchBox.setCursorVisible(false);
            searchBox.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.4

                /* renamed from: com.stzbmumu.helper.FloatWin$4$1, reason: invalid class name */
                class AnonymousClass1 implements Runnable {
                    AnonymousClass1() {
                    }

                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            FloatWin.searchBox.requestFocus();
                            InputMethodManager inputMethodManager = (InputMethodManager) AnonymousClass4.this.val$ctx.getSystemService("input_method");
                            if (inputMethodManager != null) {
                                inputMethodManager.showSoftInput(FloatWin.searchBox, 1);
                            }
                        } catch (Throwable unused) {
                        }
                    }
                }

                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    try {
                        FloatWin.openSearchPopup();
                    } catch (Throwable th) {
                        Zone.log("打开搜索面板异常: " + String.valueOf(th));
                    }
                }
            });
            searchBox.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.stzbmumu.helper.FloatWin.5
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    FloatWin.dumpActDetail();
                    try {
                        Toast.makeText(FloatWin.appCtx, "实时部队结构已写入 act_detail.txt", 1).show();
                    } catch (Throwable unused6) {
                    }
                    return true;
                }
            });
            searchBox.setOnFocusChangeListener(new View.OnFocusChangeListener() { // from class: com.stzbmumu.helper.FloatWin.6
                @Override // android.view.View.OnFocusChangeListener
                public void onFocusChange(View view, boolean z) {
                    if (z) {
                        return;
                    }
                    try {
                        InputMethodManager inputMethodManager = (InputMethodManager) context.getSystemService("input_method");
                        if (inputMethodManager != null) {
                            inputMethodManager.hideSoftInputFromWindow(FloatWin.searchBox.getWindowToken(), 0);
                        }
                    } catch (Throwable unused6) {
                    }
                    FloatWin.setWinFocusable(false);
                }
            });
            searchBox.addTextChangedListener(new TextWatcher() { // from class: com.stzbmumu.helper.FloatWin.7
                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i2, int i3, int i4) {
                }

                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                    FloatWin.fKeyword = editable.toString().trim();
                    FloatWin.lastSig = "";
                }
            });
            LinearLayout linearLayout3 = new LinearLayout(context);
            filterBox = linearLayout3;
            linearLayout3.setOrientation(1);
            content.addView(filterBox, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(-1, -2);
            layoutParams6.topMargin = dp(6);
            filterBox.addView(searchBox, layoutParams6);
            HorizontalScrollView horizontalScrollView = new HorizontalScrollView(context);
            horizontalScrollView.setHorizontalScrollBarEnabled(false);
            LinearLayout linearLayout4 = new LinearLayout(context);
            filterRow = linearLayout4;
            linearLayout4.setOrientation(0);
            filterRow.setGravity(16);
            horizontalScrollView.addView(filterRow, new FrameLayout.LayoutParams(-2, dp(34)));
            LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(-1, dp(34));
            layoutParams7.topMargin = dp(6);
            filterBox.addView(horizontalScrollView, layoutParams7);
            LinearLayout linearLayout5 = new LinearLayout(context);
            linearLayout5.setOrientation(1);
            linearLayout5.setPadding(0, dp(6), 0, 0);
            LinearLayout linearLayout6 = new LinearLayout(context);
            roleBox = linearLayout6;
            linearLayout6.setOrientation(1);
            roleBox.setBackground(neu(SURF_DARK, 18, false));
            roleBox.setPadding(dp(13), dp(11), dp(13), dp(11));
            linearLayout5.addView(roleBox, new LinearLayout.LayoutParams(-1, -2));
            linearLayout5.addView(new TextView(context), new LinearLayout.LayoutParams(-1, dp(6)));
            LinearLayout linearLayout7 = new LinearLayout(context);
            listBox = linearLayout7;
            linearLayout7.setOrientation(1);
            linearLayout5.addView(listBox, new LinearLayout.LayoutParams(-1, -2));
            ScrollView scrollView = new ScrollView(context);
            bodySv = scrollView;
            scrollView.setVerticalScrollBarEnabled(false);
            bodySv.setOverScrollMode(1);
            bodySv.addView(linearLayout5);
            try {
                DisplayMetrics displayMetrics = context.getResources().getDisplayMetrics();
                i = (int) ((((int) (displayMetrics.heightPixels / displayMetrics.density)) - 160) * 0.55f);
                if (i < 240) {
                    i = 240;
                }
                if (i > 420) {
                    i = 420;
                }
            } catch (Throwable unused6) {
                i = 340;
            }
            content.addView(bodySv, new LinearLayout.LayoutParams(-1, dp(i)));
            TextView textView6 = new TextView(context);
            shoutBtn = textView6;
            textView6.setText(shoutLabel());
            shoutBtn.setTextColor(-14326872);
            shoutBtn.setTextSize(sp(11.5f));
            shoutBtn.setTypeface(Typeface.DEFAULT_BOLD);
            shoutBtn.setGravity(17);
            shoutBtn.setBackground(neu(SURF_DARK, 14, false));
            LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(-1, dp(34));
            layoutParams8.topMargin = dp(6);
            content.addView(shoutBtn, layoutParams8);
            shoutBtn.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.8
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.openShoutPanel();
                }
            });
            foldBtn.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.9
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.openScalePanel();
                }
            });
            linearLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.FloatWin.10
                private float lx;
                private float ly;
                private boolean moved;

                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    WindowManager.LayoutParams layoutParams9 = (WindowManager.LayoutParams) FloatWin.root.getLayoutParams();
                    if (layoutParams9 == null) {
                        layoutParams9 = FloatWin.lp;
                    }
                    int actionMasked = motionEvent.getActionMasked();
                    if (actionMasked == 0) {
                        this.lx = motionEvent.getRawX();
                        this.ly = motionEvent.getRawY();
                        this.moved = false;
                        return true;
                    }
                    if (actionMasked == 1) {
                        if (!this.moved) {
                            FloatWin.toggle();
                        }
                        return true;
                    }
                    if (actionMasked != 2) {
                        return false;
                    }
                    int round = Math.round(motionEvent.getRawX() - this.lx);
                    int round2 = Math.round(motionEvent.getRawY() - this.ly);
                    if (!this.moved && (Math.abs(round) > 6 || Math.abs(round2) > 6)) {
                        this.moved = true;
                    }
                    if (this.moved) {
                        layoutParams9.x += round;
                        layoutParams9.y += round2;
                        try {
                            FloatWin.wm.updateViewLayout(FloatWin.root, layoutParams9);
                        } catch (Throwable unused7) {
                        }
                        this.lx = motionEvent.getRawX();
                        this.ly = motionEvent.getRawY();
                    }
                    return true;
                }
            });
            linearLayout.setClickable(true);
            WindowManager.LayoutParams layoutParams9 = new WindowManager.LayoutParams();
            lp = layoutParams9;
            layoutParams9.type = 2038;
            try {
                int i2 = appCtx.getResources().getDisplayMetrics().widthPixels;
            } catch (Throwable unused7) {
            }
            lp.width = -2;
            lp.height = -2;
            lp.gravity = 8388659;
            lp.flags = 8;
            lp.format = -3;
            lp.x = dp(24);
            lp.y = dp(110);
            root.setAlpha(0.0f);
            wm.addView(root, lp);
            root.animate().alpha(alphaPct / 100.0f).setDuration(200L).start();
            applyAlpha();
            applyScaleLive(UI_SCALE);
            final Handler handler = new Handler(Looper.getMainLooper());
            handler.post(new Runnable() { // from class: com.stzbmumu.helper.FloatWin.11
                @Override // java.lang.Runnable
                public void run() {
                    if (FloatWin.running) {
                        try {
                            FloatWin.tick();
                        } catch (Throwable unused8) {
                        }
                        handler.postDelayed(this, 500L);
                    }
                }
            });
        } catch (Throwable unused8) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void applyAlpha() {
        try {
            float f = alphaPct / 100.0f;
            FocusAwareLayout focusAwareLayout = root;
            if (focusAwareLayout != null) {
                focusAwareLayout.setAlpha(f);
            }
            View view = searchPanel;
            if (view != null) {
                view.setAlpha(f);
                View view2 = scalePanel;
                if (view2 != null) {
                    view2.setAlpha(f);
                }
            }
            View view3 = predPanel;
            if (view3 != null) {
                view3.setAlpha(f);
            }
            View view4 = shoutPanel;
            if (view4 != null) {
                view4.setAlpha(f);
            }
            TextView textView = alphaBtn;
            if (textView != null) {
                boolean z = alphaPct < 100;
                int i = -14326872;
                textView.setTextColor(z ? -1 : -14326872);
                TextView textView2 = alphaBtn;
                if (!z) {
                    i = SURF_DARK;
                }
                textView2.setBackground(neu(i, 11, false));
            }
        } catch (Throwable unused) {
        }
    }

    private static void loadAlpha() {
        try {
            int i = appCtx.getSharedPreferences(PREF, 0).getInt("alpha", 100);
            alphaPct = i;
            if (i < 20) {
                alphaPct = 20;
            }
            if (alphaPct > 100) {
                alphaPct = 100;
            }
        } catch (Throwable unused) {
            alphaPct = 100;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveAlpha() {
        try {
            appCtx.getSharedPreferences(PREF, 0).edit().putInt("alpha", alphaPct).apply();
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openAlphaPanel() {
        try {
            if (wm != null && appCtx != null) {
                if (alphaPanel != null) {
                    closeAlphaPanel();
                    return;
                }
                LinearLayout linearLayout = new LinearLayout(appCtx);
                linearLayout.setOrientation(1);
                linearLayout.setBackground(neu(SURF_LIGHT, 18, true));
                linearLayout.setPadding(dp(16), dp(13), dp(16), dp(13));
                LinearLayout linearLayout2 = new LinearLayout(appCtx);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                TextView textView = new TextView(appCtx);
                textView.setText("透明度");
                textView.setTextColor(ON_SURFACE);
                textView.setTextSize(sp(13.0f));
                textView.setTypeface(Typeface.create("sans-serif-medium", 1));
                linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                final TextView textView2 = new TextView(appCtx);
                textView2.setText(alphaPct + "%");
                textView2.setTextColor(-14326872);
                textView2.setTextSize(sp(13.0f));
                textView2.setTypeface(Typeface.DEFAULT_BOLD);
                linearLayout2.addView(textView2);
                linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
                SeekBar seekBar = new SeekBar(appCtx);
                seekBar.setMax(80);
                seekBar.setProgress(alphaPct - 20);
                seekBar.setPadding(dp(2), dp(12), dp(2), dp(4));
                seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.stzbmumu.helper.FloatWin.12
                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStartTrackingTouch(SeekBar seekBar2) {
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onProgressChanged(SeekBar seekBar2, int i, boolean z) {
                        FloatWin.alphaPct = i + 20;
                        textView2.setText(FloatWin.alphaPct + "%");
                        FloatWin.applyAlpha();
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStopTrackingTouch(SeekBar seekBar2) {
                        FloatWin.saveAlpha();
                    }
                });
                linearLayout.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
                LinearLayout linearLayout3 = new LinearLayout(appCtx);
                linearLayout3.setOrientation(0);
                TextView textView3 = new TextView(appCtx);
                textView3.setText("20%");
                textView3.setTextColor(ON_VARIANT);
                textView3.setTextSize(sp(9.5f));
                TextView textView4 = new TextView(appCtx);
                textView4.setText("100%");
                textView4.setTextColor(ON_VARIANT);
                textView4.setTextSize(sp(9.5f));
                textView4.setGravity(8388613);
                linearLayout3.addView(textView3, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                linearLayout3.addView(textView4, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                linearLayout.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
                TextView textView5 = new TextView(appCtx);
                textView5.setText("完成");
                textView5.setTextColor(-1);
                textView5.setTextSize(sp(12.0f));
                textView5.setTypeface(Typeface.create("sans-serif-medium", 1));
                textView5.setGravity(17);
                textView5.setBackground(neu(-14326872, 12, false));
                textView5.setPadding(0, dp(8), 0, dp(8));
                textView5.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.13
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        FloatWin.closeAlphaPanel();
                        FloatWin.saveAlpha();
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = dp(11);
                linearLayout.addView(textView5, layoutParams);
                WindowManager.LayoutParams layoutParams2 = new WindowManager.LayoutParams();
                layoutParams2.type = 2038;
                layoutParams2.width = dp(268);
                layoutParams2.height = -2;
                layoutParams2.gravity = 8388659;
                layoutParams2.flags = 8;
                layoutParams2.format = -3;
                int i = lp.x;
                int i2 = lp.y;
                try {
                    WindowManager.LayoutParams layoutParams3 = (WindowManager.LayoutParams) root.getLayoutParams();
                    if (layoutParams3 != null) {
                        i = layoutParams3.x;
                        i2 = layoutParams3.y;
                    }
                } catch (Throwable unused) {
                }
                int dp = dp(268);
                int dp2 = dp(BASE_W_DP);
                try {
                    FocusAwareLayout focusAwareLayout = root;
                    if (focusAwareLayout != null && focusAwareLayout.getWidth() > 0) {
                        dp2 = root.getWidth();
                    }
                } catch (Throwable unused2) {
                }
                layoutParams2.x = i + Math.max(0, (dp2 - dp) / 2);
                layoutParams2.y = i2 + dp(72);
                try {
                    DisplayMetrics displayMetrics = appCtx.getResources().getDisplayMetrics();
                    int dp3 = displayMetrics.heightPixels - dp(230);
                    if (layoutParams2.y > dp3) {
                        layoutParams2.y = Math.max(0, dp3);
                    }
                    if (layoutParams2.x + dp > displayMetrics.widthPixels) {
                        layoutParams2.x = Math.max(0, displayMetrics.widthPixels - dp);
                    }
                } catch (Throwable unused3) {
                }
                alphaPanel = linearLayout;
                wm.addView(linearLayout, layoutParams2);
            }
        } catch (Throwable unused4) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeAlphaPanel() {
        WindowManager windowManager;
        try {
            View view = alphaPanel;
            if (view != null && (windowManager = wm) != null) {
                windowManager.removeView(view);
            }
        } catch (Throwable unused) {
        }
        alphaPanel = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void minimize() {
        EditText editText;
        try {
            if (root != null && wm != null) {
                closePredPanel();
                closeShoutPanel();
                closeScalePanel();
                closeAlphaPanel();
                try {
                    InputMethodManager inputMethodManager = (InputMethodManager) appCtx.getSystemService("input_method");
                    if (inputMethodManager != null && (editText = searchBox) != null) {
                        inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                    }
                } catch (Throwable unused) {
                }
                WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) root.getLayoutParams();
                int i = layoutParams != null ? layoutParams.x : lp.x;
                if (layoutParams == null) {
                    layoutParams = lp;
                }
                int i2 = layoutParams.y;
                int dp = dp(46);
                LinearLayout linearLayout = new LinearLayout(appCtx);
                miniView = linearLayout;
                linearLayout.setOrientation(1);
                miniView.setGravity(17);
                miniView.setBackground(neu(SURF_LIGHT, 14, true));
                TextView textView = new TextView(appCtx);
                textView.setText("率");
                textView.setTextColor(-14326872);
                textView.setTextSize(sp(17.0f));
                textView.setTypeface(Typeface.create("sans-serif-medium", 1));
                textView.setGravity(17);
                miniView.addView(textView);
                final WindowManager.LayoutParams layoutParams2 = new WindowManager.LayoutParams();
                layoutParams2.type = 2038;
                layoutParams2.width = dp;
                layoutParams2.height = dp;
                layoutParams2.gravity = 8388659;
                layoutParams2.flags = 8;
                layoutParams2.format = -3;
                layoutParams2.x = i;
                layoutParams2.y = i2;
                wm.removeView(root);
                wm.addView(miniView, layoutParams2);
                miniView.setAlpha(SCALE_MAX);
                miniView.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.FloatWin.14
                    private float lx;
                    private float ly;
                    private boolean moved;

                    @Override // android.view.View.OnTouchListener
                    public boolean onTouch(View view, MotionEvent motionEvent) {
                        int actionMasked = motionEvent.getActionMasked();
                        if (actionMasked == 0) {
                            this.lx = motionEvent.getRawX();
                            this.ly = motionEvent.getRawY();
                            this.moved = false;
                            return true;
                        }
                        if (actionMasked == 1) {
                            if (!this.moved) {
                                FloatWin.restore();
                            }
                            return true;
                        }
                        if (actionMasked != 2) {
                            return false;
                        }
                        int round = Math.round(motionEvent.getRawX() - this.lx);
                        int round2 = Math.round(motionEvent.getRawY() - this.ly);
                        if (!this.moved && (Math.abs(round) > 6 || Math.abs(round2) > 6)) {
                            this.moved = true;
                        }
                        if (this.moved) {
                            layoutParams2.x += round;
                            layoutParams2.y += round2;
                            try {
                                FloatWin.wm.updateViewLayout(FloatWin.miniView, layoutParams2);
                            } catch (Throwable unused2) {
                            }
                            this.lx = motionEvent.getRawX();
                            this.ly = motionEvent.getRawY();
                        }
                        return true;
                    }
                });
                miniView.setClickable(true);
            }
        } catch (Throwable unused2) {
        }
    }

    private static final class Act {
        long arrive;
        long depart;
        long fromW;
        String name;
        long pid;
        long toW;
        String troops;
        long type;

        private Act() {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void restore() {
        EditText editText;
        try {
            LinearLayout linearLayout = miniView;
            if (linearLayout != null && root != null && wm != null) {
                WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) linearLayout.getLayoutParams();
                int i = layoutParams != null ? layoutParams.x : lp.x;
                if (layoutParams == null) {
                    layoutParams = lp;
                }
                int i2 = layoutParams.y;
                wm.removeView(miniView);
                miniView = null;
                lp.x = i;
                lp.y = i2;
                lp.flags = 8;
                wm.addView(root, lp);
                root.setAlpha(alphaPct / 100.0f);
                LinearLayout linearLayout2 = miniView;
                if (linearLayout2 != null) {
                    linearLayout2.setAlpha(SCALE_MAX);
                }
                InputMethodManager inputMethodManager = (InputMethodManager) appCtx.getSystemService("input_method");
                if (inputMethodManager == null || (editText = searchBox) == null) {
                    return;
                }
                inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
            }
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void setWinFocusable(boolean z) {
        FocusAwareLayout focusAwareLayout = root;
        if (focusAwareLayout == null || wm == null) {
            return;
        }
        try {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) focusAwareLayout.getLayoutParams();
            if (layoutParams == null) {
                return;
            }
            if (z) {
                layoutParams.flags &= -9;
                layoutParams.flags |= 32;
            } else {
                layoutParams.flags |= 8;
                layoutParams.flags &= -33;
            }
            layoutParams.softInputMode = 48;
            wm.updateViewLayout(root, layoutParams);
        } catch (Throwable unused) {
        }
    }

    private static String parseAct18(List<?> list) {
        Object obj;
        List list2;
        if (list == null || list.size() <= 18 || (obj = list.get(18)) == null) {
            return "";
        }
        if (obj instanceof List) {
            list2 = (List) obj;
        } else {
            String trim = String.valueOf(obj).trim();
            if (trim.length() >= 20 && trim.startsWith("[")) {
                String substring = trim.substring(1, trim.length() - 1);
                ArrayList arrayList = new ArrayList();
                StringBuilder sb = new StringBuilder();
                boolean z = false;
                for (int i = 0; i < substring.length(); i++) {
                    char charAt = substring.charAt(i);
                    if (charAt == '\"') {
                        z = !z;
                    } else if (charAt == ',' && !z) {
                        arrayList.add(sb.toString().trim());
                        sb.setLength(0);
                    } else {
                        sb.append(charAt);
                    }
                }
                arrayList.add(sb.toString().trim());
                list2 = arrayList;
            }
            return "";
        }
        if (list2 != null && list2.size() >= 14) {
            try {
                String trim2 = String.valueOf(list2.get(13)).trim();
                String trim3 = String.valueOf(list2.get(11)).trim();
                String trim4 = String.valueOf(list2.get(9)).trim();
                if (trim2.matches("\\d{3,8}") && trim3.matches("\\d{3,8}") && trim4.matches("\\d{3,8}") && !"0".equals(trim2) && !"0".equals(trim3) && !"0".equals(trim4)) {
                    return trim2 + "," + trim3 + "," + trim4;
                }
            } catch (Throwable unused) {
            }
        }
        return "";
    }

    public static void dumpActDetail() {
        StringBuilder sb = new StringBuilder();
        try {
            Store store = Store.get();
            if (store == null) {
                sb.append("Store 未初始化\n");
            } else {
                Set actKeys = store.actKeys();
                sb.append("=== 部队行动记录 共 ");
                sb.append(actKeys == null ? 0 : actKeys.size());
                sb.append(" 条 ===\n\n");
                if (actKeys != null) {
                    Iterator it = actKeys.iterator();
                    int i = 0;
                    while (true) {
                        if (!it.hasNext()) {
                            break;
                        }
                        Long l = (Long) it.next();
                        if (l != null) {
                            long longValue = l.longValue();
                            Object actOf = store.actOf(longValue);
                            sb.append("──── 第 ");
                            i++;
                            sb.append(i);
                            sb.append(" 条  actKey=");
                            sb.append(longValue);
                            sb.append("\n");
                            if (actOf instanceof List) {
                                List list = (List) actOf;
                                sb.append("  [act] ");
                                sb.append(list.size());
                                sb.append(" 项\n");
                                for (int i2 = 0; i2 < list.size(); i2++) {
                                    sb.append("    [");
                                    sb.append(i2);
                                    sb.append("] ");
                                    sb.append(String.valueOf(list.get(i2)));
                                    sb.append("\n");
                                }
                                try {
                                    Object obj = list.size() > 1 ? list.get(1) : null;
                                    long longValue2 = obj instanceof Number ? ((Number) obj).longValue() : 0L;
                                    if (longValue2 > 0) {
                                        Object armyOf = store.armyOf(longValue2);
                                        if (armyOf instanceof List) {
                                            List list2 = (List) armyOf;
                                            sb.append("  [army] id=");
                                            sb.append(longValue2);
                                            sb.append("  ");
                                            sb.append(list2.size());
                                            sb.append(" 项\n");
                                            for (int i3 = 0; i3 < list2.size(); i3++) {
                                                sb.append("    [");
                                                sb.append(i3);
                                                sb.append("] ");
                                                sb.append(String.valueOf(list2.get(i3)));
                                                sb.append("\n");
                                            }
                                        }
                                    }
                                } catch (Throwable th) {
                                    sb.append("  [army] 读取失败 ");
                                    sb.append(th);
                                    sb.append("\n");
                                }
                            } else {
                                sb.append("  actOf 返回 ");
                                sb.append(actOf);
                                sb.append("\n");
                            }
                            sb.append("\n");
                            if (i >= 12) {
                                sb.append("...(只列前 12 条)\n");
                                break;
                            }
                        }
                    }
                }
            }
            writeText("act_detail.txt", sb.toString());
        } catch (Throwable th2) {
            try {
                writeText("act_detail.txt", "异常: " + String.valueOf(th2));
            } catch (Throwable unused) {
            }
        }
    }

    private static void writeText(String str, String str2) {
        FileOutputStream fileOutputStream = null;
        try {
            try {
                FileOutputStream fileOutputStream2 = new FileOutputStream(new File(dir(), str), false);
                try {
                    fileOutputStream2.write(str2.getBytes("UTF-8"));
                    fileOutputStream2.flush();
                    fileOutputStream2.close();
                } catch (Throwable unused) {
                    fileOutputStream = fileOutputStream2;
                    if (fileOutputStream != null) {
                        fileOutputStream.close();
                    }
                }
            } catch (Throwable unused2) {
            }
        } catch (Throwable unused3) {
        }
    }

    private static View wrapScaled(View view, int i) {
        int i2 = (int) ((i * UI_SCALE) + SCALE_MIN);
        if (i2 < dp(60)) {
            i2 = dp(60);
        }
        view.measure(View.MeasureSpec.makeMeasureSpec(i, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
        int measuredHeight = view.getMeasuredHeight();
        if (measuredHeight < dp(40)) {
            measuredHeight = dp(40);
        }
        int i3 = (int) ((measuredHeight * UI_SCALE) + SCALE_MIN);
        if (i3 < dp(40)) {
            i3 = dp(40);
        }
        view.setPivotX(0.0f);
        view.setPivotY(0.0f);
        view.setScaleX(UI_SCALE);
        view.setScaleY(UI_SCALE);
        FrameLayout frameLayout = new FrameLayout(appCtx);
        frameLayout.addView(view, new FrameLayout.LayoutParams(i, measuredHeight));
        FrameLayout frameLayout2 = new FrameLayout(appCtx);
        frameLayout2.addView(frameLayout, new FrameLayout.LayoutParams(i2, i3));
        return frameLayout2;
    }

    private static String shoutLabel() {
        int i;
        try {
            i = ShoutLog.count();
        } catch (Throwable unused) {
            i = 0;
        }
        if (i <= 0) {
            return "叫阵";
        }
        return "叫阵 " + i;
    }

    private static void refreshShoutBtn() {
        try {
            TextView textView = shoutBtn;
            if (textView != null) {
                textView.setText(shoutLabel());
            }
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeShoutPanel() {
        View view = shoutPanel;
        if (view == null) {
            return;
        }
        WindowManager windowManager = wm;
        if (windowManager != null) {
            try {
                windowManager.removeView(view);
            } catch (Throwable unused) {
            }
        }
        shoutPanel = null;
        shoutListBox = null;
        shoutCountTv = null;
        shoutTabsBox = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openShoutPanel() {
        if (appCtx == null || wm == null || root == null) {
            return;
        }
        try {
            ShoutLog.ensureLoaded();
        } catch (Throwable unused) {
        }
        closeShoutPanel();
        Context context = appCtx;
        int[] calcShoutBox = calcShoutBox();
        int dp = ((int) (calcShoutBox[2] / UI_SCALE)) - dp(92);
        if (dp < dp(90)) {
            dp = dp(90);
        }
        LinearLayout linearLayout = new LinearLayout(context);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(12), dp(10), dp(12), dp(10));
        linearLayout.setBackground(neu(SURFACE, 18, true));
        LinearLayout linearLayout2 = new LinearLayout(context);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(context);
        textView.setText("叫阵");
        textView.setTextColor(ON_SURFACE);
        textView.setTextSize(sp(13.0f));
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
        TextView textView2 = new TextView(context);
        shoutCountTv = textView2;
        textView2.setTextColor(ON_VARIANT);
        shoutCountTv.setTextSize(sp(10.5f));
        linearLayout2.addView(shoutCountTv, new LinearLayout.LayoutParams(-2, -2));
        TextView textView3 = new TextView(context);
        textView3.setText("✕");
        textView3.setTextColor(ON_VARIANT);
        textView3.setTextSize(sp(11.0f));
        textView3.setGravity(17);
        textView3.setBackground(neu(SURF_DARK, 11, false));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(26), dp(26));
        layoutParams.leftMargin = dp(8);
        linearLayout2.addView(textView3, layoutParams);
        textView3.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.15
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                FloatWin.closeShoutPanel();
            }
        });
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(context);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayout3 = new LinearLayout(context);
        linearLayout3.setOrientation(0);
        horizontalScrollView.addView(linearLayout3, new FrameLayout.LayoutParams(-2, -2));
        linearLayout.addView(horizontalScrollView, new LinearLayout.LayoutParams(-1, -2));
        ScrollView scrollView = new ScrollView(context);
        scrollView.setVerticalScrollBarEnabled(false);
        LinearLayout linearLayout4 = new LinearLayout(context);
        shoutListBox = linearLayout4;
        linearLayout4.setOrientation(1);
        scrollView.addView(shoutListBox, new FrameLayout.LayoutParams(-1, -2));
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, dp);
        layoutParams2.topMargin = dp(6);
        linearLayout.addView(scrollView, layoutParams2);
        shoutTabsBox = linearLayout3;
        try {
            shoutUnions = ShoutLog.unions();
        } catch (Throwable unused2) {
        }
        if (shoutUnions == null) {
            shoutUnions = new ArrayList();
        }
        refreshShoutTabs();
        fillShoutList();
        View wrapScaled = wrapScaled(linearLayout, dp(BASE_W_DP));
        shoutPanel = wrapScaled;
        try {
            WindowManager.LayoutParams layoutParams3 = new WindowManager.LayoutParams();
            layoutParams3.type = 2038;
            layoutParams3.format = -3;
            layoutParams3.flags = 8;
            layoutParams3.width = -2;
            layoutParams3.height = Math.max(dp(120), calcShoutBox[2]);
            layoutParams3.gravity = 8388659;
            layoutParams3.x = calcShoutBox[0];
            layoutParams3.y = calcShoutBox[1];
            wm.addView(wrapScaled, layoutParams3);
            applyAlpha();
        } catch (Throwable unused3) {
            shoutPanel = null;
        }
    }

    private static int[] calcShoutBox() {
        int i;
        int i2;
        int i3;
        int i4 = 1080;
        try {
            DisplayMetrics displayMetrics = appCtx.getResources().getDisplayMetrics();
            i4 = displayMetrics.widthPixels;
            i = displayMetrics.heightPixels;
        } catch (Throwable unused) {
            i = 1920;
        }
        int dp = dp(BASE_W_DP);
        int dp2 = dp(320);
        try {
            WindowManager.LayoutParams layoutParams = (WindowManager.LayoutParams) root.getLayoutParams();
            if (layoutParams != null) {
                i3 = layoutParams.x;
                try {
                    i2 = layoutParams.y;
                } catch (Throwable unused2) {
                    i2 = 120;
                }
            } else {
                i2 = 120;
                i3 = 12;
            }
            try {
                int height = root.getHeight();
                if (height <= 0) {
                    height = root.getMeasuredHeight();
                }
                if (height > 0) {
                    dp2 = height;
                }
                int width = root.getWidth();
                if (width > 0) {
                    dp = width;
                }
            } catch (Throwable unused3) {
            }
        } catch (Throwable unused4) {
            i2 = 120;
            i3 = 12;
        }
        if (i3 < 0) {
            i3 = 12;
        }
        int i5 = i2 >= 0 ? i2 : 12;
        int dp3 = dp(8);
        int dp4 = (int) ((dp(BASE_W_DP) * UI_SCALE) + SCALE_MIN);
        int dp5 = dp(180);
        int dp6 = dp(300);
        if (expanded) {
            int i6 = dp + i3;
            int i7 = (i4 - i6) - dp3;
            boolean z = i3 - dp3 >= dp4;
            if (i7 >= dp4) {
                return new int[]{i6 + dp3, i5, Math.min(dp6, Math.max(dp5, (i - i5) - (dp3 * 2)))};
            }
            if (z) {
                return new int[]{(i3 - dp4) - dp3, i5, Math.min(dp6, Math.max(dp5, (i - i5) - (dp3 * 2)))};
            }
        }
        int i8 = dp2 + i5 + dp3;
        int i9 = (i - i8) - dp3;
        if (i9 >= dp5) {
            return new int[]{i3, i8, Math.min(dp6, i9)};
        }
        int i10 = i5 - (dp3 * 2);
        if (i10 >= dp5) {
            int min = Math.min(dp6, i10);
            return new int[]{i3, Math.max(dp3, (i5 - dp3) - min), min};
        }
        int max = Math.max(dp(120), i9);
        return new int[]{i3, Math.max(dp3, (i - dp3) - max), max};
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshShoutTabs() {
        Context context;
        int i;
        LinearLayout linearLayout = shoutTabsBox;
        if (linearLayout == null || (context = appCtx) == null) {
            return;
        }
        linearLayout.removeAllViews();
        ArrayList arrayList = new ArrayList();
        arrayList.add("");
        List<String> list = shoutUnions;
        if (list != null) {
            arrayList.addAll(list);
        }
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            final String str = (String) arrayList.get(i2);
            String str2 = str.length() == 0 ? "全部" : str;
            try {
                i = str.length() == 0 ? ShoutLog.count() : ShoutLog.countOf(str);
            } catch (Throwable unused) {
                i = 0;
            }
            TextView textView = new TextView(context);
            if (i > 0) {
                str2 = str2 + " " + i;
            }
            textView.setText(str2);
            boolean equals = str.equals(shoutUnionSel);
            textView.setTextColor(equals ? -1 : ON_VARIANT);
            textView.setTextSize(sp(10.5f));
            textView.setTypeface(Typeface.DEFAULT_BOLD);
            textView.setGravity(17);
            textView.setPadding(dp(10), dp(5), dp(10), dp(5));
            textView.setBackground(neu(equals ? -14326872 : SURF_DARK, 12, false));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(26));
            layoutParams.rightMargin = dp(6);
            shoutTabsBox.addView(textView, layoutParams);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.16
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (str.equals(FloatWin.shoutUnionSel)) {
                        return;
                    }
                    FloatWin.shoutUnionSel = str;
                    FloatWin.refreshShoutTabs();
                    FloatWin.fillShoutList();
                }
            });
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void fillShoutList() {
        Context context;
        char c;
        LinearLayout linearLayout = shoutListBox;
        if (linearLayout == null || (context = appCtx) == null) {
            return;
        }
        linearLayout.removeAllViews();
        List<ShoutLog.Shout> list = null;
        try {
            String str = shoutUnionSel;
            if (str.length() == 0) {
                str = null;
            }
            list = ShoutLog.byUnion(str, 200);
        } catch (Throwable unused) {
        }
        if (list == null) {
            list = new ArrayList<>();
        }
        TextView textView = shoutCountTv;
        if (textView != null) {
            textView.setText(list.size() + " 条");
        }
        int i = 16;
        char c2 = 65535;
        if (list.isEmpty()) {
            TextView textView2 = new TextView(context);
            textView2.setText("还没有抓到叫阵弹幕");
            textView2.setTextColor(ON_VARIANT);
            textView2.setTextSize(sp(10.5f));
            textView2.setGravity(17);
            textView2.setPadding(0, dp(16), 0, dp(16));
            shoutListBox.addView(textView2, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US);
        int i2 = 0;
        while (i2 < list.size()) {
            ShoutLog.Shout shout = list.get(i2);
            if (shout == null) {
                c = c2;
            } else {
                LinearLayout linearLayout2 = new LinearLayout(context);
                linearLayout2.setOrientation(1);
                linearLayout2.setPadding(dp(10), dp(7), dp(10), dp(7));
                linearLayout2.setBackground(neu(SURF_LIGHT, 12, false));
                LinearLayout linearLayout3 = new LinearLayout(context);
                linearLayout3.setOrientation(0);
                linearLayout3.setGravity(i);
                TextView textView3 = new TextView(context);
                textView3.setText(shout.unionKey());
                textView3.setTextColor(TERTIARY);
                textView3.setTextSize(sp(9.5f));
                textView3.setTypeface(Typeface.DEFAULT_BOLD);
                textView3.setPadding(dp(5), dp(1), dp(5), dp(1));
                textView3.setBackground(neu(SURF_DARK, 8, false));
                linearLayout3.addView(textView3, new LinearLayout.LayoutParams(-2, -2));
                TextView textView4 = new TextView(context);
                textView4.setText(shout.name);
                textView4.setTextColor(-14326872);
                textView4.setTextSize(sp(11.0f));
                textView4.setTypeface(Typeface.DEFAULT_BOLD);
                textView4.setSingleLine(true);
                textView4.setEllipsize(TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, SCALE_MAX);
                layoutParams.leftMargin = dp(6);
                linearLayout3.addView(textView4, layoutParams);
                TextView textView5 = new TextView(context);
                try {
                    textView5.setText(simpleDateFormat.format(new Date(shout.sec * 1000)));
                } catch (Throwable unused2) {
                    textView5.setText("");
                }
                textView5.setTextColor(ON_VARIANT);
                textView5.setTextSize(sp(8.5f));
                textView5.setSingleLine(true);
                textView5.setMinWidth(0);
                linearLayout3.addView(textView5, new LinearLayout.LayoutParams(-2, -2));
                linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(-1, -2));
                TextView textView6 = new TextView(context);
                textView6.setText(shout.text);
                textView6.setTextColor(SHOUT_TEXT);
                textView6.setTextSize(sp(11.5f));
                textView6.setLineSpacing(dp(3), SCALE_MAX);
                c = 65535;
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams2.topMargin = dp(3);
                linearLayout2.addView(textView6, layoutParams2);
                LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(-1, -2);
                layoutParams3.bottomMargin = dp(5);
                shoutListBox.addView(linearLayout2, layoutParams3);
            }
            i2++;
            c2 = c;
            i = 16;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closePredPanel() {
        View view = predPanel;
        if (view == null) {
            curPredName = null;
            return;
        }
        WindowManager windowManager = wm;
        if (windowManager != null) {
            try {
                windowManager.removeView(view);
            } catch (Throwable unused) {
            }
        }
        predPanel = null;
        curPredName = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Can't wrap try/catch for region: R(27:5|(4:(3:89|90|(2:94|(24:96|(4:83|84|85|86)|11|12|13|14|15|(2:17|18)|20|(3:22|(1:24)(2:66|(1:68)(2:69|(1:71)(1:72)))|25)(2:(1:74)(2:76|(1:78)(1:79))|75)|26|(4:29|(2:31|32)(1:34)|33|27)|35|36|37|38|(6:55|56|(3:58|59|60)|63|59|60)(1:40)|41|42|(1:44)|46|47|48|49)))|47|48|49)|7|(1:9)|83|84|85|86|11|12|13|14|15|(0)|20|(0)(0)|26|(1:27)|35|36|37|38|(0)(0)|41|42|(0)|46) */
    /* JADX WARN: Can't wrap try/catch for region: R(30:5|(3:89|90|(2:94|(24:96|(4:83|84|85|86)|11|12|13|14|15|(2:17|18)|20|(3:22|(1:24)(2:66|(1:68)(2:69|(1:71)(1:72)))|25)(2:(1:74)(2:76|(1:78)(1:79))|75)|26|(4:29|(2:31|32)(1:34)|33|27)|35|36|37|38|(6:55|56|(3:58|59|60)|63|59|60)(1:40)|41|42|(1:44)|46|47|48|49)))|7|(1:9)|83|84|85|86|11|12|13|14|15|(0)|20|(0)(0)|26|(1:27)|35|36|37|38|(0)(0)|41|42|(0)|46|47|48|49) */
    /* JADX WARN: Code restructure failed: missing block: B:65:0x02a6, code lost:
    
        r1 = r21;
     */
    /* JADX WARN: Code restructure failed: missing block: B:88:0x004f, code lost:
    
        r1 = new java.util.ArrayList<>();
     */
    /* JADX WARN: Removed duplicated region for block: B:17:0x00d8 A[Catch: all -> 0x00ea, TRY_LEAVE, TryCatch #5 {all -> 0x00ea, blocks: (B:15:0x00ce, B:17:0x00d8), top: B:14:0x00ce }] */
    /* JADX WARN: Removed duplicated region for block: B:22:0x00f0  */
    /* JADX WARN: Removed duplicated region for block: B:29:0x0190  */
    /* JADX WARN: Removed duplicated region for block: B:40:0x0294  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x02a1 A[Catch: all -> 0x02a8, TRY_LEAVE, TryCatch #2 {all -> 0x02a8, blocks: (B:42:0x0296, B:44:0x02a1), top: B:41:0x0296 }] */
    /* JADX WARN: Removed duplicated region for block: B:55:0x027b A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /* JADX WARN: Removed duplicated region for block: B:73:0x011e  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public static void showPredictPanel(java.lang.String r17, java.lang.String r18, java.lang.String r19, java.lang.String r20, int r21, int r22) {
        /*
            Method dump skipped, instructions count: 701
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.FloatWin.showPredictPanel(java.lang.String, java.lang.String, java.lang.String, java.lang.String, int, int):void");
    }

    private static View buildGuessCard(Predictor.Guess guess, int i, int i2) {
        String str;
        String str2;
        LinearLayout linearLayout = new LinearLayout(appCtx);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(9), dp(8), dp(9), dp(8));
        linearLayout.setBackground(neu(SURF_DARK, 12, false));
        TextView textView = new TextView(appCtx);
        if (guess.tyMatch == 3) {
            str = "精确命中";
        } else if (guess.tyMatch == 2 && i2 == 1 && guess.pct >= 95) {
            str = "确定";
        } else if (guess.tyMatch == 2) {
            str = guess.pct + "%";
        } else if (guess.pct >= 60) {
            str = guess.pct + "%";
        } else if (guess.pct >= 30) {
            str = "约" + guess.pct + "%";
        } else {
            str = "?" + guess.pct + "%";
        }
        String str3 = "";
        if (guess.tyMatch == 3) {
            str2 = " ✔";
        } else if (guess.tyMatch == 2) {
            str2 = " ⚡";
        } else {
            str2 = guess.tyMatch == 1 ? " ~" : "";
        }
        if (guess.latest) {
            str3 = "  【最新】";
        } else if (guess.conflict != null && guess.conflict.length() > 0) {
            str3 = "  【旧配置】";
        }
        textView.setText("#" + i + "  " + str + str2 + "  出战" + guess.games + str3);
        int i3 = guess.tyMatch >= 2 ? TERTIARY : guess.tyMatch == 1 ? -14326872 : -9735552;
        if (guess.latest) {
            i3 = -16742021;
        } else if (str3.length() > 0) {
            i3 = -6643546;
        }
        textView.setTextColor(i3);
        textView.setTextSize(sp(9.5f));
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setSingleLine(true);
        linearLayout.addView(textView);
        if (guess.conflict != null && guess.conflict.length() > 0) {
            TextView textView2 = new TextView(appCtx);
            textView2.setText(guess.conflict);
            textView2.setTextColor(-6643546);
            textView2.setTextSize(sp(8.0f));
            textView2.setSingleLine(true);
            textView2.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout.addView(textView2);
        }
        if (guess.latest) {
            GradientDrawable gradientDrawable = new GradientDrawable();
            gradientDrawable.setColor(SURF_DARK);
            gradientDrawable.setCornerRadius(dp(12));
            gradientDrawable.setStroke(dp(1), -16742021);
            linearLayout.setBackground(gradientDrawable);
        }
        JSONArray jSONArray = guess.team;
        if (jSONArray != null) {
            for (int i4 = 0; i4 < jSONArray.length(); i4++) {
                JSONObject optJSONObject = jSONArray.optJSONObject(i4);
                if (optJSONObject != null) {
                    linearLayout.addView(buildHeroRow(optJSONObject), new LinearLayout.LayoutParams(-1, -2));
                }
            }
        }
        return linearLayout;
    }

    private static View buildHeroRow(JSONObject jSONObject) {
        LinearLayout linearLayout = new LinearLayout(appCtx);
        linearLayout.setOrientation(0);
        linearLayout.setPadding(0, dp(5), 0, 0);
        ImageView imageView = new ImageView(appCtx);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        try {
            String optString = jSONObject.optString("ic", "");
            if (optString.length() == 0) {
                optString = jSONObject.optString("id", "");
            }
            String avatarOf = ReportExport.avatarOf(optString, jSONObject.optString("id", ""));
            if (avatarOf != null && avatarOf.length() > 0) {
                byte[] decode = Base64.decode(avatarOf.substring(avatarOf.indexOf(44) + 1), 0);
                imageView.setImageBitmap(BitmapFactory.decodeByteArray(decode, 0, decode.length));
            }
        } catch (Throwable unused) {
        }
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(-14012614);
        gradientDrawable.setCornerRadius(dp(6));
        imageView.setBackground(gradientDrawable);
        linearLayout.addView(imageView, new LinearLayout.LayoutParams(dp(32), dp(32)));
        LinearLayout linearLayout2 = new LinearLayout(appCtx);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(7), 0, 0, 0);
        SpannableStringBuilder spannableStringBuilder = new SpannableStringBuilder();
        spannableStringBuilder.append((CharSequence) jSONObject.optString("n", "?"));
        spannableStringBuilder.length();
        int optInt = jSONObject.optInt("red", 0);
        if (optInt > 0) {
            spannableStringBuilder.append((CharSequence) "  ");
            int length = spannableStringBuilder.length();
            for (int i = 0; i < optInt; i++) {
                spannableStringBuilder.append((CharSequence) "★");
            }
            spannableStringBuilder.setSpan(new ForegroundColorSpan(-2937041), length, spannableStringBuilder.length(), 33);
        }
        int optInt2 = jSONObject.optInt("lv", 0);
        spannableStringBuilder.append((CharSequence) "  ");
        int length2 = spannableStringBuilder.length();
        spannableStringBuilder.append((CharSequence) (optInt2 > 0 ? "Lv" + optInt2 : "Lv—"));
        spannableStringBuilder.setSpan(new ForegroundColorSpan(-9735552), length2, spannableStringBuilder.length(), 33);
        TextView textView = new TextView(appCtx);
        textView.setText(spannableStringBuilder);
        textView.setTextSize(sp(10.0f));
        textView.setSingleLine(true);
        linearLayout2.addView(textView);
        String optString2 = jSONObject.optString("ty", "");
        if (optString2.length() > 0) {
            TextView textView2 = new TextView(appCtx);
            textView2.setText(optString2);
            textView2.setTextColor(-11890732);
            textView2.setTextSize(sp(8.5f));
            textView2.setSingleLine(true);
            linearLayout2.addView(textView2);
        }
        String optString3 = jSONObject.optString("gn", "");
        String optString4 = jSONObject.optString("fn", "");
        if (optString3.length() > 0 || optString4.length() > 0) {
            TextView textView3 = new TextView(appCtx);
            StringBuilder sb = new StringBuilder();
            if (optString3.length() > 0) {
                sb.append(optString3);
                int optInt3 = jSONObject.optInt("gl", 0);
                if (optInt3 > 0) {
                    sb.append("+");
                    sb.append(optInt3);
                }
            }
            if (optString4.length() > 0) {
                if (sb.length() > 0) {
                    sb.append("   ");
                }
                sb.append(optString4);
                String featVal = Predictor.featVal(optString4, jSONObject.optInt("fq", 0), jSONObject.optInt("fa", 0));
                if (featVal != null) {
                    sb.append(" ");
                    sb.append(featVal);
                }
            }
            textView3.setText(sb.toString());
            textView3.setTextColor(-2937041);
            textView3.setTextSize(sp(8.5f));
            textView3.setSingleLine(true);
            textView3.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView3);
        }
        String optString5 = jSONObject.optString("id", "");
        if (ReportExport.isSoldier(optString5)) {
            String mainSkillOfSoldier = ReportExport.mainSkillOfSoldier(optString5);
            TextView textView4 = new TextView(appCtx);
            textView4.setText(mainSkillOfSoldier.length() > 0 ? "主战法：" + mainSkillOfSoldier : "主战法：未知");
            textView4.setTextColor(-4959479);
            textView4.setTextSize(sp(8.5f));
            textView4.setSingleLine(true);
            textView4.setEllipsize(TextUtils.TruncateAt.END);
            linearLayout2.addView(textView4);
        }
        TextView textView5 = new TextView(appCtx);
        JSONArray optJSONArray = jSONObject.optJSONArray("sk");
        StringBuilder sb2 = new StringBuilder();
        if (optJSONArray != null) {
            for (int i2 = 0; i2 < optJSONArray.length(); i2++) {
                if (sb2.length() > 0) {
                    sb2.append(" / ");
                }
                sb2.append(optJSONArray.optString(i2, ""));
            }
        }
        textView5.setText(sb2.length() > 0 ? sb2.toString() : "无携带战法");
        textView5.setTextColor(-8708190);
        textView5.setTextSize(sp(9.0f));
        textView5.setSingleLine(true);
        textView5.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout2.addView(textView5);
        linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
        return linearLayout;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void applyScaleLive(float f) {
        if (f < SCALE_MIN) {
            f = 0.5f;
        }
        if (f > SCALE_MAX) {
            f = 1.0f;
        }
        UI_SCALE = f;
        try {
            LinearLayout linearLayout = content;
            if (linearLayout != null) {
                linearLayout.setPivotX(0.0f);
                content.setPivotY(0.0f);
                content.setScaleX(f);
                content.setScaleY(f);
            }
        } catch (Throwable unused) {
        }
        try {
            if (inner != null && content != null) {
                DisplayMetrics displayMetrics = appCtx.getResources().getDisplayMetrics();
                int dp = dp(BASE_W_DP);
                content.measure(View.MeasureSpec.makeMeasureSpec(dp, 1073741824), View.MeasureSpec.makeMeasureSpec(0, 0));
                int measuredHeight = content.getMeasuredHeight();
                int dp2 = dp(56);
                if (measuredHeight < dp2) {
                    measuredHeight = dp2;
                }
                int i = (int) ((dp * f) + SCALE_MIN);
                int i2 = (int) ((measuredHeight * f) + SCALE_MIN);
                if (i > displayMetrics.widthPixels - dp(8)) {
                    i = displayMetrics.widthPixels - dp(8);
                }
                if (i < dp(60)) {
                    i = dp(60);
                }
                if (i2 < dp(44)) {
                    i2 = dp(44);
                }
                ViewGroup.LayoutParams layoutParams = content.getLayoutParams();
                if (layoutParams != null && layoutParams.height != measuredHeight) {
                    layoutParams.width = dp;
                    layoutParams.height = measuredHeight;
                    content.setLayoutParams(layoutParams);
                }
                ViewGroup.LayoutParams layoutParams2 = inner.getLayoutParams();
                if (layoutParams2 != null) {
                    layoutParams2.width = i;
                    if (f >= 0.999f) {
                        i2 = -2;
                    }
                    layoutParams2.height = i2;
                    inner.setLayoutParams(layoutParams2);
                }
                if (root != null) {
                    int dp3 = (int) ((dp(6) * f) + SCALE_MIN);
                    if (dp3 < 1) {
                        dp3 = 1;
                    }
                    root.setPadding(dp3, dp3, dp3, dp3);
                }
            }
        } catch (Throwable unused2) {
        }
        try {
            TextView textView = foldBtn;
            if (textView != null) {
                textView.setText(Math.round(f * 100.0f) + "%");
            }
        } catch (Throwable unused3) {
        }
        if (shoutPanel != null) {
            FocusAwareLayout focusAwareLayout = root;
            Runnable runnable = new Runnable() { // from class: com.stzbmumu.helper.FloatWin.18
                @Override // java.lang.Runnable
                public void run() {
                    if (FloatWin.shoutPanel == null) {
                        return;
                    }
                    String str = FloatWin.shoutUnionSel;
                    try {
                        FloatWin.closeShoutPanel();
                        FloatWin.shoutUnionSel = str;
                        FloatWin.openShoutPanel();
                    } catch (Throwable unused4) {
                    }
                }
            };
            if (focusAwareLayout != null) {
                focusAwareLayout.post(runnable);
            } else {
                runnable.run();
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeScalePanel() {
        WindowManager windowManager;
        View view = scalePanel;
        if (view == null || (windowManager = wm) == null) {
            return;
        }
        try {
            windowManager.removeView(view);
        } catch (Throwable unused) {
        }
        scalePanel = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openScalePanel() {
        try {
            if (wm != null && appCtx != null) {
                if (scalePanel != null) {
                    closeScalePanel();
                    return;
                }
                LinearLayout linearLayout = new LinearLayout(appCtx);
                linearLayout.setOrientation(1);
                linearLayout.setBackground(neu(SURF_LIGHT, 18, true));
                linearLayout.setPadding(dp(16), dp(13), dp(16), dp(13));
                LinearLayout linearLayout2 = new LinearLayout(appCtx);
                linearLayout2.setOrientation(0);
                linearLayout2.setGravity(16);
                TextView textView = new TextView(appCtx);
                textView.setText("界面缩放");
                textView.setTextColor(ON_SURFACE);
                textView.setTextSize(sp(13.0f));
                textView.setTypeface(Typeface.create("sans-serif-medium", 1));
                linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                final TextView textView2 = new TextView(appCtx);
                int round = Math.round(UI_SCALE * 100.0f);
                textView2.setText(round + "%");
                textView2.setTextColor(-14326872);
                textView2.setTextSize(sp(13.0f));
                textView2.setTypeface(Typeface.DEFAULT_BOLD);
                linearLayout2.addView(textView2);
                linearLayout.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
                SeekBar seekBar = new SeekBar(appCtx);
                seekBar.setMax(50);
                seekBar.setProgress(Math.max(0, Math.min(50, round - 50)));
                seekBar.setPadding(dp(2), dp(12), dp(2), dp(4));
                seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() { // from class: com.stzbmumu.helper.FloatWin.19
                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStartTrackingTouch(SeekBar seekBar2) {
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onProgressChanged(SeekBar seekBar2, int i, boolean z) {
                        int i2 = i + 50;
                        textView2.setText(i2 + "%");
                        FloatWin.applyScaleLive(((float) i2) / 100.0f);
                    }

                    @Override // android.widget.SeekBar.OnSeekBarChangeListener
                    public void onStopTrackingTouch(SeekBar seekBar2) {
                        int progress = seekBar2.getProgress() + 50;
                        FloatWin.lastScaleApplyMs = 0L;
                        FloatWin.applyScaleLive(progress / 100.0f);
                        FloatWin.saveScale();
                    }
                });
                linearLayout.addView(seekBar, new LinearLayout.LayoutParams(-1, -2));
                LinearLayout linearLayout3 = new LinearLayout(appCtx);
                linearLayout3.setOrientation(0);
                TextView textView3 = new TextView(appCtx);
                textView3.setText("50%");
                textView3.setTextColor(ON_VARIANT);
                textView3.setTextSize(sp(9.5f));
                TextView textView4 = new TextView(appCtx);
                textView4.setText("100%");
                textView4.setTextColor(ON_VARIANT);
                textView4.setTextSize(sp(9.5f));
                textView4.setGravity(17);
                TextView textView5 = new TextView(appCtx);
                textView5.setText("75%");
                textView5.setTextColor(ON_VARIANT);
                textView5.setTextSize(sp(9.5f));
                textView5.setGravity(17);
                linearLayout3.addView(textView3, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                linearLayout3.addView(textView5, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                linearLayout3.addView(textView4, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
                layoutParams.topMargin = dp(2);
                linearLayout.addView(linearLayout3, layoutParams);
                TextView textView6 = new TextView(appCtx);
                textView6.setText("完成");
                textView6.setTextColor(-1);
                textView6.setTextSize(sp(12.0f));
                textView6.setGravity(17);
                textView6.setBackgroundColor(-13733936);
                textView6.setOnClickListener(new ScaleDone());
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(-1, -2);
                int dp = dp(11);
                layoutParams2.setMargins(dp, dp, dp, dp);
                linearLayout.addView(textView6, layoutParams2);
                WindowManager.LayoutParams layoutParams3 = new WindowManager.LayoutParams();
                layoutParams3.type = 2038;
                layoutParams3.flags = 8;
                layoutParams3.width = dp(272);
                layoutParams3.height = -2;
                layoutParams3.gravity = 8388659;
                layoutParams3.format = -3;
                try {
                    WindowManager.LayoutParams layoutParams4 = (WindowManager.LayoutParams) root.getLayoutParams();
                    int dp2 = layoutParams4 != null ? layoutParams4.x : dp(40);
                    int dp3 = layoutParams4 != null ? layoutParams4.y : dp(120);
                    DisplayMetrics displayMetrics = appCtx.getResources().getDisplayMetrics();
                    int dp4 = dp(272);
                    if (dp2 + dp4 > displayMetrics.widthPixels) {
                        dp2 = Math.max(0, (displayMetrics.widthPixels - dp4) - dp(8));
                    }
                    layoutParams3.x = dp2;
                    layoutParams3.y = dp3 + dp(56);
                } catch (Throwable unused) {
                }
                wm.addView(linearLayout, layoutParams3);
                scalePanel = linearLayout;
                linearLayout.setAlpha(alphaPct / 100.0f);
            }
        } catch (Throwable unused2) {
        }
    }

    private static String scaleLabel() {
        return Math.round(UI_SCALE * 100.0f) + "%";
    }

    private static void loadScale() {
        try {
            SharedPreferences sharedPreferences = appCtx.getSharedPreferences(PREF_UI, 0);
            float f = SCALE_MAX;
            float f2 = sharedPreferences.getFloat("scale", SCALE_MAX);
            if (f2 < SCALE_MIN) {
                f2 = 0.5f;
            }
            if (f2 <= SCALE_MAX) {
                f = f2;
            }
            UI_SCALE = f;
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void saveScale() {
        try {
            SharedPreferences.Editor edit = appCtx.getSharedPreferences(PREF_UI, 0).edit();
            edit.putFloat("scale", UI_SCALE);
            edit.apply();
        } catch (Throwable unused) {
        }
    }

    private static void applyScale(float f) {
        LinearLayout linearLayout;
        FocusAwareLayout focusAwareLayout;
        if (f < SCALE_MIN) {
            f = 0.5f;
        }
        if (f > SCALE_MAX) {
            f = 1.0f;
        }
        UI_SCALE = f;
        saveScale();
        try {
            closePredPanel();
        } catch (Throwable unused) {
        }
        try {
            closeScalePanel();
        } catch (Throwable unused2) {
        }
        try {
            closeAlphaPanel();
        } catch (Throwable unused3) {
        }
        try {
            closeSearchPanel();
        } catch (Throwable unused4) {
        }
        try {
            WindowManager windowManager = wm;
            if (windowManager != null && (focusAwareLayout = root) != null) {
                windowManager.removeViewImmediate(focusAwareLayout);
            }
        } catch (Throwable unused5) {
        }
        try {
            WindowManager windowManager2 = wm;
            if (windowManager2 != null && (linearLayout = miniView) != null) {
                windowManager2.removeViewImmediate(linearLayout);
            }
        } catch (Throwable unused6) {
        }
        root = null;
        inner = null;
        miniView = null;
        running = false;
        try {
            start(appCtx);
        } catch (Throwable unused7) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void closeSearchPanel() {
        WindowManager windowManager;
        View view = searchPanel;
        if (view == null || (windowManager = wm) == null) {
            return;
        }
        try {
            windowManager.removeView(view);
        } catch (Throwable unused) {
        }
        searchPanel = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void openSearchPopup() {
        if (appCtx == null || root == null || wm == null) {
            return;
        }
        if (searchPanel != null) {
            closeSearchPanel();
            return;
        }
        try {
            LinearLayout linearLayout = new LinearLayout(appCtx);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(14), dp(12), dp(14), dp(10));
            linearLayout.setBackground(neu(SURF_LIGHT, 16, true));
            final EditText editText = new EditText(appCtx);
            editText.setHint("搜索玩家昵称");
            editText.setSingleLine(true);
            String str = fKeyword;
            if (str == null) {
                str = "";
            }
            editText.setText(str);
            editText.addTextChangedListener(new SearchWatcher());
            editText.setTextSize(sp(13.0f));
            editText.setTextColor(ON_SURFACE);
            editText.setHintTextColor(ON_VARIANT);
            editText.setBackground(neu(SURF_DARK, 12, false));
            editText.setPadding(dp(13), dp(10), dp(13), dp(10));
            linearLayout.addView(editText, new LinearLayout.LayoutParams(-1, -2));
            LinearLayout linearLayout2 = new LinearLayout(appCtx);
            linearLayout2.setOrientation(0);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(10);
            TextView textView = new TextView(appCtx);
            textView.setText("清空");
            textView.setTextSize(sp(12.5f));
            textView.setGravity(17);
            textView.setTextColor(-14326872);
            textView.setBackground(neu(SURF_DARK, 12, false));
            textView.setPadding(0, dp(10), 0, dp(10));
            TextView textView2 = new TextView(appCtx);
            textView2.setText("完成");
            textView2.setTextSize(sp(12.5f));
            textView2.setGravity(17);
            textView2.setTextColor(-1);
            textView2.setBackground(neu(-14326872, 12, false));
            textView2.setPadding(0, dp(10), 0, dp(10));
            linearLayout2.addView(textView, new LinearLayout.LayoutParams(0, -2, SCALE_MAX));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, SCALE_MAX);
            layoutParams2.leftMargin = dp(10);
            linearLayout2.addView(textView2, layoutParams2);
            linearLayout.addView(linearLayout2, layoutParams);
            textView.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.20
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    editText.setText("");
                }
            });
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.21
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.fKeyword = editText.getText().toString().trim();
                    FloatWin.lastSig = "";
                    FloatWin.closeSearchPanel();
                }
            });
            int dp = dp(20);
            int dp2 = dp(200);
            try {
                WindowManager.LayoutParams layoutParams3 = (WindowManager.LayoutParams) root.getLayoutParams();
                if (layoutParams3 != null) {
                    dp = layoutParams3.x;
                    dp2 = dp(56) + layoutParams3.y;
                }
            } catch (Throwable unused) {
            }
            try {
                DisplayMetrics displayMetrics = appCtx.getResources().getDisplayMetrics();
                int dp3 = dp(300);
                if (dp + dp3 > displayMetrics.widthPixels) {
                    dp = Math.max(0, displayMetrics.widthPixels - dp3);
                }
                int dp4 = displayMetrics.heightPixels - dp(180);
                if (dp2 > dp4) {
                    dp2 = Math.max(0, dp4);
                }
            } catch (Throwable unused2) {
            }
            WindowManager.LayoutParams layoutParams4 = new WindowManager.LayoutParams();
            layoutParams4.type = 2038;
            layoutParams4.flags = 262176;
            layoutParams4.width = dp(300);
            layoutParams4.height = -2;
            layoutParams4.gravity = 8388659;
            layoutParams4.format = -3;
            layoutParams4.x = dp;
            layoutParams4.y = dp2;
            linearLayout.setOnTouchListener(new View.OnTouchListener() { // from class: com.stzbmumu.helper.FloatWin.22
                @Override // android.view.View.OnTouchListener
                public boolean onTouch(View view, MotionEvent motionEvent) {
                    if (motionEvent.getActionMasked() != 4) {
                        return false;
                    }
                    FloatWin.closeSearchPanel();
                    return false;
                }
            });
            wm.addView(linearLayout, layoutParams4);
            searchPanel = linearLayout;
            linearLayout.setAlpha(alphaPct / 100.0f);
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.stzbmumu.helper.FloatWin.23
                @Override // java.lang.Runnable
                public void run() {
                    if (FloatWin.searchPanel != null) {
                        FloatWin.closeSearchPanel();
                    }
                }
            }, 60000L);
            editText.requestFocus();
            editText.postDelayed(new Runnable() { // from class: com.stzbmumu.helper.FloatWin.24
                @Override // java.lang.Runnable
                public void run() {
                    try {
                        InputMethodManager inputMethodManager = (InputMethodManager) FloatWin.appCtx.getSystemService("input_method");
                        if (inputMethodManager != null) {
                            inputMethodManager.showSoftInput(editText, 1);
                        }
                    } catch (Throwable unused3) {
                    }
                }
            }, 120L);
        } catch (Throwable unused3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void toggle() {
        EditText editText;
        expanded = !expanded;
        bodySv.setVisibility(expanded ? 0 : 8);
        LinearLayout linearLayout = filterBox;
        if (linearLayout != null) {
            linearLayout.setVisibility(expanded ? 0 : 8);
        }
        if (!expanded) {
            closePredPanel();
            closeScalePanel();
            try {
                InputMethodManager inputMethodManager = (InputMethodManager) appCtx.getSystemService("input_method");
                if (inputMethodManager != null && (editText = searchBox) != null) {
                    inputMethodManager.hideSoftInputFromWindow(editText.getWindowToken(), 0);
                }
            } catch (Throwable unused) {
            }
            setWinFocusable(false);
        }
        try {
            LinearLayout linearLayout2 = content;
            if (linearLayout2 != null) {
                linearLayout2.post(new Runnable() { // from class: com.stzbmumu.helper.FloatWin.25
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            FloatWin.applyScaleLive(FloatWin.UI_SCALE);
                        } catch (Throwable unused2) {
                        }
                    }
                });
            }
        } catch (Throwable unused2) {
        }
    }

    private static void refreshPredIfStale() {
        String str;
        String str2;
        String str3;
        String str4;
        if (predPanel == null || curPredName == null) {
            return;
        }
        List list = cachedAllRows;
        if (list != null) {
            int size = list.size();
            for (int i = 0; i < size; i++) {
                Store.Row row = (Store.Row) list.get(i);
                if (row == null && (str = curPredHids) == null && (str2 = row.hidRaw) == null && !str.equals(str2) && (str3 = row.tyRaw) == null && ((str4 = curPredTroops) == null || !str3.equals(str4))) {
                    curPredTroops = str3;
                    curPredX = row.tx;
                    curPredY = row.ty;
                    curPredVersion = -1;
                    break;
                }
            }
        }
        int version = Predictor.version();
        if (version == curPredVersion) {
            return;
        }
        curPredVersion = version;
        try {
            showPredictPanel(curPredName, curPredUnion, curPredTroops, curPredHids, curPredX, curPredY);
        } catch (Throwable unused) {
        }
    }

    private static void refreshShoutIfStale() {
        try {
            ShoutLog.ensureLoaded();
            int version = ShoutLog.version();
            if (version == shoutVersion) {
                return;
            }
            shoutVersion = version;
            try {
                refreshShoutBtn();
            } catch (Throwable unused) {
            }
            if (shoutPanel != null) {
                try {
                    refreshShoutTabs();
                } catch (Throwable unused2) {
                }
                fillShoutList();
            }
        } catch (Throwable unused3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void tick() {
        try {
            Predictor.refreshIfNeeded(appCtx);
        } catch (Throwable unused) {
        }
        try {
            refreshPredIfStale();
        } catch (Throwable unused2) {
        }
        try {
            refreshShoutIfStale();
        } catch (Throwable unused3) {
        }
        try {
            fillRole();
        } catch (Throwable unused4) {
        }
        try {
            List ensureRows = ensureRows();
            List<Store.Row> filterRows = filterRows(ensureRows);
            try {
                countBattles();
            } catch (Throwable unused5) {
            }
            int size = filterRows == null ? 0 : filterRows.size();
            try {
                refreshFilterBar(ensureRows);
            } catch (Throwable unused6) {
            }
            String str = "队伍" + size + "支·战报" + reportBattles + "场";
            if (!str.equals(lastBadge)) {
                lastBadge = str;
                headBadge.setText(str);
            }
            if (expanded) {
                buildList(filterRows);
                refreshCountdowns();
            }
        } catch (Throwable unused7) {
        }
    }

    private static long nowSec() {
        long j;
        try {
            j = Store.get().now();
        } catch (Throwable unused) {
            j = 0;
        }
        return j <= 0 ? System.currentTimeMillis() / 1000 : j;
    }

    private static String lastLine(File file) {
        BufferedReader bufferedReader = null;
        String str = null;
        try {
            if (!file.exists()) {
                return "";
            }
            BufferedReader bufferedReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"));
            while (true) {
                try {
                    String readLine = bufferedReader2.readLine();
                    if (readLine == null) {
                        break;
                    }
                    if (readLine.trim().length() > 4) {
                        str = readLine;
                    }
                } catch (Throwable unused) {
                    bufferedReader = bufferedReader2;
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable unused2) {
                        }
                    }
                    return "";
                }
            }
            String str2 = str != null ? str : "";
            try {
                bufferedReader2.close();
            } catch (Throwable unused3) {
            }
            return str2;
        } catch (Throwable unused4) {
        }
    }

    private static String grab(String str, String str2, String str3) {
        int indexOf;
        char charAt;
        try {
            int indexOf2 = str.indexOf(str2);
            if (indexOf2 < 0 || (indexOf = str.indexOf(58, indexOf2 + str2.length())) < 0) {
                return str3;
            }
            while (true) {
                indexOf++;
                if (indexOf >= str.length() || (str.charAt(indexOf) != ' ' && str.charAt(indexOf) != '\"')) {
                    break;
                }
            }
            int i = indexOf;
            while (i < str.length() && (charAt = str.charAt(i)) != '\"' && charAt != ',' && charAt != '}' && charAt != ']') {
                i++;
            }
            String trim = str.substring(indexOf, i).trim();
            return trim.length() == 0 ? str3 : trim;
        } catch (Throwable unused) {
            return str3;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:42:0x010c  */
    /* JADX WARN: Removed duplicated region for block: B:44:0x0111  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x013a  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x0183  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x0190  */
    /* JADX WARN: Removed duplicated region for block: B:58:0x01e7  */
    /* JADX WARN: Removed duplicated region for block: B:61:0x027c  */
    /* JADX WARN: Removed duplicated region for block: B:64:0x02db  */
    /* JADX WARN: Removed duplicated region for block: B:70:0x0309  */
    /* JADX WARN: Removed duplicated region for block: B:71:0x0194  */
    /* JADX WARN: Removed duplicated region for block: B:72:0x0185  */
    /* JADX WARN: Removed duplicated region for block: B:73:0x013f  */
    /* JADX WARN: Removed duplicated region for block: B:74:0x00e8 A[EXC_TOP_SPLITTER, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private static void fillRole() {
        /*
            Method dump skipped, instructions count: 794
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.FloatWin.fillRole():void");
    }

    private static String arrayAt(String str, String str2) {
        int indexOf = str.indexOf(str2);
        if (indexOf < 0) {
            return null;
        }
        int length = indexOf + str2.length();
        boolean z = false;
        int i = length;
        int i2 = 1;
        while (i < str.length() && i2 > 0) {
            char charAt = str.charAt(i);
            if (z) {
                if (charAt == '\"' && (i == 0 || str.charAt(i - 1) != '\\')) {
                    z = false;
                }
            } else if (charAt == '\"') {
                z = true;
            } else if (charAt == '[') {
                i2++;
            } else if (charAt == ']') {
                i2--;
            }
            i++;
        }
        if (i2 != 0) {
            return null;
        }
        return str.substring(length, i - 1);
    }

    private static String[] splitTop(String str) {
        ArrayList arrayList = new ArrayList();
        StringBuilder sb = new StringBuilder();
        boolean z = false;
        int i = 0;
        for (int i2 = 0; i2 < str.length(); i2++) {
            char charAt = str.charAt(i2);
            if (z) {
                sb.append(charAt);
                if (charAt == '\"' && (i2 == 0 || str.charAt(i2 - 1) != '\\')) {
                    z = false;
                }
            } else if (charAt == '\"') {
                sb.append(charAt);
                z = true;
            } else if (charAt == '[' || charAt == '{') {
                i++;
                sb.append(charAt);
            } else if (charAt == ']' || charAt == '}') {
                i--;
                sb.append(charAt);
            } else if (charAt == ',' && i == 0) {
                arrayList.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(charAt);
            }
        }
        if (sb.length() > 0) {
            arrayList.add(sb.toString());
        }
        return (String[]) arrayList.toArray(new String[0]);
    }

    private static String clean(String str) {
        return str == null ? "" : str.trim().replace("\"", "");
    }

    private static long L(List<?> list, int i) {
        if (list == null || i < 0) {
            return 0L;
        }
        try {
            if (i >= list.size()) {
                return 0L;
            }
            Object obj = list.get(i);
            if (obj instanceof Number) {
                return ((Number) obj).longValue();
            }
            return 0L;
        } catch (Throwable unused) {
            return 0L;
        }
    }

    private static String S(List<?> list, int i) {
        Object obj;
        if (list == null || i < 0) {
            return "";
        }
        try {
            if (i < list.size() && (obj = list.get(i)) != null) {
                return obj.toString();
            }
            return "";
        } catch (Throwable unused) {
            return "";
        }
    }

    private static List<Store.Row> buildAllRows() {
        boolean z = suppressFilter;
        suppressFilter = true;
        try {
            return buildRows();
        } finally {
            suppressFilter = z;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static List<Store.Row> buildRows() {
        String str;
        String str2;
        long j;
        Iterator it;
        Object actOf;
        ArrayList arrayList = new ArrayList();
        Store store = Store.get();
        long j2 = 1000;
        long currentTimeMillis = System.currentTimeMillis() / 1000;
        HashSet hashSet = new HashSet();
        int i = 0;
        try {
            Set actKeys = store.actKeys();
            if (actKeys != null) {
                Iterator it2 = actKeys.iterator();
                while (it2.hasNext()) {
                    try {
                        actOf = store.actOf(((Number) it2.next()).longValue());
                    } catch (Throwable unused) {
                        j = j2;
                        it = it2;
                    }
                    if (actOf instanceof List) {
                        List list = (List) actOf;
                        boolean z = true;
                        long L = L(list, 1);
                        if (L > 0) {
                            Object armyOf = store.armyOf(L);
                            if (armyOf instanceof List) {
                                List list2 = (List) armyOf;
                                Store.Row row = new Store.Row();
                                row.name = S(list2, i);
                                row.union = (int) L(list2, 2);
                                try {
                                    Object allianceOf = store.allianceOf(row.union);
                                    if (allianceOf instanceof List) {
                                        row.unionName = S((List) allianceOf, 2);
                                    }
                                } catch (Throwable unused2) {
                                }
                                row.isMove = true;
                                row.type = (int) L(list, i);
                                row.depart = L(list, 4);
                                row.arrive = L(list, 5);
                                if (row.arrive == 0 && list.size() > 23) {
                                    row.arrive = L(list, 23);
                                }
                                try {
                                    row.troops = Predictor.tyNames(S(list, 16));
                                } catch (Throwable unused3) {
                                }
                                try {
                                    row.tyRaw = S(list, 16);
                                } catch (Throwable unused4) {
                                }
                                try {
                                    row.hidRaw = parseAct18(list);
                                } catch (Throwable unused5) {
                                }
                                int L2 = (int) L(list, 2);
                                if (L2 <= 0) {
                                    L2 = (int) L(list2, 1);
                                }
                                row.x = L2 / 10000;
                                row.y = L2 % 10000;
                                int L3 = (int) L(list, 3);
                                if (L3 > 0 && L3 != L2) {
                                    row.tx = L3 / 10000;
                                    row.ty = L3 % 10000;
                                    try {
                                        row.targetName = store.objNameOf(L3);
                                    } catch (Throwable unused6) {
                                    }
                                }
                                it = it2;
                                if (row.arrive > 0) {
                                    j = 1000;
                                    row.left = Math.max(0L, (row.arrive - currentTimeMillis) * 1000);
                                } else {
                                    j = 1000;
                                }
                                if (store.me <= 0 || row.union != store.me) {
                                    z = false;
                                }
                                row.mine = z;
                                arrayList.add(row);
                                hashSet.add(Long.valueOf(L));
                                it2 = it;
                                j2 = j;
                                i = 0;
                            } else {
                                j2 = 1000;
                            }
                        }
                    }
                }
            }
        } catch (Throwable unused7) {
        }
        try {
            if (!suppressFilter && (str2 = fUnion) != null && !str2.equals(CellLog.FILTER) && str2.length() > 0) {
                int i2 = 0;
                while (true) {
                    if (i2 < arrayList.size()) {
                        Store.Row row2 = (Store.Row) arrayList.get(i2);
                        if (row2 != null && fUnion.equals(unionKey(row2))) {
                            break;
                        }
                        i2++;
                    } else {
                        fUnion = "";
                        lastFilterSig = "";
                        break;
                    }
                }
            }
            if (suppressFilter) {
                return arrayList;
            }
            String str3 = fKeyword;
            if ((str3 == null || str3.length() <= 0) && ((str = fUnion) == null || str.length() <= 0)) {
                return arrayList;
            }
            ArrayList arrayList2 = new ArrayList();
            String str4 = fKeyword;
            String lowerCase = str4 == null ? "" : str4.toLowerCase();
            for (int i3 = 0; i3 < arrayList.size(); i3++) {
                Store.Row row3 = (Store.Row) arrayList.get(i3);
                if (row3 != null) {
                    if (lowerCase.length() > 0) {
                        if ((row3.name == null ? "" : row3.name.toLowerCase()).indexOf(lowerCase) < 0) {
                        }
                    }
                    String str5 = fUnion;
                    if (str5 == null || str5.length() <= 0 || fUnion.equals(unionKey(row3))) {
                        arrayList2.add(row3);
                    }
                }
            }
            return arrayList2;
        } catch (Throwable unused8) {
            return arrayList;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshFilterBar(List<Store.Row> list) {
        try {
            CellLog.ensureNames();
        } catch (Throwable unused) {
        }
        if (filterRow == null) {
            return;
        }
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                Store.Row row = list.get(i);
                if (row != null) {
                    String unionKey = unionKey(row);
                    Integer num = (Integer) linkedHashMap.get(unionKey);
                    linkedHashMap.put(unionKey, Integer.valueOf(num != null ? 1 + num.intValue() : 1));
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            sb.append((String) entry.getKey());
            sb.append('=');
            sb.append(entry.getValue());
            sb.append(';');
        }
        sb.append("|");
        sb.append(fUnion);
        sb.append("|sb=");
        sb.append(CellLog.standbyCount());
        String sb2 = sb.toString();
        if (sb2.equals(lastFilterSig)) {
            return;
        }
        lastFilterSig = sb2;
        filterRow.removeAllViews();
        addFilterChip("全部(" + (list != null ? list.size() : 0) + ")", "");
        addFilterChip("要塞待命(" + CellLog.standbyCount() + ")", CellLog.FILTER);
        for (Map.Entry entry2 : linkedHashMap.entrySet()) {
            addFilterChip(((String) entry2.getKey()) + "(" + String.valueOf(entry2.getValue()) + ")", (String) entry2.getKey());
        }
    }

    private static void addFilterChip(String str, final String str2) {
        TextView textView = new TextView(appCtx);
        textView.setText(str);
        boolean equals = str2.equals(fUnion);
        textView.setTextColor(equals ? -1 : -14326872);
        textView.setTextSize(sp(10.5f));
        textView.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView.setGravity(17);
        textView.setBackground(neu(equals ? -14326872 : SURF_DARK, 11, false));
        textView.setPadding(dp(11), dp(6), dp(11), dp(6));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.rightMargin = dp(6);
        textView.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.26
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                FloatWin.fUnion = str2;
                FloatWin.lastSig = "";
                FloatWin.lastFilterSig = "";
                try {
                    List buildRows = FloatWin.buildRows();
                    FloatWin.buildList(buildRows);
                    FloatWin.refreshCountdowns();
                    FloatWin.refreshFilterBar(buildRows);
                } catch (Throwable unused) {
                }
            }
        });
        filterRow.addView(textView, layoutParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void buildList(List<Store.Row> list) {
        LinearLayout linearLayout = listBox;
        if (linearLayout == null) {
            return;
        }
        String str = fUnion;
        if (str != null && str.equals(CellLog.FILTER)) {
            StandbyUI.build(appCtx, linearLayout);
            return;
        }
        try {
            StandbyUI.markRealList();
        } catch (Throwable unused) {
        }
        StringBuilder sb = new StringBuilder();
        sb.append(list == null ? 0 : list.size());
        sb.append('|');
        sb.append(shownCount);
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                Store.Row row = list.get(i);
                if (row != null) {
                    sb.append(row.type);
                    sb.append(',');
                    sb.append(row.arrive);
                    sb.append(',');
                    sb.append(row.tx);
                    sb.append(';');
                    long j = row.arrive;
                }
            }
        }
        String sb2 = sb.toString();
        if (sb2.equals(lastSig)) {
            return;
        }
        lastSig = sb2;
        listBox.removeAllViews();
        cdViews.clear();
        if (list == null || list.isEmpty()) {
            LinearLayout linearLayout2 = new LinearLayout(appCtx);
            linearLayout2.setOrientation(1);
            linearLayout2.setGravity(17);
            linearLayout2.setBackground(neu(SURF_DARK, 16, false));
            linearLayout2.setPadding(0, dp(22), 0, dp(22));
            TextView textView = new TextView(appCtx);
            textView.setText("暂无队伍数据");
            textView.setTextColor(ON_VARIANT);
            textView.setTextSize(sp(12.0f));
            textView.setGravity(17);
            linearLayout2.addView(textView);
            listBox.addView(linearLayout2, new LinearLayout.LayoutParams(-1, -2));
            return;
        }
        final long nowSec = nowSec();
        ArrayList arrayList = new ArrayList();
        for (int i2 = 0; i2 < list.size(); i2++) {
            if (list.get(i2) != null) {
                arrayList.add(list.get(i2));
            }
        }
        Collections.sort(arrayList, new Comparator<Store.Row>() { // from class: com.stzbmumu.helper.FloatWin.27
            @Override // java.util.Comparator
            public int compare(Store.Row row2, Store.Row row3) {
                long max = row2.arrive > 0 ? Math.max(0L, (row2.arrive - nowSec) * 1000) : row2.left > 0 ? row2.left : 0L;
                long max2 = row3.arrive > 0 ? Math.max(0L, (row3.arrive - nowSec) * 1000) : row3.left > 0 ? row3.left : 0L;
                boolean z = max <= 0;
                if (z != (max2 <= 0)) {
                    return z ? 1 : -1;
                }
                if (z) {
                    if (row2.marker != row3.marker) {
                        return row2.marker ? 1 : -1;
                    }
                    return 0;
                }
                return Long.compare(max, max2);
            }
        });
        lastRows = arrayList;
        int min = Math.min(shownCount, arrayList.size());
        int i3 = 0;
        while (i3 < min) {
            LinearLayout linearLayout3 = listBox;
            Store.Row row2 = (Store.Row) arrayList.get(i3);
            i3++;
            linearLayout3.addView(card(row2, i3));
        }
        if (arrayList.size() > min) {
            TextView textView2 = new TextView(appCtx);
            textView2.setText("加载更多（还有 " + (arrayList.size() - min) + " 条）");
            textView2.setTextColor(-14326872);
            textView2.setTextSize(sp(12.0f));
            textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
            textView2.setGravity(17);
            textView2.setBackground(neu(SURF_DARK, 14, false));
            textView2.setPadding(0, dp(11), 0, dp(11));
            textView2.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.28
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    FloatWin.shownCount += 8;
                    if (FloatWin.lastRows != null) {
                        FloatWin.buildList(FloatWin.lastRows);
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-1, -2);
            layoutParams.topMargin = dp(7);
            listBox.addView(textView2, layoutParams);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void refreshCountdowns() {
        HashMap<Integer, Object[]> hashMap = cdViews;
        if (hashMap.isEmpty()) {
            return;
        }
        long nowSec = nowSec();
        Iterator<Map.Entry<Integer, Object[]>> it = hashMap.entrySet().iterator();
        while (it.hasNext()) {
            Object[] value = it.next().getValue();
            if (value != null && value.length >= 2) {
                TextView textView = (TextView) value[0];
                long max = Math.max(0L, (((Long) value[1]).longValue() - nowSec) * 1000);
                textView.setText(max > 0 ? fmtLeft(max) : "已到达");
                textView.setTextColor(max > 0 ? ERROR : ON_VARIANT);
            }
        }
    }

    private static View card(Store.Row row, int i) {
        int i2;
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(appCtx);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        horizontalScrollView.setOverScrollMode(1);
        LinearLayout linearLayout = new LinearLayout(appCtx);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(neu(row.mine ? -2232092 : SURF_DARK, 15, false));
        linearLayout.setPadding(dp(11), dp(9), dp(11), dp(9));
        LinearLayout linearLayout2 = new LinearLayout(appCtx);
        linearLayout2.setOrientation(0);
        linearLayout2.setGravity(16);
        TextView textView = new TextView(appCtx);
        textView.setText(String.valueOf(i));
        textView.setTextColor(-1);
        textView.setTextSize(sp(9.5f));
        textView.setTypeface(Typeface.DEFAULT_BOLD);
        textView.setGravity(17);
        boolean z = row.mine;
        int i3 = TERTIARY;
        textView.setBackground(circle(z ? TERTIARY : -7628888));
        linearLayout2.addView(textView, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView textView2 = new TextView(appCtx);
        textView2.setText(row.name == null ? "?" : row.name);
        if (!row.mine) {
            i3 = ON_SURFACE;
        }
        textView2.setTextColor(i3);
        textView2.setTextSize(sp(12.5f));
        textView2.setTypeface(Typeface.create("sans-serif-medium", 1));
        textView2.setSingleLine(true);
        textView2.setPadding(dp(8), 0, 0, 0);
        linearLayout2.addView(textView2);
        TextView textView3 = new TextView(appCtx);
        textView3.setText(typeName(row.type));
        textView3.setTextColor(-14326872);
        textView3.setTextSize(sp(9.5f));
        textView3.setTypeface(Typeface.DEFAULT_BOLD);
        textView3.setPadding(dp(7), dp(2), dp(7), dp(2));
        textView3.setBackground(neu(SURF_LIGHT, 7, true));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
        layoutParams.leftMargin = dp(8);
        linearLayout2.addView(textView3, layoutParams);
        TextView textView4 = new TextView(appCtx);
        long max = row.arrive > 0 ? Math.max(0L, (row.arrive - nowSec()) * 1000) : row.left > 0 ? row.left : 0L;
        textView4.setText(max > 0 ? fmtLeft(max) : "已到达");
        if (row.arrive > 0) {
            cdViews.put(Integer.valueOf(i), new Object[]{textView4, Long.valueOf(row.arrive)});
        }
        textView4.setTextColor(max > 0 ? ERROR : ON_VARIANT);
        textView4.setTextSize(sp(11.5f));
        textView4.setTypeface(Typeface.create("monospace", 1));
        textView4.setPadding(dp(8), 0, 0, 0);
        linearLayout2.addView(textView4);
        linearLayout.addView(linearLayout2);
        TextView textView5 = new TextView(appCtx);
        StringBuilder sb = new StringBuilder();
        sb.append(row.x);
        sb.append(',');
        sb.append(row.y);
        int length = sb.length();
        if (row.tx > 0 || row.ty > 0) {
            sb.append("  →  ");
            sb.append(row.tx);
            sb.append(',');
            sb.append(row.ty);
        }
        int length2 = sb.length();
        if (row.troops == null || row.troops.length() <= 0) {
            i2 = -1;
        } else {
            sb.append("    ");
            i2 = sb.length();
            sb.append(row.troops);
        }
        SpannableString spannableString = new SpannableString(sb.toString());
        spannableString.setSpan(new ForegroundColorSpan(-16746133), 0, length, 33);
        if (length2 > length) {
            spannableString.setSpan(new ForegroundColorSpan(ON_VARIANT), length, length2, 33);
        }
        if (length2 > length) {
            spannableString.setSpan(new ForegroundColorSpan(-16746133), length + 5, length2, 33);
        }
        if (i2 > 0) {
            spannableString.setSpan(new ForegroundColorSpan(-8708190), i2, sb.length(), 33);
            spannableString.setSpan(new StyleSpan(1), i2, sb.length(), 33);
        }
        textView5.setText(spannableString);
        textView5.setTextColor(ON_VARIANT);
        textView5.setTextSize(sp(10.5f));
        final String str = row.name;
        final String str2 = row.unionName;
        final String str3 = (row.tyRaw == null || row.tyRaw.length() <= 0) ? row.troops : row.tyRaw;
        final String str4 = row.hidRaw != null ? row.hidRaw : "";
        textView5.setSingleLine(false);
        textView5.setMaxLines(2);
        textView5.setEllipsize(null);
        textView5.setPadding(0, dp(4), 0, 0);
        linearLayout.addView(textView5);
        horizontalScrollView.addView(linearLayout, new ViewGroup.LayoutParams(-2, -2));
        LinearLayout linearLayout3 = new LinearLayout(appCtx);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(0, 0, 0, dp(6));
        linearLayout3.addView(horizontalScrollView, new LinearLayout.LayoutParams(-1, -2));
        try {
            View.OnClickListener onClickListener = new View.OnClickListener() { // from class: com.stzbmumu.helper.FloatWin.29
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    int dp = FloatWin.dp(20);
                    int dp2 = FloatWin.dp(120);
                    try {
                        WindowManager.LayoutParams layoutParams2 = (WindowManager.LayoutParams) FloatWin.root.getLayoutParams();
                        if (layoutParams2 != null) {
                            int dp3 = FloatWin.dp(FloatWin.BASE_W_DP);
                            try {
                                if (FloatWin.root != null && FloatWin.root.getWidth() > 0) {
                                    dp3 = FloatWin.root.getWidth();
                                }
                            } catch (Throwable unused) {
                            }
                            dp = FloatWin.dp(8) + layoutParams2.x + dp3;
                            dp2 = layoutParams2.y;
                        }
                    } catch (Throwable unused2) {
                    }
                    FloatWin.showPredictPanel(str, str2, str3, str4, dp, dp2);
                }
            };
            linearLayout3.setClickable(true);
            linearLayout3.setOnClickListener(onClickListener);
            horizontalScrollView.setClickable(true);
            horizontalScrollView.setOnClickListener(onClickListener);
            linearLayout.setClickable(true);
            linearLayout.setOnClickListener(onClickListener);
        } catch (Throwable unused) {
        }
        try {
            String summary = Predictor.summary(str, str2, str3);
            if (summary != null && summary.length() > 0) {
                TextView textView6 = new TextView(appCtx);
                textView6.setText("预测：" + summary);
                textView6.setTextColor(-8708190);
                textView6.setTextSize(sp(10.0f));
                textView6.setSingleLine(true);
                textView6.setEllipsize(TextUtils.TruncateAt.END);
                textView6.setPadding(0, dp(3), 0, 0);
                linearLayout3.addView(textView6, new LinearLayout.LayoutParams(-1, -2));
            }
        } catch (Throwable unused2) {
        }
        return linearLayout3;
    }

    private static String unionKey(Store.Row row) {
        String str;
        return (row == null || (str = row.unionName) == null || str.length() == 0) ? "无同盟" : str;
    }

    private static String typeName(int i) {
        if (i < 0) {
            return "标记";
        }
        String[] strArr = TYPE_NAME;
        if (i < strArr.length) {
            return strArr[i];
        }
        return "未知" + i;
    }

    private static String fmtLeft(long j) {
        long j2 = j / 1000;
        if (j2 <= 0) {
            return "已到达";
        }
        long j3 = j2 / 3600;
        long j4 = (j2 % 3600) / 60;
        long j5 = j2 % 60;
        if (j3 > 0) {
            return String.format("%d:%02d:%02d", Long.valueOf(j3), Long.valueOf(j4), Long.valueOf(j5));
        }
        return String.format("%02d:%02d", Long.valueOf(j4), Long.valueOf(j5));
    }

    private static GradientDrawable neu(int i, int i2, boolean z) {
        int[] iArr;
        GradientDrawable.Orientation orientation = z ? GradientDrawable.Orientation.TL_BR : GradientDrawable.Orientation.BR_TL;
        if (z) {
            iArr = new int[]{lighten(i, 10), darken(i, 12)};
        } else {
            iArr = new int[]{darken(i, 10), lighten(i, 8)};
        }
        GradientDrawable gradientDrawable = new GradientDrawable(orientation, iArr);
        gradientDrawable.setCornerRadius(i2);
        gradientDrawable.setStroke(1, z ? lighten(i, 22) : darken(i, 20));
        return gradientDrawable;
    }

    private static GradientDrawable circle(int i) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setShape(1);
        gradientDrawable.setColor(i);
        return gradientDrawable;
    }

    private static int lighten(int i, int i2) {
        int i3 = (i >>> 24) & 255;
        int i4 = (i >> 16) & 255;
        int i5 = (i >> 8) & 255;
        int i6 = i & 255;
        return Math.min(255, i6 + (((255 - i6) * i2) / 100)) | (i3 << 24) | (Math.min(255, i4 + (((255 - i4) * i2) / 100)) << 16) | (Math.min(255, i5 + (((255 - i5) * i2) / 100)) << 8);
    }

    private static int darken(int i, int i2) {
        int i3 = 100 - i2;
        return (((i & 255) * i3) / 100) | (((i >>> 24) & 255) << 24) | (((((i >> 16) & 255) * i3) / 100) << 16) | (((((i >> 8) & 255) * i3) / 100) << 8);
    }

    public static void stop() {
        FocusAwareLayout focusAwareLayout;
        LinearLayout linearLayout;
        running = false;
        closePredPanel();
        closeScalePanel();
        closeSearchPanel();
        closeAlphaPanel();
        try {
            WindowManager windowManager = wm;
            if (windowManager != null && (linearLayout = miniView) != null) {
                windowManager.removeViewImmediate(linearLayout);
            }
        } catch (Throwable unused) {
        }
        miniView = null;
        try {
            WindowManager windowManager2 = wm;
            if (windowManager2 == null || (focusAwareLayout = root) == null) {
                return;
            }
            windowManager2.removeViewImmediate(focusAwareLayout);
        } catch (Throwable unused2) {
        }
    }
}
