package mahjong.model;

public record Tile(Suit suit, int rank, boolean red) {
    public Tile {
        if (suit == null || rank < 1 || rank > (suit == Suit.HONORS ? 7 : 9) || (red && (rank != 5 || suit == Suit.HONORS)))
            throw new IllegalArgumentException("Invalid tile");
    }

    public static Tile of(int i) {
        return new Tile(Suit.values()[i / 9], i % 9 + 1, false);
    }

    public int index() {
        return suit.ordinal() * 9 + rank - 1;
    }

    public boolean terminalOrHonor() {
        return suit == Suit.HONORS || rank == 1 || rank == 9;
    }

    public String toString() {
        return "" + (red ? 0 : rank) + "mpsz".charAt(suit.ordinal());
    }
}
