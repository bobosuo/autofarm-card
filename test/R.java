package kr.autofarm.card;
import java.nio.file.*; import java.util.*;
/** 리롤 흐름과 덱 유사도 시험 */
public class R {
  static Map<String,Deck.Info> N=new HashMap<>();
  static Reader.Slot s(int id,int i){Reader.Slot q=new Reader.Slot();q.id=id;q.x=180+180*i;q.y=500;q.grade=1;q.icon=true;q.score=.85f;q.gap=.2f;return q;}
  static Reader.Slot no(int i){Reader.Slot q=s(1,i);q.score=.4f;q.gap=0;q.grade=-1;q.icon=false;return q;}
  /** 화면 목록을 차례로 보여준다. dead면 리롤 터치가 먹지 않는다. */
  static String play(int[][] hands,int free,int limit,boolean dead,int... want){ Brain b=new Brain(); b.freeLimit=limit; int h=0,rr=0,taps=0; long busy=0; Integer got=null; Set<Integer> w=new HashSet<>(); for(int x:want)w.add(x);
    for(long t=0;t<40000&&got==null;t+=Integer.getInteger("dt",350)){ Reader.Result r=new Reader.Result(); r.unit=2.15; r.slots=new Reader.Slot[3]; for(int i=0;i<3;i++)r.slots[i]=t<busy?no(i):s(hands[h][i],i); r.free=free>0&&t>=busy; r.freeX=360;r.freeY=697;
      Brain.Act a=b.step(r,t,new Brain.Scorer(){public float of(int id,boolean p){return id;} public boolean want(int id){return w.contains(id);}},true);
      if(a.type==Brain.Act.REROLL){taps++; if(!dead){free--;rr++;h++;busy=t+600;}} else if(a.type==Brain.Act.TAP)got=a.id; }
    return "선택 "+got+" · 리롤 "+rr+" · 리롤 터치 "+taps; }
  static void eq(String n,String a,String b){ System.out.println((a.equals(b)?"ok   ":"FAIL ")+n+": "+a+(a.equals(b)?"":" (기대 "+b+")")); }
  static void show(String title,String[] deck,String... cards){ List<Deck.Info> d=new ArrayList<>(); for(String x:deck)d.add(N.get(x)); System.out.println("["+title+"] 덱: "+String.join(", ",deck)); List<String> l=new ArrayList<>(Arrays.asList(cards)); l.sort((x,y)->Float.compare(Deck.score(N.get(y),d).score,Deck.score(N.get(x),d).score)); for(String c:l){Deck.Hit h=Deck.score(N.get(c),d);System.out.printf("   %5.1f %s  (%s)%s%n",h.score,c,h.why,Deck.want(N.get(c),d)?"":" · 리롤 대상");} }
  public static void main(String[] a) throws Exception {
    int[][] H={{10,20,30},{11,21,31},{12,22,32},{13,23,33}};
    eq("원하는 카드 있으면 바로",play(H,2,3,false,20),"선택 30 · 리롤 0 · 리롤 터치 0");
    eq("두 번째 판에서 나옴",play(H,2,3,false,21),"선택 31 · 리롤 1 · 리롤 터치 1");
    eq("설정 한도 1회",play(H,2,1,false,99),"선택 31 · 리롤 1 · 리롤 터치 1");
    eq("무료 2회뿐",play(H,2,5,false,99),"선택 32 · 리롤 2 · 리롤 터치 2");
    eq("리롤 끔",play(H,2,0,false,99),"선택 30 · 리롤 0 · 리롤 터치 0");
    eq("무료 없음",play(H,0,3,false,99),"선택 30 · 리롤 0 · 리롤 터치 0");
    eq("리롤 터치가 계속 씹힘",play(H,2,3,true,99),"선택 30 · 리롤 0 · 리롤 터치 2");
    for(String l:Files.readAllLines(Paths.get("assets/cards.txt"))){String[] p=l.split("\\|",-1);Deck.Info f=new Deck.Info();f.id=Integer.parseInt(p[0]);f.grade=Integer.parseInt(p[1]);f.name=p[2];f.role=p[3];f.tag=p[4];f.fam=Integer.parseInt(p[13]);f.section=p[14];f.sub=p[16].isEmpty()?new String[0]:p[16].split(",");N.put(f.name,f);}
    String[] ring={"고리 폭주","심연의 각성","반지의 폭주","피의 공명","고리 자극"};
    show("반지 덱",ring,"고리 격화","빠른 학습","강타"); show("반지 덱",ring,"고리 자극","고리 폭주","빠른 학습"); show("반지 덱",ring,"맹공","영혼 흡취","광역 회수");
    show("반지 덱에 없는 카드만",ring,"행운의 여신","강적 방패","꾸준한 회복"); show("키스톤",ring,"초전박살","마나 포식","마력 흡혈");
    show("경험치 덱",new String[]{"경험 특화","황금의 심판"},"빠른 학습","금광 발견","일격필살"); } }
