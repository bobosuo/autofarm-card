import kr.autofarm.card.Reader; import java.io.DataInputStream; import java.io.BufferedInputStream; import java.io.EOFException; import java.nio.file.*; import java.util.*;
public class T { // stdin: rgb24 frames; args W H atlas cards
  public static void main(String[] a) throws Exception {
    int W=Integer.parseInt(a[0]),H=Integer.parseInt(a[1]); int[] gr=new int[256];
    Map<Integer,String> nm=new HashMap<>(); for(String l:Files.readAllLines(Paths.get(a[3]))){String[] p=l.split("\\|");nm.put(Integer.parseInt(p[0]),p[2]);gr[Integer.parseInt(p[0])]=Integer.parseInt(p[1]);} Reader r=new Reader(Files.readAllBytes(Paths.get(a[2])),gr);
    byte[] b=new byte[W*H*3]; DataInputStream in=new DataInputStream(new BufferedInputStream(System.in,1<<20)); int[] px=new int[W*H]; int f=0; r.setFree(Files.readAllBytes(Paths.get("assets/free.bin")));
    while(true){ try{in.readFully(b);}catch(EOFException e){break;}
      for(int i=0;i<px.length;i++)px[i]=0xff000000|(b[3*i]&255)<<16|(b[3*i+1]&255)<<8|b[3*i+2]&255;
      long t=System.nanoTime(); Reader.Result q=r.read(px,W,H); t=(System.nanoTime()-t)/1000000;
      StringBuilder s=new StringBuilder(f+++"\t"+t+"\t"+String.format("%.2f",q.unit));
      for(Reader.Slot c:q.slots)s.append(String.format("\t%s%s %.2f/%.2f %s g%d @%d,%d",c.strong()?"*":c.fair()?"~":"-",nm.get(c.id),c.score,c.gap,c.icon?"I":".",c.grade,c.x,c.y));
      s.append(String.format("\t무료 %.2f %s @%d,%d",q.freeScore,q.free,q.freeX,q.freeY)); System.out.println(s);} } }
