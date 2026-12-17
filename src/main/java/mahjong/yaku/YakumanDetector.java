package mahjong.yaku;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class YakumanDetector {
    private void add(List<Yakuman> y, String id, int n) {
        y.add(new Yakuman(id, id.replace('_', ' '), n));
    }

    public List<Yakuman> detect(Hand h, HandDecomposition d, GameContext c) {
        List<Yakuman> y = new ArrayList<>();
        var t = HandFacts.tiles(h);
        int[] counts = HandFacts.counts(h.concealedTiles());
        if (c.tenhou()) add(y, "TENHOU", 1);
        if (c.chiihou()) add(y, "CHIIHOU", 1);
        if (d.type() == HandType.KOKUSHI) {
            add(y, "KOKUSHI_MUSOU", counts[h.winningTile().index()] == 2 ? 2 : 1);
            return y;
        }
        if (t.stream().allMatch(x -> x.suit() == Suit.HONORS)) add(y, "TSUUIISOU", 1);
        if (t.stream().allMatch(x -> x.suit() != Suit.HONORS && (x.rank() == 1 || x.rank() == 9)))
            add(y, "CHINROUTOU", 1);
        if (t.stream().allMatch(x -> x.index() == 32 || x.suit() == Suit.SOUZU && Set.of(2, 3, 4, 6, 8).contains(x.rank())))
            add(y, "RYUUIISOU", 1);
        if (h.declaredMelds().isEmpty() && t.size() == 14 && t.get(0).suit() != Suit.HONORS && t.stream().allMatch(x -> x.suit() == t.get(0).suit())) {
            int base = t.get(0).suit().ordinal() * 9;
            boolean chuuren = true, pure = true;
            for (int r = 0; r < 9; r++) {
                int need = (r == 0 || r == 8) ? 3 : 1;
                if (counts[base + r] < need) chuuren = false;
                if (counts[base + r] - (h.winningTile().index() == base + r ? 1 : 0) != need) pure = false;
            }
            if (chuuren) add(y, "CHUUREN_POUTOU", pure ? 2 : 1);
        }
        if (d.type() != HandType.STANDARD) return y;
        Set<Integer> sets = new HashSet<>();
        d.melds().stream().filter(m -> m.type() != MeldType.SEQUENCE).forEach(m -> sets.add(m.tiles().get(0).index()));
        if (sets.containsAll(Set.of(31, 32, 33))) add(y, "DAISANGEN", 1);
        long winds = sets.stream().filter(i -> i >= 27 && i <= 30).count();
        if (winds == 4) add(y, "DAISUUSHII", 2);
        else if (winds == 3 && d.pairTiles().get(0).index() >= 27 && d.pairTiles().get(0).index() <= 30)
            add(y, "SHOUSUUSHII", 1);
        if (HandFacts.concealedSets(d, c) == 4) add(y, "SUUANKOU", d.winningMeldIndex() == -1 ? 2 : 1);
        if (d.melds().stream().filter(m -> m.type() == MeldType.KAN).count() == 4) add(y, "SUUKANTSU", 1);
        return y;
    }
}
