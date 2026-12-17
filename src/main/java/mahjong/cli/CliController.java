package mahjong.cli;

import mahjong.model.*;
import mahjong.service.DiagnosticSink;
import mahjong.service.ScoringEngine;
import mahjong.service.ScoringException;

import java.io.PrintStream;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class CliController {
    private final Scanner input;
    private final PrintStream output, errors;
    private final HandParser handParser;
    private final ContextParser contextParser;
    private final ScoringEngine engine;

    public CliController(Scanner input, PrintStream output, PrintStream errors, HandParser handParser, ContextParser contextParser, ScoringEngine engine) {
        this.input = input;
        this.output = output;
        this.errors = errors;
        this.handParser = handParser;
        this.contextParser = contextParser;
        this.engine = engine;
    }

    private String ask(String prompt) {
        output.print(prompt + ": ");
        output.flush();
        if (!input.hasNextLine()) throw new NoSuchElementException("End of input");
        return input.nextLine().trim();
    }

    public void run() {
        output.println("Riichi Mahjong winning-hand scorer. Type quit at the hand prompt to exit.");
        while (true) try {
            String text = ask("Concealed tiles, followed by chi:/pon:/kan:/ankan: melds");
            if (text.equalsIgnoreCase("quit")) return;
            Hand h = handParser.parse(text);
            Map<String, String> f = new HashMap<>();
            f.put("dora", ask("Active dora indicators (blank for none)"));
            f.put("ura", ask("Active ura indicators (blank for none)"));
            f.put("seat", ask("Winner seat (east/south/west/north)"));
            f.put("round", ask("Round wind"));
            f.put("win", ask("Win method (ron/tsumo)"));
            if (contextParser.parseWinType(f.get("win")) == WinType.RON)
                f.put("discarder", ask("Discarder (absolute wind or left/opposite/right)"));
            f.put("flags", ask("Flags: riichi double-riichi ippatsu rinshan chankan haitei houtei tenhou chiihou (space-separated, or blank)"));
            String honba = ask("Honba (blank = 0)"), sticks = ask("Riichi sticks (blank = 0)");
            f.put("honba", honba.isBlank() ? "0" : honba);
            f.put("sticks", sticks.isBlank() ? "0" : sticks);
            f.put("DAISANGEN", ask("Daisangen liable player (blank = none)"));
            f.put("DAISUUSHII", ask("Daisuushii liable player (blank = none)"));
            GameContext c = contextParser.parse(f);
            boolean trace = ask("Diagnostic trace? (yes/no)").equalsIgnoreCase("yes");
            printResult(engine.score(h, c, trace ? (stage, detail) -> errors.println("[" + stage + "] " + detail) : DiagnosticSink.none()), c);
        } catch (NoSuchElementException e) {
            output.println("Input closed.");
            return;
        } catch (IllegalArgumentException | ScoringException e) {
            errors.println("Cannot score: " + e.getMessage());
        }
    }

    public void printResult(ScoringResult r, GameContext c) {
        if (!r.yakuman().isEmpty()) {
            for (Yakuman y : r.yakuman())
                output.println(y.displayName() + ": " + y.multiplier() + "x yakuman" + (c.paoLiabilities().containsKey(y.id()) ? "; pao: " + c.paoLiabilities().get(y.id()) : ""));
            output.println("Total yakuman: " + r.handValue().yakumanMultiplier());
        } else {
            for (Yaku y : r.yaku()) output.println(y.displayName() + ": " + y.han() + " han");
            output.println("Dora (normal + kan): " + r.dora().normalAndKan() + "; red: " + r.dora().red() + "; ura + kan-ura: " + r.dora().uraAndKanUra());
            output.println("Total han: " + r.totalHan());
            for (FuComponent f : r.fu().components()) output.println(f.reason() + ": " + f.fu() + " fu");
            output.println("Total fu: " + r.fu().totalFu());
        }
        output.println("Limit: " + r.handValue().limit() + "; basic points: " + r.handValue().basicPoints());
        output.println("Honba: " + c.honba() + "; awarded riichi sticks: " + c.riichiSticks());
        for (Wind w : Wind.values()) output.printf("%s: %+d%n", w, r.settlement().deltas().get(w));
    }
}
