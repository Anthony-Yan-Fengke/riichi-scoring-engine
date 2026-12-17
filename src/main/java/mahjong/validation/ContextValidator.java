package mahjong.validation;

import mahjong.analysis.HandFacts;
import mahjong.model.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class ContextValidator {
    public ValidationResult validate(Hand h, GameContext c) {
        List<String> e = new ArrayList<>();
        boolean ts = c.winType() == WinType.TSUMO, ri = c.riichi() || c.doubleRiichi();
        if (c.honba() < 0 || c.riichiSticks() < 0 || c.honba() > 10000 || c.riichiSticks() > 10000)
            e.add("Counts must be between 0 and 10000");
        if (ts ? c.discarder() != null : c.discarder() == null || c.discarder() == c.seatWind())
            e.add("Invalid discarder for winning method");
        if (ri && !HandFacts.closed(h)) e.add("Riichi requires a closed hand");
        if (c.riichi() && c.doubleRiichi()) e.add("Choose riichi or double riichi");
        if (c.ippatsu() && !ri) e.add("Ippatsu requires riichi");
        if ((c.rinshan() || c.haitei() || c.tenhou() || c.chiihou()) && !ts)
            e.add("Selected circumstance requires tsumo");
        if ((c.chankan() || c.houtei()) && ts) e.add("Selected circumstance requires ron");
        int circumstances = (c.rinshan() ? 1 : 0) + (c.chankan() ? 1 : 0) + (c.haitei() ? 1 : 0) + (c.houtei() ? 1 : 0) + (c.tenhou() ? 1 : 0) + (c.chiihou() ? 1 : 0);
        if (circumstances > 1) e.add("Winning circumstances are mutually exclusive");
        if (c.rinshan() && h.declaredMelds().stream().noneMatch(m -> m.type() == MeldType.KAN))
            e.add("Rinshan requires a declared kan");
        if (c.rinshan() && c.ippatsu()) e.add("Kan interrupts ippatsu");
        if (c.tenhou() && c.seatWind() != Wind.EAST || c.chiihou() && c.seatWind() == Wind.EAST)
            e.add("Initial win is inconsistent with seat");
        if ((c.tenhou() || c.chiihou()) && (!h.declaredMelds().isEmpty() || ri || c.ippatsu()))
            e.add("Initial win cannot include melds or riichi");
        if (!ri && !c.uraIndicators().isEmpty()) e.add("Ura indicators require riichi");
        if (c.doraIndicators().size() > 5 || c.uraIndicators().size() > 5)
            e.add("At most five indicators of each kind");
        if (!c.uraIndicators().isEmpty() && c.uraIndicators().size() != c.doraIndicators().size())
            e.add("Supplied ura indicators must match the active dora count");
        List<Tile> visible = new ArrayList<>(HandFacts.tiles(h));
        visible.addAll(c.doraIndicators());
        visible.addAll(c.uraIndicators());
        e.addAll(HandValidator.physicalErrors(visible));
        c.paoLiabilities().forEach((id, seat) -> {
            if (!Set.of("DAISANGEN", "DAISUUSHII").contains(id) || seat == c.seatWind())
                e.add("Invalid pao component or liable seat");
        });
        return new ValidationResult(e);
    }
}
