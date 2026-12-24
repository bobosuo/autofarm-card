package kr.autofarm.card;
import java.awt.image.BufferedImage; import java.io.File; import java.nio.file.*; import java.util.*;
public class S { public static void main(String[] z) throws Exception {
  Scene s=new Scene(Files.readAllBytes(Paths.get("assets/scenes.bin"))); long tm=0; int c=0;
  int[] gr=new int[256]; for(String l:Files.readAllLines(Paths.get("assets/cards.txt"))){String[] p=l.split("\\|");gr[Integer.parseInt(p[0])]=Integer.parseInt(p[1]);} Reader rd=new Reader(Files.readAllBytes(Paths.get("assets/atlas.bin")),gr);
  for(String f:z){ BufferedImage b=javax.imageio.ImageIO.read(new File(f)); int w=b.getWidth(),h=b.getHeight(); if(w<700){BufferedImage q=new BufferedImage(720,1280,1);java.awt.Graphics2D g=q.createGraphics();g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);g.drawImage(b,0,0,720,1280,null);b=q;w=720;h=1280;}
    int[] px=b.getRGB(0,0,w,h,null,0,w); long t=System.nanoTime(); s.set(px,w,h); Scene.Hit r=s.read(); tm+=System.nanoTime()-t; c++;
    Reader.Result q=rd.read(px,w,h); int fr=0; for(Reader.Slot k:q.slots)if(k.grade>=0)fr++;
    System.out.printf("%-34s %-6s %d,%d 카드%d/%d%n",new File(f).getName().replaceAll(".*blob-",""),r.name,r.x,r.y,q.strong(),fr); }
  System.out.println("장면 판독 평균 ms "+tm/1e6/c); } }
