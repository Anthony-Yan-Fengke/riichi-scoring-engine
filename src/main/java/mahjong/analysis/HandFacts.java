package mahjong.analysis;

import mahjong.model.*;

import java.util.ArrayList;
import java.util.List;

public final class HandFacts {
    private HandFacts() {
    }

    public static List<Tile> tiles(Hand h) {
        var t = new ArrayList<>(h.concealedTiles());
        h.declaredMelds().forEach(m -> t.addAll(m.tiles()));
        return t;
    }

    public static boolean closed(Hand h) {
        return h.declaredMelds().stream().noneMatch(Meld::open);
    }

    public static int[] counts(List<Tile> t) {
        int[] c = new int[34];
        t.forEach(x -> c[x.index()]++);
        return c;
    }

    public static int concealedSets(HandDecomposition d, GameContext c) {
        int n = 0;
        for (int i = 0; i < d.melds().size(); i++) {
            Meld m = d.melds().get(i);
            if (m.type() != MeldType.SEQUENCE && !m.open() && !(c.winType() == WinType.RON && i == d.winningMeldIndex()))
                n++;
        }
        return n;
    }

    public static int pairFu(Tile t, GameContext c) {
        return t.suit() != Suit.HONORS ? 0 : (t.rank() >= 5 ? 2 : 0) + (t.rank() == c.seatWind().ordinal() + 1 ? 2 : 0) + (t.rank() == c.prevailingWind().ordinal() + 1 ? 2 : 0);
    }
}
