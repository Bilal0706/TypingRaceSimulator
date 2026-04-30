import java.util.ArrayList;

/**
 * Write a description of class Typist here.
 *
 * Starter code generously abandoned by Ty Posaurus, your predecessor,
 * who typed with two fingers and considered that "good enough".
 * He left a sticky note: "the slide-back thing is optional probably".
 * It is not optional. Good luck.
 *
 * @author (your name)
 * @version (a version number or a date)
 */
public class Typist
{
    // Fields of class Typist
    // Hint: you will need six fields. Think carefully about their types.
    // One of them tracks how far along the passage the typist has reached.
    // Another tracks whether the typist is currently burnt out.
    // A third tracks HOW MANY turns of burnout remain (not just whether they are burnt out).
    // The remaining three should be fairly obvious.
    private int progress;
    private boolean burnout;
    private boolean mistype;
    private int turns;
    private final String typistName;
    private double typistAccuracy;
    private char typistSymbol;

    private double speed = 0.5;
    private double mistype_chance = 0.3;
    private boolean wrist_support;
    private boolean energy_drink;
    private String color;
    private int caffeineTurns = 0;
    private int burnoutCount = 0;
    private int correctCharacterCount = 0;
    private int totalCharacterTyped = 0;
    private boolean finished = false;
    private int points = 0;
    private ArrayList<String> titles = new ArrayList<>();
    // Constructor of class Typist
    /**
     * Constructor for objects of class Typist.
     * Creates a new typist with a given symbol, name, and accuracy rating.
     *
     * @param typistSymbol  a single Unicode character representing this typist (e.g. '①', '②', '③')
     * @param typistName    the name of the typist (e.g. "TURBOFINGERS")
     * @param typistAccuracy the typist's accuracy rating, between 0.0 and 1.0
     */
    public Typist(char typistSymbol, String typistName, double typistAccuracy)
    {
        this.typistName = typistName;
        this.typistSymbol = typistSymbol;
        this.typistAccuracy = typistAccuracy;
    }


    // Methods of class Typist

    /**
     * Sets this typist into a burnout state for a given number of turns.
     * A burnt-out typist cannot type until their burnout has worn off.
     *
     * @param turns the number of turns the burnout will last
     */
    public void burnOut(int turns)
    {
        this.burnout = true;
        this.turns = turns;
        this.burnoutCount += 1;
        if (this.wrist_support){
            this.turns -= 2;
        }
    }
    /**
     * Reduces the remaining burnout counter by one turn.
     * When the counter reaches zero, the typist recovers automatically.
     * Has no effect if the typist is not currently burnt out.
     */
    public void recoverFromBurnout()
    {
        if (this.burnout){
            turns--;
            if (turns == 0){
                burnout = false;
            }
        }
    }

    /**
     * Returns the typist's accuracy rating.
     *
     * @return accuracy as a double between 0.0 and 1.0
     */
    public double getAccuracy()
    {
        return this.typistAccuracy;
    }

    /**
     * Returns the typist's current progress through the passage.
     * Progress is measured in characters typed correctly so far.
     * Note: this value can decrease if the typist mistypes.
     *
     * @return progress as a non-negative integer
     */
    public int getProgress()
    {
        return this.progress;
    }

    /**
     * Returns the name of the typist.
     *
     * @return the typist's name as a String
     */
    public String getName()
    {
        if (!titles.isEmpty()){
            return this.typistName + "(" + titles.get(0) + ")";
        }
        return this.typistName;
    }

    /**
     * Returns the character symbol used to represent this typist.
     *
     * @return the typist's symbol as a char
     */
    public char getSymbol()
    {
        return this.typistSymbol;
    }

    /**
     * Returns the number of turns of burnout remaining.
     * Returns 0 if the typist is not currently burnt out.
     *
     * @return burnout turns remaining as a non-negative integer
     */
    public int getBurnoutTurnsRemaining()
    {
        return this.turns;
    }

