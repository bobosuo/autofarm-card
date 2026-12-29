package kr.autofarm.card;
import android.accessibilityservice.*; import android.graphics.*; import android.view.*; import android.os.*; import android.widget.*;
import org.junit.*; import org.junit.runner.*; import org.robolectric.*; import org.robolectric.android.controller.*; import org.robolectric.annotation.*; import org.robolectric.shadows.*;
import java.io.*; import java.util.*;
@RunWith(RobolectricTestRunner.class) @Config(sdk={28,30},qualifiers="w360dp-h640dp-xhdpi")
public class RunTest {
  @Test public void 설정화면() throws Exception {
    Main m=Robolectric.buildActivity(Main.class).setup().get(); View v=m.getWindow().getDecorView(); ShadowLooper.idleMainLooper();
    v.measure(View.MeasureSpec.makeMeasureSpec(720,1<<30),View.MeasureSpec.makeMeasureSpec(1520,1<<30)); v.layout(0,0,720,1520);
    System.out.println("화면 요소 "+dump(v,0));
    Store.cur=1; Store.decks.get(1).clear(); Store.decks.get(1).addAll(Arrays.asList(64,66,43)); java.lang.reflect.Method dn=Main.class.getDeclaredMethod("done"); dn.setAccessible(true); dn.invoke(m);
    java.lang.reflect.Method mv=Main.class.getDeclaredMethod("move",int.class,int.class); mv.setAccessible(true); mv.invoke(m,2,-1); Assert.assertEquals(Arrays.asList(64,43,66),new ArrayList<>(Store.decks.get(1)));
    ShadowLooper.idleMainLooper(); v.measure(View.MeasureSpec.makeMeasureSpec(720,1<<30),View.MeasureSpec.makeMeasureSpec(4000,1<<30)); v.layout(0,0,720,4000); String du=dump(v,0); System.out.println("덱 화면 "+du.substring(du.indexOf("내 덱"),Math.min(du.length(),du.indexOf("내 덱")+900)));
    java.lang.reflect.Field ff=Main.class.getDeclaredField("fh"); ff.setAccessible(true); java.lang.reflect.Field bf0=Main.class.getDeclaredField("fb"); bf0.setAccessible(true); for(TextView t:(TextView[])ff.get(m)){ System.out.println("묶음 "+t.getText()); t.performClick(); } for(View x:(LinearLayout[])bf0.get(m)) Assert.assertEquals(View.VISIBLE,x.getVisibility());
    int[] o0=Store.opt.clone(); java.lang.reflect.Field obf=Main.class.getDeclaredField("ob"); obf.setAccessible(true); TextView[] ob=(TextView[])obf.get(m); Store.opt[Flow.GRADE+3]=0; ob[Flow.GRADE+3].performClick(); Assert.assertEquals("에픽은 묻기 전에 안 켜짐",0,Store.opt[Flow.GRADE+3]); org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog().getButton(-1).performClick(); ShadowLooper.idleMainLooper(); Assert.assertEquals(1,Store.opt[Flow.GRADE+3]); ob[Flow.GRADE+3].performClick(); Assert.assertEquals(0,Store.opt[Flow.GRADE+3]); System.arraycopy(o0,0,Store.opt,0,o0.length);
    { ob[Flow.ECHO].performClick(); ShadowLooper.idleMainLooper(); LinearLayout[] ll={null}; android.app.AlertDialog ad=org.robolectric.shadows.ShadowAlertDialog.getLatestAlertDialog(); java.util.List<TextView> tv=new java.util.ArrayList<>(); 
      java.util.function.Function<String,TextView> pick=q->{ tv.clear(); java.util.ArrayDeque<View> dq=new java.util.ArrayDeque<>(); dq.add(ad.getWindow().getDecorView()); while(!dq.isEmpty()){ View x=dq.poll(); if(x instanceof ViewGroup) for(int i=0;i<((ViewGroup)x).getChildCount();i++)dq.add(((ViewGroup)x).getChildAt(i)); if(x instanceof TextView&&((TextView)x).getText().toString().startsWith(q))tv.add((TextView)x); } return tv.isEmpty()?null:tv.get(tv.size()-1); };
      Assert.assertEquals("1:0",Echo.save(Store.echo)); pick.apply("+ 전설").performClick(); pick.apply("▲").performClick(); Assert.assertEquals("3:0,1:0",Echo.save(Store.echo)); pick.apply("계속"); tv.get(0).performClick(); Assert.assertEquals("3:1,1:0",Echo.save(Store.echo)); System.out.println("버튼 "+ob[Flow.ECHO].getText());
      Store.echo=Echo.parse("0:0"); Store.load(m); Assert.assertEquals("저장됨","3:1,1:0",Echo.save(Store.echo)); pick.apply("✕").performClick(); pick.apply("✕").performClick(); Assert.assertEquals(0,Store.echo.length); System.out.println("버튼 "+ob[Flow.ECHO].getText()); Store.echo=Echo.parse("1:0"); Store.save(m); ad.dismiss(); }
    Store.mark[64]=2; Store.save(m); Store.load(m); Assert.assertEquals(2,Store.mark[64]); Assert.assertEquals(1,Store.cur); Store.mark[64]=0;
    Assert.assertFalse(du.contains("생존")&&du.contains("성장\n"));
    // 시험 덱: 매번 8~10장, 직전 덱과 겹치지 않음, 내 덱은 그대로
    Store.shuffle=true; Set<Integer> last=new HashSet<>(); for(int i=0;i<60;i++){ Store.refill(m); List<Integer> k=new ArrayList<>(Store.deck()); Assert.assertTrue(k.size()>=8&&k.size()<=10&&new HashSet<>(k).size()==k.size()); int ks=0; for(int x:k){Assert.assertFalse(last.contains(x)); if(Store.CARDS[x].grade==4)ks++;} Assert.assertTrue(ks>=1); last=new HashSet<>(k); if(i<3)System.out.println("시험 덱 "+Store.names()); }
    Assert.assertEquals(Arrays.asList(64,43,66),new ArrayList<>(Store.decks.get(1))); Store.shuffle=false; Store.save(m);
  }
  @Test public void 서비스와터치() throws Exception {
    Core s=Robolectric.buildService(Core.class).create().get(); Store.load(s); Store.cur=0; Store.shuffle=false; Store.touch=true; Store.decks.get(0).clear(); Store.decks.get(0).add(64); Arrays.fill(Store.mark,0); Store.save(s);
    java.lang.reflect.Method c=Core.class.getDeclaredMethod("onServiceConnected"); c.setAccessible(true); c.invoke(s); ShadowLooper.idleMainLooper();
    Assert.assertNotNull(Core.live);
    java.lang.reflect.Field g0=Core.class.getDeclaredField("gen"); g0.setAccessible(true); g0.setLong(s,0L);
    int w=720,h=1280; byte[] raw=java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("/home/claude/app/out/ld.rgb")); int[] px=new int[w*h];
    for(int i=0;i<px.length;i++)px[i]=0xff000000|(raw[3*i]&255)<<16|(raw[3*i+1]&255)<<8|raw[3*i+2]&255;
    java.lang.reflect.Method hd=Core.class.getDeclaredMethod("handle",Core.Frame.class,long.class); hd.setAccessible(true);
    for(int i=0;i<4;i++){ hd.invoke(s,new Core.Frame(px.clone(),w,h),0L); SystemClock.sleep(350); } ShadowLooper.idleMainLooper();
    System.out.println("SDK"+Build.VERSION.SDK_INT+" 상태: "+Core.status);
    ShadowAccessibilityService sh=Shadows.shadowOf((AccessibilityService)s); List<ShadowAccessibilityService.GestureDispatch> g=sh.getGesturesDispatched();
    for(ShadowAccessibilityService.GestureDispatch d:g){ RectF r=new RectF(); d.description().getStroke(0).getPath().computeBounds(r,true); System.out.println("터치 "+r.left+","+r.top); }
    // 덱 방식: 같은 화면에서 덱과 같은 효과인 카드를 고른다
    Store.cur=0; Store.rerolls=0; Store.decks.get(0).clear(); Store.decks.get(0).add(190); Store.save(s); Store.decks.get(0).clear(); Store.load(s); Assert.assertEquals(1,Store.deck().size());
    for(int i=0;i<16;i++){ hd.invoke(s,new Core.Frame(new int[w*h],w,h),0L); SystemClock.sleep(350);} int n0=sh.getGesturesDispatched().size(); String st="";
    for(int i=0;i<4;i++){ hd.invoke(s,new Core.Frame(px.clone(),w,h),0L); if(Core.status.startsWith("선택: "))st=Core.status; SystemClock.sleep(350);} ShadowLooper.idleMainLooper(); System.out.println("덱 "+st); Assert.assertEquals(n0+1,sh.getGesturesDispatched().size()); Assert.assertTrue(st,st.contains("묵직한 일격"));
    // 원하는 카드가 없으면 무료 리롤 버튼을 누른다
    Store.decks.get(0).clear(); Store.decks.get(0).add(64); Store.rerolls=2; for(int i=0;i<16;i++){ hd.invoke(s,new Core.Frame(new int[w*h],w,h),0L); SystemClock.sleep(350);} n0=sh.getGesturesDispatched().size();
    for(int i=0;i<3;i++){ hd.invoke(s,new Core.Frame(px.clone(),w,h),0L); if(Core.status.startsWith("무료"))st=Core.status; SystemClock.sleep(350);} ShadowLooper.idleMainLooper(); Assert.assertEquals(n0+1,sh.getGesturesDispatched().size());
    RectF rb=new RectF(); sh.getGesturesDispatched().get(n0).description().getStroke(0).getPath().computeBounds(rb,true); System.out.println("리롤 "+st+" 위치 "+rb.left+","+rb.top); Assert.assertTrue(rb.top>650&&rb.top<740);
    // 떠 있는 버튼과 앱 안 버튼은 접근성 클릭으로도 켜고 끌 수 있다
    java.lang.reflect.Field bf=Core.class.getDeclaredField("btn"); bf.setAccessible(true); TextView bt=(TextView)bf.get(s); Cap.live=null; boolean was=Core.running; bt.performClick(); System.out.println("버튼 클릭: "+was+" → "+Core.running+" "+Core.status); if(Build.VERSION.SDK_INT>=30){Assert.assertTrue(Core.running); bt.performClick(); Assert.assertFalse(Core.running);} java.lang.reflect.Field gf=Core.class.getDeclaredField("gen"); gf.setAccessible(true); gf.setLong(s,0L);
    // 실행 중에 꺼진 뒤 다시 연결되면 덱과 판 수를 유지하고 이어서 한다. 정지했거나 오래됐으면 이어서 하지 않는다
    if(Build.VERSION.SDK_INT>=30){ android.content.SharedPreferences sp=Store.prefs(s); java.lang.reflect.Method osc=Core.class.getDeclaredMethod("onServiceConnected"); osc.setAccessible(true);
      sp.edit().putBoolean("on",true).putLong("beat",System.currentTimeMillis()-5000).putInt("onRuns",2).putInt("onPicks",7).commit(); List<Integer> before2=new ArrayList<>(Store.deck()); osc.invoke(s); Assert.assertTrue("이어하기",Core.running); Assert.assertEquals(before2,new ArrayList<>(Store.deck()));
      s.halt("멈춤"); Assert.assertFalse(sp.getBoolean("on",true)); osc.invoke(s); Assert.assertFalse("정지 뒤",Core.running);
      sp.edit().putBoolean("on",true).putLong("beat",System.currentTimeMillis()-3600000).commit(); Core.running=false; osc.invoke(s); Assert.assertFalse("오래됨",Core.running); sp.edit().putInt("resumes",0).putLong("resumeAt",0).putLong("resumeLast",0).commit(); for(int i=0;i<12;i++){ sp.edit().putBoolean("on",true).putLong("beat",System.currentTimeMillis()).commit(); Core.running=false; osc.invoke(s); Assert.assertTrue("연달아 연결 "+i,Core.running); } Assert.assertEquals(1,sp.getInt("resumes",-1));
      int on=0; for(int i=0;i<12;i++){ sp.edit().putBoolean("on",true).putLong("beat",System.currentTimeMillis()).putLong("resumeLast",System.currentTimeMillis()-60000).commit(); Core.running=false; osc.invoke(s); if(Core.running)on++; } Assert.assertEquals("자꾸 꺼지면 멈춤",7,on); s.halt("멈춤"); sp.edit().putInt("resumes",0).commit(); sp.edit().putBoolean("on",false).putBoolean("wait",true).putInt("onRuns",4).putInt("onPicks",3).putLong("beat",System.currentTimeMillis()-7200000).commit(); Core.running=false; osc.invoke(s); Assert.assertTrue("접근성 껐다 켜면 이어하기",Core.running); Assert.assertFalse(sp.getBoolean("wait",true)); s.halt("멈춤"); Core.running=false; osc.invoke(s); Assert.assertFalse("정지했으면 안 이어함",Core.running);
      java.lang.reflect.Method ct=Core.class.getDeclaredMethod("cut"); ct.setAccessible(true); ct.invoke(s); Assert.assertTrue(sp.getBoolean("wait",false)); Assert.assertFalse(sp.getBoolean("on",true)); System.out.println("끊김: "+Core.status); s.halt("멈춤"); Assert.assertFalse(sp.getBoolean("wait",true)); System.out.println("이어하기 확인"); gf.setLong(s,0L); }
    // 자동 진행: 실제 LDCloud 창 화면에서 접근성 터치가 나가는지
    Store.auto=true; for(String[] q:new String[][]{{"183206","870"},{"183207","691"},{"183409","828"},{"183121","923"}}){ byte[] rw=java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("/home/claude/app/out/s"+q[0]+".rgb")); int[] sp=new int[w*h]; for(int i=0;i<sp.length;i++)sp[i]=0xff000000|(rw[3*i]&255)<<16|(rw[3*i+1]&255)<<8|rw[3*i+2]&255;
      SystemClock.sleep(3000); int n1=sh.getGesturesDispatched().size();
      if(q[0].startsWith("18320")){ int by=Integer.parseInt(q[1]); for(int i=0;i<4;i++){hd.invoke(s,new Core.Frame(sp.clone(),w,h),0L);SystemClock.sleep(350);} ShadowLooper.idleMainLooper(); Assert.assertEquals("어두운 버튼은 기다림 "+q[0],n1,sh.getGesturesDispatched().size()); for(int y=by-8;y<=by+8;y++)for(int x=116;x<=144;x++)sp[y*w+x]=0xff5d3ab8; } // 버튼이 켜진 색
      for(int i=0;i<4;i++){hd.invoke(s,new Core.Frame(sp.clone(),w,h),0L);SystemClock.sleep(350);} ShadowLooper.idleMainLooper(); Assert.assertEquals(q[0],n1+1,sh.getGesturesDispatched().size()); RectF rf=new RectF(); sh.getGesturesDispatched().get(n1).description().getStroke(0).getPath().computeBounds(rf,true); System.out.println("창 "+q[0]+" "+Core.status+" "+rf.left+","+rf.top); Assert.assertEquals(Float.parseFloat(q[1]),rf.top,3f); }
    int before=sh.getGesturesDispatched().size(); Store.collect=true; for(int i=0;i<30;i++){ int[] q=px.clone(); if(i>=10&&i<20)for(int k=0;k<q.length;k++)q[k]=0xff000000|((k/720/40)%2==0?0x808080:0x202020); if(i>=20)for(int k=0;k<q.length;k++)q[k]=0xff000000|(((k/720+i*37)/90)%2==0?0xc0c0c0:0x101010); hd.invoke(s,new Core.Frame(q,w,h),0L); SystemClock.sleep(350);} ShadowLooper.idleMainLooper(); Store.collect=false;
    System.out.println("수집: "+Core.status+" / 추가 터치 "+(sh.getGesturesDispatched().size()-before)); Assert.assertEquals(before,sh.getGesturesDispatched().size());
    System.out.println(Store.tail(s,8)); if(Build.VERSION.SDK_INT>=29)return; System.out.println("내보내기 "+Store.export(s));
    
  }
  static String dump(View v,int d){ StringBuilder s=new StringBuilder(); if(v instanceof TextView)s.append("\n  ["+v.getWidth()+"x"+v.getHeight()+"] "+((TextView)v).getText()); if(v instanceof ViewGroup)for(int i=0;i<((ViewGroup)v).getChildCount();i++)s.append(dump(((ViewGroup)v).getChildAt(i),d+1)); return s.toString(); }
}
