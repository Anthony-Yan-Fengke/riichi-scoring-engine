package mahjong.validation;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

public class HandValidator {
    public static List<String> physicalErrors(List<Tile> tiles) {
        List<String> e = new ArrayList<>();
        int[] c = HandFacts.counts(tiles);
        if (Arrays.stream(c).anyMatch(n -> n > 4)) e.add("More than four copies of a tile");
        for (Suit s : List.of(Suit.MANZU, Suit.PINZU, Suit.SOUZU)) {
            if (tiles.stream().filter(t -> t.suit() == s && t.red()).count() > 1)
                e.add("More than one red five in " + s);
            if (tiles.stream().filter(t -> t.suit() == s && t.rank() == 5 && !t.red()).count() > 3)
                e.add("More than three ordinary fives in " + s);
        }
        return e;
    }

    public ValidationResult validate(Hand h) {
        List<String> e = new ArrayList<>();
        if (h.declaredMelds().size() > 4 || h.concealedTiles().size() != 14 - 3 * h.declaredMelds().size())
            e.add("Incorrect concealed tile count for declared melds");
        if (h.concealedTiles().isEmpty() || !h.concealedTiles().get(h.concealedTiles().size() - 1).equals(h.winningTile()))
            e.add("Winning tile must be last concealed tile");
        for (Meld m : h.declaredMelds()) {
            var t = m.tiles().stream().sorted(Comparator.comparingInt(Tile::index)).toList();
            int n = m.type() == MeldType.KAN ? 4 : 3;
            if (t.size() != n) {
                e.add("Wrong meld size");
                continue;
            }
            if (m.type() == MeldType.SEQUENCE) {
                if (!m.open() || t.get(0).suit() == Suit.HONORS || t.get(0).suit() != t.get(2).suit() || t.get(1).rank() != t.get(0).rank() + 1 || t.get(2).rank() != t.get(0).rank() + 2)
                    e.add("Invalid chi");
            } else if (t.stream().anyMatch(x -> x.index() != t.get(0).index()) || (m.type() == MeldType.TRIPLET && !m.open()))
                e.add("Invalid declared set");
        }
        e.addAll(physicalErrors(HandFacts.tiles(h)));
        return new ValidationResult(e);
    }

    public ValidationResult validateWinningStructure(List<HandDecomposition> d) {
        return new ValidationResult(d.isEmpty() ? List.of("Hand is not complete") : List.of());
    }
}
