package com.studioapp.photoappthree;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

public class MainActivity extends AppCompatActivity {

    private EditText editTextNapDuration;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textRestGainResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextNapDuration = findViewById(R.id.editTextNapDuration);
        btnCalculate = findViewById(R.id.btnCalculateRestGain);
        btnCopy = findViewById(R.id.btnCopyRestGain);
        btnShare = findViewById(R.id.btnShareRestGain);
        btnReset = findViewById(R.id.btnResetRestGain);
        resultCard = findViewById(R.id.resultCardRestGain);
        textRestGainResult = findViewById(R.id.textRestGainResult);

        resultCard.setVisibility(View.VISIBLE);
        textRestGainResult.setText("Energy regained % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(v -> calculateRestGain());
        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    /**
     * Calculation logic:
     * - 100% is gained at 90min nap (typical sleep cycle); more minutes capped at 100%
     * - Energy regained % = (napDuration / 90) * 100 : max 100, min 0
     */
    private void calculateRestGain() {
        String napStr = editTextNapDuration.getText().toString().trim();

        if (napStr.isEmpty()) {
            Toast.makeText(this, "Enter nap duration.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int napMinutes = Integer.parseInt(napStr);
            if (napMinutes < 0) {
                resultText = "Duration must be zero or positive.";
            } else {
                float percent = Math.min(100f, (napMinutes / 90f) * 100f);
                resultText = "Energy Regained: " + String.format("%.1f", percent) + "%";
            }

            textRestGainResult.setText(resultText);
            btnCopy.setVisibility(resultText.startsWith("Energy Regained:") ? View.VISIBLE : View.GONE);
            btnShare.setVisibility(resultText.startsWith("Energy Regained:") ? View.VISIBLE : View.GONE);

        } catch (NumberFormatException e) {
            resultText = "Please enter a valid number.";
            textRestGainResult.setText(resultText);
            btnCopy.setVisibility(View.GONE);
            btnShare.setVisibility(View.GONE);
        }
    }

    private void copyResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Energy Regained:")) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("RestGain Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty() || !resultText.startsWith("Energy Regained:")) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextNapDuration.setText("");
        resultText = "";
        textRestGainResult.setText("Energy regained % will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}