package kr.autofarm.card;

import android.content.*;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.*;
import android.provider.MediaStore;
import java.io.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.zip.*;

/** 카드 자료, 설정, 기록을 맡는다. */
final class Store {
    static final String[] DECKS = {"덱 1", "덱 2", "덱 3", "시험 덱"}, GRADES = {"일반", "매직", "에픽", "전설", "키스톤"};
    static final class Card { int id, grade; String name, role, tag; Deck.Info info = new Deck.Info(); }
    static final Card[] CARDS = new Card[227];
    static byte[] atlas, free, scenes, map, digit; static volatile boolean auto = true; static volatile int[][] echo = {{Echo.EXP, 0}}; static final int[] opt = new int[Flow.NAMES.length];
    static volatile int rerolls, gold; /** 한 판 골드 리롤 횟수 */ static final int[] GOLD = {0, 5, 10, 30}; static byte[] roll;
    static final List<List<Integer>> decks = new ArrayList<>(); static { for (int i = 0; i < 4; i++) decks.add(new java.util.concurrent.CopyOnWriteArrayList<Integer>()); }
    static volatile int cur; /** 판마다 임의 덱으로 바꾸는 시험 방식 */ static volatile boolean shuffle; private static final Set<Integer> used = new HashSet<>();
    static volatile boolean touch = true, blind = true, collect, ban = true, learn = true; /** 이번 판에 배운 점수를 쓰는지 */ static volatile boolean learning; static volatile Learn learnt = new Learn();
    static final int[] mark = new int[227]; // 0 기본, 2 금지

