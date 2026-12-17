package mahjong.analysis;

import mahjong.model.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class HandDecomposer {
    public List<HandDecomposition> decompose(Hand h) {
        List<HandDecomposition> out = new ArrayList<>();
        int[] c = HandFacts.counts(h.concealedTiles());
        if (h.declaredMelds().isEmpty()) {
            if (Arrays.stream(c).filter(n -> n == 2).count() == 7)
                out.add(new HandDecomposition(HandType.CHIITOITSU, List.of(), List.of(), h.concealedTiles(), -2));
            int[] terminals = {0, 8, 9, 17, 18, 26, 27, 28, 29, 30, 31, 32, 33};
            if (h.concealedTiles().size() == 14 && Arrays.stream(terminals).allMatch(i -> c[i] > 0) && h.concealedTiles().stream().allMatch(Tile::terminalOrHonor))
                out.add(new HandDecomposition(HandType.KOKUSHI, List.of(), List.of(), h.concealedTiles(), -2));
        }
        for (int i = 0; i < 34; i++)
            if (c[i] >= 2) {
                c[i] -= 2;
                search(c, new ArrayList<>(h.declaredMelds()), i, h, out);
                c[i] += 2;
            }
        return out;
    }

    private void search(int[] c, List<Meld> sets, int pair, Hand h, List<HandDecomposition> out) {
        int i = 0;
        while (i < 34 && c[i] == 0) i++;
        if (i == 34) {
            if (sets.size() != 4) return;
            var p = List.of(Tile.of(pair), Tile.of(pair));
            int w = h.winningTile().index();
            if (w == pair) out.add(new HandDecomposition(HandType.STANDARD, sets, p, List.of(), -1));
            for (int k = h.declaredMelds().size(); k < sets.size(); k++)
                if (sets.get(k).tiles().stream().anyMatch(t -> t.index() == w))
                    out.add(new HandDecomposition(HandType.STANDARD, sets, p, List.of(), k));
            return;
        }
        if (sets.size() >= 4) return;
        if (c[i] >= 3) {
            c[i] -= 3;
            sets.add(new Meld(MeldType.TRIPLET, List.of(Tile.of(i), Tile.of(i), Tile.of(i)), false));
            search(c, sets, pair, h, out);
            sets.remove(sets.size() - 1);
            c[i] += 3;
        }
        if (i < 27 && i % 9 <= 6 && c[i + 1] > 0 && c[i + 2] > 0) {
            c[i]--;
            c[i + 1]--;
            c[i + 2]--;
            sets.add(new Meld(MeldType.SEQUENCE, List.of(Tile.of(i), Tile.of(i + 1), Tile.of(i + 2)), false));
            search(c, sets, pair, h, out);
            sets.remove(sets.size() - 1);
            c[i]++;
            c[i + 1]++;
            c[i + 2]++;
        }
    }
}
