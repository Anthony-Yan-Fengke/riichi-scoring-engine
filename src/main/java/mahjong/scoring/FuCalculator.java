package mahjong.scoring;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.ArrayList;
import java.util.List;

public class FuCalculator {
    public FuResult calculate(Hand h, HandDecomposition d, WaitType wait, List<Yaku> y, GameContext c) {
        if (d.type() == HandType.CHIITOITSU)
            return new FuResult(List.of(new FuComponent("Chiitoitsu fixed fu", 25)), 25);
        if (d.type() != HandType.STANDARD) throw new IllegalArgumentException("Fu requires an ordinary hand");
        boolean pinfu = y.stream().anyMatch(x -> x.id().equals("PINFU"));
        if (pinfu && c.winType() == WinType.TSUMO && !c.rinshan())
            return new FuResult(List.of(new FuComponent("Pinfu tsumo fixed fu", 20)), 20);
        List<FuComponent> f = new ArrayList<>();
        f.add(new FuComponent("Base", 20));
        int pair = HandFacts.pairFu(d.pairTiles().get(0), c);
        if (pair > 0) f.add(new FuComponent("Value pair", pair));
        for (int i = 0; i < d.melds().size(); i++) {
            Meld m = d.melds().get(i);
            if (m.type() == MeldType.SEQUENCE) continue;
            boolean open = m.open() || c.winType() == WinType.RON && i == d.winningMeldIndex();
            int n = 2 * (open ? 1 : 2) * (m.tiles().get(0).terminalOrHonor() ? 2 : 1) * (m.type() == MeldType.KAN ? 4 : 1);
            f.add(new FuComponent((open ? "Open " : "Concealed ") + m.type() + " " + m.tiles().get(0), n));
        }
        if (wait == WaitType.TANKI || wait == WaitType.KANCHAN || wait == WaitType.PENCHAN)
            f.add(new FuComponent("Wait " + wait, 2));
        if (c.winType() == WinType.TSUMO) f.add(new FuComponent("Tsumo", 2));
        else if (HandFacts.closed(h)) f.add(new FuComponent("Closed ron", 10));
        int total = f.stream().mapToInt(FuComponent::fu).sum();
        if (total == 20) {
            f.add(new FuComponent("Open hand minimum", 10));
            total = 30;
        }
        int rounded = (total + 9) / 10 * 10;
        if (rounded != total) f.add(new FuComponent("Rounding", rounded - total));
        return new FuResult(f, rounded);
    }
}
