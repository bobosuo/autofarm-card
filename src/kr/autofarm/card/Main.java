package kr.autofarm.card;

import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.media.projection.MediaProjectionManager;
import android.os.*;
import android.provider.Settings;
import android.text.*;
import android.view.*;
import android.widget.*;
import java.util.*;

public class Main extends Activity {
    static final int BG = 0xFF0C151C, PANEL = 0xFF15232D, INK = 0xFFE6EEF2, DIM = 0xFF93A7B3, KEY = 0xFF5CE6CC;
    static final int[] GC = {0xFFB4B9C4, 0xFF6DB0DC, 0xFFC08BE6, 0xFFFBB737, 0xFF84F2EC};
    private float d; private TextView acc, cap, state, logs; private final TextView[] bb = new TextView[3]; private TextView go, mix, gold, ban, learn, up; private LinearLayout probe, gr; private final TextView[] fh = new TextView[7]; private final LinearLayout[] fb = new LinearLayout[7]; private TextView recs, bell, disc, unk; private final TextView[] gb = new TextView[6]; private TextView touch, blind, col, roll, help, auto; private final TextView[] ob = new TextView[Flow.NAMES.length]; private int gf = -1; private BaseAdapter ad;
    private final List<Store.Card> list = new ArrayList<>(); private String q = ""; private final Handler h = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); Store.load(this); d = getResources().getDisplayMetrics().density; getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        LinearLayout head = col(); head.setPadding(px(16), px(12), px(16), px(8));
        head.addView(text("오토팜 카드", 22, INK, true));
        state = text("", 14, DIM, false); state.setPadding(0, px(2), 0, 0); head.addView(state);
        acc = button(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); head.addView(acc);
        go = button(v -> { Core s = Core.live; if (s == null) return; boolean on = Core.running; s.toggle(); if (!on && Core.running) { Intent i = getPackageManager().getLaunchIntentForPackage(Core.GAME); if (i != null) startActivity(i); } sync(); }); go.setMinHeight(px(56)); go.setTextSize(16); head.addView(go);
        ob[Flow.STAGE] = button(v -> stage()); head.addView(ob[Flow.STAGE]);

        LinearLayout f = fold(head, 0); // 리롤과 밴
        roll = button(v -> { Store.rerolls = Store.rerolls > 0 ? 0 : 5; Store.save(this); sync(); }); f.addView(roll);
        ban = button(v -> { Store.ban = !Store.ban; Store.save(this); sync(); }); f.addView(ban);
        learn = button(v -> { Store.learn = !Store.learn; if (!Store.learn) Store.learning = false; Store.save(this); sync(); }); f.addView(learn);
        gold = button(v -> { Store.gold = (Store.gold + 1) % Store.GOLD.length; Store.save(this); sync(); }); f.addView(gold);
        f.addView(text("덱과 비슷한 카드가 없을 때 무료 리롤, 밴, 골드 리롤 순서로 써요. 골드는 가격이 세 자리일 때만 써요.", 12, DIM, false));

        f = fold(head, 1); // 자동 진행
        auto = button(v -> { Store.auto = !Store.auto; Store.save(this); sync(); }); f.addView(auto);
        LinearLayout ev = fold(head, 5); ev.addView(text("던전에서 만나는 창에서 무엇을 고를지 정해요. 누를 때마다 다음 선택으로 바뀌어요.", 12, DIM, false)); // 만나는 창
        LinearLayout dead = fold(head, 6); dead.addView(text("둘 다 켜면 처음 죽었을 때는 광고 없이 되돌리고, 또 죽으면 골드를 줘요. 골드는 한 번에 가진 골드의 절반이 들고, 한 판에 " + Flow.REVIVES + "번까지만 써요.", 12, DIM, false)); // 죽었을 때
        LinearLayout sell = fold(head, 2); sell.addView(text("고른 등급과 티어의 장비를 판매처에서 한꺼번에 팔아요. 판 장비는 되돌릴 수 없어요.", 12, DIM, false));
        for (int i = 0; i < ob.length; i++) { if (i == Flow.STAGE) continue; int k = i; ob[i] = button(v -> { if (k == Flow.ECHO) echo(); else option(k); });
            if (i >= Flow.FREE && i <= Flow.DEAD) { dead.addView(ob[i]); continue; }
            if (i < Flow.SELL || i > Flow.GRADE + 5) { (i == Flow.REPEAT || i == Flow.DEEP || i == Flow.ECHO || i == Flow.FAST || i == Flow.ODD || i == Flow.POTION || i == Flow.SPECIAL || i == Flow.REOPEN ? f : ev).addView(ob[i]); continue; }
            if (i < Flow.GRADE) { sell.addView(ob[i]); continue; }
            if (i == Flow.GRADE || i == Flow.GRADE + 3) { gr = new LinearLayout(this); sell.addView(gr); }
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins((i - Flow.GRADE) % 3 == 0 ? 0 : px(6), px(6), 0, 0); ob[i].setTextSize(13); gr.addView(ob[i], p); }
        f.addView(text("맥주로 보상 2배는 누르지 않아요. 상점에서는 부족한 포션만 사요.", 12, DIM, false));

        f = fold(head, 4); // 판 기록
        recs = text("", 12, INK, false); recs.setPadding(0, px(6), 0, px(4)); recs.setLineSpacing(px(2), 1); f.addView(recs);
        TextView cl = button(v -> new AlertDialog.Builder(this).setMessage("판 기록을 모두 지울까요? 되돌릴 수 없어요.").setPositiveButton("지우기", (x, w) -> { Store.clearRuns(this); sync(); }).setNegativeButton("취소", null).show()); cl.setText("판 기록 지우기"); f.addView(cl);

        f = fold(head, 3); // 앱 관리
        bell = button(v -> bell()); f.addView(bell);
        disc = button(v -> disc()); f.addView(disc);
        unk = button(v -> unknown()); f.addView(unk);
        up = button(v -> Up.check(this, m -> { if (!isDestroyed()) up.setText(m); })); f.addView(up); up.setText("업데이트 확인 · 지금 " + Up.name(this));
        TextView ex = button(v -> export()); ex.setText("기록과 화면 사진을 다운로드 폴더에 저장"); f.addView(ex);
        cap = button(v -> { if (Cap.on()) { Store.prefs(this).edit().putBoolean("cap", false).apply(); stopService(new Intent(this, Cap.class)); h.postDelayed(this::sync, 300); } else share(); }); f.addView(cap);
        blind = button(v -> { Store.blind = !Store.blind; Store.save(this); sync(); }); f.addView(blind);
        f.addView(text("아래는 점검할 때만 써요.", 12, DIM, false));
        mix = button(v -> { Store.shuffle = !Store.shuffle; Store.save(this); if (Store.shuffle) Store.refill(this); sort(); sync(); }); f.addView(mix);
        touch = button(v -> { Store.touch = !Store.touch; Store.save(this); sync(); }); f.addView(touch);
        col = button(v -> { Store.collect = !Store.collect; Store.save(this); sync(); }); f.addView(col);
        probe = new LinearLayout(this); EditText pe = new EditText(this); pe.setHint("시험 터치 x,y"); pe.setHintTextColor(DIM); pe.setTextColor(INK); pe.setTextSize(14); pe.setSingleLine(true); probe.addView(pe, new LinearLayout.LayoutParams(0, -2, 1));
        TextView pb = button(v -> { String s = pe.getText().toString(); ClipData cd = s.isEmpty() ? getSystemService(android.content.ClipboardManager.class).getPrimaryClip() : null; // 비워 두면 복사해 둔 좌표를 쓴다
            if (cd != null && cd.getItemCount() > 0) s = String.valueOf(cd.getItemAt(0).getText()); if (s.trim().equals("learn") || s.trim().startsWith("log ")) { logs.setText(s.trim().equals("learn") ? Store.learnDump(this) : Store.part(this, s.trim().substring(4))); pin = SystemClock.uptimeMillis() + 60000; return; } if (Core.live != null) Core.live.probe(s); }); pb.setText("한 번 누르기"); probe.addView(pb, new LinearLayout.LayoutParams(0, -2, 1)); f.addView(probe);
        logs = text("", 11, DIM, false); logs.setPadding(0, px(6), 0, 0); f.addView(logs);

        head.addView(title("내 덱")); LinearLayout r = new LinearLayout(this);
        for (int i = 0; i < 3; i++) { int k = i; bb[i] = button(v -> { Store.cur = k; Store.shuffle = false; Store.save(this); sort(); sync(); }); bb[i].setText(Store.DECKS[i]);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(i == 0 ? 0 : px(6), px(6), 0, 0); r.addView(bb[i], p); }
        head.addView(r); help = text("", 12, DIM, false); help.setPadding(0, px(6), 0, 0); head.addView(help);
        LinearLayout r3 = new LinearLayout(this); String[] gn = {"전체", "일반", "매직", "에픽", "전설", "키스톤"};
        for (int i = 0; i < 6; i++) { int k = i - 1; gb[i] = button(v -> { gf = k; sort(); sync(); }); gb[i].setText(gn[i]); gb[i].setTextSize(12); gb[i].setPadding(0, 0, 0, 0);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(i == 0 ? 0 : px(4), px(6), 0, 0); r3.addView(gb[i], p); }
        head.addView(r3);
        EditText e = new EditText(this); e.setHint("카드 이름이나 효과 검색"); e.setHintTextColor(DIM); e.setTextColor(INK); e.setTextSize(15); e.setSingleLine(true);
        e.addTextChangedListener(new TextWatcher() { public void beforeTextChanged(CharSequence s, int a, int c, int f) { } public void onTextChanged(CharSequence s, int a, int c, int f) { q = s.toString().trim(); sort(); } public void afterTextChanged(Editable s) { } });
        head.addView(e);

        ListView lv = new ListView(this); lv.setBackgroundColor(BG); lv.setDivider(null); lv.addHeaderView(head, null, false);
        ad = new BaseAdapter() {
            public int getCount() { return list.size(); } public Object getItem(int i) { return list.get(i); } public long getItemId(int i) { return list.get(i).id; }
            public View getView(int i, View v, ViewGroup g) {
                LinearLayout w; TextView n, t, m;
                if (v == null) { w = new LinearLayout(Main.this); w.setGravity(Gravity.CENTER_VERTICAL); w.setPadding(px(16), px(9), px(16), px(9));
                    LinearLayout c = col(); n = text("", 15, INK, true); t = text("", 12, DIM, false); c.addView(n); c.addView(t); w.addView(c, new LinearLayout.LayoutParams(0, -2, 1)); m = text("", 13, KEY, true); m.setGravity(Gravity.CENTER); m.setMinWidth(px(44)); m.setMinHeight(px(44)); w.addView(m);
                    TextView up = arrow("▲"), dn = arrow("▼"); w.addView(up, 1); w.addView(dn, 2); w.setTag(new TextView[]{n, t, m, up, dn}); }
                else w = (LinearLayout) v;
                TextView[] a = (TextView[]) w.getTag(); Store.Card c = list.get(i); int k = Store.mark[c.id];
                a[0].setText(c.name); a[0].setTextColor(GC[c.grade]); a[1].setText(Store.GRADES[c.grade] + " · " + c.tag + "");
                int at = Store.deck().indexOf(c.id);
                a[3].setVisibility(at >= 0 ? View.VISIBLE : View.GONE); a[4].setVisibility(at >= 0 ? View.VISIBLE : View.GONE); a[2].setClickable(false); w.setBackgroundColor(at >= 0 ? PANEL : BG);
                    a[0].setText(at >= 0 ? (at + 1) + ". " + c.name : c.name); a[1].setText(Store.GRADES[c.grade] + " · " + c.info.effect + (at >= 0 || Store.deck().isEmpty() ? "" : "\n→ " + Store.why(c.id)));
                    a[3].setOnClickListener(x -> move(at, -1)); a[4].setOnClickListener(x -> move(at, 1));
                    if (at >= 0) a[2].setOnClickListener(x -> { Store.deck().remove((Integer) c.id); done(); }); else a[2].setOnClickListener(null);
                    a[2].setClickable(at >= 0); a[2].setText(k == 2 ? "금지" : at >= 0 ? "✕" : "추가"); a[2].setTextColor(k == 2 || at >= 0 ? 0xFFFF9B8E : KEY); return w;
            }
        };
        lv.setAdapter(ad); lv.setOnItemClickListener((p, v, i, id) -> { if (id > 0 && id < 227) { if (Store.mark[(int) id] == 2) Store.mark[(int) id] = 0; else if (!Store.deck().contains((int) id)) Store.deck().add((int) id); done(); } });
        lv.setOnItemLongClickListener((p, v, i, id) -> { if (id <= 0 || id >= 227) return false; Store.mark[(int) id] = Store.mark[(int) id] == 2 ? 0 : 2; Store.deck().remove((Integer) (int) id); done(); return true; });
        lv.setDescendantFocusability(ViewGroup.FOCUS_AFTER_DESCENDANTS); lv.setFitsSystemWindows(true); setContentView(lv); sort(); sync();
        asked(getIntent());
        long v = Up.code(this); if (Store.prefs(this).getLong("tidied", 0) != v) new Thread(() -> { try { int n = Store.tidy(getApplicationContext()); Store.prefs(this).edit().putLong("tidied", v).apply(); if (n > 0) { Store.log(getApplicationContext(), "이제 아는 창의 사진 " + n + "장 정리"); h.post(() -> { if (!isDestroyed()) sync(); }); } } catch (RuntimeException x) { Store.log(getApplicationContext(), "사진 정리 실패 " + x); } }).start();
    }
    /** 접어 두는 설정 묶음. 제목 줄에 지금 설정을 짧게 보여 준다. */
    private LinearLayout fold(LinearLayout head, int i) {
        fb[i] = col(); fb[i].setPadding(px(10), 0, 0, px(8)); fb[i].setVisibility(View.GONE);
        fh[i] = button(v -> { fb[i].setVisibility(fb[i].getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE); sync(); }); fh[i].setGravity(Gravity.CENTER_VERTICAL | Gravity.LEFT); fh[i].setPadding(px(14), px(8), px(14), px(8));
        head.addView(fh[i]); head.addView(fb[i]); return fb[i];
    }
    private void bar(int i, String name, String now) { boolean o = fb[i].getVisibility() == View.VISIBLE; SpannableString s = new SpannableString((o ? "▾ " : "▸ ") + name + "   " + now); int n = name.length() + 2; s.setSpan(new android.text.style.ForegroundColorSpan(DIM), n, s.length(), 0); s.setSpan(new android.text.style.RelativeSizeSpan(.86f), n, s.length(), 0); s.setSpan(new android.text.style.StyleSpan(Typeface.NORMAL), n, s.length(), 0); fh[i].setText(s); }
    /** 스테이지를 지역별로 늘어놓고 하나를 고른다. */
    private void stage() {
        LinearLayout l = col(), r = null; l.setPadding(px(14), px(8), px(14), px(8)); AlertDialog[] d = new AlertDialog[1]; char zone = 0;
        l.addView(text(Core.running ? "지금 판이 끝나면 고른 곳으로 옮겨요." : "시작하면 지도에서 찾아가요.", 13, 0xFFB9C7D0, false));
        for (int i = 0; i < Stages.NAMES.length; i++) { int k = i; String n = Stages.NAMES[i]; if (n.charAt(0) != zone || r.getChildCount() == 4) { zone = n.charAt(0); r = new LinearLayout(this); l.addView(r); }
            TextView b = button(v -> { Store.opt[Flow.STAGE] = k; Store.save(this); sync(); d[0].dismiss(); }); set(b, n, k == Store.opt[Flow.STAGE]);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(px(3), px(6), px(3), 0); r.addView(b, p); if (i + 1 == Stages.NAMES.length || Stages.NAMES[i + 1].charAt(0) != zone) while (r.getChildCount() < 4) r.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1)); }
        ScrollView s = new ScrollView(this); s.addView(l); d[0] = new AlertDialog.Builder(this).setTitle("스테이지 고르기").setView(s).setNegativeButton("닫기", null).show();
    }
    /** 잔향 교환 순서. 위에서부터 사고, 못 사게 되거나 정한 횟수를 채우면 다음으로 넘어간다. */
    private void echo() {
        LinearLayout l = col(); l.setPadding(px(14), px(4), px(14), px(8)); fillEcho(l); ScrollView s = new ScrollView(this); s.addView(l);
        new AlertDialog.Builder(this).setTitle("잔향 교환 순서").setView(s).setPositiveButton("닫기", null).show();
    }
    private void putEcho(LinearLayout l, java.util.List<int[]> a) { Store.echo = a.toArray(new int[0][]); Store.save(this); sync(); fillEcho(l); }
    private void fillEcho(LinearLayout l) {
        l.removeAllViews(); java.util.List<int[]> a = new java.util.ArrayList<>(); for (int[] e : Store.echo) a.add(e.clone()); boolean[] in = new boolean[Echo.NAMES.length];
        l.addView(text(a.isEmpty() ? "고른 보상이 없으면 교환 창에서 멈춰요." : "위에서부터 사요. 못 사거나 횟수를 채우면 다음 보상으로 넘어가요.", 13, 0xFFB9C7D0, false));
        for (int i = 0; i < a.size(); i++) { int k = i; int[] e = a.get(i); in[e[0]] = true; LinearLayout r = new LinearLayout(this); l.addView(r);
            TextView t = text((i + 1) + ". " + Echo.NAMES[e[0]] + "  ◆" + Echo.COST[e[0]], 14, INK, true); t.setGravity(Gravity.CENTER_VERTICAL); t.setMinHeight(px(48)); r.addView(t, new LinearLayout.LayoutParams(0, -2, 1));
            small(r, e[1] == 0 ? "계속" : e[1] + "번", 52, v -> { int j = 0; while (j < Echo.LIMITS.length && Echo.LIMITS[j] != e[1]) j++; e[1] = Echo.LIMITS[(j + 1) % Echo.LIMITS.length]; putEcho(l, a); });
            small(r, "▲", 40, v -> { if (k > 0) { java.util.Collections.swap(a, k, k - 1); putEcho(l, a); } }); small(r, "✕", 40, v -> { a.remove(k); putEcho(l, a); }); }
        l.addView(text("누르면 맨 아래 순위로 들어가요. ◆는 필요한 잔향이에요.", 12, 0xFFB9C7D0, false));
        for (int i = 0; i < in.length; i++) if (!in[i]) { int k = i; TextView b = button(v -> { a.add(new int[]{k, 0}); putEcho(l, a); }); set(b, "+ " + Echo.NAMES[i] + "  ◆" + Echo.COST[i], false); l.addView(b); }
    }
    private void small(LinearLayout r, String s, int w, View.OnClickListener c) { TextView b = button(c); set(b, s, false); b.setTextSize(13); b.setPadding(0, 0, 0, 0); b.setMinHeight(px(42)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(px(w), -2); p.setMargins(px(4), px(3), 0, px(3)); r.addView(b, p); }
    private void option(int k) {
        int to = (Store.opt[k] + 1) % Flow.CHOICES[k].length; Runnable r = () -> { Store.opt[k] = to; Store.save(this); sync(); };
        if (k < Flow.GRADE + 3 || k > Flow.GRADE + 5 || to == 0) { r.run(); return; } // 에픽 이상은 한 번 더 묻는다
        new AlertDialog.Builder(this).setMessage(Flow.NAMES[k] + " 장비도 자동으로 팔까요? 판 장비는 되돌릴 수 없어요.").setPositiveButton("팔기", (x, w) -> r.run()).setNegativeButton("취소", null).show();
    }
    @Override protected void onResume() { super.onResume(); tick.run(); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }
    private final Runnable tick = new Runnable() { public void run() { sync(); h.removeCallbacks(this); h.postDelayed(this, 1500); } };

    private void sync() {
        boolean a = Core.live != null, cut = Core.broken(), c = Cap.on(), need = Build.VERSION.SDK_INT < 30;
        acc.setVisibility(a && !cut ? View.GONE : View.VISIBLE); set(acc, cut ? "접근성 열기 · ‘오토팜 카드’를 껐다 켜기" : "접근성 켜기 (목록에서 ‘오토팜 카드’)", false); acc.setTextColor(0xFFFFC46B);
        set(cap, c ? "화면 공유: 켜짐 (누르면 끄기)" : need ? "화면 공유 시작 (필수)" : "화면 공유 시작 (선택 · 화면을 더 빨리 읽음)", c);
        state.setText(!a ? "접근성을 켜면 게임 위에 시작 버튼이 떠요." : cut ? "안드로이드와 연결이 끊겼어요. 접근성을 껐다 켜면 다시 돼요." : need && !c ? "앱 관리에서 화면 공유를 시작한 뒤 게임에서 시작을 누르세요." : Core.running ? Core.status : Core.status.equals("멈춤") ? "준비됐어요." : "멈춤 · " + Core.status); state.setTextColor(cut || !a ? 0xFFFFC46B : DIM);
        for (int i = 0; i < 3; i++) set(bb[i], Store.DECKS[i] + " (" + Store.decks.get(i).size() + "장)", !Store.shuffle && i == Store.cur);
        set(mix, Store.shuffle ? "판마다 임의 덱: 켜짐 (지금 " + Store.deck().size() + "장)" : "판마다 임의 덱: 꺼짐", Store.shuffle);
        probe.setVisibility(Store.collect ? View.VISIBLE : View.GONE); go.setVisibility(a && (!cut || Core.waiting) ? View.VISIBLE : View.GONE); set(go, Core.active() ? "정지" : "시작하고 게임 열기", Core.active());
        for (int i = 0; i < 6; i++) set(gb[i], gb[i].getText().toString(), i - 1 == gf);
        set(auto, Store.auto ? "자동 진행: 켜짐" : "자동 진행: 꺼짐 (카드만 고름)", Store.auto);
        for (int i = 0; i < ob.length; i++) { ob[i].setVisibility(Store.auto ? View.VISIBLE : View.GONE); set(ob[i], i >= Flow.GRADE && i < Flow.RIFT ? Flow.NAMES[i] + (Store.opt[i] == 1 ? " 팔기" : "") : Flow.NAMES[i] + ": " + Flow.CHOICES[i][Store.opt[i]], i >= Flow.GRADE && i < Flow.RIFT && Store.opt[i] == 1 || (i == Flow.SELL || i == Flow.FREE || i == Flow.GOLD) && Store.opt[i] == 1); }
        ob[Flow.ECHO].setText("잔향 교환: " + Echo.text(Store.echo));
        set(roll, Store.rerolls == 0 ? "무료 리롤: 안 함" : "무료 리롤: 항상 (키스톤 0g 포함)", Store.rerolls > 0);
        set(gold, Store.gold == 0 ? "골드 리롤: 안 함" : "골드 리롤: 한 판에 " + Store.GOLD[Store.gold] + "번까지", Store.gold > 0);
        set(learn, Store.learn ? "카드 학습: 켜짐 (덱에 없는 카드만)" : "카드 학습: 꺼짐", Store.learn);
        set(ban, Store.ban ? "밴: 켜짐 (한 판에 일반 3번 · 키스톤 1번)" : "밴: 안 함", Store.ban);
        help.setText(Store.shuffle ? "지금은 판마다 임의 덱으로 돌아요. 내 덱을 쓰려면 위에서 덱을 고르세요." : "카드를 누르면 덱에 들어가요. ▲▼ 순서, ✕ 빼기, 길게 누르면 금지. 덱에 없는 카드는 비슷한 순서로 보여요.");
        bar(0, "리롤과 밴", (Store.rerolls > 0 ? "무료 · " : "") + (Store.ban ? "밴 · " : "") + (Store.gold > 0 ? "골드 " + Store.GOLD[Store.gold] + "번" : "골드 안 씀"));
        boolean df = Store.opt[Flow.FREE] == 1, dg = Store.opt[Flow.GOLD] == 1; bar(6, "죽었을 때", !Store.auto ? "꺼짐" : df && dg ? "광고 없이 → 골드" : df ? "광고 없이 되돌리기" : dg ? "골드로 되살리기" : Flow.CHOICES[Flow.DEAD][Store.opt[Flow.DEAD]]);
        bar(5, "만나는 창", Store.auto ? "운명의 제단: " + Flow.CHOICES[Flow.FATE][Store.opt[Flow.FATE]].split(" \\(")[0] : "꺼짐"); bar(1, "자동 진행", Store.auto ? Flow.CHOICES[Flow.REPEAT][Store.opt[Flow.REPEAT]] : "꺼짐");
        StringBuilder sg = new StringBuilder(); for (int i = 0; i < 6; i++) if (Store.opt[Flow.GRADE + i] == 1) sg.append(sg.length() > 0 ? "·" : "").append(Flow.NAMES[Flow.GRADE + i]);
        bar(2, "장비 판매", Store.auto && Store.opt[Flow.SELL] == 1 ? (sg.length() == 0 ? "등급 안 고름" : sg + " " + Flow.CHOICES[Flow.TIER][Store.opt[Flow.TIER]]) : "안 함"); bar(3, "앱 관리", Up.name(this)); List<Tally.Run> rl = Store.runs(this); bar(4, "판 기록", Tally.today(rl, System.currentTimeMillis())); if (fb[4].getVisibility() == View.VISIBLE) recs.setText(Tally.report(rl));
        boolean bo = getSystemService(android.app.NotificationManager.class).areNotificationsEnabled(); set(bell, bo ? "멈춤 알림: 켜짐" : "멈춤 알림: 꺼짐 (누르면 켜기)", bo); boolean dk = !Store.prefs(this).getString("hook", "").isEmpty(); set(disc, dk ? "디스코드 알림: 연결됨" : "디스코드 알림: 꺼짐 (누르면 연결)", dk); int un = Store.unknown(this).length; set(unk, "모르고 거절한 창: " + (un == 0 ? "없음" : un + "장 (누르면 보기)"), un > 0);
        set(touch, Store.touch ? "실제 터치: 켜짐" : "실제 터치: 꺼짐 (고를 카드만 알려 줌)", Store.touch);
        set(blind, Store.blind ? "이름을 못 읽으면: 높은 등급 선택" : "이름을 못 읽으면: 누르지 않고 기다림", Store.blind);
        set(col, Store.collect ? "화면 수집: 켜짐 (터치 안 함)" : "화면 수집: 꺼짐", Store.collect);
        if (SystemClock.uptimeMillis() > pin) logs.setText(Store.tail(this, 25));
    }
    private void sort() {
        list.clear(); for (Store.Card c : Store.CARDS) if (c != null && (gf < 0 || c.grade == gf) && (q.isEmpty() || c.name.contains(q) || c.tag.contains(q) || c.info.effect.contains(q))) list.add(c);
        float[] sc = new float[227]; for (Store.Card c : list) { int at = Store.deck().indexOf(c.id); sc[c.id] = at >= 0 ? 10000 - at : Store.score(c.id, false); }
        Collections.sort(list, (x, y) -> { int k = Float.compare(sc[y.id], sc[x.id]); return k != 0 ? k : y.grade != x.grade ? y.grade - x.grade : x.id - y.id; }); ad.notifyDataSetChanged();
    }
    private void move(int at, int by) { List<Integer> l = Store.deck(); int to = at + by; if (at < 0 || to < 0 || at >= l.size() || to >= l.size()) return; int a = l.get(at); l.set(at, l.get(to)); l.set(to, a); done(); }
    private void done() { Store.save(this); sort(); sync(); }
    private TextView arrow(String s) { TextView t = text(s, 15, INK, true); t.setGravity(Gravity.CENTER); t.setMinWidth(px(44)); t.setMinHeight(px(44)); return t; }
    private long pin; // 점검용 글을 띄워 두는 때까지
    /** 매크로가 화면 공유를 다시 켜 달라고 이 화면을 연 경우 */
    private void asked(Intent i) { if (i != null && i.getBooleanExtra("share", false)) { i.removeExtra("share"); if (!Cap.on()) share(); } }
    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); asked(i); }
    private void share() {
        try { startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(), 7); } catch (RuntimeException e) { Toast.makeText(this, "화면 공유를 열 수 없어요: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onActivityResult(int r, int c, Intent i) {
        super.onActivityResult(r, c, i); if (r != 7 || c != RESULT_OK || i == null) return;
        startForegroundService(new Intent(this, Cap.class).putExtra("code", c).putExtra("data", i)); h.postDelayed(this::sync, 700);
    }
    /** 멈춤 알림을 켠다. 처음에는 허용 창을 띄우고, 이미 거절했으면 알림 설정을 연다. */
    private void bell() {
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != android.content.pm.PackageManager.PERMISSION_GRANTED && !asked) { asked = true; requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 9); return; }
        startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName()));
    }
    private boolean asked;
    /** 매크로가 모르고 거절한 창의 사진을 보여 준다. */
    private void unknown() {
        java.io.File[] l = Store.unknown(this); if (l.length == 0) { Toast.makeText(this, "아직 모르고 거절한 창이 없어요.", Toast.LENGTH_SHORT).show(); return; }
        LinearLayout c = col(); c.setPadding(px(12), px(8), px(12), px(8)); c.addView(text("새것부터 " + l.length + "장. '창 넣어줘'라고 하면 Claude가 여기서 보고 매크로에 넣어요.", 12, DIM, false));
        android.graphics.BitmapFactory.Options o = new android.graphics.BitmapFactory.Options(); o.inPreferredConfig = Bitmap.Config.RGB_565;
        for (int i = 0; i < l.length; i++) { Bitmap b = android.graphics.BitmapFactory.decodeFile(l[i].getPath(), o); if (b == null) continue; ImageView v = new ImageView(this); v.setAdjustViewBounds(true); v.setImageBitmap(b); v.setContentDescription("모르고 거절한 창 " + (i + 1)); LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = px(8); c.addView(v, p); }
        ScrollView s = new ScrollView(this); s.addView(c); new AlertDialog.Builder(this).setView(s).setPositiveButton("닫기", null).setNeutralButton("모두 지우기", (x, w) -> { for (java.io.File f : Store.unknown(this)) f.delete(); sync(); }).show();
    }
    /** 디스코드 웹후크 주소를 넣고, 시험 글을 보내 본 뒤에 저장한다. */
    private void disc() {
        SharedPreferences p = Store.prefs(this); boolean on = !p.getString("hook", "").isEmpty();
        EditText e = new EditText(this); e.setHint("https://discord.com/api/webhooks/..."); e.setTextSize(13); e.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_URI); e.setTag("hook");
        ClipData cd = getSystemService(android.content.ClipboardManager.class).getPrimaryClip(); String c = cd == null || cd.getItemCount() == 0 ? null : Hook.clean(String.valueOf(cd.getItemAt(0).coerceToText(this))); if (c != null) e.setText(c);
        AlertDialog.Builder b = new AlertDialog.Builder(this).setTitle("디스코드로 알림 받기").setMessage(on ? "연결돼 있어요. 바꾸려면 새 웹후크 주소를 넣으세요." : "디스코드 채널의 웹후크 주소를 붙여넣으세요. 시험 글을 한 번 보내요. 이 주소는 다른 사람에게 알려 주지 마세요.").setView(e)
            .setPositiveButton("연결", (x, w) -> { String u = Hook.clean(e.getText().toString()); if (u == null) { Toast.makeText(this, "웹후크 주소가 아니에요. discord.com/api/webhooks/ 로 시작해야 해요.", Toast.LENGTH_LONG).show(); return; } set(disc, "디스코드에 시험 글 보내는 중", false);
                new Thread(() -> { String r = Hook.send(u, "✅ 오토팜 카드가 연결됐어요. 매크로가 멈추면 여기로 알려 드릴게요."); h.post(() -> { if (r == null) p.edit().putString("hook", u).apply(); Toast.makeText(this, r == null ? "연결됐어요. 디스코드를 확인해 보세요." : "연결하지 못했어요 · " + r, Toast.LENGTH_LONG).show(); sync(); }); }).start(); })
            .setNegativeButton("닫기", null);
        if (on) b.setNeutralButton("연결 끊기", (x, w) -> { p.edit().remove("hook").apply(); sync(); }); b.show();
    }
    private void export() {
        if (Build.VERSION.SDK_INT < 29 && checkSelfPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE) != android.content.pm.PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{android.Manifest.permission.WRITE_EXTERNAL_STORAGE}, 8); return; }
        new Thread(() -> { String m; try { m = "다운로드 폴더에 저장: " + Store.export(getApplicationContext()); } catch (Exception e) { m = "저장 실패: " + e.getMessage(); } String s = m; h.post(() -> Toast.makeText(this, s, Toast.LENGTH_LONG).show()); }).start();
    }
    @Override public void onRequestPermissionsResult(int r, String[] p, int[] g) { if (r == 8 && g.length > 0 && g[0] == 0) export(); }

    private int px(float v) { return Math.round(v * d); }
    private LinearLayout col() { LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l; }
    private TextView text(String s, int z, int c, boolean b) { TextView t = new TextView(this); t.setText(s); t.setTextSize(z); t.setTextColor(c); if (b) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    private TextView title(String s) { TextView t = text(s, 16, INK, true); t.setPadding(0, px(20), 0, px(2)); return t; }
    private TextView button(View.OnClickListener l) {
        TextView t = text("", 14, INK, true); t.setGravity(Gravity.CENTER); t.setMinHeight(px(48)); t.setPadding(px(8), px(8), px(8), px(8)); t.setOnClickListener(l); set(t, "", false);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2); p.topMargin = px(6); t.setLayoutParams(p); return t;
    }
    private void set(TextView t, String s, boolean on) {
        t.setText(s); GradientDrawable g = new GradientDrawable(); g.setCornerRadius(10 * d); g.setColor(on ? 0xFF14453F : PANEL); g.setStroke(px(1), on ? KEY : 0xFF2A3C48); t.setBackground(g); t.setTextColor(on ? KEY : INK);
    }
}
