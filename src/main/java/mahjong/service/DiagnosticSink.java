package mahjong.service;


@FunctionalInterface
public interface DiagnosticSink {
    static DiagnosticSink none() {
        return (stage, detail) -> {
        };
    }

    void record(String stage, String detail);


}
