package online.beanish.bhop;
public class MomentumTest {
 public static void main(String[] args){
  check(AudioEnvelope.rise(0,1,1,20)==.05,"soft initial music gain");
  double gain=0;for(int i=0;i<30;i++)gain=AudioEnvelope.rise(gain,.6,1,20);check(Math.abs(gain-.6)<1e-8,"gain follows speed ratio");
  for(int i=0;i<20;i++)gain=AudioEnvelope.rise(gain,1,1,20);check(gain==1,"maximum speed can reach full gain");
  check(AudioEnvelope.fade(.8,10,20)==.4,"linear fade out midpoint");
  check(AudioEnvelope.fade(.8,20,20)==0&&AudioEnvelope.fade(.8,100,20)==0,"fade completes without negative volume");
  org.bukkit.util.Vector forward=new org.bukkit.util.Vector(0,0,1);
  org.bukkit.util.Vector moving=new org.bukkit.util.Vector(0,0,.5);
  org.bukkit.util.Vector accelerated=Momentum.airAccelerate(moving,forward,1,.1);
  check(Math.abs(accelerated.getZ()-.6)<1e-9,"air acceleration adds only along wish direction");
  org.bukkit.util.Vector alreadyFast=Momentum.airAccelerate(new org.bukkit.util.Vector(0,0,1),forward,1,.1);
  check(Math.abs(alreadyFast.getZ()-1)<1e-9,"no forward acceleration past wish-speed projection");
  org.bukkit.util.Vector strafed=Momentum.airAccelerate(new org.bukkit.util.Vector(0,0,.5),new org.bukkit.util.Vector(1,0,0),1,.1);
  check(Math.abs(strafed.getX()-.1)<1e-9&&Math.abs(strafed.getZ()-.5)<1e-9&&strafed.length()>.5,"air-strafe adds sideways momentum without snapping speed");
  org.bukkit.util.Vector unchanged=Momentum.airAccelerate(new org.bukkit.util.Vector(.2,0,.4),null,1,.1);
  check(Math.abs(unchanged.getX()-.2)<1e-9&&Math.abs(unchanged.getZ()-.4)<1e-9,"no movement input preserves momentum");
  org.bukkit.util.Vector wishForward=Momentum.wishDirection(0,1,0);
  check(Math.abs(wishForward.getX())<1e-9&&Math.abs(wishForward.getZ()-1)<1e-9,"yaw zero points forward along positive Z");
  org.bukkit.util.Vector wishRight=Momentum.wishDirection(0,0,1);
  check(Math.abs(wishRight.getX()+1)<1e-9&&Math.abs(wishRight.getZ())<1e-9,"right strafe at yaw zero points along negative X");
  check(Momentum.wishDirection(0,0,0)==null,"no directional input has no air wish direction");
  check(Momentum.lift(10.9,11,.3)<.101,"step ascent stops at obstacle top");
  check(Momentum.lift(11,11,.3)==0,"no excess upward boost above obstacle");
  check(Momentum.jumpVertical(64,64,3)==.42,"BHop cannot launch harder than a normal jump");
  check(Math.abs(Momentum.jumpVertical(65.4,64,.42)-.09)<1e-9,"a midair boost stays below 1.5 blocks");
  check(Momentum.jumpVertical(65.49,64,.42)==0,"repeated boosts cannot gain altitude at the ceiling");
  check(Momentum.jumpVertical(65.49,64,-.2)==-.2,"falling is unchanged at the ceiling");
  System.out.println("Movement/audio tests passed");
 }
 static void check(boolean v,String label){if(!v)throw new AssertionError(label);}
}
