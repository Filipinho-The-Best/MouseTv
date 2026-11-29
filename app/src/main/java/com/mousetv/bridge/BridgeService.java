package com.mousetv.bridge;
import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.Looper;
import android.view.*;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class BridgeService extends AccessibilityService {
 static BridgeService instance;
 private final Handler h=new Handler(Looper.getMainLooper());
 private WindowManager wm;
 private View overlay;
 private boolean active, busy;
 private int generation;
 private float x,y;
 private long down;
 @Override protected void onServiceConnected(){instance=this;wm=(WindowManager)getSystemService(WINDOW_SERVICE);}
 public void schedule(){stopTest();int g=generation;h.postDelayed(()->{if(g!=generation)return;active=true;show();h.postDelayed(()->{if(g==generation)stopTest();},120000);},8000);}
 public void stopTest(){generation++;active=false;busy=false;hide();}
 private void hide(){if(overlay!=null){try{wm.removeViewImmediate(overlay);}catch(RuntimeException ignored){}overlay=null;}}
 private void show(){if(!active||overlay!=null||!getSharedPreferences("mapping",0).getBoolean("direct",true))return;
 View v=new View(this);v.setBackgroundColor(0x00000000);
 v.setOnTouchListener((view,e)->{
 if(!e.isFromSource(InputDevice.SOURCE_MOUSE))return true;
 switch(e.getActionMasked()){
 case MotionEvent.ACTION_DOWN: x=e.getRawX();y=e.getRawY();down=e.getEventTime();return true;
 case MotionEvent.ACTION_MOVE:return true;
 case MotionEvent.ACTION_UP: if(e.getEventTime()-down<1000 && Math.hypot(e.getRawX()-x,e.getRawY()-y)<25)tap(e.getRawX(),e.getRawY());return true;
 default:return true;
 }});
 WindowManager.LayoutParams p=new WindowManager.LayoutParams(-1,-1,WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
 p.gravity=Gravity.TOP|Gravity.LEFT;
 try{wm.addView(v,p);overlay=v;}catch(RuntimeException ex){stopTest();Toast.makeText(this,"Falha ao abrir captura",Toast.LENGTH_LONG).show();}
 }
 private void tap(float x,float y){if(!active||busy)return;busy=true;int g=generation;hide();
 h.postDelayed(()->{if(!active||g!=generation)return;
 if(getSharedPreferences("mapping",0).getBoolean("shizuku",true)){ShizukuTap.tap(x,y,ok->{if(!ok)Toast.makeText(this,"Falha no Shizuku; verifique autorização",Toast.LENGTH_SHORT).show();restore(g);});return;}
 Path p=new Path();p.moveTo(x,y);
 GestureDescription d=new GestureDescription.Builder().addStroke(new GestureDescription.StrokeDescription(p,0,50)).build();
 boolean ok=dispatchGesture(d,new GestureResultCallback(){
 @Override public void onCompleted(GestureDescription d){restore(g);}
 @Override public void onCancelled(GestureDescription d){restore(g);}
 },h);
 if(!ok)restore(g);
 },100);}
 private void restore(int g){if(g==generation&&active){busy=false;show();}}
 @Override protected boolean onKeyEvent(KeyEvent e){if(active&&(e.getKeyCode()==KeyEvent.KEYCODE_BACK||e.getKeyCode()==KeyEvent.KEYCODE_ESCAPE)){stopTest();return true;}
 if(active&&e.isFromSource(InputDevice.SOURCE_KEYBOARD)){String m=getSharedPreferences("mapping",0).getString("key_"+e.getKeyCode(),null);if(m!=null){if(e.getAction()==KeyEvent.ACTION_DOWN&&e.getRepeatCount()==0){try{String[] xy=m.split(",");android.util.DisplayMetrics dm=new android.util.DisplayMetrics();wm.getDefaultDisplay().getRealMetrics(dm);tap(Float.parseFloat(xy[0])*(dm.widthPixels-1)/100f,Float.parseFloat(xy[1])*(dm.heightPixels-1)/100f);}catch(RuntimeException ignored){}}return true;}}return super.onKeyEvent(e);}
 @Override public void onAccessibilityEvent(AccessibilityEvent e){}
 @Override public void onInterrupt(){stopTest();}
 @Override public void onDestroy(){stopTest();h.removeCallbacksAndMessages(null);instance=null;super.onDestroy();}
}