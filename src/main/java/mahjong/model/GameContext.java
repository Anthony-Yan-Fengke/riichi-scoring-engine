package mahjong.model;

import java.util.List;
import java.util.Map;


public record GameContext(Wind seatWind, Wind prevailingWind, WinType winType, Wind discarder,
                          boolean riichi, boolean doubleRiichi, boolean ippatsu, boolean rinshan,
                          boolean chankan, boolean haitei, boolean houtei, boolean tenhou, boolean chiihou,
                          int honba, int riichiSticks, List<Tile> doraIndicators, List<Tile> uraIndicators,
                          Map<String, Wind> paoLiabilities) {
    public GameContext {
        doraIndicators = List.copyOf(doraIndicators);
        uraIndicators = List.copyOf(uraIndicators);
        paoLiabilities = Map.copyOf(paoLiabilities);
        java.util.Objects.requireNonNull(seatWind);
        java.util.Objects.requireNonNull(prevailingWind);
        java.util.Objects.requireNonNull(winType);
    }


}
