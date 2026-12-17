package mahjong.cli;

import mahjong.model.GameContext;
import mahjong.model.Tile;
import mahjong.model.WinType;
import mahjong.model.Wind;

import java.util.*;

public class ContextParser {
    public List<Tile> parseIndicators(String input) {
        if (input == null || input.isBlank()) return List.of();
        List<Tile> out = new ArrayList<>();
        for (String token : input.trim().split("\\s+")) out.addAll(new HandParser().parseTiles(token));
        return out;
    }

    public Wind parseWind(String input) {
        return switch (input.trim().toLowerCase(Locale.ROOT)) {
            case "e", "east", "1", "1z" -> Wind.EAST;
            case "s", "south", "2", "2z" -> Wind.SOUTH;
            case "w", "west", "3", "3z" -> Wind.WEST;
            case "n", "north", "4", "4z" -> Wind.NORTH;
            default -> throw new IllegalArgumentException("Wind must be east, south, west or north");
        };
    }

    public WinType parseWinType(String input) {
        try {
            return WinType.valueOf(input.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Win method must be ron or tsumo");
        }
    }

    public int parseNonNegativeCount(String input) {
        try {
            int n = Integer.parseInt(input.trim());
            if (n < 0 || n > 10000) throw new NumberFormatException();
            return n;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Count must be an integer between 0 and 10000");
        }
    }

    private Wind player(String input, Wind winner) {
        return switch (input.trim().toLowerCase(Locale.ROOT)) {
            case "left" -> Wind.values()[(winner.ordinal() + 3) % 4];
            case "opposite" -> Wind.values()[(winner.ordinal() + 2) % 4];
            case "right" -> Wind.values()[(winner.ordinal() + 1) % 4];
            default -> parseWind(input);
        };
    }

    public GameContext parse(Map<String, String> f) {
        for (String key : List.of("seat", "round", "win"))
            if (!f.containsKey(key) || f.get(key).isBlank()) throw new IllegalArgumentException("Missing " + key);
        Wind seat = parseWind(f.get("seat"));
        WinType win = parseWinType(f.get("win"));
        Set<String> flags = new HashSet<>();
        String raw = f.getOrDefault("flags", "").trim();
        if (!raw.isEmpty()) flags.addAll(Arrays.asList(raw.toLowerCase(Locale.ROOT).split("\\s+")));
        if (!Set.of("riichi", "double-riichi", "ippatsu", "rinshan", "chankan", "haitei", "houtei", "tenhou", "chiihou").containsAll(flags))
            throw new IllegalArgumentException("Unknown circumstance flag");
        Map<String, Wind> pao = new HashMap<>();
        for (String id : List.of("DAISANGEN", "DAISUUSHII")) {
            String value = f.getOrDefault(id, "");
            if (!value.isBlank()) pao.put(id, player(value, seat));
        }
        String discard = f.getOrDefault("discarder", "");
        return new GameContext(seat, parseWind(f.get("round")), win, discard.isBlank() ? null : player(discard, seat), flags.contains("riichi"), flags.contains("double-riichi"), flags.contains("ippatsu"), flags.contains("rinshan"), flags.contains("chankan"), flags.contains("haitei"), flags.contains("houtei"), flags.contains("tenhou"), flags.contains("chiihou"), parseNonNegativeCount(f.getOrDefault("honba", "0")), parseNonNegativeCount(f.getOrDefault("sticks", "0")), parseIndicators(f.getOrDefault("dora", "")), parseIndicators(f.getOrDefault("ura", "")), pao);
    }
}
