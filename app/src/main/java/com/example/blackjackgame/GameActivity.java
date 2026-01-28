package com.example.blackjackgame;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private Deck deck;
    private Hand playerHand = new Hand();
    private Hand dealerHand = new Hand();
    private double bet;
    private double balance;
    private boolean playerTurnEnded = false;

    private LinearLayout playerCardsContainer, dealerCardsContainer;
    private TextView tvPlayerScore, tvDealerScore, tvBetInfo, tvPlayerPoints;
    private Button btnHit, btnStand, btnDouble;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        playerCardsContainer = findViewById(R.id.player_cards);
        dealerCardsContainer = findViewById(R.id.dealer_cards);
        tvPlayerScore = findViewById(R.id.tv_player_score);
        tvDealerScore = findViewById(R.id.tv_dealer_score);
        tvBetInfo = findViewById(R.id.tv_bet_info);
        tvPlayerPoints = findViewById(R.id.tv_player_points); // Новый TextView для очков
        btnHit = findViewById(R.id.btn_hit);
        btnStand = findViewById(R.id.btn_stand);
        btnDouble = findViewById(R.id.btn_double);

        bet = getIntent().getDoubleExtra("bet", 100.0);
        balance = getIntent().getDoubleExtra("balance", 1200.0);
        tvBetInfo.setText("СТАВКА: $" + (int) bet);

        deck = new Deck();
        deck.shuffle();

        // Начальная раздача
        dealerHand.takeCard(deck);
        dealerHand.takeCard(deck);
        playerHand.takeCard(deck);
        playerHand.takeCard(deck);

        updatePlayerCards();
        updateDealerCardsHidden();

        // Автоматический подсчет и отображение очков
        updatePlayerScoreDisplay();

        // Проверка блэкджека на старте
        boolean playerBlackjack = playerHand.scoreCount() == 21;
        boolean dealerBlackjack = dealerHand.scoreCount() == 21;

        if (playerBlackjack || dealerBlackjack) {
            setButtonsEnabled(false);

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                updateDealerCards();
                tvDealerScore.setText(String.valueOf(dealerHand.scoreCount()));

                if (playerBlackjack && dealerBlackjack) {
                    endGame("ОБА С БЛЭКДЖЕКОМ! Ничья", balance);
                } else if (playerBlackjack) {
                    double winAmount = bet * 1.5;
                    endGame("БЛЭКДЖЕК! Вы выиграли $" + (int) winAmount, balance + winAmount);
                } else {
                    endGame("Дилер с блэкджеком! Вы проиграли", balance - bet);
                }
            }, 1500);
            return;
        }

        btnHit.setOnClickListener(v -> playerHit());
        btnStand.setOnClickListener(v -> {
            playerTurnEnded = true;
            dealerTurn();
        });
        btnDouble.setOnClickListener(v -> playerDouble());

        // Double доступен только если хватает денег и у игрока ровно 2 карты
        btnDouble.setEnabled(balance >= bet * 2 && playerHand.getCards().size() == 2);
    }

    private void updatePlayerScoreDisplay() {
        int score = playerHand.scoreCount();
        tvPlayerScore.setText(String.valueOf(score));

        // Показываем детализацию очков
        StringBuilder pointsInfo = new StringBuilder();
        pointsInfo.append("Очки: ").append(score);

        // Если есть тузы, показываем альтернативный счет
        int aces = 0;
        for (Card card : playerHand.getCards()) {
            if (card.getValue() == 11) {
                aces++;
            }
        }

        if (aces > 0) {
            int altScore = score;
            int tempAces = aces;
            while (altScore > 21 && tempAces > 0) {
                altScore -= 10;
                tempAces--;
            }
            if (altScore != score) {
                pointsInfo.append(" (").append(altScore).append(")");
            }
        }

        tvPlayerPoints.setText(pointsInfo.toString());
    }

    private void playerHit() {
        playerHand.takeCard(deck);
        updatePlayerCards();
        updatePlayerScoreDisplay();

        int score = playerHand.scoreCount();
        if (score > 21) {
            endGame("ПЕРЕБОР! Вы проиграли", balance - bet);
        } else if (score == 21) {
            playerTurnEnded = true;
            dealerTurn();
        }

        btnDouble.setEnabled(false);
    }

    private void playerDouble() {
        if (balance < bet * 2) {
            Toast.makeText(this, "Недостаточно средств для удвоения", Toast.LENGTH_SHORT).show();
            return;
        }

        if (playerHand.getCards().size() != 2) {
            Toast.makeText(this, "Удвоение возможно только с двумя картами", Toast.LENGTH_SHORT).show();
            return;
        }

        bet *= 2;
        tvBetInfo.setText("СТАВКА: $" + (int) bet);

        playerHand.takeCard(deck);
        updatePlayerCards();
        updatePlayerScoreDisplay();

        int score = playerHand.scoreCount();
        if (score > 21) {
            endGame("ПЕРЕБОР! Вы проиграли", balance - bet);
        } else {
            playerTurnEnded = true;
            dealerTurn();
        }
    }

    private void dealerTurn() {
        setButtonsEnabled(false);

        updateDealerCards();
        tvDealerScore.setText(String.valueOf(dealerHand.scoreCount()));

        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (dealerHand.scoreCount() < 17) {
                    dealerHand.takeCard(deck);
                    updateDealerCards();
                    tvDealerScore.setText(String.valueOf(dealerHand.scoreCount()));
                    new Handler(Looper.getMainLooper()).postDelayed(this, 800);
                } else {
                    checkWinner();
                }
            }
        }, 800);
    }

    private void checkWinner() {
        int playerScore = playerHand.scoreCount();
        int dealerScore = dealerHand.scoreCount();

        String message;
        double newBalance;

        if (playerScore > 21) {
            message = "ПЕРЕБОР! Вы проиграли";
            newBalance = balance - bet;
        } else if (dealerScore > 21) {
            message = "ПЕРЕБОР ДИЛЕРА! Вы выиграли +$" + (int) bet;
            newBalance = balance + bet;
        } else if (playerScore > dealerScore) {
            message = "Вы выиграли +$" + (int) bet;
            newBalance = balance + bet;
        } else if (playerScore < dealerScore) {
            message = "Дилер выиграл -$" + (int) bet;
            newBalance = balance - bet;
        } else {
            message = "НИЧЬЯ";
            newBalance = balance;
        }

        endGame(message, newBalance);
    }

    private void endGame(String message, double newBalance) {
        new AlertDialog.Builder(this)
                .setTitle("Игра окончена")
                .setMessage(message + "\nНовый баланс: $" + (int) newBalance)
                .setPositiveButton("Играть снова", (dialog, which) -> {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("new_balance", newBalance);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .setNegativeButton("В меню", (dialog, which) -> {
                    Intent resultIntent = new Intent();
                    resultIntent.putExtra("new_balance", newBalance);
                    setResult(RESULT_OK, resultIntent);
                    finish();
                })
                .setCancelable(false)
                .show();
    }

    private void updatePlayerCards() {
        playerCardsContainer.removeAllViews();
        int cardCount = playerHand.getCards().size();

        // Динамически меняем размер карт в зависимости от их количества
        int cardWidth, cardHeight;
        float density = getResources().getDisplayMetrics().density;

        if (cardCount <= 3) {
            // Нормальный размер для 3 и менее карт
            cardWidth = (int) (140 * density);
            cardHeight = (int) (200 * density);
        } else if (cardCount <= 5) {
            // Средний размер для 4-5 карт
            cardWidth = (int) (110 * density);
            cardHeight = (int) (160 * density);
        } else {
            // Маленький размер для 6+ карт
            cardWidth = (int) (80 * density);
            cardHeight = (int) (120 * density);
        }

        for (Card card : playerHand.getCards()) {
            ImageView iv = new ImageView(this);
            int resId = card.getDrawableResId(this);
            iv.setImageResource(resId != 0 ? resId : R.drawable.back_navy);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(cardWidth, cardHeight);
            params.setMargins(8, 0, 8, 0);
            iv.setLayoutParams(params);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);

            playerCardsContainer.addView(iv);
        }

        updatePlayerScoreDisplay();
    }

    private void updateDealerCardsHidden() {
        dealerCardsContainer.removeAllViews();
        if (!dealerHand.getCards().isEmpty()) {
            // Первая карта открыта
            addCardImage(dealerHand.getCards().get(0), dealerCardsContainer);
            // Вторая — рубашка
            ImageView back = new ImageView(this);
            back.setImageResource(R.drawable.back_navy);
            float density = getResources().getDisplayMetrics().density;
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    (int) (140 * density),
                    (int) (200 * density)
            );
            params.setMargins(12, 0, 12, 0);
            back.setLayoutParams(params);
            back.setScaleType(ImageView.ScaleType.FIT_CENTER);
            dealerCardsContainer.addView(back);
        }
    }

    private void updateDealerCards() {
        dealerCardsContainer.removeAllViews();
        int cardCount = dealerHand.getCards().size();

        // Динамически меняем размер карт для дилера
        int cardWidth, cardHeight;
        float density = getResources().getDisplayMetrics().density;

        if (cardCount <= 3) {
            cardWidth = (int) (140 * density);
            cardHeight = (int) (200 * density);
        } else if (cardCount <= 5) {
            cardWidth = (int) (110 * density);
            cardHeight = (int) (160 * density);
        } else {
            cardWidth = (int) (80 * density);
            cardHeight = (int) (120 * density);
        }

        for (Card card : dealerHand.getCards()) {
            ImageView iv = new ImageView(this);
            int resId = card.getDrawableResId(this);
            iv.setImageResource(resId != 0 ? resId : R.drawable.back_navy);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(cardWidth, cardHeight);
            params.setMargins(8, 0, 8, 0);
            iv.setLayoutParams(params);
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);

            dealerCardsContainer.addView(iv);
        }
    }

    private void addCardImage(Card card, LinearLayout container) {
        ImageView iv = new ImageView(this);
        int resId = card.getDrawableResId(this);
        iv.setImageResource(resId != 0 ? resId : R.drawable.back_navy);

        float density = getResources().getDisplayMetrics().density;
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                (int) (140 * density),
                (int) (200 * density)
        );
        params.setMargins(12, 0, 12, 0);
        iv.setLayoutParams(params);
        iv.setScaleType(ImageView.ScaleType.FIT_CENTER);

        container.addView(iv);
    }

    private void setButtonsEnabled(boolean enabled) {
        btnHit.setEnabled(enabled);
        btnStand.setEnabled(enabled);
        btnDouble.setEnabled(enabled && balance >= bet * 2 && playerHand.getCards().size() == 2);
    }
}