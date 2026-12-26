import local.rimtownqol.*;
import local.rimtownqol.TableLayout.Rect;
import java.util.*;
public class TableTest {
  static int n; static void ck(boolean b,String m){ n++; if(!b) throw new AssertionError(m); }
  static boolean hit(Rect a,Rect b){ return a.x()<b.x()+b.w()&&b.x()<a.x()+a.w()&&a.y()<b.y()+b.h()&&b.y()<a.y()+a.h(); }
  public static void main(String[] z){
    for(int[] c:new int[][]{{0,0},{1,0},{24,24},{48,48},{49,48},{10,90}}){ TableLayout l=new TableLayout(85,3,c[0],c[1]); String m=Arrays.toString(c);
      Rect[] r={l.left,l.right,l.note,l.copy,l.hint,new Rect(85+91,13,16,16),new Rect(85+235,13,16,16),new Rect(85+83,3+191,176,88)};
      for(int i=0;i<r.length;i++){ ck(r[i].x()>=85&&r[i].y()>=3&&r[i].x()+r[i].w()<=85+342&&r[i].y()+r[i].h()<=3+279,"bounds "+i); for(int j=0;j<i;j++) ck(!hit(r[i],r[j]),"overlap "+i+" "+j); }
      ck((l.maxScroll==0)==(Math.max(c[0],c[1])<=48),"scroll "+m); boolean[] seen=new boolean[c[0]+c[1]];
      for(int k=0;k<=l.maxScroll;k++) for(int i=0;i<seen.length;i++){ Rect a=l.aspect(i,k); if(a==null) continue; seen[i]=true; ck(l.aspectAt(a.x()+8,a.y()+8,k)==i,"hit "+m); }
      for(boolean b:seen) ck(b,"unreachable "+m);
      NoteView v=new NoteView(1,true); v.area(l.note); ck(v.zoom()==1,"fit"); double px=l.note.x()+100,py=l.note.y()+40,nx=v.noteX(px); for(int i=0;i<30;i++) v.step(1,px,py); ck(v.zoom()==6&&Math.abs(v.noteX(px)-nx)<1e-6,"anchor");
      v.pan(1e6,1e6); ck(Math.abs(v.noteX(l.note.x())+75)<1e-6,"pan clamp"); v.fit(); ck(v.noteX(l.note.x()+75)==0,"refit"); }
    Map<String,List<String>> c=new HashMap<>(); for(String p:"aer terra ignis aqua ordo perditio".split(" ")) c.put("t:"+p,List.of());
    c.put("t:vitreus",List.of("t:terra","t:ordo")); c.put("t:permutatio",List.of("t:perditio","t:ordo")); c.put("t:potentia",List.of("t:ordo","t:ignis")); c.put("t:gelum",List.of("t:ignis","t:perditio")); c.put("x:odd",List.of("x:missing","t:aer"));
    AspectSides s=new AspectSides(c); ck(s.left.subList(0,3).equals(List.of("t:ordo","t:terra","t:aqua"))&&s.right.subList(0,3).equals(List.of("t:perditio","t:ignis","t:aer")),"primals first "+s.left+s.right);
    ck(s.left.contains("t:vitreus")&&s.right.contains("t:gelum")&&s.left.size()+s.right.size()==c.size()&&Math.abs(s.left.size()-s.right.size())<=1,"split "+s.left+s.right);
    ck(ScaleMath.pick(0,5,ScaleMath.largest(2560,1440,316,240))==5,"tree"); ck(ScaleMath.pick(0,0,ScaleMath.largest(2560,1440,344,240))==6,"book"); ck(ScaleMath.pick(0,0,ScaleMath.largest(1920,1080,344,240))==4,"book 1080p");
    ck(ScaleMath.pick(0,5,ScaleMath.largest(2560,1440,350,305))==4.5,"table 1440p"); ck(ScaleMath.pick(0,2,ScaleMath.largest(300,200,344,240))==1,"tiny"); ck(ScaleMath.pick(9,2,ScaleMath.largest(1920,1080,344,240))==4.5,"clamp");
    System.out.println("OK "+n+" checks"); } }
