package kr.autofarm.card;
import android.app.*; import android.content.*; import android.os.*; import org.junit.*; import org.junit.runner.*; import org.robolectric.*; import org.robolectric.annotation.*; import org.robolectric.shadows.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = {30, 33})
public class GuardTest {
  @Test public void 다시켜기() throws Exception {
    Svc v = Robolectric.buildService(Svc.class).create().get(); Core s = (Core) WatchTest.get(v, "core"); Store.load(s); Store.auto = Store.touch = true; Store.collect = Store.shuffle = false; Store.decks.get(0).clear(); Store.decks.get(0).add(64); Store.cur = 0; Store.opt[Flow.REOPEN] = 0; Store.save(s);
    WatchTest.m(s, "setup").invoke(s); ShadowLooper.idleMainLooper(); s.begin(); Assert.assertTrue(Core.running); Shadows.shadowOf(((HandlerThread) WatchTest.get(s, "th")).getLooper()).idle();
    ShadowPackageManager pm = Shadows.shadowOf(s.getPackageManager()); ComponentName cn = new ComponentName(Core.GAME, "Main"); pm.addActivityIfNotPresent(cn); IntentFilter f = new IntentFilter(Intent.ACTION_MAIN); f.addCategory(Intent.CATEGORY_LAUNCHER); pm.addIntentFilterForActivity(cn, f);
    java.lang.reflect.Method gd = WatchTest.m(s, "guard", String.class, long.class); long now = SystemClock.uptimeMillis(); WatchTest.set(s, "shotFails", 0);
    boolean linked = true; WatchTest.set(s, "progress", now); WatchTest.set(s, "gain", now); Assert.assertFalse((Boolean) gd.invoke(s, Core.GAME, now));
    if (linked) { boolean r = false; for (int i = 0; i < 70 && !r; i++) { now += 1000; r = (Boolean) gd.invoke(s, "com.android.launcher3", now); } if (!r) for (int i = 0; i < 70 && !r; i++) { now += 1000; r = (Boolean) gd.invoke(s, "android", now); } Assert.assertTrue("꺼지면 엶", r); ShadowLooper.idleMainLooper(); Intent i = Shadows.shadowOf((Application) RuntimeEnvironment.getApplication()).getNextStartedActivity(); Assert.assertNotNull(i); Assert.assertEquals(Core.GAME, i.getComponent().getPackageName()); Assert.assertTrue(WatchTest.note(s, 4).extras.getString("android.title").contains("다시 켰어요"));
      now += 400000; Assert.assertTrue("굳으면 다시 켬", (Boolean) gd.invoke(s, Core.GAME, now)); ShadowLooper.idleMainLooper(java.util.concurrent.TimeUnit.SECONDS.toMillis(1), java.util.concurrent.TimeUnit.MILLISECONDS); Assert.assertTrue(Shadows.shadowOf((android.accessibilityservice.AccessibilityService) s).getGlobalActionsPerformed().contains(3)); ShadowLooper.idleMainLooper(6, java.util.concurrent.TimeUnit.SECONDS); Assert.assertNotNull("닫을 카드를 못 찾아도 엶", Shadows.shadowOf((Application) RuntimeEnvironment.getApplication()).getNextStartedActivity());
      Store.opt[Flow.REOPEN] = 1; now += 4000000; Assert.assertFalse("알리기만", (Boolean) gd.invoke(s, Core.GAME, now)); Store.opt[Flow.REOPEN] = 0; }
    System.out.println("시험함 " + linked);
    // 화면 공유가 꺼지면 3분 뒤 한 번만. 앱에서 직접 끈 것은 알리지 않음
    NotificationManager nm = s.getSystemService(NotificationManager.class); nm.cancel(4); java.lang.reflect.Method sd = WatchTest.m(s, "shared", long.class); Cap.live = null; Store.prefs(s).edit().putBoolean("cap", false).commit(); for (int i = 0; i < 400; i++) sd.invoke(s, 1000L * i); Assert.assertNull(WatchTest.note(s, 4)); Assert.assertEquals("진행 중", WatchTest.m(s, "going").invoke(s));
    Store.prefs(s).edit().putBoolean("cap", true).commit(); int at = -1; for (int i = 0; i < 400; i++) { sd.invoke(s, 1000L * i); if (at < 0 && WatchTest.note(s, 4) != null) { at = i; Assert.assertTrue(WatchTest.note(s, 4).extras.getString("android.title").contains("화면 공유")); nm.cancel(4); } else if (at >= 0) Assert.assertNull("한 번만", WatchTest.note(s, 4)); } Assert.assertEquals(181, at); Assert.assertEquals("공유 꺼짐", WatchTest.m(s, "going").invoke(s));
    Store.prefs(s).edit().putBoolean("cap", false).commit(); s.halt("멈춤");
  }
}
