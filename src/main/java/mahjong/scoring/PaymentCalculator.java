package mahjong.scoring;

import mahjong.model.*;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class PaymentCalculator {
    private int round(int n) {
        return (n + 99) / 100 * 100;
    }

    private void pay(Map<Wind, Integer> d, Wind from, Wind winner, int n) {
        d.merge(from, -n, Integer::sum);
        d.merge(winner, n, Integer::sum);
    }

    private void component(Map<Wind, Integer> d, int basic, Wind liable, GameContext c) {
        Wind w = c.seatWind();
        int full = round(basic * (w == Wind.EAST ? 6 : 4));
        if (liable != null) {
            if (c.winType() == WinType.TSUMO || liable == c.discarder()) pay(d, liable, w, full);
            else {
                pay(d, liable, w, full / 2);
                pay(d, c.discarder(), w, full / 2);
            }
        } else if (c.winType() == WinType.RON) pay(d, c.discarder(), w, full);
        else for (Wind from : Wind.values())
                if (from != w) pay(d, from, w, round(basic * (w == Wind.EAST || from == Wind.EAST ? 2 : 1)));
    }

    public PlayerSettlement calculate(HandValue v, List<Yakuman> y, GameContext c) {
        Map<Wind, Integer> d = new EnumMap<>(Wind.class);
        for (Wind w : Wind.values()) d.put(w, 0);
        Wind liable = null;
        if (y.isEmpty()) component(d, v.basicPoints(), null, c);
        else for (Yakuman part : y) {
            Wind p = c.paoLiabilities().get(part.id());
            component(d, 8000 * part.multiplier(), p, c);
            if (p != null) liable = p;
        }
        if (liable != null) pay(d, liable, c.seatWind(), 300 * c.honba());
        else if (c.winType() == WinType.RON) pay(d, c.discarder(), c.seatWind(), 300 * c.honba());
        else for (Wind w : Wind.values()) if (w != c.seatWind()) pay(d, w, c.seatWind(), 100 * c.honba());
        d.merge(c.seatWind(), 1000 * c.riichiSticks(), Integer::sum);
        return new PlayerSettlement(d);
    }
}
