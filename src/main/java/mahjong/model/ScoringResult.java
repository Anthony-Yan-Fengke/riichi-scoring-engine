package mahjong.model;

import java.util.List;


public record ScoringResult(List<Yaku> yaku, List<Yakuman> yakuman, DoraResult dora,
                            Integer totalHan, FuResult fu, HandValue handValue, PlayerSettlement settlement) {
    public ScoringResult {
        yaku = List.copyOf(yaku);
        yakuman = List.copyOf(yakuman);
    }


}
