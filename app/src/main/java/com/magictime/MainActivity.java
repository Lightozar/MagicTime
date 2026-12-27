package com.magictime;
import android.app.*;import android.os.*;import android.content.*;import android.graphics.*;import android.hardware.*;import android.view.*;import android.widget.*;import java.util.Locale;
public class MainActivity extends Activity implements SensorEventListener {
 ClockEngine e=new ClockEngine(); Dial dial; SensorManager sm; Sensor prox; boolean feedback=true; long lap=-1; final Handler h=new Handler();
 long now(){return SystemClock.elapsedRealtime();}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);getWindow().setStatusBarColor(Color.BLACK);getWindow().setNavigationBarColor(Color.BLACK);sm=(SensorManager)getSystemService(SENSOR_SERVICE);prox=sm.getDefaultSensor(Sensor.TYPE_PROXIMITY);dial=new Dial();setContentView(dial);}
 @Override protected void onResume(){super.onResume();if(prox!=null)sm.registerListener(this,prox,SensorManager.SENSOR_DELAY_NORMAL);}
 @Override protected void onPause(){super.onPause();sm.unregisterListener(this);e.cancel();}
 public void onAccuracyChanged(Sensor s,int a){} public void onSensorChanged(SensorEvent s){e.proximity(s.values[0]<Math.min(5f,s.sensor.getMaximumRange()),now());if(dial!=null)dial.invalidate();}
 @Override public boolean onKeyDown(int k,KeyEvent ev){if(k==KeyEvent.KEYCODE_VOLUME_UP||k==KeyEvent.KEYCODE_VOLUME_DOWN){if(ev.getRepeatCount()==0){if(k==KeyEvent.KEYCODE_VOLUME_DOWN)e.cancel();else if(e.arm()&&feedback){Vibrator v=(Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null)v.vibrate(35);}if(dial!=null)dial.invalidate();}return true;}return super.onKeyDown(k,ev);}
 @Override public boolean onKeyUp(int k,KeyEvent ev){return k==24||k==25||super.onKeyUp(k,ev);}
 int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
 void settings(){
  if(e.running||e.rewinding)return;
  final StringBuilder digits=new StringBuilder();
  final int panelBg=0xff1d2228, keyBg=0xff303943, accent=0xffdca16a;
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setPadding(dp(16),dp(16),dp(16),dp(14));
  android.graphics.drawable.GradientDrawable panelShape=new android.graphics.drawable.GradientDrawable();panelShape.setColor(panelBg);panelShape.setCornerRadius(dp(24));panelShape.setStroke(dp(1),0xff414a54);panel.setBackground(panelShape);
  TextView title=new TextView(this);title.setText("ЗАГАДАННОЕ ВРЕМЯ");title.setTextColor(0xffaeb8c2);title.setTextSize(11);title.setLetterSpacing(.08f);title.setGravity(Gravity.CENTER);panel.addView(title,new LinearLayout.LayoutParams(-1,dp(22)));
  TextView display=new TextView(this);display.setText("00:00.000");display.setTextColor(Color.WHITE);display.setTextSize(25);display.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));display.setGravity(Gravity.CENTER);display.setIncludeFontPadding(false);LinearLayout.LayoutParams dpv=new LinearLayout.LayoutParams(-1,dp(54));dpv.topMargin=dp(5);panel.addView(display,dpv);
  TextView hint=new TextView(this);hint.setText("МИНУТЫ  ·  СЕКУНДЫ  ·  МИЛЛИСЕКУНДЫ");hint.setTextColor(0xff87919b);hint.setTextSize(9);hint.setGravity(Gravity.CENTER);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,dp(22));hp.bottomMargin=dp(8);panel.addView(hint,hp);
  String[] keys={"1","2","3","4","5","6","7","8","9","⌫","0","C"};
  for(int row=0;row<4;row++){LinearLayout line=new LinearLayout(this);line.setOrientation(LinearLayout.HORIZONTAL);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(-1,dp(52));rp.topMargin=dp(5);panel.addView(line,rp);
   for(int col=0;col<3;col++){String key=keys[row*3+col];TextView button=new TextView(this);button.setText(key);button.setTextColor(Color.WHITE);button.setTextSize(20);button.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));button.setGravity(Gravity.CENTER);android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(key.equals("C")?0xff414b55:keyBg);bg.setCornerRadius(dp(13));button.setBackground(bg);button.setMinHeight(dp(48));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(0,-1,1);bp.setMargins(dp(3),dp(1),dp(3),dp(1));line.addView(button,bp);button.setOnClickListener(v->{if(key.equals("C"))digits.setLength(0);else if(key.equals("⌫")){if(digits.length()>0)digits.deleteCharAt(digits.length()-1);}else if(digits.length()<7)digits.append(key);long ms=0;try{if(digits.length()>0)ms=Long.parseLong(digits.toString());}catch(Exception ignored){}ms=Math.min(ms,3599999);display.setText(String.format(Locale.US,"%02d:%02d.%03d",ms/60000,ms/1000%60,ms%1000));display.setTextColor(Color.WHITE);});}
  }
  LinearLayout actions=new LinearLayout(this);actions.setOrientation(LinearLayout.HORIZONTAL);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-1,dp(50));ap.topMargin=dp(12);panel.addView(actions,ap);
  TextView cancel=new TextView(this);cancel.setText("Отмена");cancel.setTextColor(0xffc5cbd1);cancel.setTextSize(14);cancel.setGravity(Gravity.CENTER);actions.addView(cancel,new LinearLayout.LayoutParams(0,-1,1));
  TextView save=new TextView(this);save.setText("СОХРАНИТЬ");save.setTextColor(0xff171717);save.setTextSize(13);save.setLetterSpacing(.04f);save.setTypeface(null,Typeface.BOLD);save.setGravity(Gravity.CENTER);android.graphics.drawable.GradientDrawable sbg=new android.graphics.drawable.GradientDrawable();sbg.setColor(accent);sbg.setCornerRadius(dp(14));save.setBackground(sbg);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(0,-1,1.8f);sp.leftMargin=dp(6);actions.addView(save,sp);
  AlertDialog dialog=new AlertDialog.Builder(this).setView(panel).create();dialog.setOnShowListener(v->{Window w=dialog.getWindow();if(w!=null){w.setBackgroundDrawableResource(android.R.color.transparent);w.setDimAmount(.62f);w.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);int screen=getResources().getDisplayMetrics().widthPixels;w.setLayout(Math.min(dp(310),Math.round(screen*.88f)),WindowManager.LayoutParams.WRAP_CONTENT);}});
  cancel.setOnClickListener(v->dialog.dismiss());save.setOnClickListener(v->{try{if(digits.length()==0)throw new Exception();long ms=Long.parseLong(digits.toString());if(ms>3599999)throw new Exception();e.setTarget(ms);lap=-1;dialog.dismiss();}catch(Exception ex){display.setTextColor(0xffff7777);display.setText("Неверное время");}});
  dialog.show();Window w=dialog.getWindow();if(w!=null)w.setLayout(Math.min(dp(310),Math.round(getResources().getDisplayMetrics().widthPixels*.88f)),WindowManager.LayoutParams.WRAP_CONTENT);
 }

 class Dial extends View {
  Paint p=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
  final Typeface face=Typeface.create("sans-serif",Typeface.NORMAL);
  final Typeface medium=Typeface.create("sans-serif-medium",Typeface.NORMAL);
  final Typeface digits=Typeface.create("monospace",Typeface.NORMAL);
  final int gold=0xffd9a66f;
  float scale,cx,cy,by,downX,downY;
  boolean held=false;
  Runnable hold=()->{held=true;settings();};
  Dial(){super(MainActivity.this);setLayerType(View.LAYER_TYPE_HARDWARE,null);setFocusable(true);}
  void fill(int color){p.clearShadowLayer();p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.FILL);}
  void stroke(int color,float width){p.clearShadowLayer();p.setShader(null);p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);p.setStrokeCap(Paint.Cap.ROUND);}
  void circle(Canvas c,float x,float y,float r,int color){fill(color);c.drawCircle(x,y,r,p);}
  void line(Canvas c,float x,float y,float x2,float y2,int color,float width){stroke(color,width);c.drawLine(x,y,x2,y2,p);}
  void label(Canvas c,String s,float x,float y,float size,int color,Typeface type){fill(color);p.setTypeface(type);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);p.setSubpixelText(true);c.drawText(s,x,y,p);}
  // Draw each glyph in a fixed cell. The decimal display therefore never
  // shifts horizontally when a digit changes.
  void fixedDigits(Canvas c,String s,float x,float y,float size,int color){
   fill(color);p.setTypeface(digits);p.setTextSize(size);p.setTextAlign(Paint.Align.CENTER);
   p.setSubpixelText(false);
   float cell=p.measureText("0");
   float left=x-(cell*s.length())/2f+cell/2f;
   for(int i=0;i<s.length();i++) c.drawText(s.substring(i,i+1),left+i*cell,y,p);
   p.setSubpixelText(true);
  }
  void round(Canvas c,float l,float t,float r,float b,float radius,int color){fill(color);c.drawRoundRect(l,t,r,b,radius,radius,p);}
  void drawButton(Canvas c,float x,float y,int kind,boolean active){
   fill(0xff141619);p.setShader(new LinearGradient(x-20,y-25,x+20,y+28,0xff292d31,0xff111315,Shader.TileMode.CLAMP));c.drawCircle(x,y,25,p);p.setShader(null);
   stroke(0xff45413b,1);c.drawCircle(x,y,25,p);
   int col=active?gold:0xffc7c9cb;
   if(kind==0){ // lap flag
    line(c,x-6,y-11,x-6,y+11,col,1.8f);
    Path flag=new Path();flag.moveTo(x-5,y-10);flag.lineTo(x+8,y-7);flag.lineTo(x+3,y);flag.lineTo(x-5,y-2);flag.close();fill(col);c.drawPath(flag,p);
   }else if(kind==1){
    if(active){round(c,x-2,y-10,x+3,y+10,1.5f,Color.WHITE);round(c,x+6,y-10,x+11,y+10,1.5f,Color.WHITE);}
    else{Path tri=new Path();tri.moveTo(x-6,y-11);tri.lineTo(x+12,y);tri.lineTo(x-6,y+11);tri.close();fill(Color.WHITE);c.drawPath(tri,p);}
   }else{
    stroke(col,2.1f);c.drawArc(x-10,y-10,x+10,y+10,-55,295,false,p);
    Path a=new Path();a.moveTo(x+7,y-12);a.lineTo(x+12,y-11);a.lineTo(x+11,y-5);fill(col);c.drawPath(a,p);
   }
  }
  @Override protected void onDraw(Canvas c){
   e.tick(now());
   c.drawColor(0xff08090b);
   // Soft central glow, kept subtle so the stopwatch remains the focus.
   p.setShader(new RadialGradient(cx,cy,Math.max(getWidth(),getHeight())*.62f,new int[]{0xff17191c,0xff0b0c0e,0xff070809},null,Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);c.drawRect(0,0,getWidth(),getHeight(),p);p.setShader(null);
   scale=Math.min(getWidth()/320f,getHeight()/560f);cx=getWidth()/2f;cy=getHeight()*.36f;by=getHeight()*.83f;
   c.save();c.translate(cx,cy);c.scale(scale,scale);
   // Bezel and dial face.
   p.setShader(new RadialGradient(-28,-48,190,new int[]{0xff202327,0xff15181b,0xff0d0f11},new float[]{0f,.72f,1f},Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);c.drawCircle(0,0,148,p);p.setShader(null);
   stroke(0xff55504a,1.2f);c.drawCircle(0,0,146,p);stroke(0xff292d31,1);c.drawCircle(0,0,141,p);
   // Minute track and indices.
   for(int i=0;i<60;i++){c.save();c.rotate(i*6);line(c,0,-135,0,i%5==0?-123:-130,i%5==0?0xffc5a27e:0xff555b60,i%5==0?1.8f:.8f);c.restore();}
   for(int i=0;i<12;i++){double a=i*Math.PI/6;label(c,String.valueOf(i==0?60:i*5),(float)(112*Math.sin(a)),(float)(5-112*Math.cos(a)),14,i%3==0?0xffd5d6d7:0xffa4a8ab,face);}
   // Stable digital readout: fixed monospace glyph widths and fixed center anchor.
   round(c,-91,-67,91,-22,12,0x99101418);
   stroke(0x553f454b,.8f);c.drawRoundRect(-91,-67,91,-22,12,12,p);
   // Keep the stopwatch's internal clock at millisecond precision, but
   // refresh the visible digits in stable 10 ms steps like a physical stopwatch.
   // The final target is still shown exactly when the correction completes.
   long shown=e.value;
   String time=String.format(Locale.US,"%02d:%02d.%03d",shown/60000,shown/1000%60,shown%1000);
   fixedDigits(c,time,0,-36,26,0xfff4f1eb);
   // Minimal sub-dial.
   p.setShader(new RadialGradient(-4,48,42,new int[]{0xff24282c,0xff111417},null,Shader.TileMode.CLAMP));p.setStyle(Paint.Style.FILL);c.drawCircle(0,61,34,p);p.setShader(null);
   stroke(0xff42484d,1);c.drawCircle(0,61,34,p);
   for(int i=0;i<30;i++){c.save();c.rotate(i*12,0,61);line(c,0,31,0,i%5==0?36:33,0xff777e83,i%5==0?1.2f:.7f);c.restore();}
   for(int i=0;i<6;i++){double a=i*Math.PI/3;label(c,String.valueOf(i==0?30:i*5),(float)(23*Math.sin(a)),(float)(64-23*Math.cos(a)),8,0xff9ca2a6,face);}
   c.save();c.rotate(e.value/1800000f*360,0,61);line(c,0,61,0,38,0xffd5d8da,1.5f);c.restore();
   // Main hand with a restrained warm accent and counterweight.
   c.save();c.rotate((e.value%60000)/60000f*360);
   line(c,0,17,0,-125,0xff765337,4.2f);line(c,0,15,0,-124,gold,1.8f);line(c,0,17,0,29,0xffb98a5b,2.4f);c.restore();
   circle(c,0,0,8,0xff654b35);circle(c,0,0,5,gold);circle(c,-1.5f,-1.5f,1.5f,0xffffe7c7);
   c.restore();
   // Controls: understated, consistent circular buttons.
   c.save();c.translate(cx,by);c.scale(scale,scale);
   drawButton(c,-95,0,0,false);drawButton(c,0,0,1,e.running);drawButton(c,95,0,2,false);
   if(lap>=0)label(c,String.format(Locale.US,"КРУГ  %02d:%02d.%03d",lap/60000,lap/1000%60,lap%1000),0,-57,12,0xffaeb3b7,medium);
   c.restore();
   // Keep the frame loop alive only while the stopwatch is moving. A permanent
   // invalidation loop wastes power and can introduce unnecessary scheduling jitter.
   if(e.running||e.rewinding) postInvalidateOnAnimation();
  }
  @Override public boolean onTouchEvent(android.view.MotionEvent m){
   float x=m.getX(),y=m.getY();
   switch(m.getActionMasked()){
    case MotionEvent.ACTION_DOWN:downX=x;downY=y;held=false;if(Math.abs(x-cx)<130*scale&&Math.abs(y-cy)<150*scale)h.postDelayed(hold,2000);return true;
    case MotionEvent.ACTION_MOVE:if(Math.hypot(x-downX,y-downY)>20)h.removeCallbacks(hold);return true;
    case MotionEvent.ACTION_UP:h.removeCallbacks(hold);if(!held&&Math.abs(y-by)<40*scale){float xx=(x-cx)/scale;if(Math.abs(xx)<40)e.toggle(now());else if(Math.abs(xx-95)<35){e.reset();lap=-1;}else if(Math.abs(xx+95)<35&&e.running){e.tick(now());lap=e.value;}invalidate();}return true;
    case MotionEvent.ACTION_CANCEL:h.removeCallbacks(hold);return true;
   }
   return true;
  }
 }
}
