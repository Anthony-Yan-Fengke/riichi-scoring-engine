package mahjong.model;

import java.util.List;


public record Meld(MeldType type, List<Tile> tiles, boolean open) {
    public Meld {
        tiles = List.copyOf(tiles);
        java.util.Objects.requireNonNull(type);
    }


}
