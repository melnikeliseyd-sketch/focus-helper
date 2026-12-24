package focus;
import java.nio.file.*;
import java.util.*;
import javax.sound.sampled.*;
import net.minecraft.client.gui.DrawContext;
import static focus.Focus.*;
final class PlayerBox {
 static final Path folder=Focus.folder.resolve("focus-helper/music");
 static List<Path> tracks=List.of();
 static volatile int generation;
 static volatile boolean paused,playing;
 static volatile float pulse;
 static volatile String status="Нет файлов WAV";
 static int index;
 static void scan(){
  stop();
  try{Files.createDirectories(folder);try(var files=Files.list(folder)){
   tracks=files.filter(p->Files.isRegularFile(p,LinkOption.NOFOLLOW_LINKS)&&p.toString().toLowerCase(Locale.ROOT).endsWith(".wav")).sorted().toList();}
  }catch(Exception e){tracks=List.of();}
  index=0;status=tracks.isEmpty()?"Добавь свои WAV":title();
 }
 static String title(){return tracks.isEmpty()?"Нет файлов WAV":tracks.get(index).getFileName().toString();}
 static void stop(){generation++;playing=false;paused=false;pulse=0;}
 static void control(int dir){
  if(tracks.isEmpty())scan();if(tracks.isEmpty())return;
  if(dir==0&&playing){paused=!paused;pulse=0;return;}
  stop();index=Math.floorMod(index+dir,tracks.size());Path file=tracks.get(index);int id=generation;
  playing=true;status=title();
  Thread.startVirtualThread(()->{
   try(var src=AudioSystem.getAudioInputStream(file.toFile())){
    var f=src.getFormat();var fmt=new AudioFormat(f.getSampleRate(),16,f.getChannels(),true,false);
    try(var pcm=AudioSystem.getAudioInputStream(fmt,src);var line=AudioSystem.getSourceDataLine(fmt)){
     int size=1024*fmt.getFrameSize();line.open(fmt,size*3);line.start();byte[] buf=new byte[size];
     double avg=.04;
     while(generation==id){
      if(paused){line.stop();while(paused&&generation==id)Thread.sleep(25);if(generation!=id)break;line.start();}
      int n=pcm.read(buf);if(n<0)break;if(n==0)continue;
      double sum=0;float volume=gain/100f;
      for(int j=0;j<n-1;j+=2){int sample=(short)((buf[j]&255)|(buf[j+1]<<8));sum+=Math.abs(sample);int v=Math.round(sample*volume);buf[j]=(byte)v;buf[j+1]=(byte)(v>>8);}
      double energy=sum*2/n/32768.;avg=avg*.94+energy*.06;
      if(generation!=id)break;
      pulse=(float)Math.clamp((energy-avg)*5+energy*.6,0,1);line.write(buf,0,n);
     }
     if(id==generation)line.drain();
    }
   }catch(Exception e){if(id==generation)status="Ошибка WAV или аудиовыхода";}
   finally{if(id==generation){playing=false;paused=false;pulse=0;}}
  });
 }
 static volatile int gain=65;
 static void tick(){gain=Extra.value("music.volume",65,0,100);if(!Extra.on(38)&&playing)stop();}
 static void hud(DrawContext g,boolean edit){
  if(!edit&&!Extra.on(38))return;
  var b=Tools.box(g,9,174,35,edit);int x=b.x()+6,y=b.y()+3;
  Tools.text(g,Tools.mc().textRenderer.trimToWidth(status,160),x,y);
  for(int j=0;j<3;j++){
   Skin.card(g,x+j*54,y+13,50,15,Skin.tint(0x191922,13));
   g.drawCenteredTextWithShadow(Tools.mc().textRenderer,j==0?"‹‹":j==1?(playing&&!paused?"Пауза":"Старт"):"››",x+j*54+25,y+16,Skin.accent);
  }
  g.fill(x,y+30,x+1+(int)(158*pulse),y+31,Skin.accent);
 }
 static boolean click(Tools.Box b,double x,double y){
  if(b.index()!=9||!Extra.on(38)||y<b.y()+Clouds.HEAD+16||y>=b.y()+Clouds.HEAD+31)return false;
  int i=(int)x-b.x()-6;if(i<0||i>=162||i%54>=50)return false;
  control(i/54-1);return true;
 }
}
