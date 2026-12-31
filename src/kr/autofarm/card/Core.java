package kr.autofarm.card;

import android.accessibilityservice.*;
import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.view.accessibility.*;
import android.widget.*;
import java.util.concurrent.*;

/** 게임 화면을 읽고 카드를 누르는 접근성 서비스. */
public class Core extends AccessibilityService {
    static final String GAME = "com.kgameboys.abgmk";
    static final class Frame { final int[] px; final int w, h; Frame(int[] p, int w, int h) { px = p; this.w = w; this.h = h; } }
    static volatile Core live;
    static volatile String status = "멈춤";
    static volatile boolean running;

    private HandlerThread th; private Handler work, ui; private Reader reader; private final Brain brain = new Brain();
    private WindowManager wm; private LinearLayout box; private TextView btn, txt; private WindowManager.LayoutParams lp;
    private volatile String lastPkg = ""; private String logged = ""; private int shotFails;
    private volatile long gen; private Collect col = new Collect(); private Scene scene; private final Flow flow = new Flow(); private float[] prevT; private long moved; private boolean oddSaved, sizeSaid; private int runsSeen; private long beatAt, oddAt; private boolean fight, doubt; private int away; private long trust; private int[] buf = new int[0]; private volatile int lost;

    private Svc host; private final Handler once = new Handler(Looper.getMainLooper()); private final Runnable setup = this::setup;
    void attach(Svc s) { host = s; attachBaseContext(s); }
    /** 업데이트 직후에는 한꺼번에 여러 번 연결된다. 잠잠해진 뒤 한 번만 준비한다. */
    @Override protected void onServiceConnected() { if (host == null) { setup(); return; } once.removeCallbacks(setup); once.postDelayed(setup, 600); }
    private void setup() {
        if (host != null && !linked() && host.rotate()) return;
        boolean was = running; if (was) beat(true); close();
        Store.load(this); reader = new Reader(Store.atlas, Store.grades()); reader.setFree(Store.free); reader.setRoll(Store.roll); scene = new Scene(Store.scenes); scene.stages = new Stages(Store.map);
        ui = new Handler(Looper.getMainLooper()); th = new HandlerThread("card"); th.start(); work = new Handler(th.getLooper());
        live = this; running = false; status = "멈춤"; overlay(); Store.log(this, "서비스 연결 · 안드로이드 " + Build.VERSION.SDK_INT + " " + Build.MODEL + (linked() ? "" : " · 연결 끊김"));
        if (Build.VERSION.SDK_INT >= 33) setCacheEnabled(false);
        Store.watch(this); Store.exits(this); tally = new Tally(Store.digit); android.content.Context cx0 = getApplicationContext(); new Thread(() -> Store.study(cx0)).start(); resume(was);
    }
    /** 실행 중에 앱이 강제로 꺼졌다가 다시 연결되면 덱과 판 수를 그대로 두고 이어서 한다. */
    private void resume(boolean was) {
        SharedPreferences p = Store.prefs(this); long now = System.currentTimeMillis(), gap = now - p.getLong("beat", 0);
        if (was && p.getBoolean("on", false)) { Store.log(this, "연결을 바꿔 이어서 진행"); front(true); start(p.getInt("onRuns", 0), p.getInt("onPicks", 0)); return; }
        if (p.getBoolean("wait", false)) { // 연결이 끊겨 멈춰 있었다. 접근성을 껐다 켰으면 이어서 한다.
            p.edit().putBoolean("wait", false).apply(); if (gap >= 0 && gap < 86400000L) { Store.log(this, "접근성이 다시 연결돼 이어서 시작"); front(true); start(p.getInt("onRuns", 0), p.getInt("onPicks", 0)); return; }
        }
        if (!p.getBoolean("on", false)) return;
        // 업데이트 직후에는 몇 초 사이에 여러 번 연결된다. 한 번 꺼진 것을 여러 번으로 세지 않는다.
        long first = p.getLong("resumeAt", 0), last = p.getLong("resumeLast", 0); int n = now - first > 1800000 ? 0 : p.getInt("resumes", 0); boolean dup = n > 0 && now >= last && now - last < 20000;
        if (gap > 900000 || gap < 0 || n >= 8 && !dup) { p.edit().putBoolean("on", false).apply(); Store.log(this, "이어서 하지 않음 · 꺼진 지 " + gap / 1000 + "초 · 최근 재시작 " + n + "번"); alert("매크로가 멈췄어요", gap > 900000 || gap < 0 ? "꺼진 지 오래돼서 이어서 하지 않았어요. 시작을 눌러 주세요." : "앱이 자꾸 꺼져서 멈췄어요. 시작을 눌러 주세요."); return; }
        p.edit().putInt("resumes", dup ? n : n + 1).putLong("resumeAt", n == 0 ? now : first).putLong("resumeLast", dup ? last : now).commit();
        Store.log(this, "꺼져서 이어서 시작 · " + gap / 1000 + "초 전까지 실행"); front(true); start(p.getInt("onRuns", 0), p.getInt("onPicks", 0));
    }
    private synchronized void beat(boolean on) { if (on && !running) return; beatAt = SystemClock.uptimeMillis(); Store.prefs(this).edit().putBoolean("on", on).putLong("beat", System.currentTimeMillis()).putInt("onRuns", flow.runs).putInt("onPicks", brain.picks).putInt("onGold", brain.goldUsed).putInt("onBan", brain.banUsed).putInt("onKeyBan", brain.keyBanUsed).putInt("onStage", flow.cur).apply(); }
    @Override public void onAccessibilityEvent(AccessibilityEvent e) {
        CharSequence p = e.getPackageName(); if (p != null && !p.toString().equals("com.android.systemui")) lastPkg = p.toString();
    }
    @Override public void onInterrupt() { }
    @Override public boolean onUnbind(Intent i) { if (live == this) beat(false); once.removeCallbacks(setup); close(); return super.onUnbind(i); }
    @Override public void onDestroy() { close(); super.onDestroy(); }
    private void close() {
        running = false; gen++; if (live == this) live = null;
        if (box != null) try { wm.removeView(box); } catch (RuntimeException ignored) { }
        box = null; if (th != null) th.quitSafely();
    }

