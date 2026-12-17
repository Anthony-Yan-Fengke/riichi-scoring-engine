package mahjong.cli;

import mahjong.model.*;

import java.util.ArrayList;
import java.util.List;

public class HandParser {
    public List<Tile> parseTiles(String input) {
        if (input == null) throw new IllegalArgumentException("Missing tiles");
        List<Tile> out = new ArrayList<>();
        String digits = "";
        for (char ch : input.trim().toCharArray()) {
            if (ch >= '0' && ch <= '9') {
                digits += ch;
                continue;
            }
            int suit = "mpsz".indexOf(ch);
            if (suit < 0 || digits.isEmpty())
                throw new IllegalArgumentException("Expected digits followed by m, p, s or z");
            for (char digit : digits.toCharArray()) {
                int n = digit - '0';
                out.add(new Tile(Suit.values()[suit], n == 0 ? 5 : n, n == 0));
            }
            digits = "";
        }
        if (!digits.isEmpty() || out.isEmpty()) throw new IllegalArgumentException("Incomplete tile notation");
        return out;
    }

    public Hand parse(String input) {
        if (input == null) throw new IllegalArgumentException("Missing hand");
        String[] parts = input.split(",", -1);
        var concealed = parseTiles(parts[0]);
        List<Meld> melds = new ArrayList<>();
        for (int i = 1; i < parts.length; i++) {
            String[] m = parts[i].trim().split(":", -1);
            if (m.length != 2) throw new IllegalArgumentException("Meld requires chi:, pon:, kan: or ankan:");
            MeldType type = switch (m[0]) {
                case "chi" -> MeldType.SEQUENCE;
                case "pon" -> MeldType.TRIPLET;
                case "kan", "ankan" -> MeldType.KAN;
                default -> throw new IllegalArgumentException("Unknown meld type");
            };
            melds.add(new Meld(type, parseTiles(m[1]), !m[0].equals("ankan")));
        }
        return new Hand(concealed, melds, concealed.get(concealed.size() - 1));
    }
}
