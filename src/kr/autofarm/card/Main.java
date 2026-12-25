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
    private float d; private TextView acc, cap, state, logs; private final TextView[] bb = new TextView[3]; private TextView go, mix, gold, ban, up; private LinearLayout probe, gr, ev; private final TextView[] gb = new TextView[6]; private TextView touch, blind, col, roll, help, auto; private final TextView[] ob = new TextView[Flow.NAMES.length]; private int gf = -1; private BaseAdapter ad;
    private final List<Store.Card> list = new ArrayList<>(); private String q = ""; private final Handler h = new Handler(Looper.getMainLooper());

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b); Store.load(this); d = getResources().getDisplayMetrics().density; getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        LinearLayout head = col(); head.setPadding(px(16), px(16), px(16), px(8));
        head.addView(text("오토팜 카드", 22, INK, true)); head.addView(text("출정부터 카드, 심층, 보상, 장비 판매, 다시 플레이까지 해요. 물약은 아직 없어요.", 13, DIM, false));

        head.addView(title("1. 준비"));
        acc = button(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))); head.addView(acc);
        cap = button(v -> { if (Cap.on()) { stopService(new Intent(this, Cap.class)); h.postDelayed(this::sync, 300); } else share(); }); head.addView(cap);
        up = button(v -> Up.check(this, m -> { if (!isDestroyed()) up.setText(m); })); head.addView(up); up.setText("업데이트 확인 · 지금 " + Up.name(this));
        state = text("", 13, DIM, false); state.setPadding(0, px(6), 0, 0); head.addView(state);

        go = button(v -> { Svc s = Svc.live; if (s == null) return; boolean on = Svc.running; s.toggle(); if (!on && Svc.running) { Intent i = getPackageManager().getLaunchIntentForPackage(Svc.GAME); if (i != null) startActivity(i); } sync(); }); head.addView(go);

        head.addView(title("2. 내 덱")); LinearLayout r = new LinearLayout(this);
        for (int i = 0; i < 3; i++) { int k = i; bb[i] = button(v -> { Store.cur = k; Store.shuffle = false; Store.save(this); sort(); sync(); }); bb[i].setText(Store.DECKS[i]);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins(i == 0 ? 0 : px(6), px(6), 0, 0); r.addView(bb[i], p); }
        head.addView(r); head.addView(text("덱에 넣은 카드와, 그 카드와 효과가 비슷한 카드를 골라요. 카드는 아래 ‘5. 카드’에서 넣어요.", 12, DIM, false));
        mix = button(v -> { Store.shuffle = !Store.shuffle; Store.save(this); if (Store.shuffle) Store.refill(this); sort(); sync(); }); head.addView(mix);
        roll = button(v -> { Store.rerolls = Store.rerolls > 0 ? 0 : 5; Store.save(this); sync(); }); head.addView(roll);
        gold = button(v -> { Store.gold = (Store.gold + 1) % Store.GOLD.length; Store.save(this); sync(); }); head.addView(gold);
        head.addView(text("덱 카드가 나왔으면 리롤하지 않아요. 골드는 무료를 다 쓰고도 비슷한 카드가 없을 때만, 세 자리 가격일 때만 써요.", 12, DIM, false));
        ban = button(v -> { Store.ban = !Store.ban; Store.save(this); sync(); }); head.addView(ban);
        head.addView(text("밴은 고를 수 있는 카드가 모두 덱과 멀 때만 써요. 무료 리롤 다음에 쓰고, 밴을 다 쓴 뒤에만 골드 리롤을 해요.", 12, DIM, false));
        touch = button(v -> { Store.touch = !Store.touch; Store.save(this); sync(); }); head.addView(touch);
        blind = button(v -> { Store.blind = !Store.blind; Store.save(this); sync(); }); head.addView(blind);

        head.addView(title("3. 자동 진행"));
        auto = button(v -> { Store.auto = !Store.auto; Store.save(this); sync(); }); head.addView(auto);
        head.addView(text("맥주로 보상 2배와 상점 구매는 누르지 않아요. 처음 보는 창은 사진을 남기고 아래 설정대로 해요.", 12, DIM, false));
        ev = new LinearLayout(this); ev.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < ob.length; i++) { int k = i; ob[i] = button(v -> { Store.opt[k] = (Store.opt[k] + 1) % Flow.CHOICES[k].length; Store.save(this); sync(); });
            if (i > Flow.GRADE + 5) { ev.addView(ob[i]); continue; }
            if (i == Flow.SELL) { head.addView(ev); head.addView(title("장비 판매")); head.addView(text("고른 등급과 티어의 장비를 판매처에서 한꺼번에 팔아요. 판 장비는 되돌릴 수 없어요.", 12, DIM, false)); }
            if (i < Flow.GRADE) { head.addView(ob[i]); continue; }
            if (i == Flow.GRADE || i == Flow.GRADE + 3) { gr = new LinearLayout(this); head.addView(gr); }
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1); p.setMargins((i - Flow.GRADE) % 3 == 0 ? 0 : px(6), px(6), 0, 0); ob[i].setTextSize(13); gr.addView(ob[i], p); }
        head.addView(title("4. 화면 수집과 기록"));
        col = button(v -> { Store.collect = !Store.collect; Store.save(this); sync(); }); head.addView(col);
        head.addView(text("켜면 이 앱은 누르지 않고 새 화면만 사진으로 모아요. 직접 플레이하거나 기존 오토팜을 돌리면서 쓰세요.", 12, DIM, false)); TextView ex = button(v -> export()); ex.setText("기록과 화면 사진을 다운로드 폴더에 저장"); head.addView(ex);
        probe = new LinearLayout(this); EditText pe = new EditText(this); pe.setHint("시험 터치 x,y"); pe.setHintTextColor(DIM); pe.setTextColor(INK); pe.setTextSize(14); pe.setSingleLine(true); probe.addView(pe, new LinearLayout.LayoutParams(0, -2, 1));
        TextView pb = button(v -> { String s = pe.getText().toString(); ClipData cd = s.isEmpty() ? getSystemService(android.content.ClipboardManager.class).getPrimaryClip() : null; // 비워 두면 복사해 둔 좌표를 쓴다
            if (cd != null && cd.getItemCount() > 0) s = String.valueOf(cd.getItemAt(0).getText()); if (Svc.live != null) Svc.live.probe(s); }); pb.setText("한 번 누르기"); probe.addView(pb, new LinearLayout.LayoutParams(0, -2, 1)); head.addView(probe);
        logs = text("", 11, DIM, false); logs.setPadding(0, px(6), 0, 0); head.addView(logs);

        head.addView(title("5. 카드")); help = text("", 12, DIM, false); head.addView(help);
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
    }
    @Override protected void onResume() { super.onResume(); tick.run(); }
    @Override protected void onPause() { super.onPause(); h.removeCallbacks(tick); }
    private final Runnable tick = new Runnable() { public void run() { sync(); h.removeCallbacks(this); h.postDelayed(this, 1500); } };

    private void sync() {
        boolean a = Svc.live != null, c = Cap.on(), need = Build.VERSION.SDK_INT < 30;
        set(acc, a ? "접근성: 켜짐" : "접근성 켜기 (목록에서 ‘오토팜 카드’)", a);
        set(cap, c ? "화면 공유: 켜짐 (누르면 끄기)" : need ? "화면 공유 시작 (필수)" : "화면 공유 시작 (더 빠름 · 선택)", c);
        state.setText(!a ? "접근성을 켜면 게임 위에 시작 버튼이 떠요." : need && !c ? "화면 공유를 시작한 뒤 게임에서 시작을 누르세요." : "준비됐어요. 게임을 열고 떠 있는 ‘시작’을 누르세요. 상태: " + Svc.status);
        for (int i = 0; i < 3; i++) set(bb[i], Store.DECKS[i] + " (" + Store.decks.get(i).size() + "장)", !Store.shuffle && i == Store.cur);
        set(mix, Store.shuffle ? "시험용: 판마다 임의 덱 (" + Store.deck().size() + "장)" : "시험용: 판마다 임의 덱 · 꺼짐", Store.shuffle);
        probe.setVisibility(Store.collect ? View.VISIBLE : View.GONE); go.setVisibility(a ? View.VISIBLE : View.GONE); set(go, Svc.running ? "정지" : "시작하고 게임 열기", Svc.running);
        for (int i = 0; i < 6; i++) set(gb[i], gb[i].getText().toString(), i - 1 == gf);
        set(auto, Store.auto ? "자동 진행: 켜짐" : "자동 진행: 꺼짐 (카드만 고름)", Store.auto);
        for (int i = 0; i < ob.length; i++) { ob[i].setVisibility(Store.auto ? View.VISIBLE : View.GONE); set(ob[i], i >= Flow.GRADE && i < Flow.RIFT ? Flow.NAMES[i] + (Store.opt[i] == 1 ? " 팔기" : "") : Flow.NAMES[i] + ": " + Flow.CHOICES[i][Store.opt[i]], i >= Flow.GRADE && i < Flow.RIFT && Store.opt[i] == 1 || i == Flow.SELL && Store.opt[i] == 1); }
        set(roll, Store.rerolls == 0 ? "무료 리롤: 안 함" : "무료 리롤: 항상 (키스톤 0g 포함)", Store.rerolls > 0);
        set(gold, Store.gold == 0 ? "골드 리롤: 안 함" : "골드 리롤: 한 판에 " + Store.GOLD[Store.gold] + "번까지", Store.gold > 0);
        set(ban, Store.ban ? "밴: 켜짐 (한 판에 일반 3번 · 키스톤 1번)" : "밴: 안 함", Store.ban);
        help.setText("카드를 누르면 덱에 들어가요. ▲▼로 순서를 바꾸고 ✕로 빼요. 길게 누르면 금지. 덱에 없는 카드는 비슷한 순서로 보여요.");
        set(touch, Store.touch ? "실제 터치: 켜짐" : "실제 터치: 꺼짐 (추천만 표시)", Store.touch);
        set(blind, Store.blind ? "이름을 못 읽으면: 높은 등급 선택" : "이름을 못 읽으면: 누르지 않고 기다림", Store.blind);
        set(col, Store.collect ? "화면 수집: 켜짐 (터치 안 함)" : "화면 수집: 꺼짐", Store.collect);
        logs.setText(Store.tail(this, 25));
    }
    private void sort() {
        list.clear(); for (Store.Card c : Store.CARDS) if (c != null && (gf < 0 || c.grade == gf) && (q.isEmpty() || c.name.contains(q) || c.tag.contains(q) || c.info.effect.contains(q))) list.add(c);
        float[] sc = new float[227]; for (Store.Card c : list) { int at = Store.deck().indexOf(c.id); sc[c.id] = at >= 0 ? 10000 - at : Store.score(c.id, false); }
        Collections.sort(list, (x, y) -> { int k = Float.compare(sc[y.id], sc[x.id]); return k != 0 ? k : y.grade != x.grade ? y.grade - x.grade : x.id - y.id; }); ad.notifyDataSetChanged();
    }
    private void move(int at, int by) { List<Integer> l = Store.deck(); int to = at + by; if (at < 0 || to < 0 || at >= l.size() || to >= l.size()) return; int a = l.get(at); l.set(at, l.get(to)); l.set(to, a); done(); }
    private void done() { Store.save(this); sort(); sync(); }
    private TextView arrow(String s) { TextView t = text(s, 15, INK, true); t.setGravity(Gravity.CENTER); t.setMinWidth(px(44)); t.setMinHeight(px(44)); return t; }
    private void share() {
        try { startActivityForResult(getSystemService(MediaProjectionManager.class).createScreenCaptureIntent(), 7); } catch (RuntimeException e) { Toast.makeText(this, "화면 공유를 열 수 없어요: " + e.getMessage(), Toast.LENGTH_LONG).show(); }
    }
    @Override protected void onActivityResult(int r, int c, Intent i) {
        super.onActivityResult(r, c, i); if (r != 7 || c != RESULT_OK || i == null) return;
        startForegroundService(new Intent(this, Cap.class).putExtra("code", c).putExtra("data", i)); h.postDelayed(this::sync, 700);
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
