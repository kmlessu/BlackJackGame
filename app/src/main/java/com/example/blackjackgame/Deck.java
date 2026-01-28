package com.example.blackjackgame;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Deck {

    private final List<Card> cards = new ArrayList<>();

    public Deck() {
        initDeck();
    }

    private void initDeck() {
        cards.clear();

        for (Card.Suit suit : Card.Suit.values()) {
            for (Card.Rank rank : Card.Rank.values()) {
                cards.add(new Card(rank, suit));
            }
        }
    }

    public void shuffle() {
        Collections.shuffle(cards);
    }

    public Card takeCard() {
        if (cards.isEmpty()) {
            // Пересоздаём колоду и перемешиваем
            initDeck();
            shuffle();
            // Возвращаем карту из новой колоды
            if (!cards.isEmpty()) {
                return cards.remove(cards.size() - 1);
            }
        }
        return cards.remove(cards.size() - 1);
    }

    public int size() {
        return cards.size();
    }
}