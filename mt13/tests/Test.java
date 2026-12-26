import com.magictime.ClockEngine;
class Test {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  for(long stop:new long[]{27000,28000,34000,30028}){
   ClockEngine e=new ClockEngine();e.setTarget(30028);e.toggle(0);check(!e.arm());e.toggle(stop);
   e.proximity(true,stop);check(!e.rewinding);check(e.arm());
   e.proximity(true,stop+1);check(!e.rewinding);
   e.proximity(false,stop+2);e.proximity(true,stop+3);check(e.rewinding);
   long initial=e.value;
   if(Math.abs(30028-stop)<=3000) check(e.duration>=5000);
   e.tick(stop+3+e.delay);
   check(e.value==initial);
   long previous=e.value;
   // During the ramp, time must move monotonically in the correct direction.
   for(int i=1;i<=100;i++){
    long t=stop+3+e.delay+(e.duration*i)/100;
    e.tick(t);
    if(stop<30028) check(e.value>=previous); else if(stop>30028) check(e.value<=previous);
    previous=e.value;
   }
   e.tick(stop+3+e.delay+e.duration);
   check(e.value==30028&&!e.rewinding&&e.target==-1);
   // The correction should not jump at its beginning or end.
   check(e.duration>=5000 && e.duration<=10000);
   check(!e.arm());
  }
  ClockEngine close=new ClockEngine();close.setTarget(10025);close.toggle(0);close.toggle(8000);close.proximity(true,8000);close.arm();close.proximity(false,8001);close.proximity(true,8002);check(close.duration>=5000 && close.duration<=10000);
  ClockEngine e=new ClockEngine();e.setTarget(5);e.arm();e.cancel();e.proximity(true,0);check(!e.rewinding);
  System.out.println("PASS");
 }
}
