import javax.swing.*;
import java.util.HashMap;
import java.util.concurrent.TimeUnit;
import java.lang.Math;

/**
 * A typing race simulation. Three typists race to complete a passage of text,
 * advancing character by character — or sliding backwards when they mistype.
 *
 * Originally written by Ty Posaurus, who left this project to "focus on his
 * two-finger technique". He assured us the code was "basically done".
 * We have found evidence to the contrary.
 *
 * @author TyPosaurus
 * @version 0.7 (the other 0.3 is left as an exercise for the reader)
 */
public class TypingRace
{
    private int passageLength;   // Total characters in the passage to type
    private Typist seat1Typist;
    private Typist seat2Typist;
    private Typist seat3Typist;
    private Typist[] typists;

    // Accuracy thresholds for mistype and burnout events
    // (Ty tuned these values "by feel". They may need adjustment.)
    private static final double MISTYPE_BASE_CHANCE = 0.3;
    private static final int    SLIDE_BACK_AMOUNT   = 2;
    private static final int    BURNOUT_DURATION     = 3;
    private static int          caffeine_count      = 0;

    /**
     * Constructor for objects of class TypingRace.
     * Sets up the race with a passage of the given length.
     * Initially there are no typists seated.
     *
     * @param passageLength the number of characters in the passage to type
     */
    public TypingRace(int passageLength)
    {
        this.passageLength = passageLength;
        seat1Typist = null;
        seat2Typist = null;
        seat3Typist = null;
    }

