package mahjong.scoring;

import mahjong.model.DoraResult;
import mahjong.model.Yaku;

import java.util.List;

public class HanCalculator {
    public int calculate(List<Yaku> y, DoraResult d) {
        if (y.isEmpty()) throw new IllegalArgumentException("At least one yaku is required");
        return y.stream().mapToInt(Yaku::han).sum() + d.normalAndKan() + d.red() + d.uraAndKanUra();
    }
}
