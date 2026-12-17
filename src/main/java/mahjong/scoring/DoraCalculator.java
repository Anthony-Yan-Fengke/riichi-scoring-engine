package mahjong.scoring;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.List;

public class DoraCalculator {
    private int count(List<Tile> tiles, List<Tile> indicators) {
        int total = 0;
        for (Tile i : indicators) {
            int r = i.rank();
            int next = i.suit() != Suit.HONORS ? r % 9 + 1 : r <= 4 ? r % 4 + 1 : 5 + (r - 4) % 3;
            for (Tile t : tiles) if (t.suit() == i.suit() && t.rank() == next) total++;
        }
        return total;
    }

    public DoraResult calculate(Hand h, GameContext c) {
        var t = HandFacts.tiles(h);
        return new DoraResult(count(t, c.doraIndicators()), (int) t.stream().filter(Tile::red).count(), c.riichi() || c.doubleRiichi() ? count(t, c.uraIndicators()) : 0);
    }
}
