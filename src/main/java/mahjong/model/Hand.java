package mahjong.model;

import java.util.List;


public record Hand(List<Tile> concealedTiles, List<Meld> declaredMelds, Tile winningTile) {
    public Hand {
        concealedTiles = List.copyOf(concealedTiles);
        declaredMelds = List.copyOf(declaredMelds);
        java.util.Objects.requireNonNull(winningTile);
    }


}
