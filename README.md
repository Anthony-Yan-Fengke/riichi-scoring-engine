# Riichi Mahjong Scoring System

A Java 17 command-line calculator for **four-player Japanese Riichi Mahjong**.
Enter a completed hand and the circumstances of the win. The engine finds the
highest-paying interpretation, explains the score and shows the point change
for each seat.

I built this to explore a question that comes up at the table. When the same
tiles can form several different hands, which interpretation should count?
I used AI assistance during development. The scoring rules and examples below
describe this project's ruleset.

## Quick start

The scorer uses only the Java standard library. Install JDK 17 or later.
From the directory containing `pom.xml`, build and start the CLI with Maven
3.9.x. Maven may need to download build plugins on the first run.

```sh
mvn clean package
java -jar target/riichi-scoring-system-1.0-SNAPSHOT.jar
```

<details>
<summary>Build with the JDK alone on macOS or Linux</summary>

From a fresh source directory, run the following commands. They create the
same executable JAR path as the Maven build, targeting your installed JDK.

```sh
mkdir -p target/classes
find src/main/java -name '*.java' -print > target/sources.txt
javac -encoding UTF-8 -d target/classes @target/sources.txt
jar --create --file target/riichi-scoring-system-1.0-SNAPSHOT.jar --main-class mahjong.Main -C target/classes .
java -jar target/riichi-scoring-system-1.0-SNAPSHOT.jar
```

</details>

In an IDE, import the Maven project and run [mahjong.Main](src/main/java/mahjong/Main.java).
Type `quit` at the hand prompt to finish. An invalid request sends you back to
the hand prompt, so enter the whole hand and context again.

### Try a hand

To replay a complete session in a macOS or Linux terminal, including the blank
answers to optional prompts, run

```sh
java -jar target/riichi-scoring-system-1.0-SNAPSHOT.jar < examples/riichi-ron.txt
```

South wins on West's discard of **4m**. The hand is `123m456p456s77z23m4m`.
Riichi gives one han and the `3m` indicator makes the winning tile worth one
more. The red dragon pair adds two fu. With ten fu for closed ron, the subtotal
of 32 rounds up to 40. The relevant output is

```text
Total han: 2
Base: 20 fu
Value pair: 2 fu
Closed ron: 10 fu
Rounding: 8 fu
Total fu: 40
Limit: NONE; basic points: 640
Honba: 0; awarded riichi sticks: 0
EAST: +0
SOUTH: +2600
WEST: -2600
NORTH: +0
```

Each file below contains one answer per line and ends with `quit`. Replace the
input filename in the command above to try a different example.

| Session | What to look for |
| --- | --- |
| [Closed ron](examples/riichi-ron.txt) | South receives 2,600 points from West. |
| [Open tsumo](examples/open-tsumo.txt) | West has an open white dragon triplet. One honba brings the payment to 600 from East and 400 each from South and North. |
| [Thirteen orphans](examples/kokushi.txt) | East completes a thirteen-sided wait. Double yakuman pays 32,000 from each opponent. |

## Entering a hand

**Put the winning tile last in the concealed portion**, even for ron. The
engine uses it to determine the wait and the value of the completed set.

| Notation | Meaning |
| --- | --- |
| `123m`, `456p`, `789s` | Characters, circles and bamboo. Write digits first, then a lowercase suit. |
| `0m`, `0p`, `0s` | Red fives. The tile set has one red and three ordinary fives per suit. |
| `1z`–`4z` | East, South, West, North. |
| `5z`–`7z` | White, Green, Red dragons. |
| `chi:123m`, `pon:555z` | Called sequence or triplet. |
| `kan:1111p`, `ankan:9999s` | Open or concealed kan. Only the latter preserves a closed hand. |

Keep each tile group compact. Separate declared melds with commas and leave
those tiles out of the concealed portion. For example, in
`234m456p66s78s9s,pon:555z` the winning tile is `9s`. The eleven tiles before
the comma plus the declared triplet form a complete hand. For each declared
meld, including a kan, subtract three from the initial concealed count of 14.

### Prompts after the hand

| Prompt | Accepted input |
| --- | --- |
| Dora, then ura | Enter the **indicators**. For example, `3m` awards dora for `4m`. Include active kan indicators. Use `3m1z` or `3m 1z`, or leave blank. |
| Winner seat, then round wind | Use `east`, `south`, `west`, `north` or their initials. The numbers `1`–`4` and `1z`–`4z` also work. |
| Win method | `ron` for a discard, `tsumo` for a self-draw. |
| Discarder | Asked only for ron. Enter a seat or `left`, `opposite`, `right` relative to the winner. For South, left is East and right is West. |
| Flags | Space-separated, or blank. Choose at most one of `riichi` and `double-riichi`. Other flags are `ippatsu`, `rinshan`, `chankan`, `haitei`, `houtei`, `tenhou` and `chiihou`. |
| Honba, then riichi sticks | Each is an integer from 0 to 10,000. Blank means zero. Enter the number of sticks awarded from the pot. |
| Daisangen, then Daisuushii liability | Leave blank unless a player is responsible for that yakuman. Use the same seat notation as the discarder. |
| Diagnostic trace | Enter `yes` to print intermediate steps to standard error, or `no` for the score alone. |

## Scoring choices

- A hand needs a yaku before dora can count. Open tanyao and atozuke are
  allowed. Supply up to five indicators of each type. Ura requires riichi or
  double riichi and, if supplied, must match the number of dora indicators.
  The hand and all supplied indicators share the same physical tile limits.
- The engine checks standard hands, seven pairs and thirteen orphans.
  Seven pairs scores 25 fu. Pinfu tsumo scores 20 fu. A double-wind pair
  scores four fu. Rinshan retains the two fu for tsumo.
- There is no kiriage mangan. Thirteen or more ordinary han count as a
  single kazoe yakuman. Actual yakuman take precedence over ordinary scoring
  and can stack. The thirteen-sided kokushi wait, suuankou tanki, pure
  chuuren and daisuushii count double.
- Pao applies to daisangen and daisuushii with all relevant sets exposed.
  For tsumo the liable player covers that component. For ron from a different
  player, the liable player and discarder split it. Other components settle
  normally. The liable player pays all honba.
- The output uses absolute seat names. Awarded sticks come from the existing
  pot, so the four deltas sum to 1,000 times the number of sticks awarded.

This scorer handles one winning hand at a time. You supply the circumstances
of the win. It can reject contradictions such as riichi on an open hand, but
cannot reconstruct discards, furiten, interruptions, kan timing or who caused
a liability. It does not simulate rounds, settle draws or handle multiple
winners in one request.

## Inside the engine

[ScoringEngine](src/main/java/mahjong/service/ScoringEngine.java) validates
the hand and context, then evaluates the possible decompositions and winning
tile placements. Among eligible interpretations it prefers actual yakuman,
then the highest payment to the winner, then higher han and fu.

| Package | Responsibility |
| --- | --- |
| [cli](src/main/java/mahjong/cli) and [model](src/main/java/mahjong/model) | Parse input, represent hands and results, and format the settlement. |
| [validation](src/main/java/mahjong/validation) | Check tiles, declarations and win conditions. |
| [analysis](src/main/java/mahjong/analysis) | Enumerate decompositions and identify waits. |
| [yaku](src/main/java/mahjong/yaku) | Detect ordinary yaku and yakuman. |
| [scoring](src/main/java/mahjong/scoring) | Calculate bonuses, han, fu, limits and payments. |
