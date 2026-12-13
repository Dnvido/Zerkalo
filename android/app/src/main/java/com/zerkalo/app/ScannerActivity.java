package com.zerkalo.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.KeyEvent;

import com.journeyapps.barcodescanner.CaptureManager;
import com.journeyapps.barcodescanner.DecoratedBarcodeView;

/**
 * Собственный экран сканирования QR.
 * Работает внутри приложения, без внешних интентов — ничего не «выкидывает».
 * Результат возвращается в MainActivity как extra Intents.Scan.RESULT.
 */
public class ScannerActivity extends Activity {
    private CaptureManager capture;
    private DecoratedBarcodeView scanner;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        scanner = new DecoratedBarcodeView(this);
        setContentView(scanner);
        capture = new CaptureManager(this, scanner);
        capture.initializeFromIntent(getIntent(), savedInstanceState);
        capture.decode();
    }

    @Override
    protected void onResume() {
        super.onResume();
        capture.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        capture.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        capture.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        capture.onSaveInstanceState(outState);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        return scanner.onKeyDown(keyCode, event) || super.onKeyDown(keyCode, event);
    }
}
