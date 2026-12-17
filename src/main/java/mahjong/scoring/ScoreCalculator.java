package mahjong.scoring;

import mahjong.model.HandValue;
import mahjong.model.ScoreLimit;
import mahjong.model.Yakuman;

import java.util.List;

public class ScoreCalculator {
    public HandValue calculate(int han, int fu) {
        if (han < 1 || fu < 20) throw new IllegalArgumentException("Invalid han/fu");
        if (han >= 13) return new HandValue(8000, ScoreLimit.KAZOE_YAKUMAN, 0);
        if (han >= 11) return new HandValue(6000, ScoreLimit.SANBAIMAN, 0);
        if (han >= 8) return new HandValue(4000, ScoreLimit.BAIMAN, 0);
        if (han >= 6) return new HandValue(3000, ScoreLimit.HANEMAN, 0);
        long basic = (long) fu * (1L << (han + 2));
        if (han >= 5 || basic >= 2000) return new HandValue(2000, ScoreLimit.MANGAN, 0);
        return new HandValue((int) basic, ScoreLimit.NONE, 0);
    }

    public HandValue calculateYakuman(List<Yakuman> y) {
        int n = y.stream().mapToInt(Yakuman::multiplier).sum();
        if (n < 1) throw new IllegalArgumentException("No yakuman");
        return new HandValue(8000 * n, ScoreLimit.YAKUMAN, n);
    }
}