    static synchronized void load(Context c) {
        if (atlas == null) try {
            byte[] at = all(c.getAssets().open("atlas.bin")); free = all(c.getAssets().open("free.bin")); roll = all(c.getAssets().open("roll.bin")); scenes = all(c.getAssets().open("scenes.bin")); map = all(c.getAssets().open("map.bin")); digit = all(c.getAssets().open("digit.bin"));
            for (String l : new String(all(c.getAssets().open("cards.txt")), "UTF-8").split("\n")) {
                String[] p = l.trim().split("\\|"); Card k = new Card();
                k.id = Integer.parseInt(p[0]); k.grade = Integer.parseInt(p[1]); k.name = p[2]; k.role = p[3]; k.tag = p[4];
                Deck.Info f = k.info; f.id = k.id; f.grade = k.grade; f.name = k.name; f.role = k.role; f.tag = k.tag;
                f.fam = Integer.parseInt(p[13]); f.section = p[14]; f.effect = p[15]; f.sub = p.length > 16 && !p[16].isEmpty() ? p[16].split(",") : new String[0];
                CARDS[k.id] = k;
            }
            atlas = at;
        } catch (IOException e) { throw new RuntimeException(e); }
        SharedPreferences p = prefs(c); cur = p.contains("cur") ? p.getInt("cur", 0) : Math.max(0, p.getInt("build", 0) - 4); shuffle = p.getBoolean("shuffle", false); touch = p.getBoolean("touch", true); blind = p.getBoolean("blind", true); collect = p.getBoolean("collect", false); ban = p.getBoolean("ban", true); learn = p.getBoolean("learn", true);
        String m = p.getString("mark", ""); rerolls = p.getInt("rerolls", 5) > 0 ? 5 : 0; gold = Math.max(0, Math.min(3, p.getInt("gold", 2))); auto = p.getBoolean("auto", true); for (int i = 0; i < opt.length; i++) opt[i] = Math.min(p.getInt("opt" + i, Flow.DEFAULT[i]), Flow.CHOICES[i].length - 1); int oe = opt[Flow.ECHO]; echo = Echo.parse(p.getString("echo", oe == 3 ? "" : oe == 1 ? "0:0" : oe == 2 ? "2:0" : "1:0"));
        for (int i = 0; i < 4; i++) { List<Integer> l = new ArrayList<>(); for (String s : p.getString("deck" + i, "").split(",")) if (!s.isEmpty()) l.add(Integer.parseInt(s)); if (!l.equals(decks.get(i))) { decks.get(i).clear(); decks.get(i).addAll(l); } }
        for (int i = 1; i < 227; i++) mark[i] = i < m.length() ? m.charAt(i) == '2' ? 2 : 0 : 0;
    }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("s", 0); }
    static void save(Context c) {
        StringBuilder s = new StringBuilder(); for (int v : mark) s.append(v);
        SharedPreferences.Editor e = prefs(c).edit();
        for (int i = 0; i < 4; i++) { StringBuilder d = new StringBuilder(); for (int id : decks.get(i)) d.append(id).append(','); e.putString("deck" + i, d.toString()); }
        for (int i = 0; i < opt.length; i++) e.putInt("opt" + i, opt[i]); e.putString("echo", Echo.save(echo));
        e.putBoolean("auto", auto).putInt("rerolls", rerolls).putInt("gold", gold).putInt("cur", cur).putBoolean("shuffle", shuffle).putBoolean("touch", touch).putBoolean("blind", blind).putBoolean("collect", collect).putBoolean("ban", ban).putBoolean("learn", learn).putString("mark", s.toString()).apply();
    }
    static int[] grades() { int[] g = new int[256]; for (Card c : CARDS) if (c != null) g[c.id] = c.grade; return g; }
    static float score(int id, boolean plus) {
        Card c = CARDS[id]; if (c == null) return 0;
        List<Deck.Info> d = deckInfo(); float v = Deck.score(c.info, d).score; if (mark[id] == 2) return v - 1000;
        // 배운 점수는 덱에 없는 카드끼리 고를 때만 조금 더한다. 덱 카드와 같은 효과(51점부터)를 새로 앞지르지는 못한다.
        float b = learn && learning ? learnt.bonus[id] : 0; return b == 0 || Deck.want(c.info, d) ? v : Math.min(v + b, Math.max(v, 50.5f));
    }
    static List<Integer> deck() { return decks.get(shuffle ? 3 : Math.min(2, cur)); }
    static String deckName() { return DECKS[shuffle ? 3 : Math.min(2, cur)]; }
    /** 최근에 쓴 카드를 빼고 8~10장을 뽑아 시험 덱을 새로 채운다. 키스톤이 두 장 들어간다. */
    static void refill(Context c) {
        Random r = new Random(); int n = 8 + r.nextInt(3); List<Integer> key = new ArrayList<>(), rest = new ArrayList<>(), out = new ArrayList<>();
        for (Card k : CARDS) if (k != null && mark[k.id] != 2 && !used.contains(k.id)) (k.grade == 4 ? key : rest).add(k.id);
        if (key.size() < 2 || rest.size() < n) { used.clear(); used.addAll(decks.get(3)); key.clear(); rest.clear(); for (Card k : CARDS) if (k != null && mark[k.id] != 2 && !used.contains(k.id)) (k.grade == 4 ? key : rest).add(k.id); }
        Collections.shuffle(key, r); Collections.shuffle(rest, r);
        for (int i = 0; i < n; i++) { List<Integer> from = i < 2 && !key.isEmpty() ? key : rest; if (!from.isEmpty()) out.add(from.remove(0)); }
        Collections.shuffle(out, r); used.addAll(out); decks.get(3).clear(); decks.get(3).addAll(out); save(c); log(c, "시험 덱 " + names());
    }
    static String names() { StringBuilder s = new StringBuilder(deck().size() + "장:"); for (int id : deck()) s.append(' ').append(name(id)).append(','); return s.toString(); }
    static List<Deck.Info> deckInfo() { List<Deck.Info> l = new ArrayList<>(); for (int id : deck()) if (id > 0 && id < 227 && CARDS[id] != null) l.add(CARDS[id].info); return l; }
    /** 이 카드가 있으면 리롤하지 않는다. */
    static boolean want(int id) {
        Card c = CARDS[id]; if (c == null) return true; if (deck().isEmpty()) return true; if (mark[id] == 2) return false;
        return Deck.want(c.info, deckInfo());
    }
    /** 덱과 먼 카드들 가운데 밴할 카드. 금지로 표시한 카드가 있으면 그 카드부터 밴한다. */
    static int banPick(int[] ids) {
        List<Deck.Info> l = new ArrayList<>(), d = deckInfo(); if (d.isEmpty()) return 0; for (int id : ids) { if (id < 1 || id > 226 || CARDS[id] == null) return 0; if (mark[id] == 2) return id; l.add(CARDS[id].info); }
        Deck.Info[] a = new Deck.Info[227]; for (Card c : CARDS) if (c != null) a[c.id] = c.info; return Deck.ban(l, d, a);
    }
    static boolean near(int id) { Card c = CARDS[id]; return c == null || deck().isEmpty() || mark[id] != 2 && Deck.near(c.info, deckInfo()); }
    static String why(int id) { return id > 0 && id < 227 ? Deck.score(CARDS[id].info, deckInfo()).why : ""; }
    static String name(int id) { return id > 0 && id < 227 && CARDS[id] != null ? CARDS[id].name : "?"; }
    private static byte[] all(InputStream in) throws IOException {
        try { ByteArrayOutputStream o = new ByteArrayOutputStream(); byte[] b = new byte[8192]; int n; while ((n = in.read(b)) > 0) o.write(b, 0, n); return o.toByteArray(); } finally { in.close(); }
    }

    // ---- 판 기록 ----
    static synchronized void addRun(Context c, Tally.Run r) {
        File f = new File(dir(c), "runs.csv"); if (f.length() > 600000) { List<Tally.Run> l = runs(c); try (Writer w = new OutputStreamWriter(new FileOutputStream(f), "UTF-8")) { for (Tally.Run x : l.subList(l.size() / 2, l.size())) w.write(x.line() + "\n"); } catch (IOException ignored) { } }
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f, true), "UTF-8")) { w.write(r.line() + "\n"); } catch (IOException e) { log(c, "판 기록 실패 " + e); } runCache = null;
    }
    private static List<Tally.Run> runCache;
    static synchronized List<Tally.Run> runs(Context c) {
        if (runCache == null) { File f = new File(dir(c), "runs.csv"); try { runCache = f.exists() ? Tally.parse(new String(all(new FileInputStream(f)), "UTF-8")) : new ArrayList<>(); } catch (IOException e) { return new ArrayList<>(); } } return runCache;
    }
    static synchronized void clearRuns(Context c) { new File(dir(c), "runs.csv").delete(); runCache = null; learnt = new Learn(); }
    /** 쌓인 기록으로 다시 배운다. 배운 점수를 쓴 판이 확실히 나쁘면 스스로 쓰지 않는다. */
    static void study(Context c) {
        try { Learn z = Learn.from(new ArrayList<>(runs(c))); learnt = z; if (z.worse && learn) { learn = false; prefs(c).edit().putBoolean("learn", false).apply(); log(c, "카드 학습을 끔 · 안 쓴 판이 더 나았음"); } }
        catch (RuntimeException e) { learnt = new Learn(); log(c, "카드 학습 실패 " + e); }
    }
    /** 새 판을 시작할 때 이번 판에 배운 점수를 쓸지 정한다. 넷 중 한 판은 비교하려고 쓰지 않는다. */
    static void nextRun(Context c) { learning = learn && learnt.active > 0 && Math.random() < .75; }
    static String learnDump(Context c) { StringBuilder b = new StringBuilder("LEARN on=" + learn + " now=" + learning + "\n" + learnt.dump() + "RUNS\n"); for (Tally.Run r : runs(c)) b.append(r.line()).append('\n'); return b.length() > 90000 ? b.substring(0, 9000) + "\n...\n" + b.substring(b.length() - 81000) : b.toString(); }
    /** 점검용: "12-31 09:1"처럼 적은 때로 시작하는 기록만 모은다. */
    static synchronized String part(Context c, String when) {
        StringBuilder b = new StringBuilder(); for (String n : new String[]{"log_old.txt", "log.txt"}) { File f = new File(dir(c), n); if (!f.exists()) continue; try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"))) { String l; while ((l = r.readLine()) != null && b.length() < 90000) if (l.startsWith(when) && !l.contains(" 카드 배율 ")) b.append(l).append('\n'); } catch (IOException ignored) { } } return b.length() == 0 ? "기록 없음" : b.toString();
    }

    static File dir(Context c) { File f = new File(c.getFilesDir(), "log"); f.mkdirs(); return f; }
    static String stamp() { return new SimpleDateFormat("MMdd_HHmmss", Locale.US).format(new Date()); }
    /** 앱이 오류로 죽을 때 이유를 기록에 남긴다. */
    static void watch(Context c) {
        if (watching) return; watching = true; Context a = c.getApplicationContext(); Thread.UncaughtExceptionHandler h = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> { try { log(a, "앱 오류 " + android.util.Log.getStackTraceString(e)); } catch (Throwable ignored) { } if (h != null) h.uncaughtException(t, e); });
    }
    private static boolean watching;
    /** 안드로이드가 보관한 지난 종료 이유를 기록한다. */
    static void exits(Context c) {
        if (android.os.Build.VERSION.SDK_INT < 30) return;
        try {
            long seen = prefs(c).getLong("exitSeen", 0), top = seen;
            for (android.app.ApplicationExitInfo x : c.getSystemService(android.app.ActivityManager.class).getHistoricalProcessExitReasons(null, 0, 6)) if (x.getTimestamp() > seen) {
                top = Math.max(top, x.getTimestamp());
                log(c, "지난 종료 " + new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date(x.getTimestamp())) + " 이유 " + x.getReason() + "/" + x.getStatus() + " 중요도 " + x.getImportance() + " 메모리 " + x.getPss() / 1024 + "/" + x.getRss() / 1024 + "MB " + x.getDescription());
            }
            prefs(c).edit().putLong("exitSeen", top).apply();
        } catch (RuntimeException e) { log(c, "종료 이유 확인 실패 " + e); }
    }
    static synchronized void log(Context c, String s) {
        File f = new File(dir(c), "log.txt"); if (f.length() > 3000000) f.renameTo(new File(dir(c), "log_old.txt"));
        try (Writer w = new OutputStreamWriter(new FileOutputStream(f, true), "UTF-8")) {
            w.write(new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US).format(new Date()) + " " + s + "\n");
        } catch (IOException ignored) { }
    }
    static synchronized String tail(Context c, int n) {
        try (RandomAccessFile r = new RandomAccessFile(new File(dir(c), "log.txt"), "r")) {
            int k = (int) Math.min(r.length(), 6000); byte[] b = new byte[k]; r.seek(r.length() - k); r.readFully(b);
            String[] l = new String(b, "UTF-8").split("\n"); StringBuilder s = new StringBuilder();
            for (int i = l.length - 1; i >= Math.max(1, l.length - n); i--) s.append(l[i]).append('\n'); return s.toString();
        } catch (IOException e) { return ""; }
    }
    /** 화면 사진은 최근 것만 남긴다. */
    static void shot(Context c, int[] px, int w, int h, String kind) { shot(c, px, w, h, kind, 80, 92); }
    static void shot(Context c, int[] px, int w, int h, String kind, int max, int quality) {
        File[] old = dir(c).listFiles((d, n) -> n.endsWith(".jpg") && n.startsWith(kind));
        if (old != null && old.length >= max) { Arrays.sort(old, (a, b) -> a.getName().compareTo(b.getName())); for (int i = 0; i <= old.length - max; i++) old[i].delete(); }
        Bitmap b = Bitmap.createBitmap(px, w, h, Bitmap.Config.ARGB_8888);
        try (OutputStream o = new FileOutputStream(new File(dir(c), kind + "_" + stamp() + ".jpg"))) { b.compress(Bitmap.CompressFormat.JPEG, quality, o); } catch (IOException ignored) { }
        b.recycle();
    }
    /** 모르고 거절한 창 사진, 새것부터 */
    static File[] unknown(Context c) { File[] f = dir(c).listFiles((d, n) -> n.startsWith("new_") && n.endsWith(".jpg")); if (f == null) return new File[0]; Arrays.sort(f, (a, b) -> b.getName().compareTo(a.getName())); return f; }
    /** 업데이트로 알아보게 된 창의 사진은 지운다. 아직 모르는 것만 남는다. */
    static int tidy(Context c) {
        int n = 0; Scene s = new Scene(scenes); s.stages = new Stages(map);
        for (File f : unknown(c)) { Bitmap b = android.graphics.BitmapFactory.decodeFile(f.getPath()); if (b == null) continue; int w = b.getWidth(), h = b.getHeight(); int[] p = new int[w * h]; b.getPixels(p, 0, w, 0, 0, w, h); b.recycle(); if (!Scene.fits(w, h)) continue;
            s.set(p, w, h); String k = s.read().name; if (!k.isEmpty() && !k.equals("no") && !k.equals("close") && !k.equals("flee") && f.delete()) n++; }
        return n;
    }
    static synchronized String export(Context c) throws IOException {
        String name = "autofarm_card_" + stamp() + ".zip"; OutputStream o; Uri u = null;
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues v = new ContentValues(); v.put(MediaStore.MediaColumns.DISPLAY_NAME, name); v.put(MediaStore.MediaColumns.MIME_TYPE, "application/zip");
            v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            u = c.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v); if (u == null) throw new IOException("저장 공간을 열 수 없음");
            o = c.getContentResolver().openOutputStream(u); if (o == null) throw new IOException("파일을 만들 수 없음");
        } else { File d = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS); d.mkdirs(); o = new FileOutputStream(new File(d, name)); }
        try (ZipOutputStream z = new ZipOutputStream(o)) {
            File[] fs = dir(c).listFiles(); if (fs != null) for (File f : fs) { z.putNextEntry(new ZipEntry(f.getName())); z.write(all(new FileInputStream(f))); z.closeEntry(); }
        }
        return name;
    }
}
