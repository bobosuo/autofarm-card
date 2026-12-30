package kr.autofarm.card;
import android.content.*; import java.util.*; import org.junit.*; import org.junit.runner.RunWith; import org.robolectric.*; import org.robolectric.annotation.Config;
@RunWith(RobolectricTestRunner.class) @Config(sdk = 30)
public class LearnTest {
  @Test public void 배운점수() { Context c = RuntimeEnvironment.getApplication(); Store.load(c); Store.cur = 0; Store.shuffle = false; Store.decks.get(0).clear(); for (int id : new int[]{190, 64, 10}) Store.decks.get(0).add(id); Arrays.fill(Store.mark, 0); Store.mark[5] = 2;
    float[] a = new float[227]; Store.learnt = new Learn(); Store.learn = true; Store.learning = false; for (int i = 1; i < 227; i++) a[i] = Store.score(i, false);
    Learn z = new Learn(); Arrays.fill(z.bonus, 8); Store.learnt = z; for (int i = 1; i < 227; i++) Assert.assertEquals("안 쓰는 판", a[i], Store.score(i, false), 0f);
    Store.learning = true; int up = 0; for (int i = 1; i < 227; i++) { float v = Store.score(i, false); if (Store.want(i) || Store.mark[i] == 2) Assert.assertEquals("덱·금지 " + i, a[i], v, 0f); else { Assert.assertTrue(v >= a[i] && v <= Math.max(a[i], 50.5f) + .01f); if (v > a[i]) up++; } }
    Assert.assertTrue("올라간 카드 " + up, up > 100); Store.learn = false; for (int i = 1; i < 227; i++) Assert.assertEquals("끔", a[i], Store.score(i, false), 0f); Store.learn = true; }
  @Test public void 스스로끄기() { Context c = RuntimeEnvironment.getApplication(); Store.load(c); Store.clearRuns(c); Store.learn = true; Random r = new Random(3);
    for (int i = 0; i < 400; i++) { Tally.Run x = new Tally.Run(); x.at = i + 1; x.stage = 34; x.deep = 10; x.exp = 250000; x.learn = i % 4 == 0 ? 0 : 1; x.wall = (int) (300 * (x.learn == 1 ? 1.1 : 1) + r.nextGaussian() * 25); x.picks = 2; x.cards = (1 + i % 9) + ";" + (20 + i % 7); Store.addRun(c, x); }
    Assert.assertEquals(400, Store.runs(c).size()); Store.study(c); Assert.assertFalse(Store.learn); Store.load(c); Assert.assertFalse("저장됨", Store.learn); String d = Store.learnDump(c); Assert.assertTrue(d.contains("worse true") && d.contains("RUNS")); Store.clearRuns(c); Store.learn = true; Store.save(c); }
}
