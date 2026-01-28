package com.example.blackjackgame;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private double balance = 1200.0;
    private double bet = 100.0;
    private SharedPreferences prefs;
    private TextView tvBalance, tvBet, tvScore;

    private ActivityResultLauncher<Intent> gameLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        prefs = getSharedPreferences("blackjack_prefs", MODE_PRIVATE);
        balance = prefs.getFloat("balance", 1200f);

        tvBalance = findViewById(R.id.tv_balance);
        tvBet = findViewById(R.id.tv_bet);
        tvScore = findViewById(R.id.tv_score); // Добавим TextView для счета
        Button btnMinus = findViewById(R.id.btn_minus);
        Button btnPlus = findViewById(R.id.btn_plus);
        Button btnDeal = findViewById(R.id.btn_deal);
        Button btnRules = findViewById(R.id.btn_rules);

        updateUI();

        gameLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult result) {
                        if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                            balance = result.getData().getDoubleExtra("new_balance", balance);
                            prefs.edit().putFloat("balance", (float) balance).apply();
                            updateUI();
                        }
                    }
                });

        btnMinus.setOnClickListener(v -> {
            if (bet >= 20) {
                bet -= 10;
                updateUI();
            }
        });

        btnPlus.setOnClickListener(v -> {
            if (bet + 10 <= balance) {
                bet += 10;
                updateUI();
            }
        });

        btnDeal.setOnClickListener(v -> {
            if (bet <= 0 || bet > balance) {
                Toast.makeText(this, "Некорректная ставка", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, GameActivity.class);
            intent.putExtra("bet", bet);
            intent.putExtra("balance", balance);
            gameLauncher.launch(intent);
        });

        btnRules.setOnClickListener(v -> showRulesDialog());
    }

    private void updateUI() {
        tvBalance.setText("БАЛАНС: $" + (int) balance);
        tvBet.setText("$" + (int) bet);

    }

    private void showRulesDialog() {
        String rules =
                "— ЦЕЛЬ —\n" +
                        "Набрать сумму очков как можно ближе к 21, но не превышая его.\n\n" +

                        "— КАРТЫ —\n" +
                        "• 2–10 → по номиналу\n" +
                        "• Валет, Дама, Король → 10 очков\n" +
                        "• Туз → 11 или 1 (берётся лучшее значение)\n\n" +

                        "— ХОД ИГРЫ —\n" +
                        "1. Игрок и дилер получают по 2 карты\n" +
                        "2. Одна карта дилера скрыта\n" +
                        "3. Игрок может:\n" +
                        "   • Взять — получить ещё карту\n" +
                        "   • Стоп — завершить набор\n" +
                        "   • Удвоить — удвоение ставки + одна карта\n" +
                        "4. Дилер открывает карты и добирает до 17+\n\n" +

                        "— ПОБЕДА —\n" +
                        "• Блэкджек (21 двумя картами): выплата 3:2\n" +
                        "• Победа: выплата 1:1\n" +
                        "• Перебор (>21): проигрыш\n" +
                        "• Ничья: возврат ставки";

        new AlertDialog.Builder(this)
                .setTitle("Правила игры")
                .setMessage(rules)
                .setPositiveButton("Понятно", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        balance = prefs.getFloat("balance", 1200f);
        updateUI();
    }
}