package kr.autofarm.card;
import java.awt.*; import java.awt.image.BufferedImage; import java.nio.file.*; import java.util.*;
/** 잔향 교환 시험: 실제 교환 창 그림 위에 버튼 색, 남은 잔향, '획득' 안내를 그려 게임처럼 움직인다. */
public class E {
  static int bad=0; static void ck(String n,boolean ok){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n); }
  static int[] base; static int skip=-1; static final int[] CAP={99,99,99,99,1,1,99};
  static int[] draw(int left,int[] sold,boolean pop){ BufferedImage b=new BufferedImage(720,1280,1); b.setRGB(0,0,720,1280,base,0,720); Graphics2D g=b.createGraphics();
    for(int i=0;i<7;i++){ boolean on=left>=Echo.COST[i]&&sold[i]<CAP[i]; g.setColor(on?new Color(54,148,95):new Color(48,54,68)); g.fillRect(475,Echo.Y[i]-14,105,26); }
    g.setColor(new Color(40,48,64)); g.fillRect(472,388,60,24); g.setColor(new Color(235,225,205)); g.setFont(new Font("Monospaced",Font.BOLD,15)); g.drawString(""+left,479,408);
    g.setColor(new Color(30,38,54)); g.fillRect(205,488,310,30); g.setColor(new Color(235,225,205)); g.setFont(new Font("Monospaced",Font.PLAIN,13)); StringBuilder q=new StringBuilder(); for(int i=0;i<7;i++)if(sold[i]>0&&i!=skip)q.append(i).append("x").append(sold[i]*8594).append(" "); g.drawString(q.toString(),250,508);
    if(pop){ g.setColor(new Color(17,40,52)); g.fillRect(75,597,570,88); } return b.getRGB(0,0,720,1280,null,0,720); }
  /** 고른 순서대로 끝까지 진행. 산 순서를 돌려준다. drop: 터치가 씹힐 확률 */
  static String play(String want,int left,int locked,double drop,long seed,Scene s,Flow f){ Random r=new Random(seed); int[] sold=new int[7]; if(locked>0){sold[4]=sold[5]=1;} java.util.List<Integer> l=new ArrayList<>(); long pop=-9999; f.echo=Echo.parse(want); int[] o=Flow.DEFAULT.clone();
    for(long t=seed*1000000;t<seed*1000000+150000;t+=380){ s.set(draw(left,sold,t-pop<1300),720,1280); Scene.Hit h=s.read(); if(!h.name.equals("last"))return "창을 못 알아봄 "+h.name; Flow.Act a=f.step(s,h,o,t); if(a==null)continue; if(a.stop)return "멈춤"; if(a.tap){ if(a.y==959)return l.toString(); int i=-1; for(int k=0;k<7;k++)if(Echo.Y[k]==a.y)i=k; if(left<Echo.COST[i]||sold[i]>=CAP[i])return "못 사는 것을 누름 "+i; if(r.nextDouble()>=drop){left-=Echo.COST[i];sold[i]++;l.add(i);pop=t+200;} } } return "끝나지 않음 "+l; }
  /** 규칙대로면 나와야 하는 순서 */
  static String rule(String want,int left,int locked){ int[] sold=new int[7]; if(locked>0)sold[4]=sold[5]=1; int[] got=new int[7]; java.util.List<Integer> l=new ArrayList<>(); for(boolean go=true;go;){ go=false; for(int[] e:Echo.parse(want)) if((e[1]==0||got[e[0]]<e[1])&&left>=Echo.COST[e[0]]&&sold[e[0]]<CAP[e[0]]){left-=Echo.COST[e[0]];sold[e[0]]++;got[e[0]]++;l.add(e[0]);go=true;break;} } return l.toString(); }
  public static void main(String[] z) throws Exception { base=F.img(F.Z+"183415.jpg"); Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); s.stages=new Stages(Files.readAllBytes(Paths.get("assets/map.bin")));
    String[] K={"1798154141064","1798154392773","1798156422139","1798167040281"}; float[][] p=new float[6][]; for(int i=0;i<4;i++){ s.set(G.img(K[i]),720,1280); p[i]=Echo.mark(s); } for(int i=4;i<6;i++){ s.set(F.img(F.Z+(i==4?"183415":"183416")+".jpg"),720,1280); p[i]=Echo.mark(s); }
    ck("실제 화면: 6과 6은 같음",!Scene.differs(p[0],p[1])); ck("실제 화면: 6→4, 4→2, 10→7은 다름",Scene.differs(p[1],p[2])&&Scene.differs(p[2],p[3])&&Scene.differs(p[4],p[5]));
    int n=0; for(int i=0;i<4;i++){ s.set(G.img(K[i]),720,1280); int e=new Echo().next(s,Echo.parse("3:0,1:0"),5000); if(e!=-1)n++; } ck("실제 화면: 안내가 떠 있으면 기다림",n==0);
    s.set(base,720,1280); ck("실제 화면: 맥주가 회색이면 다음 순위로",new Echo().next(s,Echo.parse("4:1,5:0,3:0"),5000)==3);
    for(String w:new String[]{"1:0","3:1,1:0","3:0,1:0","4:1,5:1,3:1,1:0","6:1,3:1,0:0","2:3,0:2,1:0"}) { Flow f=new Flow(); String a=play(w,10,0,0,1,s,f),b=rule(w,10,0); ck(Echo.text(Echo.parse(w))+" ⇒ "+a,a.equals(b)); }
    Flow f0=new Flow(); ck("고른 게 없으면 "+play("",10,0,0,1,s,f0),play("",10,0,0,2,s,f0).equals("멈춤"));
    Random r=new Random(7); int fail=0; for(int i=0;i<150;i++){ java.util.List<Integer> l=new ArrayList<>(java.util.List.of(0,1,2,3,4,5,6)); Collections.shuffle(l,r); StringBuilder w=new StringBuilder(); int k=1+r.nextInt(5); for(int j=0;j<k;j++) w.append(j>0?",":"").append(l.get(j)).append(':').append(Echo.LIMITS[r.nextInt(5)]); int left=1+r.nextInt(12),lock=r.nextInt(2); String a=play(w.toString(),left,lock,i%2==0?0:.15,i+3,s,new Flow()),b=rule(w.toString(),left,lock); if(!a.equals(b)){fail++; System.out.println("  "+w+" 잔향 "+left+": "+a+" / "+b);} } ck("무작위 순서 150번 (절반은 터치가 가끔 씹힘) 어긋남 "+fail,fail==0);
    Flow f=new Flow(); String a=play("3:1,1:0",10,0,0,900,s,f); s.set(F.img(F.Z+"183259.jpg"),720,1280); for(int i=0;i<4;i++)f.step(s,s.read(),Flow.DEFAULT.clone(),901000000L+i*380); String b=play("3:1,1:0",10,0,0,902,s,f); ck("다음 판에는 횟수를 새로 셈 "+b,a.equals(b)&&b.startsWith("[3"));
    ck("저장 형식",Echo.save(Echo.parse("3:1,1:0,3:2,9:1,x:1")).equals("3:1,1:0")); System.out.println("실패 "+bad); } }
