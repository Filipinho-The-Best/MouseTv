package com.mousetv.bridge;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.*;
import android.view.Gravity;
public class MainActivity extends Activity {
 @Override public void onCreate(Bundle b){super.onCreate(b);
 LinearLayout l=new LinearLayout(this); l.setOrientation(1); l.setGravity(Gravity.CENTER); l.setPadding(32,32,32,32);
 TextView t=new TextView(this); t.setText("MouseTv 0.1 — teste de clique\nAtive o serviço de acessibilidade. Depois inicie o teste e abra o jogo em 8 segundos.\nPara parar: botão VOLTAR ou ESC. Limite automático: 2 minutos."); t.setTextSize(20); l.addView(t);
 Button a=new Button(this); a.setText("Configurar acessibilidade"); l.addView(a); a.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
 Button s=new Button(this); s.setText("Iniciar teste em 8 segundos"); l.addView(s); s.setOnClickListener(v->{if(BridgeService.instance==null){Toast.makeText(this,"Ative o serviço primeiro",Toast.LENGTH_LONG).show();return;} BridgeService.instance.schedule(); Toast.makeText(this,"Abra o jogo agora",Toast.LENGTH_LONG).show(); finish();});
 Button x=new Button(this); x.setText("Parar"); l.addView(x); x.setOnClickListener(v->{if(BridgeService.instance!=null)BridgeService.instance.stopTest();}); setContentView(l);
 }
}