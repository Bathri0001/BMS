package com.BMS_Calculator;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etHeight, etWeight;
    private MaterialButton btnCalculate;
    private MaterialCardView resultCard;
    private TextView tvBMS, tvStatus, tvDescription;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Apply Window Insets for Edge-to-Edge
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        // Initialize UI components
        etHeight = findViewById(R.id.etHeight);
        etWeight = findViewById(R.id.etWeight);
        btnCalculate = findViewById(R.id.btnCalculate);
        resultCard = findViewById(R.id.resultCard);
        tvBMS = findViewById(R.id.tvBMS);
        tvStatus = findViewById(R.id.tvStatus);
        tvDescription = findViewById(R.id.tvDescription);

        btnCalculate.setOnClickListener(v -> calculateBMS());
    }

    private void calculateBMS() {
        String heightStr = etHeight.getText() != null ? etHeight.getText().toString().trim() : "";
        String weightStr = etWeight.getText() != null ? etWeight.getText().toString().trim() : "";

        if (heightStr.isEmpty() || weightStr.isEmpty()) {
            Toast.makeText(this, "Please enter both height and weight", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            float heightCm = Float.parseFloat(heightStr);
            float weightKg = Float.parseFloat(weightStr);

            if (heightCm <= 0 || weightKg <= 0) {
                Toast.makeText(this, "Please enter valid positive numbers", Toast.LENGTH_SHORT).show();
                return;
            }

            // BMS (Body Mass Score/BMI) Formula: weight (kg) / [height (m)]^2
            float heightM = heightCm / 100;
            float bmsScore = weightKg / (heightM * heightM);

            displayResult(bmsScore);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid input. Please enter numbers only.", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayResult(float bms) {
        tvBMS.setText(String.format(Locale.getDefault(), "%.1f", bms));

        String status;
        String description;
        int color;

        // Scaling methods for BMS ranges: Low, Normal, Medium, High
        if (bms < 18.5) {
            status = "LOW";
            description = "You are in the underweight range. Focus on nutrient-rich foods and a balanced diet.";
            color = Color.parseColor("#2196F3"); // Blue
        } else if (bms < 25) {
            status = "NORMAL";
            description = "Great job! You have a healthy body score. Maintain your active lifestyle.";
            color = Color.parseColor("#4CAF50"); // Green
        } else if (bms < 30) {
            status = "MEDIUM";
            description = "Your score is in the medium range (overweight). Consider mindful eating and exercise.";
            color = Color.parseColor("#FFC107"); // Amber
        } else {
            status = "HIGH";
            description = "Your score is in the high range (obese). It is recommended to consult with a health professional.";
            color = Color.parseColor("#F44336"); // Red
        }

        tvStatus.setText(status);
        tvStatus.setTextColor(color);
        tvDescription.setText(description);

        // Attractive 3D-like Entrance Animation for the Result Card
        resultCard.setVisibility(View.VISIBLE);
        
        // Reset properties for 3D flip effect
        resultCard.setAlpha(0f);
        resultCard.setScaleX(0.7f);
        resultCard.setScaleY(0.7f);
        resultCard.setRotationX(45f); // 3D Perspective tilt
        resultCard.setCameraDistance(12000 * getResources().getDisplayMetrics().density);

        resultCard.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .rotationX(0f)
                .setDuration(800)
                .setInterpolator(new AccelerateDecelerateInterpolator())
                .start();
        
        // Button Haptic-like feedback animation
        btnCalculate.animate()
                .scaleX(0.92f)
                .scaleY(0.92f)
                .setDuration(100)
                .withEndAction(() -> btnCalculate.animate().scaleX(1f).scaleY(1f).setDuration(100))
                .start();
    }
}
