package com.mousetv.bridge;
import android.os.*;
import android.content.pm.PackageManager;
import android.view.*;
import rikka.shizuku.Shizuku;
import rikka.shizuku.ShizukuBinderWrapper;
import rikka.shizuku.SystemServiceHelper;
final class ShizukuTap {
 interface Result {void done(boolean ok);}
 static boolean ready(){try{return Shizuku.pingBinder() && Shizuku.checkSelfPermission()==PackageManager.PERMISSION_GRANTED;}catch(Exception e){return false;}}
 static void tap(float x,float y,Result result){new Thread(()->{boolean ok=false;try{
 if(!ready())throw new IllegalStateException();
 Class<?> stub=Class.forName("android.hardware.input.IInputManager$Stub");
 Object manager=stub.getMethod("asInterface",IBinder.class).invoke(null,new ShizukuBinderWrapper(SystemServiceHelper.getSystemService("input")));
 java.lang.reflect.Method inject=Class.forName("android.hardware.input.IInputManager").getMethod("injectInputEvent",InputEvent.class,int.class);
 long t=SystemClock.uptimeMillis();
 MotionEvent d=MotionEvent.obtain(t,t,MotionEvent.ACTION_DOWN,x,y,0);d.setSource(InputDevice.SOURCE_TOUCHSCREEN);
 try{ok=Boolean.TRUE.equals(inject.invoke(manager,d,2));}finally{d.recycle();}
 SystemClock.sleep(50);
 MotionEvent u=MotionEvent.obtain(t,SystemClock.uptimeMillis(),MotionEvent.ACTION_UP,x,y,0);u.setSource(InputDevice.SOURCE_TOUCHSCREEN);
 try{ok=Boolean.TRUE.equals(inject.invoke(manager,u,2))&&ok;}finally{u.recycle();}
 }catch(Throwable e){android.util.Log.e("MouseTv","Shizuku injection failed",e);ok=false;}
 final boolean success=ok;new Handler(Looper.getMainLooper()).post(()->result.done(success));}).start();}
}
