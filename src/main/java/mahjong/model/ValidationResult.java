package mahjong.model;

import java.util.List;


public record ValidationResult(List<String> errors) {
    public ValidationResult {
        errors = List.copyOf(errors);
    }


}
