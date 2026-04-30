# TypingRaceSimulator

Object Oriented Programming Project — ECS414U

## Project Structure

```
TypingRaceSimulator/
├── Part1/    # Textual simulation (Java, command-line)
└── Part2/    # GUI simulation (to be completed)
```

## Part 1 — Textual Simulation

### How to compile

```bash
cd Part1
javac Typist.java TypingRace.java
```

### How to run

The race is started by calling `startRace()` on a `TypingRace` object.
A simple way to test this is to add a `main` method to `TypingRace`, for example:

```java
public static void main(String[] args) {
    TypingRace race = new TypingRace(40);
    race.addTypist(new Typist('①', "TURBOFINGERS", 0.85), 1);
    race.addTypist(new Typist('②', "QWERTY_QUEEN",  0.60), 2);
    race.addTypist(new Typist('③', "HUNT_N_PECK",   0.30), 3);
    race.startRace();
}
```

Then run:

```bash
java TypingRace
```

## Part 2 — GUI Simulation

### How to compile
- Make sure that the part1 files are compiled

```bash
cd Part2
javac TypingRaceGUI.java
```

### How to run

Add a main method to `TypingRace.java`, for example:

```java
public static void main(String[] args) {
    TypingRace.startRaceGUI();
}
```

Then run:

```bash
java TypingRace
```

Usage Guidelines:
A window will open to prompt the user to enter information about the race.
Once submitted another window will open to prompt the user to customise his typists
Once submitted a race window will open, displaying the race.
After the race is over, another window will open displaying info about who won and statistics

## Dependencies

- Java Development Kit (JDK) 11 or higher
- No external libraries required for Part 1
- Part 2 may use Java Swing (included in standard JDK) or JavaFX

