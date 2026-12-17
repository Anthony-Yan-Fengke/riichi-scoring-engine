package mahjong.service;

import mahjong.analysis.HandDecomposer;
import mahjong.analysis.WaitTypeDetector;
import mahjong.model.*;
import mahjong.scoring.*;
import mahjong.validation.ContextValidator;
import mahjong.validation.HandValidator;
import mahjong.yaku.YakuDetector;
import mahjong.yaku.YakumanDetector;


public class ScoringEngine {
    private final HandValidator handValidator;
    private final ContextValidator contextValidator;
    private final HandDecomposer decomposer;
    private final WaitTypeDetector waitDetector;
    private final YakuDetector yakuDetector;
    private final YakumanDetector yakumanDetector;
    private final DoraCalculator doraCalculator;
    private final HanCalculator hanCalculator;
    private final FuCalculator fuCalculator;
    private final ScoreCalculator scoreCalculator;
    private final PaymentCalculator paymentCalculator;

    public ScoringEngine(HandValidator handValidator,
                         ContextValidator contextValidator,
                         HandDecomposer decomposer,
                         WaitTypeDetector waitDetector,
                         YakuDetector yakuDetector,
                         YakumanDetector yakumanDetector,
                         DoraCalculator doraCalculator,
                         HanCalculator hanCalculator,
                         FuCalculator fuCalculator,
                         ScoreCalculator scoreCalculator,
                         PaymentCalculator paymentCalculator) {
        this.handValidator = handValidator;
        this.contextValidator = contextValidator;
        this.decomposer = decomposer;
        this.waitDetector = waitDetector;
        this.yakuDetector = yakuDetector;
        this.yakumanDetector = yakumanDetector;
        this.doraCalculator = doraCalculator;
        this.hanCalculator = hanCalculator;
        this.fuCalculator = fuCalculator;
        this.scoreCalculator = scoreCalculator;
        this.paymentCalculator = paymentCalculator;
    }

    public static ScoringEngine standard() {
        return new ScoringEngine(new HandValidator(), new ContextValidator(), new HandDecomposer(), new WaitTypeDetector(), new YakuDetector(), new YakumanDetector(), new DoraCalculator(), new HanCalculator(), new FuCalculator(), new ScoreCalculator(), new PaymentCalculator());
    }

    public ScoringResult score(Hand hand, GameContext context, DiagnosticSink diagnostics) {
        diagnostics.record("input", hand + " " + context);
        var errors = new java.util.ArrayList<>(handValidator.validate(hand).errors());
        errors.addAll(contextValidator.validate(hand, context).errors());
        diagnostics.record("validation", errors.toString());
        if (!errors.isEmpty()) throw new ScoringException(String.join("; ", errors));
        var candidates = decomposer.decompose(hand);
        var shape = handValidator.validateWinningStructure(candidates);
        if (!shape.errors().isEmpty()) throw new ScoringException(String.join("; ", shape.errors()));
        ScoringResult best = null;
        for (var d : candidates) {
            diagnostics.record("structure", d.toString());
            var yakuman = yakumanDetector.detect(hand, d, context);
            boolean paoValid = true;
            for (String id : context.paoLiabilities().keySet()) {
                int required = id.equals("DAISANGEN") ? 3 : 4;
                long declared = hand.declaredMelds().stream().filter(m -> m.open() && m.type() != MeldType.SEQUENCE)
                        .filter(m -> {
                            int i = m.tiles().get(0).index();
                            return id.equals("DAISANGEN") ? i >= 31 : i >= 27 && i <= 30;
                        }).count();
                if (yakuman.stream().noneMatch(y -> y.id().equals(id)) || declared != required) paoValid = false;
            }
            if (!paoValid) continue;
            ScoringResult result;
            if (!yakuman.isEmpty()) {
                var value = scoreCalculator.calculateYakuman(yakuman);
                result = new ScoringResult(java.util.List.of(), yakuman, null, null, null, value, paymentCalculator.calculate(value, yakuman, context));
                diagnostics.record("yakuman", yakuman.toString());
            } else {
                var wait = waitDetector.detect(hand, d);
                var yaku = yakuDetector.detect(hand, d, wait, context);
                if (yaku.isEmpty()) continue;
                var dora = doraCalculator.calculate(hand, context);
                int han = hanCalculator.calculate(yaku, dora);
                var fu = fuCalculator.calculate(hand, d, wait, yaku, context);
                var value = scoreCalculator.calculate(han, fu.totalFu());
                result = new ScoringResult(yaku, java.util.List.of(), dora, han, fu, value, paymentCalculator.calculate(value, java.util.List.of(), context));
                diagnostics.record("yaku", yaku.toString());
                diagnostics.record("dora", dora.toString());
                diagnostics.record("han", Integer.toString(han));
                diagnostics.record("fu", fu.toString());
            }
            diagnostics.record("value", result.handValue().toString());
            if (best == null || better(result, best, context.seatWind())) best = result;
        }
        if (best == null)
            throw new ScoringException("No eligible yaku, or supplied pao does not match exposed responsible sets");
        diagnostics.record("pao", context.paoLiabilities().toString());
        diagnostics.record("settlement", best.settlement().toString());
        return best;
    }

    private boolean better(ScoringResult a, ScoringResult b, Wind winner) {
        if (a.yakuman().isEmpty() != b.yakuman().isEmpty()) return !a.yakuman().isEmpty();
        int gain = Integer.compare(a.settlement().deltas().get(winner), b.settlement().deltas().get(winner));
        if (gain != 0) return gain > 0;
        int han = Integer.compare(a.totalHan() == null ? 0 : a.totalHan(), b.totalHan() == null ? 0 : b.totalHan());
        if (han != 0) return han > 0;
        return (a.fu() == null ? 0 : a.fu().totalFu()) > (b.fu() == null ? 0 : b.fu().totalFu());
    }
}