    // ---- 떠 있는 버튼 ----
    private void overlay() {
        wm = (WindowManager) getSystemService(WINDOW_SERVICE); float d = getResources().getDisplayMetrics().density;
        box = new LinearLayout(this); box.setGravity(Gravity.CENTER_VERTICAL); int p = (int) (4 * d); box.setPadding(p, 0, p, 0);
        GradientDrawable g = new GradientDrawable(); g.setColor(0xE010202B); g.setCornerRadius(10 * d); box.setBackground(g);
        btn = new TextView(this); btn.setTextSize(13); btn.setTypeface(Typeface.DEFAULT_BOLD); btn.setPadding(2 * p, p, 2 * p, p);
        txt = new TextView(this); txt.setTextSize(11); txt.setTextColor(0xFFE6EEF2); txt.setMaxWidth((int) (170 * d)); txt.setMaxLines(1); txt.setPadding(p, 0, p, 0);
        box.addView(btn); box.addView(txt);
        lp = new WindowManager.LayoutParams(-2, -2, WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS, PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.LEFT; Point s = new Point(); wm.getDefaultDisplay().getRealSize(s);
        lp.x = 0; lp.y = 0;
        View.OnTouchListener drag = new View.OnTouchListener() {
            float x, y; int ox, oy; boolean moved;
            @Override public boolean onTouch(View v, MotionEvent e) {
                switch (e.getAction()) {
                    case MotionEvent.ACTION_DOWN: x = e.getRawX(); y = e.getRawY(); ox = lp.x; oy = lp.y; moved = false; return true;
                    case MotionEvent.ACTION_MOVE:
                        if (Math.abs(e.getRawX() - x) + Math.abs(e.getRawY() - y) > 12 * d) moved = true;
                        if (moved && box != null) { lp.x = ox + (int) (e.getRawX() - x); lp.y = oy + (int) (e.getRawY() - y); wm.updateViewLayout(box, lp); } return true;
                    case MotionEvent.ACTION_UP: if (!moved && v == btn) v.performClick(); return true;
                    default: return true;
                }
            }
        };
        btn.setOnClickListener(v -> toggle()); btn.setOnTouchListener(drag); txt.setOnTouchListener(drag); wm.addView(box, lp); paint();
    }
    private void paint() {
        ui.post(() -> {
            if (box == null) return;
            btn.setText(active() ? "정지" : "시작"); btn.setTextColor(active() ? 0xFFFF9B8E : 0xFF5CE6CC); txt.setText(status);
        });
    }
    private void say(String s) {
        if (s.equals(status)) return; status = s; paint();
        if (!s.equals(logged)) { logged = s; Store.log(this, s); }
    }
    void toggle() { if (active()) halt("멈춤"); else begin(); }
    /** 돌고 있거나, 연결이 끊겨 다시 시도하는 중 */
    static boolean active() { return running || waiting; }
    static volatile boolean waiting;
    void begin() {
        if (Build.VERSION.SDK_INT < 30 && !Cap.on()) {
            Toast.makeText(this, "먼저 화면 공유를 시작하세요", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return;
        }
        Store.load(this); front(true);
        if (Store.shuffle && !Store.collect) Store.refill(this);
        if (Store.deck().isEmpty() && !Store.collect) { Toast.makeText(this, "덱에 카드를 먼저 넣으세요", Toast.LENGTH_LONG).show(); say("덱이 비어 있음"); return; }
        if (Store.collect) Store.prefs(this).edit().putBoolean("on", false).apply();
        start(0, 0);
    }
    private void start(int runs, int picks) {
        long g = ++gen; running = true; waiting = false; shotFails = 0; idle = 0; once.removeCallbacks(retry); if (runs + picks == 0) { Store.prefs(this).edit().putLong("runAt", System.currentTimeMillis()).putInt("retries", 0).apply(); key = ""; progress = 0; picked.clear(); told = false; quiet(); } if (progress == 0) progress = SystemClock.uptimeMillis(); if (runs + picks == 0 || gain == 0) { gain = SystemClock.uptimeMillis(); gainKey = picks + "/" + runs; esc = 0; }
        Store.log(this, "시작 · " + Store.deckName() + " " + Store.names() + " · 무료 리롤 " + (Store.rerolls > 0 ? "항상" : "끔") + " · 골드 리롤 " + Store.GOLD[Store.gold] + " · 자동 " + (Store.auto ? java.util.Arrays.toString(Store.opt) : "끔") + (Store.collect ? " · 화면 수집" : " · 터치 " + (Store.touch ? "켬" : "끔")) + " · 잔향 " + Echo.text(Store.echo) + " · 스테이지 " + Stages.NAMES[Store.opt[Flow.STAGE]] + " · 화면 " + (Cap.on() ? "공유" : "접근성"));
        work.post(() -> { if (g != gen) return; brain.reset(); brain.picks = picks; if (runs + picks > 0) { SharedPreferences o = Store.prefs(this); brain.goldUsed = o.getInt("onGold", 0); brain.banUsed = o.getInt("onBan", 0); brain.keyBanUsed = o.getInt("onKeyBan", 0); } flow.reset(); flow.runs = runsSeen = runs; if (runs + picks > 0) flow.deep = -1; if (runs + picks > 0) flow.cur = Store.prefs(this).getInt("onStage", -1); if (!Store.collect) beat(true); lost = 0; prevT = null; guard.reset(); busy = 0; oddSaved = sizeSaid = false; moved = SystemClock.uptimeMillis(); col = new Collect(); loop(g); }); say("게임 화면 확인 중");
    }
    /** 연결이 끊겨 더 할 수 없다. 접근성을 껐다 켜면 하던 판부터 이어서 한다. */
    private void cut() {
        SharedPreferences p = Store.prefs(this); int n = p.getInt("retries", 0) + 1; long ms = n <= 12 ? 300000 : 1800000;
        halt("연결 끊김 · " + ms / 60000 + "분 뒤 다시 시도"); waiting = true; p.edit().putBoolean("wait", true).putInt("retries", n).commit(); front(true); paint();
        if (n == 1 || n % 12 == 0) alert("안드로이드와 연결이 끊겼어요", ms / 60000 + "분마다 스스로 다시 시도해요. 급하면 접근성에서 오토팜 카드를 껐다 켜 주세요.");
        once.removeCallbacks(retry); once.postDelayed(retry, ms);
    }
    /** 끊긴 뒤 다시 시도: 앱을 새로 띄우면 안드로이드가 다시 연결하고, 하던 판을 이어서 한다. */
    private final Runnable retry = () -> {
        if (running || !Store.prefs(this).getBoolean("wait", false)) return;
        Store.log(this, "다시 시도 " + Store.prefs(this).getInt("retries", 0) + "번째 · 앱을 다시 띄움"); android.os.Process.killProcess(android.os.Process.myPid());
    };
    /** 터치가 게임에 닿지 않을 때. 남은 연결로 바꾸고, 다 써 봤으면 앱을 다시 띄우고, 그래도 안 되면 간격을 두고 다시 시도한다. */
    private void relink(String why) {
        Store.log(this, why); idle = 0; lost = 0; if (host != null && host.rotate()) return; if (!heal()) cut();
    }

    // ---- 게임 다시 켜기 ----
    private final Guard guard = new Guard(); private volatile long busy;
    /** 게임이 꺼졌거나 굳었으면 다시 연다. 하던 판은 게임이 저장해 두어 이어진다. 다시 여는 동안 true. */
    private boolean guard(String p, long now) {
        if (Store.collect || !Store.auto || !Store.touch || Store.opt[Flow.REOPEN] != 0) return false;
        boolean game = p.isEmpty() || p.equals(GAME) || now < trust, home = p.equals("android") || p.equals(launcher());
        int r = guard.step(now, game, p, home, progress, gain); if (r == Guard.NONE) return false;
        if (r == Guard.GIVE) { alert("게임을 다시 켜도 진행이 안 돼요", guard.why + ". 세 번 다시 켜 봤어요. 30분마다 더 해 볼게요. 화면을 확인해 주세요."); return false; }
        note("게임을 다시 켰어요", guard.why + " · " + guard.tries + "번째"); busy = now + (r == Guard.RESTART ? 9000 : 4000); progress = now;
        if (r == Guard.OPEN) { ui.post(this::openGame); return true; }
        ui.post(() -> { performGlobalAction(GLOBAL_ACTION_RECENTS); ui.postDelayed(() -> { boolean ok = dismiss(); Store.log(this, ok ? "최근 앱에서 게임을 닫음" : "최근 앱에서 게임을 찾지 못해 열기만 함"); ui.postDelayed(this::openGame, 1800); }, 2200); });
        return true;
    }
    private void openGame() {
        try { Intent i = getPackageManager().getLaunchIntentForPackage(GAME); if (i != null) startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); else Store.log(this, "게임이 설치돼 있지 않음"); } catch (RuntimeException e) { Store.log(this, "게임 열기 실패 " + e); }
    }
    private String launcher() {
        try { android.content.pm.ResolveInfo r = getPackageManager().resolveActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), android.content.pm.PackageManager.MATCH_DEFAULT_ONLY); if (r != null && r.activityInfo != null) return r.activityInfo.packageName; } catch (RuntimeException ignored) { } return "com.android.launcher3";
    }
    /** 최근 앱 화면에서 게임 카드의 "닫기"를 쓴다. 이름이 게임과 똑같은 카드만 닫는다. */
    private boolean dismiss() {
        try {
            String name = String.valueOf(getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(GAME, 0))); AccessibilityNodeInfo root = getRootInActiveWindow(); if (root == null || GAME.contentEquals(String.valueOf(root.getPackageName()))) return false;
            java.util.ArrayDeque<AccessibilityNodeInfo> q = new java.util.ArrayDeque<>(); q.add(root); int n = 0;
            while (!q.isEmpty() && n++ < 400) { AccessibilityNodeInfo x = q.poll();
                if (x.getContentDescription() != null && name.contentEquals(x.getContentDescription())) for (AccessibilityNodeInfo.AccessibilityAction a : x.getActionList()) { String l = String.valueOf(a.getLabel()); if (l.equals("Close") || l.equals("닫기")) return x.performAction(a.getId()); }
                for (int i = 0; i < x.getChildCount(); i++) { AccessibilityNodeInfo c = x.getChild(i); if (c != null) q.add(c); } }
        } catch (Exception e) { Store.log(this, "게임 닫기 실패 " + e); } return false;
    }
    // ---- 화면 공유 확인 ----
    static volatile boolean noShare; private long oneAt; // noShare: 스스로 켜 봤는데 안 됐음
    /** 이름 모를 창에서 45초 동안 진행이 없는데 밝은 카드가 한 장만 있으면 그 카드를 누른다. */
    private boolean single(Frame f, String sn, long now, boolean fit) {
        if (!fit || !sn.isEmpty() || !Store.auto || !Store.touch || now - progress < 45000 || now - oneAt < 5000) return false; int y = Reader.loneY(f.px, f.w, f.h); if (y < 0) return false;
        oneAt = now; Store.log(this, "막힌 화면에서 한 장뿐인 카드를 누름 360," + y); Store.shot(this, f.px, f.w, f.h, "odd", 60, 90); tap(360 * f.w / 720, y * f.h / 1280, f.w, f.h); return true;
    }
    private long offAt = -1; private boolean offTold, offTried;
    /** 켜 두었던 화면 공유가 꺼지면 앱을 잠깐 앞에 띄워 다시 켜 달라고 안드로이드에 청한다. 허용 창이 떠서 못 켜면 게임으로 돌아오고, 다시 시도하지 않는다. */
    private void reshare(long now) {
        offTried = true; busy = now + 14000; Store.log(this, "화면 공유를 다시 켜는 중");
        ui.post(() -> { try { startActivity(new Intent(this, Main.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK).putExtra("share", true)); } catch (RuntimeException e) { Store.log(this, "앱 열기 실패 " + e); } });
        ui.postDelayed(() -> { if (!running) return; if (!Cap.on()) { noShare = true; Store.log(this, "화면 공유를 스스로 켜지 못함"); performGlobalAction(GLOBAL_ACTION_BACK); } ui.postDelayed(this::openGame, 700); }, Build.VERSION.SDK_INT >= 34 ? 7000 : 9000);
    }
    /** 켜 둔 화면 공유가 꺼진 채 3분이 지나면 한 번 알린다. 앱에서 직접 끈 것은 알리지 않는다. */
    private void shared(long now) {
        if (Cap.on()) { offAt = -1; offTold = offTried = false; return; } if (offTold || Store.collect || !Store.prefs(this).getBoolean("cap", false)) return;
        if (offAt < 0) offAt = now; else if (now - offAt > 15000 && !offTried && !noShare && linked()) reshare(now); else if (now - offAt > 180000) { offTold = true; note("화면 공유가 꺼졌어요", "파밍은 계속되지만 느려져요. 오토팜 카드 → 앱 관리 → 화면 공유 시작을 눌러 주세요."); }
    }
    private String going() { return Cap.on() || !Store.prefs(this).getBoolean("cap", false) ? "진행 중" : "공유 꺼짐"; }

    // ---- 알림 ----
    /** 멈춘 것은 아니지만 알아 두면 좋은 일. 빨간 멈춤 알림과 따로 보낸다. */
    private void note(String title, String text) {
        Store.log(this, "안내: " + title + " · " + text); String hook = Store.prefs(this).getString("hook", ""); if (!hook.isEmpty()) Hook.later(hook, "🟡 **" + title + "**\n" + text, r -> { if (r != null) Store.log(this, "디스코드로 보내지 못함 · " + r); });
        try {
            NotificationManager m = getSystemService(NotificationManager.class); if (Build.VERSION.SDK_INT >= 26) m.createNotificationChannel(new NotificationChannel("note", "안내", NotificationManager.IMPORTANCE_DEFAULT));
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "note") : new Notification.Builder(this);
            m.notify(4, b.setSmallIcon(R.drawable.ic).setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE)).build());
        } catch (RuntimeException e) { Store.log(this, "안내 실패 " + e); }
    }
    private void alert(String title, String text) {
        Store.log(this, "알림: " + title + " · " + text); String hook = Store.prefs(this).getString("hook", ""); if (!hook.isEmpty()) { Store.prefs(this).edit().putBoolean("sent", true).commit(); Hook.later(hook, "🔴 **" + title + "**\n" + text, r -> { if (r != null) Store.log(this, "디스코드로 보내지 못함 · " + r); }); }
        try {
            NotificationManager m = getSystemService(NotificationManager.class); if (Build.VERSION.SDK_INT >= 26) m.createNotificationChannel(new NotificationChannel("alert", "멈춤 알림", NotificationManager.IMPORTANCE_HIGH));
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "alert") : new Notification.Builder(this).setPriority(Notification.PRIORITY_HIGH);
            m.notify(3, b.setSmallIcon(R.drawable.ic).setContentTitle(title).setContentText(text).setStyle(new Notification.BigTextStyle().bigText(text)).setAutoCancel(true).setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE)).build());
        } catch (RuntimeException e) { Store.log(this, "알림 실패 " + e); }
    }
    /** 알림을 보낸 뒤 다시 진행되면 한 번 알려 준다. */
    private void fine() { if (!Store.prefs(this).getBoolean("sent", false)) return; Store.prefs(this).edit().putBoolean("sent", false).apply(); String hook = Store.prefs(this).getString("hook", ""); if (!hook.isEmpty()) Hook.later(hook, "🟢 다시 진행하고 있어요 · " + (flow.cur < 0 ? "" : Stages.NAMES[flow.cur] + " · ") + flow.runs + "판", r -> { }); }
    private void quiet() { try { getSystemService(NotificationManager.class).cancel(3); } catch (RuntimeException ignored) { } }

    // ---- 진행 확인 ----
    static final long STUCK = 300000; private String key = ""; private volatile long progress; private boolean told; private volatile int idle; private int ax = -99, ay = -99;
    /** 창, 고른 카드 수, 판 수 가운데 하나라도 바뀌면 진행한 것이다. */
    private String gainKey = ""; private volatile long gain; private int esc; private long escAt; private int escX = -99, escY = -99; private boolean slow;
    private void moved(String scene) {
        String gk = brain.picks + "/" + flow.runs; if (!gk.equals(gainKey)) { gainKey = gk; gain = SystemClock.uptimeMillis(); esc = 0; if (slow) { slow = false; told = false; quiet(); } fine(); }
        String k = (scene.equals("fight") || scene.equals("fast") ? "" : scene) + "/" + brain.picks + "/" + flow.runs; if (k.equals(key)) return;
        key = k; progress = SystemClock.uptimeMillis(); idle = 0; if (host != null) host.good(); if (told && !slow) { told = false; quiet(); } SharedPreferences p = Store.prefs(this); if (p.getInt("retries", 0) > 0) { p.edit().putInt("retries", 0).apply(); quiet(); }
    }
    /** 모르는 창에서 1분 반 동안 진행이 없으면 X를 눌러 닫는다. 카드 선택이나 판 끝이 없이 다섯 번 닫았으면 그만두고 알린다. */
    private boolean escape(Frame f, String sn, long now, boolean fit) {
        if (!fit || !sn.isEmpty() || !Store.auto || !Store.touch || now - progress < 90000 || now - escAt < 6000 || esc > 5) return false;
        escAt = now; int[] x = scene.xButton(); if (x == null) { escX = -99; return false; }
        if (Math.abs(x[0] - escX) > 4 || Math.abs(x[1] - escY) > 4) { escX = x[0]; escY = x[1]; return false; } // 두 번 같은 자리에 보일 때만
        if (++esc > 5) { if (!told) { told = slow = true; alert("모르는 창에서 빠져나오지 못했어요", "다섯 번 닫았는데 같은 자리로 돌아와요. 화면을 확인해 주세요."); } return false; }
        escX = -99; Store.log(this, "모르는 창을 X로 닫음 " + esc + "번째 · " + x[0] + "," + x[1]); Store.shot(this, f.px, f.w, f.h, "odd", 60, 90); tap(x[0] * f.w / 720, x[1] * f.h / 1280, f.w, f.h); return true;
    }
    /** 누른 뒤에도 화면이 그대로인 횟수를 센다. 잔향 교환은 같은 자리를 여러 번 누르는 것이 정상이라 뺀다. */
    private void pressed(int x, int y, boolean card, String scene) {
        if (!Store.touch || scene.equals("last")) return; boolean same = Math.abs(x - ax) < 6 && Math.abs(y - ay) < 6; ax = x; ay = y; if (!card && !same) idle = 0;
        if (++idle >= (card ? 9 : 6)) relink("눌러도 화면이 그대로임 " + idle + "번 · " + status);
    }

    // ---- 모르고 거절한 창 모으기 ----
    private final java.util.List<float[]> met = new java.util.ArrayList<>();
    /** 이름을 모르는 창을 거절하거나 닫을 때, 처음 보는 모양이면 사진을 남긴다. */
    private void unknown(Frame f, int by) {
        float[] s = new float[1 + 24 * 24]; int top = Math.max(120, by - 640), n = 1;
        for (int y = 0; y < 24; y++) for (int x = 0; x < 24; x++) { int px = (110 + x * 500 / 23) * f.w / 720, py = (top + y * (by - top - 30) / 23) * f.h / 1280; float v = 0; for (int b = 0; b < 6; b++) for (int a = 0; a < 6; a++) { int c = f.px[Math.min(f.h - 1, py + b) * f.w + Math.min(f.w - 1, px + a)]; v += (c >> 8 & 255); } s[n++] = v / 36; }
        for (float[] o : met) { if (Math.abs(o[0] - by) > 8) continue; float d = 0; for (int i = 1; i < s.length; i++) d += Math.abs(o[i] - s[i]); if (d / (s.length - 1) < 9) return; }
        s[0] = by; if (met.size() > 40) met.remove(0); met.add(s); Store.shot(this, f.px, f.w, f.h, "new", 24, 85); Store.log(this, "모르는 창을 거절하고 사진을 남김");
    }

    // ---- 판 기록 ----
    private Tally tally; private boolean tallied; private long winAt = -1, readAt; private int lastGold = -2, lastExp = -2; private final java.util.Set<Integer> picked = new java.util.LinkedHashSet<>();
    /** 승리 화면의 숫자가 두 번 같게 읽힐 때까지 잠깐 기다렸다가 기록한다. 기다려야 하면 true. */
    private boolean tally(Frame f, long now) {
        if (tallied) return false; if (winAt < 0) { winAt = now; lastGold = lastExp = -2; } else if (now - readAt < 330) return true; readAt = now; // 숫자가 올라가는 중일 수 있어 간격을 두고 비교한다
        tally.read(f.px, f.w, f.h); boolean same = tally.gold == lastGold && tally.exp == lastExp; lastGold = tally.gold; lastExp = tally.exp;
        if (!(same && tally.all()) && now - winAt < 5000) return true;
        tallied = true; SharedPreferences p = Store.prefs(this); long at = System.currentTimeMillis(), from = p.getLong("runAt", 0); p.edit().putLong("runAt", at).apply();
        Tally.Run r = new Tally.Run(); r.at = at; r.stage = flow.cur; r.deep = flow.deep; r.wall = flow.cur >= 0 && from > 0 && at - from < 7200000 && at > from ? (int) ((at - from) / 1000) : -1; r.sec = tally.sec; r.gold = tally.gold; r.exp = tally.exp; r.picks = brain.picks; r.learn = !Store.learn || Store.learnt.active == 0 ? -1 : Store.learning ? 1 : 0;
        StringBuilder c = new StringBuilder(); for (int id : picked) c.append(c.length() > 0 ? ";" : "").append(id); r.cards = c.toString(); picked.clear(); Store.addRun(this, r); Store.nextRun(this); android.content.Context cx = getApplicationContext(); Thread st = new Thread(() -> Store.study(cx)); st.setPriority(Thread.MIN_PRIORITY); st.start();
        Store.log(this, "판 기록 · 걸린 시간 " + Tally.clock(r.wall) + " · 게임 시간 " + Tally.clock(r.sec) + " · EXP " + r.exp + " · 골드 " + r.gold); return false;
    }
    void halt(String why) { running = false; gen++; beat(false); Store.prefs(this).edit().putBoolean("wait", false).apply(); front(false); waiting = false; once.removeCallbacks(retry); say(why); paint(); if (why.equals("멈춤")) quiet(); else if (!why.startsWith("연결 끊김")) alert("매크로가 멈췄어요", why); }

    // ---- 판독 반복 ----
    private void loop(long g) {
        if (!running || g != gen) return; long t = SystemClock.uptimeMillis(); if (t - beatAt > 15000 && !Store.collect) beat(true);
        if (t - progress > STUCK && !told && !Store.collect) { told = true; alert("5분째 진행이 없어요", "지금 상태: " + status + ". 화면을 확인해 주세요."); }
        else if (gain > 0 && t - gain > 900000 && !told && !Store.collect) { told = slow = true; alert("15분째 카드 선택도 판 끝도 없어요", "지금 상태: " + status + ". 화면을 확인해 주세요."); }
        shared(t); if (t < busy) { say("게임을 다시 켜는 중"); next(g, 1000); return; }
        String p = front();
        if (shotFails == 0 && linked() && guard(p, t)) { next(g, 1000); return; }
        doubt = false;
        if (!p.isEmpty() && !p.equals(GAME) && t > trust) {
            away++; if (away == 4) Store.log(this, "앞에 있는 앱 " + p + " · 연결 " + (linked() ? "살아 있음" : "끊김"));
            if (away == 8 && !linked()) { if (!heal()) cut(); return; }
            // 안드로이드가 옛 정보를 줄 때가 있다. 가끔 화면을 직접 보고 게임이면 계속한다.
            if (away % 4 != 0) { say("게임이 앞에 없음"); next(g, 1000); return; }
            doubt = true;
        } else away = 0;
        if (Cap.on()) { Cap c = Cap.live; handle(c == null ? null : c.frame(), g); next(g, Math.max(80, (fight ? 330 : 170) - (SystemClock.uptimeMillis() - t))); }
        else if (Build.VERSION.SDK_INT >= 30) shot(g);
        else { halt("화면 공유가 끊겨 멈춤"); }
    }
    private void next(long g, long ms) { if (running && g == gen) work.postDelayed(() -> loop(g), ms); }
    private String front() {
        try { AccessibilityNodeInfo n = getRootInActiveWindow(); if (n != null && n.getPackageName() != null) return n.getPackageName().toString(); } catch (RuntimeException ignored) { }
        return ""; // 모르면 화면을 보고 판단한다
    }
    private void shot(long g) {
        if (Build.VERSION.SDK_INT < 30) return;
        takeScreenshot(Display.DEFAULT_DISPLAY, r -> work.post(r), new TakeScreenshotCallback() {
            @Override public void onSuccess(ScreenshotResult r) {
                Frame f = null;
                try (android.hardware.HardwareBuffer hb = r.getHardwareBuffer()) {
                    Bitmap h = Bitmap.wrapHardwareBuffer(hb, r.getColorSpace());
                    if (h != null) { Bitmap b = h.copy(Bitmap.Config.ARGB_8888, false); h.recycle(); if (b != null) { int w = b.getWidth(), k = b.getHeight(); if (buf.length != w * k) buf = new int[w * k]; int[] px = buf; b.getPixels(px, 0, w, 0, 0, w, k); b.recycle(); f = new Frame(px, w, k); } }
                } catch (RuntimeException e) { Store.log(Core.this, "화면 변환 오류 " + e); }
                shotFails = 0; handle(f, g); next(g, Build.VERSION.SDK_INT >= 34 ? 340 : 1010);
            }
            @Override public void onFailure(int code) {
                if (code == ERROR_TAKE_SCREENSHOT_INTERVAL_TIME_SHORT) { next(g, 400); return; }
                if (code == ERROR_TAKE_SCREENSHOT_NO_ACCESSIBILITY_ACCESS) { halt("접근성 화면 권한이 없어 멈춤"); return; }
                // 화면이 잠깐 안 나오는 일은 있다. 멈추지 않고 간격을 늘려 다시 시도한다.
                shotFails++; if (shotFails == 1 || shotFails % 20 == 0) Store.log(Core.this, "화면 받기 실패 " + shotFails + "번 (" + code + ") · 연결 " + (linked() ? "살아 있음" : "끊김"));
                if (shotFails % 4 == 3 && (code == ERROR_TAKE_SCREENSHOT_INTERNAL_ERROR || !linked()) && host != null && host.rotate()) { next(g, 1500); return; }
                if ((shotFails == 8 && !linked() || shotFails == 30) && heal()) return;
                if (shotFails >= 8 && !linked()) { cut(); return; }
                if (shotFails >= 600) { cut(); return; }
                if (shotFails >= 8) say("화면을 기다리는 중 (" + code + ")"); next(g, shotFails < 8 ? 700 : 3000);
            }
        });
    }
    /** 실행 중에는 알림을 띄워 안드로이드가 쉬는 앱으로 보고 끄지 않게 한다. */
    private void front(boolean on) {
        try {
            Service f = host == null ? this : host; if (!on) { f.stopForeground(true); return; }
            if (Build.VERSION.SDK_INT >= 26) getSystemService(NotificationManager.class).createNotificationChannel(new NotificationChannel("run", "자동 진행", NotificationManager.IMPORTANCE_LOW));
            Notification.Builder b = Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this, "run") : new Notification.Builder(this);
            f.startForeground(2, b.setSmallIcon(R.drawable.ic).setContentTitle("오토팜 카드 실행 중").setContentIntent(PendingIntent.getActivity(this, 0, new Intent(this, Main.class), PendingIntent.FLAG_IMMUTABLE)).setOngoing(true).build());
            Store.log(this, "앱 유지 켬");
        } catch (RuntimeException e) { Store.log(this, "앱 유지 실패 " + e); }
    }
    /** 켜져 있다고 나오지만 안드로이드와의 연결이 끊긴 상태. 접근성을 껐다 켜야 돌아온다. */
    static boolean broken() { Core s = live; return s != null && Build.VERSION.SDK_INT >= 30 && !s.linked(); }
    private boolean linked() { try { return getServiceInfo() != null; } catch (RuntimeException e) { return false; } }
    /** 접근성 연결이 끊긴 채 켜져 있으면 앱을 다시 띄운다. 안드로이드가 새로 연결해 주고, 하던 판은 이어서 한다. 30분에 세 번까지만 한다. */
    private boolean heal() {
        SharedPreferences p = Store.prefs(this); long now = System.currentTimeMillis(), first = p.getLong("healAt", 0); int n = now - first > 1800000 ? 0 : p.getInt("heals", 0);
        if (n >= 3) { Store.log(this, "다시 연결을 세 번 해도 안 됨"); return false; }
        p.edit().putInt("heals", n + 1).putLong("healAt", n == 0 ? now : first).putBoolean("on", true).putLong("beat", now).putInt("onRuns", flow.runs).putInt("onPicks", brain.picks).commit();
        Store.log(this, "접근성 연결이 끊겨 앱을 다시 띄움"); android.os.Process.killProcess(android.os.Process.myPid()); return true;
    }
    private void handle(Frame f, long g) {
        if (g != gen || f == null) return;
        try {
            if (Store.collect) { // 수집 중에는 절대 누르지 않는다.
                if (col.want(f.px, f.w, f.h, SystemClock.uptimeMillis())) Store.shot(this, f.px, f.w, f.h, "scene", 250, 75);
                say("화면 수집 중 · " + col.count + "장 · 터치 안 함"); return;
            }
            long now = SystemClock.uptimeMillis(); boolean fit = Scene.fits(f.w, f.h); fight = false; Scene.Hit sh = null;
            if (fit) { scene.set(f.px, f.w, f.h); sh = scene.read(); fight = sh.name.equals("fight") || sh.name.equals("fast"); }
            if (doubt) {
                boolean game = sh != null && !sh.name.isEmpty() && !sh.name.equals("no") && !sh.name.equals("close") || reader.read(f.px, f.w, f.h).strong() >= 2;
                if (!game) { say("게임이 앞에 없음"); return; }
                Store.log(this, "화면으로 게임 확인"); trust = now + 30000; away = 0;
            }
            String sn = sh == null ? "" : sh.name; moved(sn); if (!sn.equals("win") && !sn.isEmpty()) { tallied = false; winAt = -1; }
            if (Store.auto && Store.touch) {
                if (fit) {
                    if (sn.equals("win") && tally(f, now)) { moved = now; say("결과 읽는 중"); return; }
                    flow.echo = Store.echo; Flow.Act w = flow.step(scene, sh, Store.opt.clone(), now);
                    if (w != null) {
                        moved = now; oddSaved = false; prevT = null;
                        if (w.shot) Store.shot(this, f.px, f.w, f.h, "flow", 60, 80);
                        if (flow.runs > runsSeen) {
                            runsSeen = flow.runs; Store.log(this, flow.runs + "판 끝 · " + (flow.cur < 0 ? "" : Stages.NAMES[flow.cur] + " · ") + Store.deckName() + " · 카드 " + brain.picks + "장 · 골드 리롤 " + brain.goldUsed + "번 · 밴 " + brain.banUsed + "+" + brain.keyBanUsed + "번"); brain.reset();
                            if (Store.shuffle && !w.stop) Store.refill(this);
                        }
                        if (w.stop) { halt(w.why); return; }
                        if (!w.why.isEmpty()) say(w.why + (flow.runs > 0 ? " · " + flow.runs + "판" : ""));
                        int x = w.x * f.w / 720, y = w.y * f.h / 1280;
                        if (w.fast) fast(x, y); else if (w.drag) drag(x, y, w.y2 * f.h / 1280); else if (w.tap) { if (sn.equals("no") || sn.equals("close")) unknown(f, w.y); if (w.times > 1) { ui.post(() -> { if (!burst(x, y, w.times, Echo.GAP, "교환")) Store.log(this, "연타 전송 실패"); }); } else tap(x, y, f.w, f.h); if (!fight) pressed(w.x, w.y, false, sn); }
                        return;
                    }
                } else if (!sizeSaid) { sizeSaid = true; Store.log(this, "9:16 화면이 아니라 카드만 고름 " + f.w + "x" + f.h); }
            }
            if (escape(f, sn, now, fit) || single(f, sn, now, fit)) return;
            Reader.Result r = fight ? new Reader.Result() : reader.read(f.px, f.w, f.h); // 전투 중에는 카드 글자를 찾지 않는다
            if (g != gen) return;
            brain.freeLimit = Store.touch ? Store.rerolls : 0; brain.goldLimit = Store.touch ? Store.GOLD[Store.gold] : 0; brain.banOn = Store.touch && Store.ban;
            Brain.Act a = brain.step(r, SystemClock.uptimeMillis(), SC, Store.blind);
            if (a.type == Brain.Act.REROLL && !Store.touch) { say("추천: 무료 리롤"); return; }
            if (a.fresh || a.type == Brain.Act.STUCK || a.type == Brain.Act.TAP && a.id == 0) {
                Store.log(this, "카드 " + line(r)); Store.shot(this, f.px, f.w, f.h, a.type == Brain.Act.STUCK || a.id == 0 ? "bad" : "ok");
            }
            if (a.type == Brain.Act.TAP) {
                String n = a.id == 0 ? "이름 미확인" : Store.name(a.id);
                String w = a.why.startsWith("점수") ? Store.why(a.id) : a.why;
                say((Store.touch ? "선택: " : "추천: ") + n + " (" + w + ")"); if (Store.touch) { if (a.id > 0) picked.add(a.id); tap(a.x, a.y, f.w, f.h); pressed(a.x, a.y, true, sn); }
            } else if (a.type == Brain.Act.REROLL) { say(a.why); tap(a.x, a.y, f.w, f.h); }
            else if (a.type == Brain.Act.BAN) { say(a.why + ": " + Store.name(a.id)); tap(a.x, a.y, f.w, f.h); }
            else if (!a.why.isEmpty()) say(a.why);
            else {
                // 멈춘 화면이 오래가면 처음 보는 창이다. 누르지 않고 사진만 남긴다.
                float[] th = Collect.thumb(f.px, f.w, f.h); if (prevT == null || Collect.diff(prevT, th) > 2f) { moved = now; oddSaved = false; prevT = th; }
                if (now - moved > 20000) { if (!oddSaved) { oddSaved = true; Store.log(this, "모르는 화면 저장"); Store.shot(this, f.px, f.w, f.h, "odd", 60, 90); } 
                    int[] b = Store.auto && Store.touch && Store.opt[Flow.ODD] == 0 && fit && now - moved > 30000 && now - oddAt > 15000 ? scene.grayButton() : null;
                    if (b != null) { oddAt = now; Store.log(this, "처음 보는 창 · 회색 버튼 누름 " + b[0] + "," + b[1]); tap(b[0] * f.w / 720, b[1] * f.h / 1280, f.w, f.h); }
                    say("모르는 화면 · 직접 눌러 주세요"); return; }
                say(going() + " · 카드 " + brain.picks + "장" + (flow.runs > 0 ? " · " + flow.runs + "판" : ""));
            }
        } catch (RuntimeException e) { Store.log(this, "판독 오류 " + android.util.Log.getStackTraceString(e)); say("판독 오류 · 기록을 보내주세요"); }
    }
    private static final Brain.Scorer SC = new Brain.Scorer() {
        @Override public boolean near(int id) { return Store.near(id); }
        @Override public int ban(int[] ids) { return Store.banPick(ids); }
        @Override public float of(int id, boolean plus) { return Store.score(id, plus); }
        @Override public boolean want(int id) { return Store.want(id); }
    };
    private static String line(Reader.Result r) {
        StringBuilder s = new StringBuilder(String.format(java.util.Locale.US, "배율 %.2f", r.unit));
        for (Reader.Slot q : r.slots) s.append(String.format(java.util.Locale.US, " | %s %.2f/%.2f 등급%d%s @%d,%d", Store.name(q.id), q.score, q.gap, q.grade, q.icon ? " 선택가능" : "", q.x, q.y));
        if (r.freeScore > 0) s.append(String.format(java.util.Locale.US, " | 무료버튼 %.2f%s", r.freeScore, r.free ? " 있음" : ""));
        return s.toString();
    }
    /** 보낸 터치가 처리됐다는 답이 여러 번 없으면 접근성 연결이 고장 난 것이다. */
    private GestureResultCallback done(String what) {
        if (++lost >= 5 && running) once.post(() -> { if (lost >= 5 && running) relink("터치 응답 없음 " + lost + "번"); });
        return new GestureResultCallback() {
            @Override public void onCompleted(GestureDescription d) { lost = 0; }
            @Override public void onCancelled(GestureDescription d) { lost = 0; Store.log(Core.this, what + " 취소됨"); }
        };
    }
    /** 지도를 위아래로 천천히 민다. */
    private void drag(int x, int y, int to) {
        if (!Store.touch) return; ui.post(() -> { Path p = new Path(); p.moveTo(x, y); p.lineTo(x, to); if (!dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 700)).build(), done("지도 밀기"), null)) Store.log(this, "지도 밀기 전송 실패"); });
    }
    /** 빨리감기: 화면 오른쪽을 빠르게 세 번 누른다. */
    private void fast(int x, int y) {
        ui.post(() -> {
            GestureDescription.Builder b = new GestureDescription.Builder();
            for (int i = 0; i < 3; i++) { Path p = new Path(); p.moveTo(x, y); b.addStroke(new GestureDescription.StrokeDescription(p, 150 * i, 50)); }
            if (!dispatchGesture(b.build(), done("빨리감기"), null)) Store.log(this, "빨리감기 전송 실패");
        });
    }
    /** 같은 자리를 여러 번 연달아 누른다. 한 번에 보내므로 화면을 기다리지 않는다. */
    private boolean burst(int x, int y, int n, int gap, String what) {
        n = Math.max(1, Math.min(n, GestureDescription.getMaxStrokeCount())); GestureDescription.Builder b = new GestureDescription.Builder();
        for (int i = 0; i < n; i++) { Path p = new Path(); p.moveTo(x, y); b.addStroke(new GestureDescription.StrokeDescription(p, (long) gap * i, Math.min(40, gap / 2))); }
        return dispatchGesture(b.build(), done(what), null);
    }
    /** 화면 수집 중에만 쓰는 시험 기능. "x,y*횟수@간격"이면 연달아 누른다. 게임을 열고 적힌 자리를 한 번 누르거나(x,y) 민다(x,y,x,y). */
    void probe(String s) {
        int times = 1, gap = 100; java.util.regex.Matcher mt = java.util.regex.Pattern.compile("\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\*\\s*(\\d{1,2})\\s*@\\s*(\\d{2,4})\\s*").matcher(s); if (mt.matches()) { times = Integer.parseInt(mt.group(3)); gap = Integer.parseInt(mt.group(4)); s = mt.group(1) + "," + mt.group(2); }
        final int tn = times, tg = gap; final String s0 = s; String[] q = s.trim().split("[ ,]+"); if (!Store.collect || q.length != 2 && q.length != 4) return; int[] a = new int[q.length];
        try { for (int i = 0; i < a.length; i++) a[i] = Integer.parseInt(q[i]); } catch (NumberFormatException e) { return; }
        Point z = new Point(); wm.getDefaultDisplay().getRealSize(z); for (int i = 0; i < a.length; i++) if (a[i] < 2 || a[i] >= (i % 2 == 0 ? z.x : z.y) - 2) return;
        Intent g = getPackageManager().getLaunchIntentForPackage(GAME); if (g == null) return; startActivity(g.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        ui.postDelayed(() -> {
            String f = front(); if (!f.isEmpty() && !f.equals(GAME)) { Store.log(this, "시험 터치 취소 · 앞 화면 " + f); return; }
            if (tn > 1) { boolean k = burst(a[0], a[1], tn, tg, "시험 연타"); Store.log(this, "시험 연타 " + s0 + " " + tn + "번 " + tg + "ms" + (k ? "" : " 실패")); return; }
            Path p = new Path(); p.moveTo(a[0], a[1]); if (a.length == 4) p.lineTo(a[2], a[3]);
            boolean ok = dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, a.length == 4 ? 500 : 60)).build(), done("시험 터치"), null); Store.log(this, "시험 터치 " + s0 + (ok ? "" : " 실패"));
        }, 2000);
    }
    private void tap(int x, int y, int w, int h) {
        Point s = new Point(); wm.getDefaultDisplay().getRealSize(s);
        if (s.x != w || s.y != h || x < 2 || y < 2 || x >= w - 2 || y >= h - 2) { Store.log(this, "좌표 불일치 " + w + "x" + h + " / " + s); say("화면 크기가 달라 누르지 않음"); return; }
        ui.post(() -> {
            if (box != null) { int[] at = new int[2]; box.getLocationOnScreen(at); // 떠 있는 버튼이 카드를 가리면 비켜 준다.
                if (x >= at[0] - 4 && x <= at[0] + box.getWidth() + 4 && y >= at[1] - 4 && y <= at[1] + box.getHeight() + 4) { lp.x = 0; lp.y = 0; wm.updateViewLayout(box, lp); return; } }
            Path p = new Path(); p.moveTo(x, y);
            boolean ok = dispatchGesture(new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p, 0, 60)).build(),
                done("터치 " + x + "," + y), null);
            if (!ok) Store.log(this, "터치 전송 실패 " + x + "," + y);
        });
    }
}
