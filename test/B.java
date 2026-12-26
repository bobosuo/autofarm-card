import kr.autofarm.card.Brain; import kr.autofarm.card.Reader; import java.util.*;
/** 가짜 게임으로 선택 흐름을 시험한다. 카드 점수 = 카드 번호. */
public class B {
  static int fails=0,total=0;
  static Reader.Slot s(int id,int x,int g,boolean icon,float sc,float gap){Reader.Slot q=new Reader.Slot();q.id=id;q.x=x;q.y=500;q.grade=g;q.icon=icon;q.score=sc;q.gap=gap;return q;}
  static class Game{ int[] c; Set<Integer> got=new LinkedHashSet<>(); int want,legend; long busy=0; boolean open=true; int lose; boolean hide,dim; Random r;
    Game(int[] c,int want,int legend,int lose,boolean hide,long seed){this.c=c;this.want=want;this.legend=legend;this.lose=lose;this.hide=hide;r=new Random(seed);}
    Reader.Result see(long t){ Reader.Result q=new Reader.Result(); q.unit=2.15; int n=c.length; q.slots=new Reader.Slot[n];
      for(int i=0;i<n;i++){ int id=c[i]; boolean last=got.size()==3&&n==3&&i==1&&want==4; if(last)id=legend;
        boolean sel=!got.contains(id)&&got.size()<3; int x=180+180*i;
        if(!open||t<busy||r.nextInt(12)==0)q.slots[i]=s(1+r.nextInt(226),x,-1,false,.5f,.01f);
        else if(hide&&i==0)q.slots[i]=s(1+r.nextInt(226),x,1,sel,.6f,.01f);
        else if(dim&&got.size()==3){ if(last)q.slots[i]=s(1+r.nextInt(226),x,3,false,.7f,.01f); else q.slots[i]=s(id,x,-1,false,.85f,.2f); }
        else q.slots[i]=s(id,x,1,sel,r.nextInt(3)==0?.72f:.85f,r.nextInt(3)==0?.05f:.2f);} return q;}
    void tap(int x,long t){ if(!open||t<busy)return; if(lose>0){lose--;return;} int i=Math.round((x-180)/180f); int id=c[i];
      if(got.size()==3){ if(i==1){got.add(legend);} } else got.add(id);
      busy=t+700; if(got.size()>=want)open=false; } }
  static void run(String name,Game g,int... expect){ Brain b=new Brain(); long t=0; int taps=0; for(;t<60000&&g.open;t+=Integer.getInteger("dt",350)){Brain.Act a=b.step(g.see(t),t,(id,p)->id,true); if(a.type==Brain.Act.TAP){taps++;g.tap(a.x,t+100);}}
    for(int k=0;k<14;k++,t+=Integer.getInteger("dt",350))b.step(g.see(t),t,(id,p)->id,true);
    List<Integer> e=new ArrayList<>(); for(int x:expect)e.add(x); boolean ok=!g.open&&(expect.length==0||new ArrayList<>(g.got).equals(e)); total++; if(!ok)fails++;
    if(!ok||total%200==1)System.out.println((ok?"ok   ":"FAIL ")+name+" 받음="+g.got+" 확인="+b.picks+" 터치="+taps+" 끝="+t+"ms"); }
  public static void main(String[] z){ for(long k=0;k<200;k++){
    run("한 장만",new Game(new int[]{10,60,30},1,0,0,false,k),60);
    run("두 장",new Game(new int[]{10,60,30},2,0,0,false,k),60,30);
    run("네 장",new Game(new int[]{10,60,30},4,200,0,false,k),60,30,10,200);
    { Game m=new Game(new int[]{10,60,30},4,200,0,false,k); m.dim=true; run("마지막 카드 못 읽음",m,60,30,10,200); }
    run("터치 두 번 씹힘",new Game(new int[]{10,60,30},2,0,2,false,k),60,30);
    run("한 장 못 읽음",new Game(new int[]{99,60,30},1,0,0,true,k),60);
    run("강화 두 장",new Game(new int[]{198,209},1,0,0,false,k),209);
    run("못 읽은 카드가 남음",new Game(new int[]{99,60,30},3,0,0,true,k)); }
    // 전투 중 잡음만 있을 때는 절대 누르지 않는다
    Brain b=new Brain();Random r=new Random(1);int bad=0; for(int i=0;i<200000;i++){Reader.Result q=new Reader.Result();q.unit=2.15;q.slots=new Reader.Slot[3];for(int j=0;j<3;j++)q.slots[j]=s(1+r.nextInt(226),180+180*j,-1,false,.35f+r.nextFloat()*.36f,r.nextFloat()*.05f); if(b.step(q,i*(long)Integer.getInteger("dt",350),(id,p)->id,true).type==1)bad++;}
    System.out.println("전투 잡음 20만 화면에서 잘못 누른 횟수 "+bad); System.out.println("실패 "+fails+" / "+total); } }
