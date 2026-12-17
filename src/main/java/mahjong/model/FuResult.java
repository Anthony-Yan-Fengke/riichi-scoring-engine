package mahjong.model;

import java.util.List;


public record FuResult(List<FuComponent> components, int totalFu) {
    public FuResult {
        components = List.copyOf(components);
    }


}
