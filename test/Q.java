package kr.autofarm.card; import java.nio.file.*; import java.util.*;
/** 승리 화면 숫자 읽기와 판 기록 시험 */
public class Q { static int bad=0; static void ck(String n,boolean ok){ if(!ok)bad++; System.out.println((ok?"ok   ":"FAIL ")+n); }
  public static void main(String[] z) throws Exception { Tally t=new Tally(Files.readAllBytes(Paths.get("assets/digit.bin"))); String m="/home/claude/shots/m/"; String[] ls=new java.io.File(m).list();
    int[][] want={{35884,57502,260},{278816,233293,343},{155553,247222,281},{93520,160063,1939},{94434,306143,305}}; String[] key={"1798111201260","1798123599057","1798164909725","1798173068483","1798175578038"};
    for(int i=0;i<5;i++){ String f=null; for(String x:ls) if(x.contains(key[i])) f=m+x; int[] p=F.img(f); t.read(p,720,1280); ck(key[i]+" 골드 "+t.gold+" EXP "+t.exp+" 시간 "+t.sec, t.gold==want[i][0]&&t.exp==want[i][1]&&t.sec==want[i][2]); }
    int wrong=0; for(String x:ls){ boolean k=false; for(String q:key) k|=x.contains(q); if(k||!x.endsWith("jpg"))continue; t.read(F.img(m+x),720,1280); if(t.all()) {wrong++; System.out.println("  다른 화면에서 숫자를 읽음 "+x+" "+t.gold+" "+t.exp);} } ck("다른 화면에서는 읽지 않음",wrong==0);
    List<Tally.Run> l=new ArrayList<>(); long now=1798214572000L; for(int i=0;i<13;i++){ Tally.Run r=new Tally.Run(); r.at=now-i*400000L; r.stage=i%3==0?39:i%3==1?33:-1; r.deep=i==4?-1:10; r.wall=i==5?-1:300+i; r.exp=i==2?-1:200000+i*1000; r.gold=94434; r.picks=30; r.cards="1;2;3"; l.add(0,r); }
    StringBuilder b=new StringBuilder(); for(Tally.Run r:l)b.append(r.line()).append('\n'); List<Tally.Run> k=Tally.parse(b+"깨진 줄\n1,2,3\n"); ck("저장하고 다시 읽기 "+k.size(),k.size()==13&&k.get(12).exp==200000&&k.get(0).cards.equals("1;2;3")); System.out.println(Tally.report(k)); System.out.println(Tally.today(k,now)); System.out.println(Tally.report(new ArrayList<>()));
    System.out.println("실패 "+bad); } }
