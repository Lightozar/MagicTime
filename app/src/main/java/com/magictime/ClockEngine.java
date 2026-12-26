package com.magictime;
public class ClockEngine {
 public long value=0,target=-1,base=0,started=0,trigger=0,from=0,duration=0;
 public boolean running=false,armed=false,near=false,farSeen=false,rewinding=false;
 public long delay=1000;
 public void setTarget(long t){reset();target=t;}
 public void reset(){value=0;target=-1;running=armed=rewinding=farSeen=false;}
 public void toggle(long now){tick(now);if(rewinding)return;armed=false;if(running){running=false;}else{base=value;started=now;running=true;}}
 public boolean arm(){if(running||rewinding||target<0)return false;armed=true;farSeen=!near;return true;}
 public void cancel(){armed=false;}
 public void proximity(boolean n,long now){near=n;if(!armed)return;if(!n){farSeen=true;return;}if(farSeen)fire(now);}
 public void fire(long now){if(!armed||running||rewinding)return;armed=false;from=value;trigger=now+delay;long distance=Math.abs(target-from);
  // Give the motion enough time to visibly accelerate and then ease into the target.
  // Slower, more theatrical correction: even a small error takes several
  // seconds to correct. Larger gaps take proportionally longer, with a cap.
  // Quintic smootherstep below gives a gentle start, smooth acceleration,
  // and a gradual stop without abrupt velocity changes.
  duration=5000+Math.min(5000,distance/4);
  rewinding=true;}
 public void tick(long now){if(running)value=base+Math.max(0,now-started);if(rewinding&&now>=trigger){double p=Math.min(1,(now-trigger)/(double)duration);// Quintic smootherstep: zero velocity and acceleration at both ends.
  double ease=p*p*p*(p*(p*6-15)+10);
  value=from+Math.round((target-from)*ease);if(p>=1){value=target;target=-1;rewinding=false;}}}
}
