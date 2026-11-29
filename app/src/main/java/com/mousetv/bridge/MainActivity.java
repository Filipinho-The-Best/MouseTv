package com.mousetv.bridge;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
import android.view.*;
import android.content.SharedPreferences;
public class MainActivity extends Activity {
 private TextView status;
 private final rikka.shizuku.Shizuku.OnRequestPermissionResultListener permission=(r,g)->runOnUiThread(this::refreshStatus);
 private void refreshStatus(){if(status!=null)status.setText(ShizukuTap.ready()?"● Shizuku autorizado":rikka.shizuku.Shizuku.pingBinder()?"● Shizuku conectado — autorize":"○ Shizuku desconectado");}
 @Override protected void onResume(){super.onResume();refreshStatus();}
 @Override protected void onDestroy(){rikka.shizuku.Shizuku.removeRequestPermissionResultListener(permission);super.onDestroy();}
 private void style(LinearLayout l){for(int i=0;i<l.getChildCount();i++){View v=l.getChildAt(i);if(v instanceof Button){android.graphics.drawable.GradientDrawable bg=new android.graphics.drawable.GradientDrawable();bg.setColor(0xff203b59);bg.setCornerRadius(18);v.setBackground(bg);((Button)v).setTextColor(0xffedf6ff);((Button)v).setAllCaps(false);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.setMargins(0,6,0,6);v.setLayoutParams(p);v.setMinimumHeight(56);}}}

 @Override public void onCreate(Bundle b){super.onCreate(b);
 SharedPreferences prefs=getSharedPreferences("mapping",0);
 ScrollView scroll=new ScrollView(this); LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setPadding(32,24,32,24);l.setBackgroundColor(0xff101b2b);scroll.addView(l);
 TextView t=new TextView(this); t.setText("MouseTv  •  0.3\nCentral de controles\nClique direto ou teclas mapeadas. Conecte mouse/teclado USB ou Bluetooth. ESC ou VOLTAR encerra o teste; limite de 2 minutos.");t.setTextSize(24);t.setTextColor(0xff8bd4ff);l.addView(t);
 status=new TextView(this);status.setTextSize(18);l.addView(status);rikka.shizuku.Shizuku.addRequestPermissionResultListener(permission);refreshStatus();
 Button auth=new Button(this);auth.setText("Autorizar Shizuku");l.addView(auth);auth.setOnClickListener(v->{try{if(!rikka.shizuku.Shizuku.pingBinder())throw new IllegalStateException();if(!ShizukuTap.ready())rikka.shizuku.Shizuku.requestPermission(101);else refreshStatus();}catch(Exception ex){Toast.makeText(this,"Inicie o Shizuku primeiro",Toast.LENGTH_LONG).show();}});
 CheckBox mode=new CheckBox(this);mode.setText("Usar Shizuku para simular toques");mode.setChecked(prefs.getBoolean("shizuku",true));l.addView(mode);mode.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("shizuku",c).apply());
 Button test=new Button(this);test.setText("Testar toque no centro em 5 segundos");l.addView(test);test.setOnClickListener(v->{if(!ShizukuTap.ready()){Toast.makeText(this,"Autorize o Shizuku",0).show();return;}if(BridgeService.instance!=null)BridgeService.instance.stopTest();android.util.DisplayMetrics dm=new android.util.DisplayMetrics();getWindowManager().getDefaultDisplay().getRealMetrics(dm);new android.os.Handler(getMainLooper()).postDelayed(()->ShizukuTap.tap(dm.widthPixels/2f,dm.heightPixels/2f,ok->Toast.makeText(this,ok?"Toque enviado":"Falha no toque Shizuku",0).show()),5000);Toast.makeText(this,"Abra uma tela de teste",0).show();finish();});
 Button a=new Button(this);a.setText("Configurar acessibilidade");l.addView(a);a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 CheckBox direct=new CheckBox(this);direct.setText("Converter mouse na posição real (captura a tela inteira)");direct.setChecked(prefs.getBoolean("direct",true));l.addView(direct);direct.setOnCheckedChangeListener((v,c)->prefs.edit().putBoolean("direct",c).apply());
 TextView info=new TextView(this);info.setText("Mapeamento de teclas: selecione a tecla física e informe X/Y em porcentagem da tela (0 a 100). Use modo apenas teclado para manter o toque normal no celular.");l.addView(info);
 TextView keyLabel=new TextView(this);keyLabel.setText("Tecla: nenhuma");l.addView(keyLabel);
 final int[] key={0};Button capture=new Button(this);capture.setText("Selecionar tecla física");l.addView(capture);
 capture.setOnClickListener(v->{capture.setText("Pressione uma tecla");capture.requestFocus();capture.setOnKeyListener((view,k,e)->{if(e.getAction()==KeyEvent.ACTION_DOWN&&k!=KeyEvent.KEYCODE_BACK&&k!=KeyEvent.KEYCODE_ESCAPE){key[0]=k;keyLabel.setText("Tecla: "+KeyEvent.keyCodeToString(k));capture.setText("Selecionar tecla física");return true;}if(e.getAction()==KeyEvent.ACTION_UP){capture.setOnKeyListener(null);return true;}return false;});});
 EditText x=new EditText(this),y=new EditText(this);x.setHint("X %");y.setHint("Y %");x.setInputType(8194);y.setInputType(8194);l.addView(x);l.addView(y);
 TextView list=new TextView(this);l.addView(list);
 Runnable refresh=()->{StringBuilder s=new StringBuilder("Teclas salvas:\n");for(java.util.Map.Entry<String,?> e:prefs.getAll().entrySet())if(e.getKey().startsWith("key_"))s.append(KeyEvent.keyCodeToString(Integer.parseInt(e.getKey().substring(4)))).append(": ").append(e.getValue()).append("\n");list.setText(s.toString());};refresh.run();
 Button save=new Button(this);save.setText("Salvar tecla");l.addView(save);save.setOnClickListener(v->{try{float px=Float.parseFloat(x.getText().toString()),py=Float.parseFloat(y.getText().toString());if(key[0]==0||!Float.isFinite(px)||!Float.isFinite(py)||px<0||px>100||py<0||py>100)throw new IllegalArgumentException();prefs.edit().putString("key_"+key[0],px+","+py).apply();refresh.run();}catch(Exception ex){Toast.makeText(this,"Selecione uma tecla e valores entre 0 e 100",Toast.LENGTH_SHORT).show();}});
 Button remove=new Button(this);remove.setText("Remover tecla selecionada");l.addView(remove);remove.setOnClickListener(v->{prefs.edit().remove("key_"+key[0]).apply();refresh.run();});
 Button s=new Button(this);s.setText("Iniciar teste em 8 segundos");l.addView(s);s.setOnClickListener(v->{if(BridgeService.instance==null){Toast.makeText(this,"Ative o serviço primeiro",Toast.LENGTH_LONG).show();return;}BridgeService.instance.schedule();Toast.makeText(this,"Abra o aplicativo agora",Toast.LENGTH_LONG).show();finish();});
 Button stop=new Button(this);stop.setText("Parar");l.addView(stop);stop.setOnClickListener(v->{if(BridgeService.instance!=null)BridgeService.instance.stopTest();});style(l);setContentView(scroll);
 }
}