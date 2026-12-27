package kr.autofarm.card; import java.nio.file.*;
/** 죽은 창(CONTINUE?): 켠 순서대로 한 번에 하나만 누르는지, 창이 늦게 닫혀도 골드까지 누르지 않는지 */
public class Y { static int bad=0; static final String m="/home/claude/shots/m/"; static int[] im(String k) throws Exception { for(String x:new java.io.File(m).list()) if(x.contains(k)) return F.img(m+x); throw new Exception(k); }
  static int[] dead,fight,done; static final int DT=Integer.getInteger("dt",380);
  static int[] part(int[] p,double f,int x0,int y0,int x1,int y1){ int[] q=p.clone(); for(int y=y0;y<y1;y++)for(int x=x0;x<x1;x++){ int c=p[y*720+x]; q[y*720+x]=0xff000000|(int)((c>>16&255)*f)<<16|(int)((c>>8&255)*f)<<8|(int)((c&255)*f); } return q; }
  static int[] noFree(int[] p){ return part(p,.4,360,600,580,712); } static int[] noGold(int[] p){ return part(p,.4,140,600,360,712); }
  static int[] shift(int[] p,int d){ int[] q=p.clone(); for(int y=320;y<960;y++) System.arraycopy(p,Math.min(1279,Math.max(0,y-d))*720,q,y*720,720); return q; }
  /** deaths번 죽는다. close: 누른 뒤 창이 닫히기까지 걸리는 시간, late: 버튼이 늦게 켜지는 시간, once: 광고 없이가 한 판에 한 번뿐 */
  static String run(int fr,int gd,int dd,int deaths,long close,long late,boolean once,int drop) throws Exception { Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin"))); Flow f=new Flow(); int[] o=Flow.DEFAULT.clone(); o[Flow.FREE]=fr; o[Flow.GOLD]=gd; o[Flow.DEAD]=dd;
    StringBuilder b=new StringBuilder(); int n=1; boolean isDead=true, freeLeft=true, wait=false; long born=0,hit=-1; int[] F1=noFree(dead), dim=part(dead,.45,120,320,610,960), dark=noGold(noFree(dead));
    for(long t=0;t<120000;t+=DT){ if(isDead&&hit>=0&&t-hit>close){ isDead=false; wait=true; born=t; hit=-1; } else if(wait) { if(t-born>40000) return b+"재개 못 누름"; } else if(!isDead&&t-born>6000){ if(++n>deaths) return b+"생존"; isDead=true; born=t; }
      s.set(wait?done:!isDead?fight:t-born<late?dark:freeLeft?dead:F1,720,1280); if(isDead&&hit>=0&&t-hit>120&&t-hit<300) s.set(part(freeLeft?dead:F1,.6,140,600,580,712),720,1280);
      Flow.Act a=f.step(s,s.read(),o,t); if(a==null||a.fast) continue; if(a.stop) return b+"멈춤"; if(!a.tap) continue; if(drop>0){drop--;continue;}
      if(wait){ if(Math.abs(a.x-360)<5&&Math.abs(a.y-712)<5){ wait=false; born=t; if(n%2==1&&n<deaths) born=t-5000; b.append("재개 "); continue; } return b+"엉뚱한 곳 "+a.x+","+a.y; }
      if(a.y<600||a.y>1000) return b+"엉뚱한 곳 "+a.x+","+a.y; if(a.y>820) return b+(s.revive(2)!=null?"죽음":"엉뚱");
      if(a.y>720) return b+"광고 버튼 누름!"; b.append(a.x>360?"광고없이 ":"골드 "); if(hit>=0) b.append("(또 누름) "); hit=t; if(a.x>360&&once) freeLeft=false; }
    return b+"시간 초과"; }
  static void ck(String n,String g,String w){ boolean ok=g.equals(w); if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n+": "+g+(ok?"":" (기대 "+w+")")); }
  public static void main(String[] z) throws Exception { dead=im("1798332097313"); fight=im("1798329149960"); done=im("1798332723304"); Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin")));
    s.set(fight,720,1280); ck("전투 화면",s.read().name,"fast");
    for(int d:new int[]{-36,-18,0,18,36}){ s.set(shift(dead,d),720,1280); Scene.Hit h=s.read(); int[] a=s.revive(0),b=s.revive(1),c=s.revive(2); ck("높이 "+d,h.name+" "+(a==null?"-":a[0]/10+","+(a[1]-d)/10)+" "+(b==null?"-":b[0]/10+","+(b[1]-d)/10)+" "+(c==null?"-":c[0]/10+","+(c[1]-d)/10),"dead 49,66 28,66 36,88"); }
    for(int d:new int[]{-24,0,24}){ int[] q=done.clone(); for(int y=450;y<820;y++) System.arraycopy(done,y*720,q,(y<620?y+d:y-d)*720,720); /* 창이 커지면 제목은 올라가고 버튼은 내려간다 */ s.set(q,720,1280); Scene.Hit h=s.read(); ck("되돌리기 완료 창 "+d,h.name+" "+(h.y-d),"resume 523"); }
    s.set(noFree(dead),720,1280); ck("광고 없이가 꺼짐",(s.revive(0)==null)+" "+(s.revive(1)!=null),"true true"); s.set(noGold(dead),720,1280); ck("골드가 꺼짐",(s.revive(0)!=null)+" "+(s.revive(1)==null),"true true");
    ck("둘 다 끔",run(0,0,0,1,600,0,true,0),"멈춤"); ck("둘 다 끔 · 죽음 받아들이기",run(0,0,1,1,600,0,true,0),"죽음");
    ck("광고 없이만 · 두 번 죽음",run(1,0,0,2,600,0,true,0),"광고없이 재개 멈춤"); ck("골드만 · 두 번 죽음",run(0,1,0,2,600,0,true,0),"골드 재개 골드 재개 생존");
    ck("둘 다 · 한 번 죽음",run(1,1,0,1,600,0,true,0),"광고없이 재개 생존"); ck("둘 다 · 두 번 죽음",run(1,1,0,2,600,0,true,0),"광고없이 재개 골드 재개 생존"); ck("광고 없이가 또 켜져 있어도 두 번째는 골드",run(1,1,0,2,600,0,false,0),"광고없이 재개 골드 재개 생존");
    ck("둘 다 · 다섯 번 죽음",run(1,1,0,5,600,0,true,0),"광고없이 재개 골드 재개 골드 재개 골드 재개 멈춤"); ck("창이 1.4초 뒤 닫힘",run(1,1,0,2,1400,0,true,0),"광고없이 재개 골드 재개 생존"); ck("버튼이 2초 늦게 켜짐",run(1,1,0,2,600,2000,true,0),"광고없이 재개 골드 재개 생존"); ck("첫 터치가 씹힘",run(1,1,0,2,600,0,true,1),"광고없이 재개 골드 재개 생존");
    System.out.println("실패 "+bad); } }
