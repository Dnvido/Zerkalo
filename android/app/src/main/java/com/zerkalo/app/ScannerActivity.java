package com.zerkalo.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeCallback;
import com.journeyapps.barcodescanner.BarcodeResult;
import com.journeyapps.barcodescanner.BarcodeView;
import com.journeyapps.barcodescanner.DefaultDecoderFactory;

import java.util.Collections;

public class ScannerActivity extends Activity {
    private BarcodeView barcodeView;
    private boolean handled = false;

    private int dp(int v) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics());
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            FrameLayout root = new FrameLayout(this);
            root.setBackgroundColor(Color.BLACK);

            // Чистый BarcodeView работает без AppCompat и XML-шаблонов
            barcodeView = new BarcodeView(this);
            barcodeView.setDecoderFactory(
                    new DefaultDecoderFactory(Collections.singletonList(BarcodeFormat.QR_CODE))
            );
            root.addView(barcodeView, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            ));

            // Строгая рамка прицела по центру экрана
            View frame = new View(this);
            GradientDrawable border = new GradientDrawable();
            border.setColor(Color.TRANSPARENT);
            border.setCornerRadius(dp(24));
            border.setStroke(dp(3), Color.WHITE);
            frame.setBackground(border);
            FrameLayout.LayoutParams fp = new FrameLayout.LayoutParams(dp(240), dp(240), Gravity.CENTER);
            root.addView(frame, fp);

            // Подсказка снизу
            String prompt = getIntent().getStringExtra("PROMPT_MESSAGE");
            if (prompt == null) prompt = "Наведите камеру на QR-код";
            TextView hint = new TextView(this);
            hint.setText(prompt);
            hint.setTextColor(Color.WHITE);
            hint.setTextSize(15);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(dp(20), dp(10), dp(20), dp(10));
            GradientDrawable pill = new GradientDrawable();
            pill.setColor(0x88000000);
            pill.setCornerRadius(dp(99));
            hint.setBackground(pill);
            FrameLayout.LayoutParams hp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL
            );
            hp.bottomMargin = dp(48);
            root.addView(hint, hp);

            setContentView(root);

            barcodeView.decodeContinuous(new BarcodeCallback() {
                @Override
                public void barcodeResult(BarcodeResult result) {
                    if (handled || result == null || result.getText() == null) return;
                    handled = true;
                    Intent data = new Intent();
                    data.putExtra("SCAN_RESULT", result.getText());
                    setResult(RESULT_OK, data);
                    finish();
                }
            });
        } catch (Throwable e) {
            Toast.makeText(this, "Ошибка камеры: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (barcodeView != null) {
            try {
                barcodeView.resume();
            } catch (Throwable e) {
                Toast.makeText(this, "Не удалось запустить камеру", Toast.LENGTH_SHORT).show();
                finish();
            }
        }
    }

    @Override
    protected void onPause() {
        if (barcodeView != null) {
            try {
                barcodeView.pause();
            } catch (Throwable ignored) {}
        }
        super.onPause();
    }
}
