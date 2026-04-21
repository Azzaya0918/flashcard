# Flashcard System – CSA311 HW1

An interactive command-line flashcard study tool written in Java.

## Features

- **Random ordering** – cards shuffled each round (default)
- **Worst-first ordering** – cards with the highest error rate appear first
- **Recent-mistakes-first ordering** – cards wrong in the previous round appear first
- **Repetitions** – require each card to be answered correctly N times
- **Invert cards** – swap question and answer sides
- **Achievements** – earn badges for speed, accuracy, and persistence

## Building

```bash
mvn clean package
```

## Running

```bash
java -jar target/flashcard-1.0-SNAPSHOT.jar <cards-file> [options]
```

Or with the wrapper script (after packaging):

```
flashcard <cards-file> [options]
```

### Options

| Option | Description | Default |
|--------|-------------|---------|
| `--help` | Show help and exit | – |
| `--order <order>` | `random` \| `worst-first` \| `recent-mistakes-first` | `random` |
| `--repetitions <num>` | Correct answers required per card | `1` |
| `--invertCards` | Swap question and answer | `false` |

### Example

```bash
java -jar target/flashcard-1.0-SNAPSHOT.jar cards/sample.txt --order worst-first --repetitions 2
```

## Cards File Format

Plain text file where each card is two consecutive lines:

```
Q: What is the capital of Mongolia?
A: Ulaanbaatar

Q: What is 2 + 2?
A: 4
```

Blank lines between cards are ignored.

## Achievements

| Badge | Condition |
|-------|-----------|
| **FAST** | Average answer time under 5 seconds in a round |
| **CORRECT** | All cards answered correctly in the last round |
| **REPEAT** | A single card answered more than 5 times total |
| **CONFIDENT** | A single card answered correctly at least 3 times |

## Running Tests

```bash
mvn test
```

## Generating Site Report

```bash
mvn site
```

Reports are generated in `target/site/`.
