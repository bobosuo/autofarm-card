package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 리롤 시험: 버튼 판독(그림 파일을 인자로)과 규칙. */
public class L {
  static int bad=0; static void ck(String n,boolean ok){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n); }
  static Reader.Result win(int g,int roll,int... id){ Reader.Result r=new Reader.Result(); r.unit=2.15; r.roll=roll; r.freeX=360; r.freeY=700; r.slots=new Reader.Slot[3]; for(int i=0;i<3;i++){ Reader.Slot s=new Reader.Slot(); s.id=id[i]; s.score=.9f; s.gap=.2f; s.grade=g; s.icon=true; s.x=180+180*i; s.y=520; r.slots[i]=s; } return r; }
  /** 창을 seq 순서로 보여 주고(리롤하면 다음 것) 리롤 수와 마지막 선택을 돌려준다. */
  static int[] play(Brain b,long t0,Reader.Result... seq){ int k=0,n=0; for(long t=t0;t<t0+40000;t+=Integer.getInteger("dt",380)){ Brain.Act a=b.step(seq[k],t,new Brain.Scorer(){ public float of(int id,boolean p){return id;} public boolean want(int id){return id>=200;} public boolean near(int id){return id>=100;} },true); if(a.type==Brain.Act.REROLL){n++; if(k<seq.length-1)k++;} else if(a.type==Brain.Act.TAP) return new int[]{n,a.id}; } return new int[]{n,0}; }
  static Brain nb(int f,int g){ Brain b=new Brain(); b.freeLimit=f; b.goldLimit=g; return b; }
  public static void main(String[] z) throws Exception {
    Reader.Result[] low={win(1,1,1,2,3),win(1,1,4,5,6),win(1,2,7,8,9),win(1,2,11,12,13),win(1,2,14,15,16)};
    int[] r=play(nb(5,10),0,low); ck("무료 2번 뒤 골드는 창마다 2번까지 "+r[0]+" 선택 "+r[1],r[0]==4&&r[1]==16);
    r=play(nb(5,0),0,low); ck("골드 끔이면 무료만 "+r[0],r[0]==2&&r[1]==9);
    r=play(nb(5,1),0,low); ck("한 판 1번 제한 "+r[0],r[0]==3&&r[1]==13);
    r=play(nb(5,10),0,win(1,1,1,200,3),low[1]); ck("덱 카드가 있으면 무료도 안 씀 "+r[0],r[0]==0&&r[1]==200);
    r=play(nb(5,10),0,win(1,1,1,100,3),low[1]); ck("비슷한 카드뿐이면 무료는 씀 "+r[0],r[0]>=1);
    r=play(nb(5,10),0,win(1,2,1,100,3),low[2]); ck("비슷한 카드가 있으면 골드는 안 씀 "+r[0],r[0]==0&&r[1]==100);
    r=play(nb(5,10),0,win(4,3,1,2,3),win(4,0,4,5,6)); ck("키스톤 0g 1번 "+r[0],r[0]==1&&r[1]==6);
    r=play(nb(5,10),0,win(4,3,1,100,3),win(4,0,4,5,6)); ck("비슷한 키스톤이 있으면 유지 "+r[0],r[0]==0&&r[1]==100);
    r=play(nb(5,10),0,win(4,2,1,2,3),win(4,0,4,5,6)); ck("키스톤 골드는 안 씀 "+r[0],r[0]==0);
    r=play(nb(5,10),0,win(1,0,1,2,3)); ck("모르는 버튼은 안 누름 "+r[0],r[0]==0&&r[1]==3);
    r=play(nb(5,10),0,win(1,2,1,2,3)); ck("눌러도 그대로면 멈춤 "+r[0],r[0]<=2&&r[1]==3);
    Brain b=nb(5,3); int sum=0; for(int i=0;i<8;i++){ long t=i*100000L; sum+=play(b,t,win(1,2,20+9*i,21+9*i,22+9*i),win(1,2,23+9*i,24+9*i,25+9*i),win(1,2,26+9*i,27+9*i,28+9*i))[0]; for(int k=0;k<20;k++)b.step(new Reader.Result(),t+50000+k*Integer.getInteger("dt",380),null,true); } ck("한 판 골드 3번을 넘지 않음 "+sum,sum==3);
    int[] g=new int[256]; for(String l:Files.readAllLines(Paths.get("assets/cards.txt"))){String[] p=l.split("\\|");if(p.length>2)g[Integer.parseInt(p[0])]=Integer.parseInt(p[1]);}
    Reader rd=new Reader(Files.readAllBytes(Paths.get("assets/atlas.bin")),g); rd.setFree(Files.readAllBytes(Paths.get("assets/free.bin"))); rd.setRoll(Files.readAllBytes(Paths.get("assets/roll.bin"))); Map<String,Integer> c=new TreeMap<>();
    for(String f:z){ int[] px=F.img(f); Reader.Result q=rd.read(px,720,1280); String k=(f.contains("ok_")?"원본":"원격")+" 종류"+q.roll+(q.slots[1].grade==4?" 키스톤":""); c.merge(k,1,Integer::sum); if(!f.contains("ok_"))System.out.println("     "+f.replaceAll(".*blob-|-.*","")+" "+q.roll); }
    System.out.println(c); System.out.println("실패 "+bad); } }
