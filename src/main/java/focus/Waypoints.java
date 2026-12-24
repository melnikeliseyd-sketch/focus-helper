package focus;
final class Waypoints {
 static int[] parse(String raw){
  String[] a=raw.strip().split("[,;\\s]+");
  if(a.length!=2&&a.length!=3)throw new IllegalArgumentException();
  int x=Integer.parseInt(a[0]),z=Integer.parseInt(a[a.length-1]),y=a.length==3?Integer.parseInt(a[1]):64;
  if(Math.abs((long)x)>29999984||Math.abs((long)z)>29999984||y< -2048||y>2048)throw new IllegalArgumentException();
  return new int[]{x,y,z};
 }
 static Object read(Object o,String name)throws ReflectiveOperationException{return o.getClass().getMethod(name).invoke(o);}
 static String add(String title,String raw){
  int[] a;
  try{a=parse(raw);}catch(IllegalArgumentException ex){return "Нужны целые X Z или X Y Z";}
  try{
   Object s=Class.forName("xaero.common.XaeroMinimapSession").getMethod("getCurrentSession").invoke(null);
   if(s==null)return "Карта ещё не готова";
   Object map=read(read(s,"getMinimapProcessor"),"getSession");
   Object world=read(read(map,"getWorldManager"),"getCurrentWorld");
   if(world==null)return "Открой карту в текущем мире";
   Object set=read(world,"getCurrentWaypointSet");
   Class<?> type=Class.forName("xaero.common.minimap.waypoints.Waypoint");
   String name=title.replaceAll("§.","").replace(':',' ').strip();
   for(Object p:(Iterable<?>)read(set,"getWaypoints"))
    if(name.equals(read(p,"getName"))&&(int)read(p,"getX")==a[0]&&(int)read(p,"getY")==a[1]&&(int)read(p,"getZ")==a[2])return "Эта точка уже есть";
   Object p=type.getConstructor(int.class,int.class,int.class,String.class,String.class,int.class).newInstance(a[0],a[1],a[2],name,"E",6);
   type.getMethod("setTemporary",boolean.class).invoke(p,true);
   set.getClass().getMethod("add",type).invoke(set,p);
   return "Точка добавлена в текущий мир";
  }catch(ClassNotFoundException ex){return "Нужен Xaero’s Minimap для Fabric";}
  catch(ReflectiveOperationException|RuntimeException|LinkageError ex){return "Карта недоступна. Проверь версию Xaero";}
 }
}
