package com.example.blackjackgame;

import android.content.Context;

public class Card {
    private final Suit suit;
    private final Rank rank;

    public Card(Rank rank, Suit suit) {
        this.rank = rank;
        this.suit = suit;
    }

    public Suit getSuit() {
        return suit;
    }

    public Rank getRank() {
        return rank;
    }

    public int getValue() {
        return rank.value;
    }

    public int getDrawableResId(Context context) {
        if (context == null) {
            return 0;
        }

        String suitPrefix;
        switch (suit) {
            case CLUBS:    suitPrefix = "club_"; break;
            case DIAMONDS: suitPrefix = "diamond_"; break;
            case HEARTS:   suitPrefix = "heart_"; break;
            case SPADES:   suitPrefix = "spade_"; break;
            default:       suitPrefix = ""; break;
        }

        String rankStr;
        switch (rank) {
            case ACE:   rankStr = "1";    break;
            case JACK:  rankStr = "jack"; break;
            case QUEEN: rankStr = "queen"; break;
            case KING:  rankStr = "king"; break;
            default:    rankStr = String.valueOf(rank.value); break;
        }

        String resourceName = suitPrefix + rankStr;
        int resId = context.getResources().getIdentifier(resourceName, "drawable", context.getPackageName());

        // Если не нашли → возвращаем рубашку
        if (resId == 0) {
            resId = context.getResources().getIdentifier("back_navy", "drawable", context.getPackageName());
        }

        return resId;
    }

    @Override
    public String toString() {
        return rank.name + suit.symbol;
    }

    public enum Rank {
        ACE("A", 11),
        TWO("2", 2),
        THREE("3", 3),
        FOUR("4", 4),
        FIVE("5", 5),
        SIX("6", 6),
        SEVEN("7", 7),
        EIGHT("8", 8),
        NINE("9", 9),
        TEN("10", 10),
        JACK("J", 10),
        QUEEN("Q", 10),
        KING("K", 10);

        final String name;
        final int value;

        Rank(String name, int value) {
            this.name = name;
            this.value = value;
        }
    }

    public enum Suit {
        CLUBS("♣"),
        DIAMONDS("♦"),
        HEARTS("♥"),
        SPADES("♠");

        final String symbol;

        Suit(String symbol) {
            this.symbol = symbol;
        }
    }
}