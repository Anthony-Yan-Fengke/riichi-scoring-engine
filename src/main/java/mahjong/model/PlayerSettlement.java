package mahjong.model;

import java.util.Map;


public record PlayerSettlement(Map<Wind, Integer> deltas) {
    public PlayerSettlement {
        deltas = Map.copyOf(deltas);
    }


}
