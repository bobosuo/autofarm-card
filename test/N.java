package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 밴 시험: 규칙, 카드 고르기, 그림에서 밴 표시 자리. */
public class N {
  static int bad=0; static void ck(String n,boolean ok){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n); }
  static Reader.Result win(int g,int roll,boolean icon,int... id){ Reader.Result r=L.win(g,roll,id); for(Reader.Slot s:r.slots){s.icon=icon; s.ix=s.x-70; s.iy=490;} return r; }
  static Brain.Scorer S=new Brain.Scorer(){ public float of(int id,boolean p){return id;} public boolean want(int id){return id>=200;} public boolean near(int id){return id>=100;} public int ban(int[] a){int m=a[0];for(int v:a)m=Math.min(m,v);return m;} };
  /** 창 하나를 진행한다. 밴/리롤을 하면 다음 그림으로. 결과: 리롤 수, 밴 수, 고른 카드 */
  static int[] play(Brain b,long t0,boolean works,Reader.Result... seq){ int k=0,n=0,m=0; for(long t=t0;t<t0+40000;t+=Integer.getInteger("dt",380)){ Brain.Act a=b.step(seq[k],t,S,true);
    if(a.type==Brain.Act.REROLL){n++; if(k<seq.length-1)k++;} else if(a.type==Brain.Act.BAN){m++; if(works&&k<seq.length-1)k++; ckXY(a);} else if(a.type==Brain.Act.TAP) return new int[]{n,m,a.id}; } return new int[]{n,m,0}; }
  static void ckXY(Brain.Act a){ if(a.y!=490) ck("밴 표시 자리를 누름",false); }
  static Brain nb(){ Brain b=L.nb(5,10); b.banOn=true; return b; }
  static void close(Brain b,long t){ for(int k=0;k<20;k++)b.step(new Reader.Result(),t+k*Integer.getInteger("dt",380),S,true); }
  public static void main(String[] z) throws Exception {
    int[] r=play(nb(),0,true,win(1,1,true,1,2,3),win(1,2,true,4,5,6),win(1,0,false,50,5,6)); ck("무료 → 밴 → 선택 "+Arrays.toString(r),r[0]==1&&r[1]==1&&r[2]==50);
    r=play(nb(),0,true,win(1,2,true,1,100,3)); ck("비슷한 카드가 있으면 밴 안 함 "+Arrays.toString(r),r[1]==0&&r[2]==100);
    r=play(nb(),0,true,win(1,2,true,1,2,200)); ck("덱 카드가 있으면 밴 안 함 "+Arrays.toString(r),r[1]==0&&r[2]==200);
    Brain b=L.nb(5,10); r=play(b,0,true,win(1,2,true,1,2,3),win(1,2,true,4,5,6),win(1,2,true,7,8,9)); ck("밴 끔이면 골드 리롤 "+Arrays.toString(r),r[0]==2&&r[1]==0);
    b=nb(); int s=0,g=0; for(int i=0;i<6;i++){ long t=i*100000L; r=play(b,t,true,win(1,2,true,10*i+1,10*i+2,10*i+3),i<3?win(1,0,false,10*i+4,10*i+2,10*i+3):win(1,0,true,10*i+7,10*i+8,10*i+9)); s+=r[1]; g+=r[0]; close(b,t+50000);} ck("일반 밴은 한 판 3번, 그 뒤에는 골드 "+s+" "+g,s==3&&g==3);
    r=play(b,900000,true,win(4,3,true,1,2,3),win(4,2,true,4,5,6),win(4,0,false,9,5,6)); ck("키스톤 0g 뒤 키스톤 밴 "+Arrays.toString(r)+" "+b.keyBanUsed,r[0]==1&&r[1]==1&&r[2]==9);
    close(b,950000); r=play(b,1000000,true,win(4,2,true,11,12,13)); ck("키스톤 밴은 1번뿐 "+Arrays.toString(r),r[1]==0&&r[2]==13);
    b=nb(); r=play(b,0,false,win(1,2,true,1,2,3)); ck("밴이 안 먹으면 두 번까지만 "+Arrays.toString(r)+" "+b.banUsed,r[1]==2&&b.banUsed==3);
    b=nb(); b.banUsed=3; r=play(b,0,true,win(1,0,true,1,2,3)); ck("밴을 다 썼으면 바로 선택 "+Arrays.toString(r),r[1]==0&&r[2]==3);
    b=nb(); b.banUsed=3; r=play(b,0,true,win(1,1,false,1,2,3),win(1,2,false,4,5,6),win(1,0,false,7,8,9)); ck("밴 0/3이라 표시가 없어도 무료·골드 리롤 "+Arrays.toString(r),r[0]==2&&r[1]==0&&r[2]==9);
    b=nb(); b.keyBanUsed=1; r=play(b,0,true,win(4,3,false,1,2,3),win(4,2,false,4,5,6)); ck("키스톤 밴을 다 써도 0g 리롤 "+Arrays.toString(r),r[0]==1&&r[2]==6);
    b=nb(); r=play(b,0,true,win(1,2,true,1,2,3),win(1,2,true,50,2,3),win(1,2,true,50,51,3),win(1,2,false,50,51,52),win(1,0,false,60,61,62)); ck("한 창에서 밴 3번 뒤 골드 "+Arrays.toString(r),r[0]==1&&r[1]==3&&r[2]==62);
    { b=nb(); int bn=0,gd=0; long ba=-1; for(long t=0;t<12000;t+=Integer.getInteger("dt",380)){ Reader.Result v=ba<0?win(1,2,true,1,2,3):win(1,2,t-ba>2600,50,2,3); Brain.Act a=b.step(v,t,S,true); if(a.type==Brain.Act.BAN){bn++; if(ba<0)ba=t; else break;} else if(a.type!=0){gd++;break;} } ck("밴 뒤 표시가 돌아올 때까지 기다림 "+bn+" "+gd,bn==2&&gd==0); }
    { b=nb(); b.banUsed=3; Reader.Result v=win(1,0,false,1,2,3); for(Reader.Slot x:v.slots){x.score=.4f;x.gap=.01f;} v.slots[1].grade=2; int id=-1,x=0; for(long t=0;t<15000&&x==0;t+=Integer.getInteger("dt",380)){Brain.Act a=b.step(v,t,S,true); if(a.type==Brain.Act.TAP)x=a.x;} ck("표시도 이름도 없으면 높은 등급 선택 "+x,x==360); }
    { b=nb(); Reader.Result v=win(1,0,false,1,2,3); for(Reader.Slot x:v.slots){x.grade=-1;x.score=.54f;x.gap=.02f;} v.slots[0].score=.69f; v.slots[0].gap=.04f; int hit=0; for(long t=0;t<7600;t+=Integer.getInteger("dt",380)) if(b.step(v,t,S,true).type!=0)hit++; ck("승리 화면을 카드로 착각하지 않음 "+hit,hit==0); }
    // 추가 선택: 1번을 고른 뒤 남은 두 장이 모두 멀면 밴
    b=nb(); Reader.Result w=win(1,0,true,1,2,200),w2=win(1,0,true,1,2,200),w3=win(1,0,false,1,60,200); w2.slots[2].icon=false; w2.slots[2].grade=-1; w3.slots[2].grade=-1; w3.slots[1].x=360; int k=0,bans=0; List<Integer> got=new ArrayList<>(); Reader.Result[] q={w,w2,w3};
    for(long t=0;t<15000;t+=Integer.getInteger("dt",380)){ Brain.Act a=b.step(q[k],t,S,true); if(a.type==Brain.Act.BAN){bans++;ck("멀리 있는 카드 밴 "+a.id,a.id==1||a.id==2);k=2;} else if(a.type==Brain.Act.TAP&&(got.isEmpty()||got.get(got.size()-1)!=a.id)){got.add(a.id); if(k==0)k=1;} } ck("추가 선택에서 밴 뒤 이미 고른 카드는 다시 안 누름 "+bans+" "+got,bans==1&&got.size()>=2&&got.get(0)==200&&got.get(1)==60&&!got.subList(1,got.size()).contains(200));
    b.reset(); ck("새 판이면 밴 횟수 초기화",b.banUsed==0&&b.keyBanUsed==0);
    // 실제 카드 자료로 고르기
    Deck.Info[] all=new Deck.Info[227]; for(String l:Files.readAllLines(Paths.get("assets/cards.txt"))){ String[] p=l.trim().split("\\|"); Deck.Info f=new Deck.Info(); f.id=Integer.parseInt(p[0]); f.grade=Integer.parseInt(p[1]); f.name=p[2]; f.role=p[3]; f.tag=p[4]; f.fam=Integer.parseInt(p[13]); f.section=p[14]; f.effect=p[15]; f.sub=p.length>16&&!p[16].isEmpty()?p[16].split(","):new String[0]; all[f.id]=f; }
    Random R=new Random(5); List<Deck.Info> pool=new ArrayList<>(); for(Deck.Info i:all) if(i!=null)pool.add(i); int none=0,tot=0; double up=0; Map<String,Integer> rank=new TreeMap<>();
    for(int i=0;i<3000;i++){ Collections.shuffle(pool,R); List<Deck.Info> d=new ArrayList<>(pool.subList(0,9)),c=new ArrayList<>(); for(Deck.Info x:pool.subList(9,226)) if(x.grade<4&&!Deck.near(x,d)&&c.size()<3) c.add(x); if(c.size()<3)continue; tot++; int id=Deck.ban(c,d,all); if(id==0){none++;continue;} boolean in=false; for(Deck.Info x:c)in|=x.id==id; if(!in)ck("화면에 없는 카드",false); rank.merge("등급"+all[id].grade,1,Integer::sum); }
    System.out.println("     밴할 카드 없음 "+none+"/"+tot+" "+rank); ck("대부분 밴할 카드가 나옴",none<tot/10);
    int[] gr=new int[256]; for(Deck.Info i:all) if(i!=null)gr[i.id]=i.grade; Reader rd=new Reader(Files.readAllBytes(Paths.get("assets/atlas.bin")),gr); rd.setFree(Files.readAllBytes(Paths.get("assets/free.bin"))); rd.setRoll(Files.readAllBytes(Paths.get("assets/roll.bin")));
    int icons=0,off=0; for(String f:z){ int[] px=F.img(f); Reader.Result o=rd.read(px,720,1280); boolean full=f.contains("ok_"); StringBuilder sb=new StringBuilder(); for(Reader.Slot x:o.slots){ if(x.icon&&full){icons++; if(Math.abs(x.ix-(x.x-72))>9||x.iy!=488){off++;sb.append(" 벗어남 "+x.ix+","+x.iy+" 카드 "+x.x+","+x.y);}} if(!full)sb.append(" "+(all[x.id]==null?"?":all[x.id].name)+String.format(" %.2f/%.2f g%d%s",x.score,x.gap,x.grade,x.icon?" 밴"+x.ix+","+x.iy:"")); } if(sb.length()>0)System.out.println("     "+f.replaceAll(".*/","")+sb+" roll"+o.roll); }
    ck("밴 표시 자리 "+icons+"개 중 벗어남 "+off,icons>8&&off==0); System.out.println("실패 "+bad); } }
