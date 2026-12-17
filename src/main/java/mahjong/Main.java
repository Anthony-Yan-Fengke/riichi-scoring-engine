package mahjong;

import mahjong.cli.CliController;
import mahjong.cli.ContextParser;
import mahjong.cli.HandParser;
import mahjong.service.ScoringEngine;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new CliController(new Scanner(System.in), System.out, System.err, new HandParser(), new ContextParser(), ScoringEngine.standard()).run();
    }
}
