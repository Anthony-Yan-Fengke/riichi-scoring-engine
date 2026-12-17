package mahjong.model;

import java.util.List;


public record HandDecomposition(HandType type, List<Meld> melds, List<Tile> pairTiles,
                                List<Tile> specialTiles, int winningMeldIndex) {
    public HandDecomposition {
        melds = List.copyOf(melds);
        pairTiles = List.copyOf(pairTiles);
        specialTiles = List.copyOf(specialTiles);
    }


}
