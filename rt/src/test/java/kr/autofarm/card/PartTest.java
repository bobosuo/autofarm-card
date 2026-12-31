package kr.autofarm.card;
import android.app.*; import android.content.*; import android.os.*; import android.widget.*; import org.junit.*; import org.junit.runner.*; import org.robolectric.*; import org.robolectric.annotation.*; import org.robolectric.shadows.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk = {30, 33}, qualifiers = "w360dp-h640dp-xhdpi")
public class PartTest {
  @Test public void 기록꺼내기() throws Exception { Svc v = Robolectric.buildService(Svc.class).create().get(); Core s = (Core) WatchTest.get(v, "core"); Store.load(s);
    Main a = Robolectric.buildActivity(Main.class, new Intent().putExtra("share", true)).setup().get(); Assert.assertNull("앱이 스스로 화면 공유를 청하지 않음", Shadows.shadowOf(a).getNextStartedActivityForResult());
    Store.log(s, "시험줄"); String day = new java.text.SimpleDateFormat("MM-dd", java.util.Locale.US).format(new java.util.Date()); Assert.assertTrue(Store.part(s, day).contains("시험줄")); Assert.assertEquals("기록 없음", Store.part(s, "99-99")); }
}
