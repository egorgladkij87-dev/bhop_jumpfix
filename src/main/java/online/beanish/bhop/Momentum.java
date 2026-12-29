package online.beanish.bhop;

import org.bukkit.util.Vector;

final class Momentum {
 static final double MAX_JUMP_RISE=1.49;

 static double jumpVertical(double y,double takeoffY,double velocity){
  if(velocity<=0)return velocity;
  return Math.min(.42,lift(y,takeoffY+MAX_JUMP_RISE,velocity));
 }

 /**
  * Source-style air acceleration: acceleration is applied only along the
  * player's requested air direction, and only until the velocity projection
  * reaches wishSpeed. Total horizontal speed is deliberately not snapped to
  * the configured wish speed, allowing momentum to grow through air-strafing.
  * All velocity values are in blocks per tick. The configured acceleration
  * is converted to a per-tick velocity delta before this method is called.
  */
 static Vector airAccelerate(Vector velocity,Vector wishDirection,double wishSpeed,double acceleration){
  Vector result=velocity==null?new Vector():velocity.clone();
  if(wishDirection==null||!Double.isFinite(wishSpeed)||!Double.isFinite(acceleration)||wishSpeed<=0||acceleration<=0)return result;

  Vector wish=wishDirection.clone();
  wish.setY(0);
  double wishLength=wish.length();
  if(!Double.isFinite(wishLength)||wishLength<1.0e-9)return result;
  wish.multiply(1.0/wishLength);

  result.setY(0);
  if(!Double.isFinite(result.getX())||!Double.isFinite(result.getZ()))return new Vector();
  double currentProjection=result.dot(wish);
  double addSpeed=wishSpeed-currentProjection;
  if(addSpeed<=0)return result;

  double accelerationStep=Math.min(addSpeed,acceleration);
  return result.add(wish.multiply(accelerationStep));
 }

 /** Creates the movement wish direction from Minecraft yaw and pressed keys. */
 static Vector wishDirection(float yaw,double forward,double sideways){
  if(!Double.isFinite(yaw)||!Double.isFinite(forward)||!Double.isFinite(sideways))return null;
  if(Math.abs(forward)<1.0e-9&&Math.abs(sideways)<1.0e-9)return null;
  double radians=Math.toRadians(yaw);
  // Minecraft yaw 0 faces +Z. Positive sideways means the player's right.
  Vector forwardVector=new Vector(-Math.sin(radians),0,Math.cos(radians));
  Vector rightVector=new Vector(-Math.cos(radians),0,-Math.sin(radians));
  Vector wish=forwardVector.multiply(forward).add(rightVector.multiply(sideways));
  double length=wish.length();
  if(length<1.0e-9)return null;
  return wish.multiply(1.0/length);
 }

 static double lift(double y,double top,double vertical){return Math.min(vertical,Math.max(0,top-y));}
}