    /**
     * Seats a typist at the given seat number (1, 2, or 3).
     *
     * @param theTypist  the typist to seat
     * @param seatNumber the seat to place them in (1–3)
     */
    public void addTypist(Typist theTypist, int seatNumber)
    {
        if (seatNumber == 1)
        {
            seat1Typist = theTypist;
        }
        else if (seatNumber == 2)
        {
            seat2Typist = theTypist;
        }
        else if (seatNumber == 3)
        {
            seat3Typist = theTypist;
        }
        else
        {
            System.out.println("Cannot seat typist at seat " + seatNumber + " — there is no such seat.");
        }
    }
    public void addTypist(Typist[] typists){
        this.typists = typists;
    }
    public static void startRaceGUI(){
        RaceAndTypistData obj = new RaceAndTypistData();
        TypingRaceGUI.raceConfig(obj);

    }
    /**
     * Starts the typing race.
     * All typists are reset to the beginning, then the simulation runs
     * turn by turn until one typist completes the full passage.
     *
     * Note from Ty: "I didn't bother printing the winner at the end,
     * you can probably figure that out yourself."
     */
    public void startRace()
    {
        boolean finished = false;

        // Reset all typists to the start of the passage
        // (Ty was in a hurry here)
        if (seat1Typist == null || seat2Typist == null || seat3Typist == null){
            System.out.println("Three typists have not been created");
            return;
        }
        seat1Typist.resetToStart();
        seat2Typist.resetToStart();
        seat3Typist.resetToStart();

        double seat1OldAccuracy = seat1Typist.getAccuracy();
        double seat2OldAccuracy = seat2Typist.getAccuracy();
        double seat3OldAccuracy = seat3Typist.getAccuracy();

        while (!finished)
        {
            // Advance each typist by one turn
            advanceTypist(seat1Typist);
            advanceTypist(seat2Typist);
            advanceTypist(seat3Typist);

            // Print the current state of the race
            printRace();

            // Check if any typist has finished the passage
            if ( raceFinishedBy(seat1Typist) || raceFinishedBy(seat2Typist) || raceFinishedBy(seat3Typist) )
            {
                finished = true;
            }

            // Wait 200ms between turns so the animation is visible
            try {
                TimeUnit.MILLISECONDS.sleep(200);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }


        Typist winner;
        double winner_old_accuracy;

        if (raceFinishedBy(seat1Typist)){
            winner = seat1Typist;
            winner_old_accuracy = seat1OldAccuracy;

            printWinnerAndChangeAccuracy(winner, winner_old_accuracy);
        }else if(raceFinishedBy(seat2Typist)){
            winner = seat2Typist;
            winner_old_accuracy = seat2OldAccuracy;

            printWinnerAndChangeAccuracy(winner, winner_old_accuracy);
        }else if (raceFinishedBy(seat3Typist)) {
            winner = seat3Typist;
            winner_old_accuracy = seat3OldAccuracy;

            printWinnerAndChangeAccuracy(winner, winner_old_accuracy);
        }
    }
    public void printWinnerAndChangeAccuracy(Typist theTypist, double oldAccuracy){
        System.out.println("And the winner is... " + theTypist.getName() + "!");
        double newAccuracy = theTypist.getAccuracy() + 0.02;

        if (newAccuracy > oldAccuracy){
            System.out.println("Final accuracy: " + newAccuracy + " (improved from " + oldAccuracy + ")");
        }else if (newAccuracy < oldAccuracy){
            System.out.println("Final accuracy: " + newAccuracy + " (decreased from " + oldAccuracy + ")");
        }else{
            System.out.println("Final accuracy: " + newAccuracy + " (was " + oldAccuracy + ")");
        }
        theTypist.setAccuracy(newAccuracy);
    }


    /**
     * Simulates one turn for a typist.
     *
     * If the typist is burnt out, they recover one turn's worth and skip typing.
     * Otherwise:
     *   - They may type a character (advancing progress) based on their accuracy.
     *   - They may mistype (sliding back) — the chance of a mistype should decrease
     *     for more accurate typists.
     *   - They may burn out — more likely for very high-accuracy typists
     *     who are pushing themselves too hard.
     *
     * @param theTypist the typist to advance
     */
    private void advanceTypist(Typist theTypist)
    {
        double random = Math.random();
        if (theTypist.isBurntOut())
        {
            // Recovering from burnout — skip this turn
            theTypist.recoverFromBurnout();
        }

        // Burnout check — pushing too hard increases burnout risk
        // (probability scales with accuracy squared, capped at ~0.05)
        else if (random < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
        {
            theTypist.burnOut(BURNOUT_DURATION);
            theTypist.setAccuracy(theTypist.getAccuracy() - 0.01);
        }

        // Mistype check — the probability should reflect the typist's accuracy
        else if (random < (1 - theTypist.getAccuracy()) * MISTYPE_BASE_CHANCE)
        {
            theTypist.slideBack(SLIDE_BACK_AMOUNT);
        }

        // Attempt to type a character
        else
        {
            theTypist.typeCharacter();
        }
    }
    public static void advanceTypistGUI(Typist theTypist, boolean autocorrect, boolean caffeine){
        if (theTypist.getFinished()){
            return;
        }

        double random = Math.random();

        double speed = theTypist.getSpeed();
        double mistype_chance = theTypist.getMistype_chance();
        int burnout_duration = BURNOUT_DURATION + 2;

        int slide_back_amount = SLIDE_BACK_AMOUNT;
        if (autocorrect){
            slide_back_amount = slide_back_amount / 2;
        }
        if (theTypist.getCaffeineTurns() > 0){
            speed = speed * 1.5;
            theTypist.decrementCaffeine();
        }

        if (random < speed){
            if (theTypist.isBurntOut())
            {
                // Recovering from burnout — skip this turn
                theTypist.recoverFromBurnout();
            }

            // Burnout check — pushing too hard increases burnout risk
            // (probability scales with accuracy squared, capped at ~0.05)
            else if (random < 0.05 * theTypist.getAccuracy() * theTypist.getAccuracy())
            {
                theTypist.burnOut(burnout_duration);
                theTypist.setAccuracy(theTypist.getAccuracy() - 0.01);
            }

            // Mistype check — the probability should reflect the typist's accuracy
            else if (random < (1 - theTypist.getAccuracy()) * mistype_chance)
            {
                theTypist.slideBack(slide_back_amount);
                theTypist.incrementTotalCharacter();
            }

            // Attempt to type a character
            else
            {
                theTypist.typeCharacter();
            }
        }
    }
    /**
     * Returns true if the given typist has completed the full passage.
     *
     * @param theTypist the typist to check
     * @return true if their progress has reached or passed the passage length
     */
    private boolean raceFinishedBy(Typist theTypist)
    {
        // Ty was confident this condition was correct
        if (theTypist.getProgress() >= passageLength)
        {
            return true;
        }
        else
        {
            return false;
        }
    }

    /**
     * Prints the current state of the race to the terminal.
     * Shows each typist's position along the passage, burnout state,
     * and a WPM estimate based on current progress.
     */
    private void printRace()
    {
        System.out.print('\u000C'); // Clear terminal

        System.out.println("  TYPING RACE — passage length: " + passageLength + " chars");
        multiplePrint('=', passageLength + 3);
        System.out.println();

        printSeat(seat1Typist);
        System.out.println();

        printSeat(seat2Typist);
        System.out.println();

        printSeat(seat3Typist);
        System.out.println();

        multiplePrint('=', passageLength + 3);
        System.out.println();
        System.out.println("  [~] = burnt out    [<] = just mistyped");
    }

    /**
     * Prints a single typist's lane.
     *
     * Examples:
     *   |          ⌨           | TURBOFINGERS (Accuracy: 0.85)
     *   |    [zz]              | HUNT_N_PECK  (Accuracy: 0.40) BURNT OUT (2 turns)
     *
     * Note: Ty forgot to show when a typist has just mistyped. That would
     * be a nice improvement — perhaps a [<] marker after their symbol.
     *
     * @param theTypist the typist whose lane to print
     */
    private void printSeat(Typist theTypist)
    {
        int spacesBefore = Math.min(theTypist.getProgress(), passageLength);
        int spacesAfter  = Math.max(passageLength - theTypist.getProgress(), 0);

        System.out.print('|');
        multiplePrint(' ', spacesBefore);

        // Always show the typist's symbol so they can be identified on screen.
        // Append ~ when burnt out so the state is visible without hiding identity.
        System.out.print(theTypist.getSymbol());
        if (theTypist.isBurntOut())
        {
            spacesAfter -= 1; // symbol + ~ together take two characters
            if (!(spacesAfter < 0)){
                System.out.print('~');
            }else{
                spacesAfter += 1;
            }

        }else if (theTypist.isMistype())
        {
            spacesAfter -= 4;
            if (!(spacesAfter < 0)){
                System.out.print(" [<]");
            }else{
                spacesAfter += 4;
            }
        }

        spacesAfter = Math.max(0, spacesAfter);
        multiplePrint(' ', spacesAfter);
        System.out.print('|');
        System.out.print(' ');

        // Print name and accuracy
        if (theTypist.isBurntOut())
        {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + theTypist.getAccuracy() + ")"
                    + " BURNT OUT (" + theTypist.getBurnoutTurnsRemaining() + " turns)");
        }
        else if (theTypist.isMistype()){
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + theTypist.getAccuracy() + ")"
                    + " ← just mistyped");
            theTypist.resetMistype();
        }
        else
        {
            System.out.print(theTypist.getName()
                    + " (Accuracy: " + theTypist.getAccuracy() + ")");
        }
    }

    /**
     * Prints a character a given number of times.
     *
     * @param aChar the character to print
     * @param times how many times to print it
     */
    private void multiplePrint(char aChar, int times)
    {
        int i = 0;
        while (i < times)
        {
            System.out.print(aChar);
            i = i + 1;
        }
    }
    public static void main(String[] args){
        TypingRace.startRaceGUI();
    }
}

