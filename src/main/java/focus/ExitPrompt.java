package focus;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import java.util.function.Consumer;
final class ExitPrompt extends Screen{
 final Consumer<Boolean> done;final Text why;
 ExitPrompt(Consumer<Boolean> action,Text title,Text reason){super(title);why=reason;done=action;}
 protected void init(){
  int x=width/2,y=height/2+14;
  addDrawableChild(ButtonWidget.builder(Text.literal("Остаться"),b->close()).dimensions(x-128,y,124,20).build());
  addDrawableChild(ButtonWidget.builder(Text.literal("Подтвердить"),b->done.accept(true)).dimensions(x+4,y,124,20).build());
 }
 public void render(DrawContext g,int x,int y,float dt){
  super.render(g,x,y,dt);g.drawCenteredTextWithShadow(textRenderer,title,width/2,height/2-31,Skin.accent);
  g.drawCenteredTextWithShadow(textRenderer,why,width/2,height/2-9,-1);
 }
 public void close(){done.accept(false);}
 public boolean shouldPause(){return false;}
}
