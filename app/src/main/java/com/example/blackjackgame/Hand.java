package com.example.blackjackgame;
import java.util.ArrayList;
import java.util.List;

public class Hand {

    private final List<Card> cards = new ArrayList<>();

    public Hand() {
    }

    /**
     * Добавляет карту из колоды в руку
     */
    public void takeCard(Deck deck) {
        Card card = deck.takeCard();
        if (card != null) {
            cards.add(card);
        }
        // Если колода пуста — можно добавить логику, но для простоты игнорируем
    }

    /**
     * Возвращает копию списка карт в руке (чтобы внешний код не мог менять руку напрямую)
     */
    public List<Card> getCards() {
        return new ArrayList<>(cards);
    }

    /**
     * Очищает руку (удаляет все карты)
     */
    public void clear() {
        cards.clear();
    }

    /**
     * Подсчитывает текущее количество очков с учётом тузов (11 → 1 при переборе)
     */
    public int scoreCount() {
        int score = 0;
        int aces = 0;

        for (Card card : cards) {
            int value = card.getValue();
            score += value;
            if (value == 11) {
                aces++;
            }
        }

        // Если перебор и есть тузы — уменьшаем каждый туз на 10 (11 → 1)
        while (score > 21 && aces > 0) {
            score -= 10;
            aces--;
        }

        return score;
    }

    /**
     * Строковое представление руки (для отладки, если нужно)
     */
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Card card : cards) {
            sb.append(card.toString()).append(" ");
        }
        return sb.toString().trim();
    }
}