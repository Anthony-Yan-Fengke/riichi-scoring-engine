package mahjong.analysis;

import mahjong.model.*;

public class WaitTypeDetector {
    public WaitType detect(Hand h, HandDecomposition d) {
        if (d.type() != HandType.STANDARD) return WaitType.SPECIAL;
        if (d.winningMeldIndex() == -1) return WaitType.TANKI;
        Meld m = d.melds().get(d.winningMeldIndex());
        if (m.type() != MeldType.SEQUENCE) return WaitType.SHANPON;
        int low = m.tiles().stream().mapToInt(Tile::rank).min().orElseThrow(), w = h.winningTile().rank();
        if (w == low + 1) return WaitType.KANCHAN;
        if ((low == 1 && w == 3) || (low == 7 && w == 7)) return WaitType.PENCHAN;
        return WaitType.RYANMEN;
    }
}