    /**
     * Resets the typist to their initial state, ready for a new race.
     * Progress returns to zero, burnout is cleared entirely.
     */
    public void resetToStart()
    {
        this.progress = 0;
        this.burnout = false;
        this.turns = 0;
        this.caffeineTurns = 0;
        this.burnoutCount = 0;
        this.correctCharacterCount = 0;
        this.totalCharacterTyped = 0;
        this.finished = false;
    }

    /**
     * Returns true if this typist is currently burnt out, false otherwise.
     *
     * @return true if burnt out
     */
    public boolean isBurntOut()
    {
        return this.burnout; // placeholder - replace with correct implementation
    }
    public boolean isMistype(){
        return this.mistype;
    }
    public void resetMistype(){
        this.mistype = false;
    }
    /**
     * Advances the typist forward by one character along the passage.
     * Should only be called when the typist is not burnt out.
     */
    public void typeCharacter()
    {
        this.progress++;
        this.correctCharacterCount++;
        incrementTotalCharacter();
    }

    /**
     * Moves the typist backwards by a given number of characters (a mistype).
     * Progress cannot go below zero — the typist cannot slide off the start.
     *
     * @param amount the number of characters to slide back (must be positive)
     */
    public void slideBack(int amount)
    {
        this.progress -= amount;
        if (this.progress <= 0){
            this.progress = 0;
        }
        mistype = true;
    }

    /**
     * Sets the accuracy rating of the typist.
     * Values below 0.0 should be set to 0.0; values above 1.0 should be set to 1.0.
     *
     * @param newAccuracy the new accuracy rating
     */
    public void setAccuracy(double newAccuracy)
    {
        this.typistAccuracy = newAccuracy;
        if (this.typistAccuracy > 1.0){
            this.typistAccuracy = 1.0;
        }else if (this.typistAccuracy < 0.0){
            this.typistAccuracy = 0.0;
        }
    }

    /**
     * Sets the symbol used to represent this typist.
     *
     * @param newSymbol the new symbol character
     */
    public void setSymbol(char newSymbol)
    {
        this.typistSymbol = newSymbol;
    }

    public double getMistype_chance() {
        return this.mistype_chance;
    }
    public void setMistype_chance(double mistype_chance) {
        this.mistype_chance = mistype_chance;

    }

    public double getSpeed() {
        return this.speed;
    }
    public void setSpeed(double speed) {
        this.speed = speed;
    }
    public void setWrist_support(boolean wrist_support){
        this.wrist_support = wrist_support;
    }
    public boolean getWrist_support(){
        return this.wrist_support;
    }
    public void setEnergy_drink(boolean energy_drink){
        this.energy_drink = energy_drink;
    }
    public boolean getEnergy_drink(){
        return this.energy_drink;
    }
    public String getColor(){
        return this.color;
    }
    public void setColor(String color){
        this.color = color;
    }
    public void setCaffeineTurns(int turns){
        this.caffeineTurns = turns;
    }
    public int getCaffeineTurns(){
        return caffeineTurns;
    }
    public void decrementCaffeine(){
        if (caffeineTurns > 0) {
            caffeineTurns--;
        }
    }
    public int getBurnoutCount(){
        return this.burnoutCount;
    }
    public int getCorrectCharacterCount(){
        return this.correctCharacterCount;
    }
    public int getTotalCharacterTyped(){
        return this.totalCharacterTyped;
    }
    public void incrementTotalCharacter(){
        this.totalCharacterTyped ++;
    }
    public boolean getFinished(){
        return this.finished;
    }
    public void setFinished(boolean finished){
        this.finished = finished;
    }
    public int getPoints(){
        return this.points;
    }
    public void setPoints(int points){
        this.points = points;
    }
    public void addToArrayList(String title){
        this.titles.add(title);
    }
    public ArrayList<String> getTitles(){
        return this.titles;
    }
    public boolean containsTitle(String title){
        for (int i=0; i<titles.size(); i++){
            if (titles.get(i).equals(title)){
                return true;
            }
        }
        return false;
    }
}


