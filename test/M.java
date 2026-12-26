package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 스테이지 찾아가기 시험: 이어 붙인 지도를 게임처럼 밀면서 41곳을 모두 찾아가 본다. */
public class M {
  static int bad=0; static void ck(String n,boolean ok){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n); }
  static int[] world,ui; static int WH; static final int MAX=4224;
  static int[] screen(double o){ int[] p=ui.clone(); for(int y=70;y<762;y++) for(int x=72;x<648;x++){ double w=y+o; int a=(int)Math.floor(w); double f=w-a; int c=0; for(int k=16;k>=0;k-=8){ int u=a<0||a>=WH?0:world[a*720+x]>>k&255,v=a+1<0||a+1>=WH?0:world[(a+1)*720+x]>>k&255; c|=(int)Math.round(u*(1-f)+v*f)<<k; } if(y<126&&x<330) continue; p[y*720+x]=0xff000000|c; } return p; }
  public static void main(String[] z) throws Exception {
    java.awt.image.BufferedImage b=javax.imageio.ImageIO.read(new java.io.File("/tmp/map.png")); WH=b.getHeight(); world=b.getRGB(0,0,720,WH,null,0,720); ui=javax.imageio.ImageIO.read(new java.io.File("/tmp/ui.png")).getRGB(0,0,720,1280,null,0,720);
    Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin")));
    String[] K={"1798163682137","1798164929607","1798164947658","1798164955327","1798164962603","1798164983737","1798164991142","1798164997894","1798165004730","1798165019308","1798163708414","1798165026262"}; int[] O={0,570,1059,1549,2039,2531,3022,3512,4004,4224,570,4224};
    int off=0; StringBuilder sb=new StringBuilder(); long tm=0; for(int i=0;i<K.length;i++){ s.set(G.img(K[i]),720,1280); String n=s.read().name; long t=System.nanoTime(); int w=s.where(); tm+=System.nanoTime()-t; if(!n.equals("map")||Math.abs(w-O[i])>4){off++; sb.append(" "+K[i]+":"+n+" "+w+"/"+O[i]);} } ck("실제 지도 화면 "+K.length+"장 위치 맞음"+sb+" · "+tm/K.length/1000000+"ms",off==0);
    // 다른 창에서는 지도 위치가 나오지 않아야 한다
    String[][] T={{"1798165102843","1-3B","prep"},{"1798165136145","1-4A","prep"},{"1798165150802","1-2","prep"},{"1798165165073","1-5","prep2"}}; for(String[] q:T){ s.set(G.img(q[0]),720,1280); int t=s.title(); String n=s.read().name; ck("출정 창 "+q[1]+" → "+(t<0?"?":Stages.NAMES[t])+" "+n+" 맥주 무한 "+s.freeBeer(n.equals("prep2")),t>=0&&Stages.NAMES[t].equals(q[1])&&n.equals(q[2])&&s.freeBeer(n.equals("prep2"))); }
    s.set(F.img("/home/claude/shots/autofarm_card_1224_183501/scene_1224_182958.jpg"),720,1280); int q0=s.title(); ck("출정 창 6-1 (원본) → "+(q0<0?"?":Stages.NAMES[q0])+" "+s.read().name,q0==Stages.HOME);
    Random r=new Random(3); int miss=0,wr=0; for(int i=0;i<300;i++){ double o=r.nextDouble()*MAX; s.set(screen(o),720,1280); int w=s.where(); if(w==Integer.MIN_VALUE)miss++; else if(Math.abs(w-o)>4){wr++; System.out.println("  틀림 "+o+" → "+w);} } ck("임의 위치 300곳: 모름 "+miss+", 틀림 "+wr,wr==0&&miss<15);
    int fail=0,most=0; double sum=0; int runs=0; for(int want=0;want<41;want++) for(int rep=0;rep<3;rep++){ double o=rep==0?0:rep==1?MAX:r.nextDouble()*MAX,v=0; Flow f=new Flow(); int[] op=Flow.DEFAULT.clone(); op[Flow.STAGE]=want; int dr=0; String end="시간 초과"; double iner=1.1+r.nextDouble()*.9;
      for(long t=0;t<120000;t+=Integer.getInteger("dt",380)){ o=Math.max(0,Math.min(MAX,o+v*.6)); v*=.4; if(Math.abs(v)<2)v=0; s.set(screen(o),720,1280); Scene.Hit h=s.read(); Flow.Act a=f.step(s,h,op,t); if(a==null){end="지도 아님 "+h.name;break;} if(a.stop){end=a.why;break;} if(a.drag){dr++; v=(a.y-a.y2)*iner;}
        if(a.tap){ double wy=a.y+o; end=Math.abs(wy-(s.stages.y(want)-45))<=8&&Math.abs(a.x-s.stages.x(want))<3&&a.y>=150&&a.y<764?"성공":"엉뚱한 자리 "+a.x+","+a.y; break; } }
      runs++; sum+=dr; most=Math.max(most,dr); if(!end.equals("성공")){fail++; System.out.println("  "+Stages.NAMES[want]+" "+rep+" "+end+" 밀기 "+dr);} } ck("41곳 × 3번 찾아가기 "+(runs-fail)+"/"+runs+", 밀기 평균 "+Math.round(sum/runs*10)/10.+"번, 가장 많이 "+most+"번",fail==0);
    // 출정 창: 다른 스테이지면 닫고, 맞으면 출정. 판이 끝나면 같은 곳은 다시 플레이, 바뀌었으면 로비로
    Flow f=new Flow(); int[] op=Flow.DEFAULT.clone(); op[Flow.STAGE]=Arrays.asList(Stages.NAMES).indexOf("4-1"); s.set(G.img("1798165102843"),720,1280); Flow.Act a=run(f,s,op,0); ck("다른 스테이지 창은 닫음 "+a.why+" "+a.x+","+a.y,a.tap&&a.x==601&&a.y==16&&f.cur==-1);
    op[Flow.STAGE]=Arrays.asList(Stages.NAMES).indexOf("1-3B"); a=run(f,s,op,20000); ck("맞는 창은 출정 "+a.why,a.tap&&a.y==1160&&f.cur==op[Flow.STAGE]);
    s.set(G.img("1798164909725"),720,1280); a=run(f,s,op,60000); ck("같은 스테이지면 "+a.why+" "+a.x,a.tap&&Math.abs(a.x-190)<6); op[Flow.STAGE]=0; a=run(f,s,op,90000); ck("바꿨으면 "+a.why,a.tap&&a.x==531);
    { Flow g=new Flow(); int[] q=Flow.DEFAULT.clone(); s.set(G.img("1798173068483"),720,1280); Flow.Act c=run(g,s,q,0); ck("버튼 두 개짜리 승리 화면: "+c.why+" "+c.x,c.tap&&Math.abs(c.x-485)<6); g=new Flow(); g.cur=q[Flow.STAGE]; c=run(g,s,q,0); ck("버튼 두 개짜리 승리 화면: "+c.why+" "+c.x,c.tap&&Math.abs(c.x-232)<6); }
    s.set(G.img("1798165165073"),720,1280); op[Flow.STAGE]=6; a=run(f,s,op,120000); ck("보스 스테이지 "+a.why,a.tap&&a.y==1160);
    System.out.println("실패 "+bad); }
  static Flow.Act run(Flow f,Scene s,int[] op,long t0){ Flow.Act a=null; for(int i=0;i<14;i++){ a=f.step(s,s.read(),op,t0+i*Integer.getInteger("dt",380)); if(a!=null&&(a.tap||a.stop))return a; } return a; }
}
