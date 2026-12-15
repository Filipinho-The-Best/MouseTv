package com.mousetv.bridge;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.*;
import android.view.KeyEvent;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private LinearLayout root;
    private TextView status;
    private int cyan = 0xff45d7ff;
    private int panel = 0xff17243a;
    private int text = 0xfff3f7ff;

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }

    private TextView label(String value, int size, int color) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        return v;
    }

    private Button button(String title, Runnable action) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(text);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        b.setBackground(shape(panel, 18));
        b.setMinHeight(58);
        b.setOnClickListener(v -> action.run());
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, 6, 0, 6);
        b.setLayoutParams(p);
        return b;
    }

    private void section(String title) {
        TextView t = label(title, 13, cyan);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setPadding(2, 18, 2, 6);
        root.addView(t);
    }

    private void refreshStatus() {
        if (status == null) return;
        boolean ready = ShizukuTap.ready();
        boolean connected = rikka.shizuku.Shizuku.pingBinder();
        status.setText(ready ? "● SHIZUKU AUTORIZADO" : connected ? "● SHIZUKU CONECTADO — AUTORIZE" : "○ SHIZUKU DESCONECTADO");
        status.setTextColor(ready ? 0xff61e6a5 : 0xffffc15c);
    }

    @Override protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("mapping", 0);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 26, 22, 28);
        root.setBackgroundColor(0xff0b1220);
        scroll.addView(root);

        TextView brand = label("MOUSE TV", 29, text);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        root.addView(brand);
        TextView sub = label("CONTROLE SEU JOGO", 11, cyan);
        sub.setLetterSpacing(0.16f);
        root.addView(sub);

        LinearLayout statusCard = new LinearLayout(this);
        statusCard.setOrientation(1);
        statusCard.setPadding(16, 14, 16, 14);
        statusCard.setBackground(shape(0xff111e31, 16));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, 20, 0, 8);
        statusCard.setLayoutParams(cp);
        status = label("", 12, text);
        statusCard.addView(status);
        root.addView(statusCard);
        refreshStatus();

        section("MAPEAMENTO");
        root.addView(button("＋  Mapear controles", () -> showMapper()));
        root.addView(button("▣  Dispositivos conectados", () -> showDevices()));
        root.addView(button("▶  Iniciar mapeamento", () -> startMapping()));

        section("CONFIGURAÇÃO");
        root.addView(button("Conectar Shizuku", () -> {
            try {
                if (!rikka.shizuku.Shizuku.pingBinder()) {
                    Toast.makeText(this, "Inicie o Shizuku primeiro", Toast.LENGTH_LONG).show();
                } else if (!ShizukuTap.ready()) {
                    rikka.shizuku.Shizuku.requestPermission(101);
                }
                refreshStatus();
            } catch (Exception e) {
                Toast.makeText(this, "Não foi possível conectar ao Shizuku", Toast.LENGTH_SHORT).show();
            }
        }));
        root.addView(button("Permissão de acessibilidade", () ->
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))));
        root.addView(button("Testar toque no centro", () -> testCenter()));

        TextView footer = label("Mouse TV 2.0 • versão experimental", 11, 0xff77869c);
        footer.setPadding(2, 22, 2, 0);
        root.addView(footer);
        setContentView(scroll);
        rikka.shizuku.Shizuku.addRequestPermissionResultListener((request, grant) -> runOnUiThread(this::refreshStatus));
    }

    private void showDevices() {
        StringBuilder out = new StringBuilder("DISPOSITIVOS DETECTADOS\n\n");
        int[] ids = android.view.InputDevice.getDeviceIds();
        if (ids.length == 0) out.append("Nenhum dispositivo de entrada encontrado.");
        for (int id : ids) {
            android.view.InputDevice d = android.view.InputDevice.getDevice(id);
            if (d == null) continue;
            out.append("• ").append(d.getName()).append("\n");
            out.append("  ").append(d.isExternal() ? "Externo" : "Integrado").append(" | ");
            out.append(android.view.InputDevice.sourcesToString(d.getSources())).append("\n\n");
        }
        new android.app.AlertDialog.Builder(this).setTitle("Dispositivos").setMessage(out.toString()).setPositiveButton("OK", null).show();
    }

    private void showMapper() {
        LinearLayout box = new LinearLayout(this);
        box.setPadding(22, 8, 22, 8);
        box.setOrientation(1);
        TextView help = label("Escolha uma tecla física e informe onde ela deve tocar na tela.", 14, text);
        box.addView(help);
        final int[] selected = {0};
        TextView keyName = label("Tecla: nenhuma", 14, cyan);
        keyName.setPadding(0, 14, 0, 8);
        box.addView(keyName);
        Button capture = new Button(this);
        capture.setText("Capturar tecla");
        box.addView(capture);
        capture.setFocusableInTouchMode(true);
        capture.setOnClickListener(v -> {
            capture.setText("Pressione a tecla...");
            capture.requestFocus();
            capture.setOnKeyListener((view, code, event) -> {
                if (event.getAction() == KeyEvent.ACTION_DOWN && code != KeyEvent.KEYCODE_BACK && code != KeyEvent.KEYCODE_ESCAPE) {
                    selected[0] = code;
                    keyName.setText("Tecla: " + KeyEvent.keyCodeToString(code));
                    capture.setText("Capturar tecla");
                    return true;
                }
                return false;
            });
        });
        EditText x = new EditText(this), y = new EditText(this);
        x.setSingleLine(true); y.setSingleLine(true);
        x.setHint("Posição X (0–100%)"); y.setHint("Posição Y (0–100%)");
        x.setInputType(8194); y.setInputType(8194);
        box.addView(x); box.addView(y);
        new android.app.AlertDialog.Builder(this).setTitle("Novo mapeamento").setView(box)
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Salvar", (dialog, which) -> {
                try {
                    float px = Float.parseFloat(x.getText().toString());
                    float py = Float.parseFloat(y.getText().toString());
                    if (selected[0] == 0 || px < 0 || px > 100 || py < 0 || py > 100) throw new IllegalArgumentException();
                    prefs.edit().putString("key_" + selected[0], px + "," + py).apply();
                    Toast.makeText(this, "Mapeamento salvo", Toast.LENGTH_SHORT).show();
                } catch (Exception e) {
                    Toast.makeText(this, "Capture uma tecla e use valores de 0 a 100", Toast.LENGTH_LONG).show();
                }
            }).show();
    }

    private void startMapping() {
        if (BridgeService.instance == null) {
            Toast.makeText(this, "Ative o serviço Mouse TV em Acessibilidade", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS));
            return;
        }
        BridgeService.instance.schedule();
        Toast.makeText(this, "Mapeamento iniciado. Abra seu jogo em até 8 segundos.", Toast.LENGTH_LONG).show();
        finish();
    }

    private void testCenter() {
        if (!ShizukuTap.ready()) {
            Toast.makeText(this, "Conecte e autorize o Shizuku primeiro", Toast.LENGTH_LONG).show();
            return;
        }
        android.util.DisplayMetrics dm = new android.util.DisplayMetrics();
        getWindowManager().getDefaultDisplay().getRealMetrics(dm);
        new android.os.Handler(getMainLooper()).postDelayed(() ->
            ShizukuTap.tap(dm.widthPixels / 2f, dm.heightPixels / 2f,
                ok -> Toast.makeText(this, ok ? "Toque enviado" : "Falha no toque", Toast.LENGTH_SHORT).show()), 1500);
        Toast.makeText(this, "Teste em 1,5 segundo", Toast.LENGTH_SHORT).show();
    }
}
