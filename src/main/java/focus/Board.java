package focus;
import java.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.scoreboard.*;
import net.minecraft.scoreboard.number.StyledNumberFormat;
import net.minecraft.text.Text;
import static focus.Focus.*;
public final class Board {
 record Row(Text name,Text score){}
 static ScoreboardObjective current(){
  var c=Tools.mc();if(c.world==null||c.player==null)return null;
  var s=c.world.getScoreboard();var team=s.getScoreHolderTeam(c.player.getNameForScoreboard());
  var slot=team==null?null:ScoreboardDisplaySlot.fromFormatting(team.getColor());
  var obj=slot==null?null:s.getObjectiveForSlot(slot);
  return obj!=null?obj:s.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
 }
 static List<Row> rows(ScoreboardObjective o){
  if(o==null)return List.of();
  var s=o.getScoreboard();var fmt=o.getNumberFormatOr(StyledNumberFormat.RED);
  return s.getScoreboardEntries(o).stream().filter(e->!e.hidden()).sorted(Comparator.comparingInt(ScoreboardEntry::value).reversed().thenComparing(ScoreboardEntry::owner,String.CASE_INSENSITIVE_ORDER)).limit(15).map(e->new Row(Team.decorateName(s.getScoreHolderTeam(e.owner()),e.name()),e.formatted(fmt))).toList();
 }
 public static boolean replace(DrawContext g,ScoreboardObjective o){
  if(Move.chat()||Tools.mc().currentScreen instanceof Panel p&&p.editing)return true;
  if(opt("board",1)==0)return false;
  if(opt("board",1)==1)draw(g,o,false);
  return true;
 }
 static void draw(DrawContext g,ScoreboardObjective o,boolean edit){
  var font=Tools.mc().textRenderer;
  Text title=o==null?Text.literal("Борд • пример"):o.getDisplayName();
  var all=rows(o);var list=new ArrayList<Row>();
  boolean numbers=opt("numbers",1)==1;
  for(int i=0;i<all.size();i++){
   Row r=all.get(i);
   if(Modules.active(11)&&(!Tools.on("line"+i)||opt("compact",0)>0&&r.name.getString().isBlank()))continue;
   list.add(new Row(r.name,numbers?r.score:Text.empty()));
  }
  if(edit&&list.isEmpty())list.add(new Row(Text.literal("Серверный борд"),Text.empty()));
  boolean head=Tools.on("header"),shadow=opt("shadow",0)>0;
  if(list.isEmpty()&&!head)return;
  int pad=opt("padding",6),step=9+opt("spacing",2),h=pad*2+list.size()*step+(head?15:0);
  int w=head?font.getWidth(title):0;
  for(var r:list)w=Math.max(w,font.getWidth(r.name)+font.getWidth(r.score)+(numbers?7:0));
  w+=pad*2;
  float zoom=Math.min(opt("boardScale",10)/10f,Math.min((g.getScaledWindowWidth()-4f)/w,(g.getScaledWindowHeight()-20f)/h));
  int bw=Math.round(w*zoom),bh=Math.round(h*zoom);
  int x=(g.getScaledWindowWidth()-bw)*opt("x7",99)/100,y=(g.getScaledWindowHeight()-bh)*opt("y7",48)/100;
  if(Move.chat())y=Math.min(y,Math.max(0,g.getScaledWindowHeight()-18-bh));
  if(edit)Tools.boxes.add(0,new Tools.Box(7,x,y,bw,bh));
  var m=g.getMatrices();m.pushMatrix();m.translate((float)x,(float)y);m.scale(zoom,zoom);
  int a=opt("opacity",75)*255/100;
  if(a>0)Skin.round(g,0,0,w,h,opt("corners",6),(a<<24)|0x151422);
  int dy=pad;
  if(head){
   g.drawText(font,title,(w-font.getWidth(title))/2,dy,0xffffffff,shadow);
   if(Tools.on("divider"))g.fill(pad,dy+11,w-pad,dy+12,colors[Math.floorMod(opt("stripe",5),8)]);
   dy+=15;
  }
  for(var r:list){
   g.drawText(font,r.name,pad,dy,0xffffffff,shadow);
   if(numbers)g.drawText(font,r.score,w-pad-font.getWidth(r.score),dy,0xffffffff,shadow);
   dy+=step;
  }
  m.popMatrix();
 }
}


