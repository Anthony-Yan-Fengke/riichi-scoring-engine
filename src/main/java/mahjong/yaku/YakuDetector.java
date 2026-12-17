package mahjong.yaku;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.*;

public class YakuDetector {
    private void add(List<Yaku> y, String id, int han) {
        y.add(new Yaku(id, id.replace('_', ' '), han));
    }

    public List<Yaku> detect(Hand h, HandDecomposition d, WaitType wait, GameContext c) {
        List<Yaku> y = new ArrayList<>();
        boolean closed = HandFacts.closed(h);
        var tiles = HandFacts.tiles(h);
        if (c.doubleRiichi()) add(y, "DOUBLE_RIICHI", 2);
        else if (c.riichi()) add(y, "RIICHI", 1);
        if (c.ippatsu()) add(y, "IPPATSU", 1);
        if (closed && c.winType() == WinType.TSUMO) add(y, "MENZEN_TSUMO", 1);
        if (c.rinshan()) add(y, "RINSHAN_KAIHOU", 1);
        if (c.chankan()) add(y, "CHANKAN", 1);
        if (c.haitei()) add(y, "HAITEI", 1);
        if (c.houtei()) add(y, "HOUTEI", 1);
        if (tiles.stream().noneMatch(Tile::terminalOrHonor)) add(y, "TANYAO", 1);
        long suits = tiles.stream().filter(t -> t.suit() != Suit.HONORS).map(Tile::suit).distinct().count();
        boolean honors = tiles.stream().anyMatch(t -> t.suit() == Suit.HONORS);
        if (suits == 1) add(y, honors ? "HONITSU" : "CHINITSU", honors ? (closed ? 3 : 2) : (closed ? 6 : 5));
        if (d.type() == HandType.CHIITOITSU) add(y, "CHIITOITSU", 2);
        if (tiles.stream().allMatch(Tile::terminalOrHonor)) add(y, "HONROUTOU", 2);
        if (d.type() != HandType.STANDARD) return y;
        List<Meld> seq = d.melds().stream().filter(m -> m.type() == MeldType.SEQUENCE).toList();
        List<Meld> sets = d.melds().stream().filter(m -> m.type() != MeldType.SEQUENCE).toList();
        Tile pair = d.pairTiles().get(0);
        if (closed && seq.size() == 4 && HandFacts.pairFu(pair, c) == 0 && wait == WaitType.RYANMEN) add(y, "PINFU", 1);
        for (Meld m : sets) {
            Tile t = m.tiles().get(0);
            if (t.suit() == Suit.HONORS) {
                if (t.rank() >= 5) add(y, switch (t.rank()) {
                    case 5 -> "HAKU";
                    case 6 -> "HATSU";
                    default -> "CHUN";
                }, 1);
                if (t.rank() == c.seatWind().ordinal() + 1) add(y, "SEAT_WIND", 1);
                if (t.rank() == c.prevailingWind().ordinal() + 1) add(y, "ROUND_WIND", 1);
            }
        }
        int[] sequences = new int[27];
        for (Meld m : seq) sequences[m.tiles().stream().mapToInt(Tile::index).min().orElseThrow()]++;
        if (closed) {
            int pairs = Arrays.stream(sequences).map(n -> n / 2).sum();
            if (pairs >= 2) add(y, "RYANPEIKOU", 3);
            else if (pairs == 1) add(y, "IIPEIKOU", 1);
        }
        for (int rank = 0; rank < 7; rank++)
            if (sequences[rank] > 0 && sequences[rank + 9] > 0 && sequences[rank + 18] > 0) {
                add(y, "SANSHOKU_DOUJUN", closed ? 2 : 1);
                break;
            }
        for (int suit = 0; suit < 3; suit++)
            if (sequences[suit * 9] > 0 && sequences[suit * 9 + 3] > 0 && sequences[suit * 9 + 6] > 0) {
                add(y, "ITTSUU", closed ? 2 : 1);
                break;
            }
        Set<Integer> setIds = new HashSet<>();
        sets.forEach(m -> setIds.add(m.tiles().get(0).index()));
        for (int rank = 0; rank < 9; rank++)
            if (setIds.contains(rank) && setIds.contains(rank + 9) && setIds.contains(rank + 18)) {
                add(y, "SANSHOKU_DOUKOU", 2);
                break;
            }
        if (sets.size() == 4) add(y, "TOITOI", 2);
        if (HandFacts.concealedSets(d, c) >= 3) add(y, "SANANKOU", 2);
        if (sets.stream().filter(m -> m.type() == MeldType.KAN).count() >= 3) add(y, "SANKANTSU", 2);
        long dragons = sets.stream().filter(m -> m.tiles().get(0).index() >= 31).count();
        if (dragons == 2 && pair.index() >= 31) add(y, "SHOUSANGEN", 2);
        boolean outside = pair.terminalOrHonor() && d.melds().stream().allMatch(m -> m.tiles().stream().anyMatch(Tile::terminalOrHonor));
        if (outside && !seq.isEmpty())
            add(y, honors ? "CHANTA" : "JUNCHAN", honors ? (closed ? 2 : 1) : (closed ? 3 : 2));
        return y;
    }
}
