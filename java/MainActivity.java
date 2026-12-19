package com.stzbmumu.helper;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.VpnService;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.Layout;
import android.text.TextWatcher;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.TextView;
import com.stzbmumu.helper.CaptureService;
import com.stzbmumu.helper.Store;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class MainActivity extends Activity implements CaptureService.Listener {
    private static final int C_BG = -920331;
    private static final int C_CARD = -1;
    private static final int C_GOLD = -4420028;
    private static final int C_HEAD = -13733960;
    private static final int C_LINE = -2366232;
    private static final int C_MAIN = -12943156;
    private static final int C_MINE = -10835482;
    private static final int C_MUTED = -10258044;
    private static final int REQ_VPN = 1001;
    private static final String[] TYPE_NAME = {"待命", "进攻", "调动", "驻守", "撤回", "待命", "驻守", "打平", "未知8", "未知9", "未知10", "未知11", "进攻", "未知13", "未知14", "未知15", "未知16", "未知17", "未知18", "驻守", "调动"};
    private static StringBuilder log;
    private ArmyAdapter armyAdapter;
    private Button btnAll;
    private Button btnMine;
    private Button btnOrder;
    private Button btnStart;
    private Button btnStop;
    private EditText etName;
    private final List<Object[]> holders;
    private volatile long lastStatBytes;
    private volatile long lastStatFrame;
    private ListView llArmy;
    private final Runnable tick;
    private TextView tvArmyCount;
    private TextView tvArmyMine;
    private TextView tvBytes;
    private TextView tvEmpty;
    private TextView tvFrames;
    private TextView tvLog;
    private TextView tvState;
    private TextView tvTun;
    private boolean onlyMine = false;
    private boolean orderDesc = true;
    private long lastBuildFrame = -1;
    private long lastBuildMs = 0;
    private final Handler ui = new Handler(Looper.getMainLooper());
    private final SimpleDateFormat fmt = new SimpleDateFormat("HH:mm:ss", Locale.CHINA);

    private static int typeColor(int i) {
        if (i == C_CARD) {
            return -6641744;
        }
        if (i == 12 || i == 1) {
            return -3648195;
        }
        if (i == 2) {
            return -7372860;
        }
        if (i == 3) {
            return -12617130;
        }
        if (i == 4) {
            return -12750936;
        }
        if (i == 6) {
            return -12617130;
        }
        if (i == 7) {
            return C_GOLD;
        }
        if (i != 19) {
            return i != 20 ? -7693659 : -7372860;
        }
        return -12617130;
    }

    public MainActivity() {
        StringBuilder sb = new StringBuilder();
        if (log == null) {
            log = sb;
        }
        this.lastStatFrame = -1L;
        this.lastStatBytes = -1L;
        this.holders = new ArrayList();
        this.tick = new Runnable() { // from class: com.stzbmumu.helper.MainActivity.11
            @Override // java.lang.Runnable
            public void run() {
                String str;
                long j = MainActivity.this.lastStatFrame;
                long j2 = MainActivity.this.lastStatBytes;
                if (j >= 0) {
                    MainActivity.this.tvFrames.setText(String.valueOf(j));
                    TextView textView = MainActivity.this.tvBytes;
                    if (j2 < 1024) {
                        str = j2 + " B";
                    } else if (j2 < 1048576) {
                        str = (j2 / 1024) + " KB";
                    } else {
                        str = (j2 / 1048576) + " MB";
                    }
                    textView.setText(str);
                }
                if (j != MainActivity.this.lastBuildFrame && System.currentTimeMillis() - MainActivity.this.lastBuildMs > 2500) {
                    MainActivity.this.lastBuildFrame = j;
                    MainActivity.this.lastBuildMs = System.currentTimeMillis();
                    MainActivity.this.rebuildArmy();
                } else {
                    long now = Store.get().now();
                    for (Object[] objArr : MainActivity.this.holders) {
                        Store.Row row = (Store.Row) objArr[0];
                        TextView textView2 = (TextView) objArr[1];
                        if (row.isMove && row.arrive > 0) {
                            long j3 = row.arrive - now;
                            textView2.setText(MainActivity.leftText(j3));
                            textView2.setTextColor((j3 <= 0 || j3 >= 300) ? MainActivity.C_MUTED : -3648195);
                        }
                    }
                }
                MainActivity.this.ui.postDelayed(this, 700L);
            }
        };
    }

    private String hhmm(long j) {
        return j <= 0 ? "--:--" : new SimpleDateFormat("HH:mm", Locale.CHINA).format(new Date(j * 1000));
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        AppInit.init(this);
        buildUi();
        ExportUi.install(this);
        SetupGate.gate(this);
        CaptureService.listener = this;
        logLine("就绪。点「开始采集」后弹系统授权框，允许即可。");
        this.ui.post(this.tick);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        CaptureService.listener = this;
        Configuration configuration = getResources().getConfiguration();
        Log.i("STZB", "screen wdp=" + configuration.screenWidthDp + " hdp=" + configuration.screenHeightDp + " density=" + getResources().getDisplayMetrics().density + " px=" + getResources().getDisplayMetrics().widthPixels);
        boolean z = CaptureService.inst != null;
        this.tvTun.setText(z ? "已建立" : "—");
        setRunning(z);
    }

    private int dp(float f) {
        return (int) TypedValue.applyDimension(1, f, getResources().getDisplayMetrics());
    }

    private TextView text(String str, float f, int i, boolean z) {
        TextView textView = new TextView(this);
        textView.setText(str);
        textView.setTextSize(f);
        textView.setTextColor(i);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public GradientDrawable round(int i, float f, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(f));
        if (i2 != 0) {
            gradientDrawable.setStroke(dp(1.0f), i2);
        }
        return gradientDrawable;
    }

    private LinearLayout card(float f) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(round(C_CARD, 12.0f, C_LINE));
        int dp = dp(f);
        linearLayout.setPadding(dp, dp, dp, dp);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(C_CARD, -2);
        layoutParams.bottomMargin = dp(12.0f);
        linearLayout.setLayoutParams(layoutParams);
        return linearLayout;
    }

    private Button btn(String str, int i, int i2) {
        Button button = new Button(this);
        button.setText(str);
        button.setAllCaps(false);
        button.setTextSize(15.0f);
        button.setTextColor(i2);
        button.setBackground(round(i, 9.0f, 0));
        button.setPadding(0, dp(12.0f), 0, dp(12.0f));
        return button;
    }

    /* JADX WARN: Unreachable blocks removed: 1, instructions: 1 */
    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(C_BG);
        scrollView.setFillViewport(true);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        scrollView.addView(linearLayout, new ViewGroup.LayoutParams(C_CARD, -2));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(0);
        linearLayout2.setBackgroundColor(C_HEAD);
        linearLayout2.setPadding(dp(20.0f), dp(16.0f), dp(20.0f), dp(16.0f));
        linearLayout2.setGravity(16);
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        TextView text = text("率土助手", 22.0f, C_CARD, true);
        TextView text2 = text("MuMu 适配版 · 旁听采集", 11.0f, -6310968, false);
        linearLayout3.addView(text);
        linearLayout3.addView(text2);
        linearLayout2.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView text3 = text("未启动", 12.0f, -6310968, true);
        this.tvState = text3;
        linearLayout2.addView(text3);
        linearLayout.addView(linearLayout2, new ViewGroup.LayoutParams(C_CARD, -2));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(0);
        linearLayout.addView(linearLayout4, new LinearLayout.LayoutParams(C_CARD, -2));
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout5.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(16.0f));
        linearLayout4.addView(linearLayout5, new LinearLayout.LayoutParams(C_CARD, -2));
        LinearLayout linearLayout6 = new LinearLayout(this);
        linearLayout6.setOrientation(1);
        linearLayout6.setBackground(round(C_CARD, 12.0f, C_LINE));
        linearLayout6.setPadding(dp(14.0f), dp(4.0f), dp(14.0f), dp(4.0f));
        linearLayout6.setLayoutParams(new LinearLayout.LayoutParams(C_CARD, -2));
        ((LinearLayout.LayoutParams) linearLayout6.getLayoutParams()).bottomMargin = dp(12.0f);
        TextView text4 = text("—", 16.0f, C_MAIN, true);
        this.tvTun = text4;
        linearLayout6.addView(statRow("TUN", text4), statLp(0));
        TextView text5 = text("0", 16.0f, C_MAIN, true);
        this.tvFrames = text5;
        linearLayout6.addView(statRow("帧数", text5), statLp(1));
        TextView text6 = text("0", 16.0f, C_MAIN, true);
        this.tvBytes = text6;
        linearLayout6.addView(statRow("累计字节", text6), statLp(2));
        linearLayout5.addView(linearLayout6);
        LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(0);
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(C_CARD, -2);
        layoutParams.bottomMargin = dp(12.0f);
        linearLayout7.setLayoutParams(layoutParams);
        this.btnStart = btn("开始采集", -11890732, C_CARD);
        Button btn = btn("停止", -1182731, -10837792);
        this.btnStop = btn;
        btn.setEnabled(false);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams2.rightMargin = dp(8.0f);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        this.btnStart.setLayoutParams(layoutParams2);
        this.btnStop.setLayoutParams(layoutParams3);
        linearLayout7.addView(this.btnStart);
        linearLayout7.addView(this.btnStop);
        linearLayout5.addView(linearLayout7);
        int max = Math.max(170, (getResources().getDisplayMetrics().heightPixels / ((int) Math.max(1.0f, getResources().getDisplayMetrics().density))) - 340);
        int max2 = Math.max(110, max - 104);
        Math.max(56, (r4 - max) - 258);
        LinearLayout card = card(14.0f);
        LinearLayout linearLayout8 = new LinearLayout(this);
        linearLayout8.setOrientation(0);
        linearLayout8.setGravity(16);
        linearLayout8.addView(text("实时部队", 16.0f, C_MAIN, true), new LinearLayout.LayoutParams(0, -2, 1.0f));
        TextView text7 = text("", 12.0f, C_MINE, true);
        this.tvArmyMine = text7;
        linearLayout8.addView(text7);
        card.addView(linearLayout8);
        TextView text8 = text("等待数据 …", 12.0f, C_MUTED, false);
        this.tvArmyCount = text8;
        text8.setPadding(0, dp(4.0f), 0, dp(8.0f));
        card.addView(this.tvArmyCount);
        HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
        horizontalScrollView.setHorizontalScrollBarEnabled(false);
        LinearLayout linearLayout9 = new LinearLayout(this);
        linearLayout9.setOrientation(0);
        linearLayout9.setGravity(16);
        linearLayout9.setPadding(0, 0, 0, 0);
        horizontalScrollView.addView(linearLayout9, new FrameLayout.LayoutParams(-2, dp(44.0f)));
        this.btnAll = btn("全部", -11890732, C_CARD);
        this.btnMine = btn("只看我方", -1182731, -10837792);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(dp(84.0f), C_CARD);
        layoutParams4.rightMargin = dp(6.0f);
        this.btnAll.setLayoutParams(layoutParams4);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(dp(100.0f), C_CARD);
        layoutParams5.rightMargin = dp(6.0f);
        this.btnMine.setLayoutParams(layoutParams5);
        linearLayout9.addView(this.btnAll);
        linearLayout9.addView(this.btnMine);
        this.btnOrder = btn("时间↓", -1182731, -10837792);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(dp(82.0f), C_CARD);
        layoutParams6.rightMargin = dp(6.0f);
        this.btnOrder.setLayoutParams(layoutParams6);
        this.btnOrder.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.MainActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.orderDesc = !r2.orderDesc;
                MainActivity.this.btnOrder.setText(MainActivity.this.orderDesc ? "时间↓" : "时间↑");
                MainActivity.this.rebuildArmy();
            }
        });
        linearLayout9.addView(this.btnOrder);
        EditText editText = new EditText(this);
        this.etName = editText;
        editText.setHint("昵称筛选");
        this.etName.setTextSize(12.0f);
        this.etName.setSingleLine(true);
        this.etName.setTextColor(C_MAIN);
        this.etName.setHintTextColor(-6641228);
        this.etName.setBackground(round(C_CARD, 8.0f, C_LINE));
        this.etName.setPadding(dp(10.0f), 0, dp(10.0f), 0);
        this.etName.setLayoutParams(new LinearLayout.LayoutParams(dp(150.0f), C_CARD));
        this.etName.addTextChangedListener(new TextWatcher() { // from class: com.stzbmumu.helper.MainActivity.2
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
                MainActivity.this.rebuildArmy();
            }
        });
        linearLayout9.addView(this.etName);
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(C_CARD, dp(44.0f));
        layoutParams7.bottomMargin = dp(6.0f);
        horizontalScrollView.setLayoutParams(layoutParams7);
        card.addView(horizontalScrollView);
        this.llArmy = new ListView(this);
        ArmyAdapter armyAdapter = new ArmyAdapter();
        this.armyAdapter = armyAdapter;
        this.llArmy.setAdapter((ListAdapter) armyAdapter);
        this.llArmy.setDivider(null);
        this.llArmy.setDividerHeight(0);
        this.llArmy.setVerticalScrollBarEnabled(true);
        this.llArmy.setFastScrollEnabled(false);
        card.addView(this.llArmy, new LinearLayout.LayoutParams(C_CARD, dp(max2)));
        TextView text9 = text("等待数据 …", 13.0f, C_MUTED, false);
        this.tvEmpty = text9;
        text9.setGravity(17);
        this.tvEmpty.setPadding(0, dp(26.0f), 0, dp(26.0f));
        card.addView(this.tvEmpty);
        new LinearLayout.LayoutParams(C_CARD, dp(max)).bottomMargin = dp(10.0f);
        LinearLayout card2 = card(14.0f);
        card2.addView(text("运行日志", 16.0f, C_MAIN, true));
        HorizontalScrollView horizontalScrollView2 = new HorizontalScrollView(this);
        new ScrollView(this);
        horizontalScrollView2.setHorizontalScrollBarEnabled(false);
        TextView text10 = text("", 11.0f, C_MUTED, false);
        this.tvLog = text10;
        text10.setTypeface(Typeface.MONOSPACE);
        text10.setTextIsSelectable(true);
        text10.setHorizontallyScrolling(true);
        text10.setMovementMethod(new ScrollingMovementMethod());
        text10.setVerticalScrollBarEnabled(true);
        UiFix.disallowParentIntercept(text10);
        this.tvLog.setPadding(0, dp(6.0f), 0, 0);
        TextView textView = this.tvLog;
        card2.addView(this.tvLog, new LinearLayout.LayoutParams(C_CARD, dp(320.0f)));
        linearLayout5.addView(card2);
        setContentView(scrollView);
        this.btnStart.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startCapture();
            }
        });
        this.btnStop.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.MainActivity.4
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.stopCapture("手动停止");
            }
        });
        this.btnAll.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.MainActivity.5
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.onlyMine = false;
                MainActivity.this.btnAll.setBackground(MainActivity.this.round(-14789781, 9.0f, 0));
                MainActivity.this.btnAll.setTextColor(MainActivity.C_CARD);
                MainActivity.this.btnMine.setBackground(MainActivity.this.round(-1182731, 9.0f, 0));
                MainActivity.this.btnMine.setTextColor(-14267038);
                MainActivity.this.lastBuildFrame = -1L;
            }
        });
        this.btnMine.setOnClickListener(new View.OnClickListener() { // from class: com.stzbmumu.helper.MainActivity.6
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.onlyMine = true;
                MainActivity.this.btnMine.setBackground(MainActivity.this.round(-14789781, 9.0f, 0));
                MainActivity.this.btnMine.setTextColor(MainActivity.C_CARD);
                MainActivity.this.btnAll.setBackground(MainActivity.this.round(-1182731, 9.0f, 0));
                MainActivity.this.btnAll.setTextColor(-14267038);
                MainActivity.this.lastBuildFrame = -1L;
            }
        });
    }

    private LinearLayout statRow(String str, TextView textView) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        linearLayout.setPadding(0, dp(9.0f), 0, dp(9.0f));
        linearLayout.addView(text(str, 13.0f, C_MUTED, false), new LinearLayout.LayoutParams(dp(110.0f), -2));
        linearLayout.addView(textView);
        return linearLayout;
    }

    private LinearLayout statCell(String str, TextView textView) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setBackground(round(C_CARD, 12.0f, C_LINE));
        linearLayout.setPadding(dp(14.0f), dp(12.0f), dp(14.0f), dp(12.0f));
        linearLayout.setGravity(16);
        linearLayout.addView(textView);
        TextView text = text(str, 11.0f, C_MUTED, false);
        text.setPadding(0, dp(2.0f), 0, 0);
        linearLayout.addView(text);
        return linearLayout;
    }

    private LinearLayout.LayoutParams statLp(int i) {
        return new LinearLayout.LayoutParams(C_CARD, -2);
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

    /* JADX INFO: Access modifiers changed from: private */
    public static String leftText(long j) {
        if (j <= 0) {
            return "已到达";
        }
        long j2 = j / 3600;
        long j3 = (j % 3600) / 60;
        long j4 = j % 60;
        if (j2 > 0) {
            return j2 + "h" + String.format(Locale.CHINA, "%02d", Long.valueOf(j3)) + "m";
        }
        return String.format(Locale.CHINA, "%02d:%02d", Long.valueOf(j3), Long.valueOf(j4));
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void rebuildArmy() {
        List<Store.Row> rows = Store.get().rows(1200);
        Iterator<Store.Row> it = rows.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().mine) {
                i++;
            }
        }
        this.tvArmyMine.setText("我方 " + i);
        this.tvArmyCount.setText("共 " + rows.size() + " 行 · 部队 " + Store.get().armyCount() + " · 地块 " + Store.get().tileCount() + " · 对象 " + Store.get().objectCount());
        EditText editText = this.etName;
        String lowerCase = editText == null ? "" : editText.getText().toString().trim().toLowerCase();
        ArrayList arrayList = new ArrayList();
        for (Store.Row row : rows) {
            if (!this.onlyMine || row.mine) {
                if (lowerCase.length() > 0) {
                    if (!(row.name + " " + row.unionName + " " + row.targetName).toLowerCase().contains(lowerCase)) {
                    }
                }
                arrayList.add(row);
            }
        }
        Collections.sort(arrayList, new Comparator<Store.Row>() { // from class: com.stzbmumu.helper.MainActivity.7
            @Override // java.util.Comparator
            public int compare(Store.Row row2, Store.Row row3) {
                long j;
                long j2;
                boolean z = row2.left <= 0;
                if (z != (row3.left <= 0)) {
                    if (z) {
                        return 1;
                    }
                    return MainActivity.C_CARD;
                }
                if (!z) {
                    if (MainActivity.this.orderDesc) {
                        j = row2.left;
                        j2 = row3.left;
                    } else {
                        j = row3.left;
                        j2 = row2.left;
                    }
                    return Long.compare(j, j2);
                }
                return Long.compare(row3.arrive, row2.arrive);
            }
        });
        this.armyAdapter.set(arrayList);
        this.tvEmpty.setVisibility(arrayList.isEmpty() ? 0 : 8);
    }

    class ArmyAdapter extends BaseAdapter {
        List<Store.Row> data = new ArrayList();

        @Override // android.widget.Adapter
        public long getItemId(int i) {
            return i;
        }

        ArmyAdapter() {
        }

        void set(List<Store.Row> list) {
            this.data = list;
            notifyDataSetChanged();
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.data.size();
        }

        @Override // android.widget.Adapter
        public Object getItem(int i) {
            return this.data.get(i);
        }

        @Override // android.widget.Adapter
        public View getView(int i, View view, ViewGroup viewGroup) {
            return MainActivity.this.rowView(this.data.get(i));
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* JADX WARN: Removed duplicated region for block: B:14:0x00f6  */
    /* JADX WARN: Removed duplicated region for block: B:22:0x011e  */
    /* JADX WARN: Removed duplicated region for block: B:25:0x012d  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x01a5  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x01af  */
    /* JADX WARN: Removed duplicated region for block: B:45:0x01a7  */
    /* JADX WARN: Removed duplicated region for block: B:49:0x0184  */
    /* JADX WARN: Removed duplicated region for block: B:51:0x0186  */
    /* JADX WARN: Removed duplicated region for block: B:52:0x0130  */
    /* JADX WARN: Removed duplicated region for block: B:55:0x0114  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    public android.view.View rowView(com.stzbmumu.helper.Store.Row r21) {
        /*
            Method dump skipped, instructions count: 677
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.stzbmumu.helper.MainActivity.rowView(com.stzbmumu.helper.Store$Row):android.view.View");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startCapture() {
        Intent prepare = VpnService.prepare(this);
        if (prepare != null) {
            startActivityForResult(prepare, REQ_VPN);
            logLine("等待 VPN 授权 …");
        } else {
            onReady();
        }
    }

    private void onReady() {
        startForegroundService(new Intent(this, (Class<?>) CaptureService.class));
        setRunning(true);
        this.tvState.setText("运行中");
        logLine("采集已启动（路由到游戏服网段，全局流量不受影响）");
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        if (i == REQ_VPN) {
            if (i2 == C_CARD) {
                onReady();
                return;
            } else {
                logLine("授权被拒绝，无法建立 tun");
                return;
            }
        }
        super.onActivityResult(i, i2, intent);
        if (!SetupGate.onActivityResult(this, i, i2, intent) && ExportUi.onActivityResult(this, i, i2, intent)) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopCapture(String str) {
        CaptureService.requestStop(this);
        setRunning(false);
        this.tvState.setText("已停止");
        this.tvTun.setText("—");
        logLine("已停止：" + str);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setRunning(boolean z) {
        this.btnStart.setEnabled(!z);
        this.btnStop.setEnabled(z);
        this.btnStart.setBackground(round(z ? -6310984 : -11890732, 9.0f, 0));
        this.btnStop.setBackground(round(z ? -1182731 : -789002, 9.0f, 0));
    }

    @Override // com.stzbmumu.helper.CaptureService.Listener
    public void onTunUp(final String str) {
        this.ui.post(new Runnable() { // from class: com.stzbmumu.helper.MainActivity.8
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.tvTun.setText("已建立");
                MainActivity.this.tvState.setText("运行中");
                MainActivity.this.setRunning(true);
                MainActivity.this.logLine("tun 已建立 " + str);
            }
        });
    }

    @Override // com.stzbmumu.helper.CaptureService.Listener
    public void onTunDown(final String str) {
        this.ui.post(new Runnable() { // from class: com.stzbmumu.helper.MainActivity.9
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.tvTun.setText("—");
                MainActivity.this.tvState.setText("已停止");
                MainActivity.this.setRunning(false);
                MainActivity.this.logLine("tun 已关闭：" + str);
            }
        });
    }

    @Override // com.stzbmumu.helper.CaptureService.Listener
    public void onStats(long j, long j2) {
        this.lastStatFrame = j;
        this.lastStatBytes = j2;
    }

    @Override // com.stzbmumu.helper.CaptureService.Listener
    public void onLog(final String str) {
        this.ui.post(new Runnable() { // from class: com.stzbmumu.helper.MainActivity.10
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.logLine(str);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logLine(String str) {
        StringBuilder sb = log;
        sb.append('[');
        sb.append(this.fmt.format(new Date()));
        sb.append("] ");
        sb.append(str);
        sb.append('\n');
        if (log.length() > 6000) {
            StringBuilder sb2 = log;
            sb2.delete(0, sb2.length() - 6000);
        }
        TextView textView = this.tvLog;
        if (textView != null) {
            textView.setText(log.toString());
            Layout layout = textView.getLayout();
            TextView textView2 = this.tvLog;
            if (layout != null) {
                int height = layout.getHeight() - textView2.getHeight();
                if (height > 0) {
                    this.tvLog.scrollTo(0, height);
                }
            }
        }
    }
}
