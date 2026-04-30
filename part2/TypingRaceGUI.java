import java.util.concurrent.TimeUnit;
import java.awt.*;
import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;

class RaceAndTypistData{
    public static ArrayList<Object> configData;
    public static Typist[] typist_array;
    public Typist winner;
    public boolean finished = false;
    public JFrame frame;

    int nextPosition = 1;
    int finishedCount = 0;
    HashMap<Typist, Boolean> hasFinished;
    HashMap<Typist, Integer> positions;
    HashMap<Typist, JPanel> map;
    HashMap<Typist, TypistData> typistStats;

}
class TypistData{
    public double WPM;
    public int accuracyPercentage;
    public int burnoutCount;
    public double oldAccuracy;
    public int position;

    public long startTime;
    public long endTime;

    //Historical Data;
    public ArrayList<Integer> allPositions = new ArrayList<>();
    public ArrayList<Double> allWPM = new ArrayList<>();
    public ArrayList<Integer> allBurnoutCount = new ArrayList<>();
    public ArrayList<Double> allAccuracy = new ArrayList<>();

    public int getPoints(){
        int sum = 0;
        for (int i=0; i<allPositions.size(); i++){
            if (allPositions.get(i) == 1){
                sum += 3;
            }else if (allPositions.get(i) == 2){
                sum += 2;
            }else if (allPositions.get(i) == 3){
                sum += 1;
            }
        }
        return sum;
    }
    public boolean hasSpeedDemon(){
        for (int i=0; i<allPositions.size() - 2; i++){
            if (allPositions.get(i) == 1 && allPositions.get(i+1) == 1 && allPositions.get(i+2) == 1){
                return true;
            }
        }
        return false;
    }
    public boolean hasIronFingers(){
        for (int i=0; i<allBurnoutCount.size() - 4; i++){
            if (allBurnoutCount.get(i) == 0 && allBurnoutCount.get(i+1) == 0 && allBurnoutCount.get(i+2) == 0 && allBurnoutCount.get(i+3) == 0 && allBurnoutCount.get(i+4) == 0){
                return true;
            }
        }
        return false;
    }
}
public class TypingRaceGUI{

    //Length, custom text, no.typists, autocorrect, caffeine, nightshift
    public static void raceConfig(RaceAndTypistData obj){
        ArrayList<Object> raceData = new ArrayList<>();

        //Passage Length Question
        String[] passageLengths = {"Short", "Medium", "Long", "Custom"};
        JComboBox<String> length = new JComboBox<>(passageLengths);
        JLabel lengthLabel = new JLabel("Passage Length: ");

        JPanel length_container = new JPanel(new FlowLayout(FlowLayout.LEFT));
        length_container.add(lengthLabel);
        length_container.add(length);

        //Custom Length Option
        JLabel customLabel = new JLabel("Custom: ");
        JTextArea customText = new JTextArea(3, 20);
        customText.setEditable(false);
        customText.setBackground(Color.lightGray);
        customText.setLineWrap(true);
        JScrollPane customTextPane = new JScrollPane(customText);

        JPanel customContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        customContainer.add(customLabel);
        customContainer.add(customTextPane);


        //Number of Typists Question
        Integer[] numberOfTypists = {2, 3, 4, 5, 6};
        JComboBox<Integer> typistMenu = new JComboBox<>(numberOfTypists);
        JLabel typistLabel = new JLabel("Number of Typists: ");

        JPanel typistContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        typistContainer.add(typistLabel);
        typistContainer.add(typistMenu);

        //Global Modifiers
        JLabel globalModifierLabel = new JLabel("Global Modifiers: ");
        JCheckBox autocorrect = new JCheckBox("AutoCorrect");
        JCheckBox caffeine = new JCheckBox("Caffeine Mode");
        JCheckBox nightshift = new JCheckBox("Night Shift");

        JPanel modifierPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JPanel optionsPanel = new JPanel(new FlowLayout());
        optionsPanel.add(autocorrect);
        optionsPanel.add(caffeine);
        optionsPanel.add(nightshift);

        modifierPanel.add(globalModifierLabel);
        modifierPanel.add(optionsPanel);

        //Submit Button
        JButton submit = new JButton("SUBMIT");

        //Main panel
        JPanel mainPanel = new JPanel(new GridLayout(5, 1));
        mainPanel.add(length_container);
        mainPanel.add(customContainer);
        mainPanel.add(typistContainer);
        mainPanel.add(modifierPanel);
        mainPanel.add(submit);

        //Frame
        JFrame frame = new JFrame("Race Configuration");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(mainPanel);
        frame.setSize(500, 500);
        frame.setVisible(true);

        //Events
        length.addActionListener(e -> {
            int index = length.getSelectedIndex();
            if (index == 3){
                customText.setEditable(true);
                customText.setBackground(Color.white);
            }else{
                customText.setEditable(false);
                customText.setBackground(Color.lightGray);
            }
        });
        submit.addActionListener(e -> {
            int index = length.getSelectedIndex();
            if (index == 3){
                String text = customText.getText();
                if (text.length() < 10){
                    JOptionPane.showMessageDialog(null, "Custom text length is too small!");
                    return;
                }
            }
            raceData.add(length.getSelectedIndex());
            raceData.add(customText.getText());
            raceData.add(typistMenu.getSelectedItem());
            raceData.add(autocorrect.isSelected());
            raceData.add(caffeine.isSelected());
            raceData.add(nightshift.isSelected());
            frame.dispose();

            obj.configData = raceData;
            customiseTypists(raceData, obj);
        });
    }
    public static void customiseTypists(List<Object> configData, RaceAndTypistData obj){
        int number_of_typists = (int) configData.get(2);
        Typist[] typists = new Typist[number_of_typists];

        for (int j=0; j<typists.length; j++){
            typists[j] = new Typist('X', "X", 0.75);
        }
        customiseTypist(typists, obj);

    }
    public static void customiseTypist(Typist[] typists, RaceAndTypistData obj){
        HashMap<Typist, ArrayList<Object>> typist_data = new HashMap<>();

        //Typist Select
        String[] typist_names = getTypistNameArray(typists.length);
        JComboBox<String> whichTypist = new JComboBox<>(typist_names);
        JLabel whichTypistLabel = new JLabel("Typist: ");

        JPanel whichTypistContainer = new JPanel(new FlowLayout());
        whichTypistContainer.add(whichTypistLabel);
        whichTypistContainer.add(whichTypist);

        //Card Layout
        CardLayout cards = new CardLayout();
        JPanel cardContainer = new JPanel(cards);

        HashMap<Typist, JPanel> typistPanelMap = new HashMap<>();
        for (int i=0; i<typists.length; i++){
            JPanel temp = getTypistPanel();
            typistPanelMap.put(typists[i], temp);
            cardContainer.add(temp, "Typist " + (i+1));
        }

        //Card and whichTypist into one panel
        JPanel mainTypistPanel = new JPanel(new BorderLayout());
        mainTypistPanel.add(whichTypistContainer, BorderLayout.NORTH);
        mainTypistPanel.add(cardContainer, BorderLayout.CENTER);

        //Additional Info Page
        JPanel additionalInfoContainer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JTextArea info = new JTextArea("Attribute info: \n\nTyping Styles: \nTouch Typist - Increases Accuracy by 10%, Burnout chance will also increase " +
                "\nHunt & Peck - Increases Accuracy by 5%, Burnout chance will slightly increase\nPhone Thumbs - Decreases Accuracy by 5%, Burnout chance will slightly decrease" +
                "\nVoice to Text - Decreases Accuracy by 10%, Burnout chance will decrease\n\nKeyboard Types: \nMechanical - Doubles Speed, Doubles Mistype chance\nMembrane - 1.5x Speed, 1.5x Mistype chance" +
                "\nTouchscreen - /1.5 Speed, /1.5 Mistype chance\nStenography - Halves Speed, Halves Mistype chance\n\nAccessories: \n" +
                "Wrist Support - Reduces Burnout Duration\nEnergy Drink - Increases Accuracy by 15% for the first half, then decreases Accuracy by 15% for the second half" +
                "\nNoise Cancelling Headphones - Reduces Mistype chance by 10%");
        info.setEditable(false);
        additionalInfoContainer.add(info);

        //Main Card Layout
        CardLayout main_cards = new CardLayout();
        JPanel mainCardsContainer = new JPanel(main_cards);
        mainCardsContainer.add(mainTypistPanel, "page1");
        mainCardsContainer.add(additionalInfoContainer, "page2");

        //Menu
        JMenuBar menuBar = new JMenuBar();
        JMenuItem customise_typists = new JMenuItem("Customise Typists");
        JMenuItem add_info = new JMenuItem("| Additional Info");
        menuBar.add(customise_typists);
        menuBar.add(add_info);

        //Submit Button
        JButton submit = new JButton("SUBMIT");

        //Frame
        JFrame frame = new JFrame("Typist Customisation");
        frame.setLayout(new BorderLayout());
        frame.setSize(500, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.add(menuBar, BorderLayout.NORTH);
        frame.add(mainCardsContainer, BorderLayout.CENTER);
        frame.add(submit, BorderLayout.SOUTH);
        frame.setVisible(true);

        whichTypist.addActionListener(e -> {
            String typist = (String) whichTypist.getSelectedItem();
            cards.show(cardContainer, typist);
        });
        customise_typists.addActionListener(e -> {
            main_cards.show(mainCardsContainer, "page1");
        });
        add_info.addActionListener(e -> {
            main_cards.show(mainCardsContainer, "page2");
        });
        submit.addActionListener(e-> {
            for (int i=0; i<typists.length; i++){
                typist_data.put(typists[i], getTypistArrayList(typistPanelMap.get(typists[i])));
                String name = (String) typist_data.get(typists[i]).get(0);
                String symbol = (String) typist_data.get(typists[i]).get(1);

                if (name.equals("") && symbol.equals("")){
                    JOptionPane.showMessageDialog(null, "Please enter the name and symbol for all Typists");
                    return;
                }
            }
            frame.dispose();
            obj.typistStats = new HashMap<>();
            applyCustomisation(typist_data, typists, obj);
            printRace(typists, obj.configData, obj);
            startRaceLoop(obj);
        });

    }
    public static void applyCustomisation(HashMap<Typist, ArrayList<Object>> data, Typist[] typists, RaceAndTypistData obj){
        HashMap<Typist, ArrayList<Object>> typistsData = data;
        for (int i=0; i<typists.length; i++){
            ArrayList<Object> list = typistsData.get(typists[i]);

            double baseAccuracy = 0.75;

            String name = (String) list.get(0);
            char symbol = ((String) list.get(1)).charAt(0);
            String color = (String) list.get(2);
            String typingStyle = (String) list.get(3);
            String keyboardType = (String) list.get(4);

            boolean wrist_support = (boolean) list.get(5);
            boolean energy_drink = (boolean) list.get(6);
            boolean headphones = (boolean) list.get(7);

            typists[i] = new Typist(symbol, name, baseAccuracy);
            if (typingStyle.equals("Touch Typist")){
                typists[i].setAccuracy(baseAccuracy+0.1);
            }else if (typingStyle.equals("Hunt & Peck")){
                typists[i].setAccuracy(baseAccuracy+0.05);
            }else if (typingStyle.equals("Phone Thumbs")){
                typists[i].setAccuracy(baseAccuracy-0.05);
            }else{
                typists[i].setAccuracy(baseAccuracy-0.1);
            }

            typists[i].setColor(color);

            double baseSpeed = typists[i].getSpeed();
            double baseMistype = typists[i].getMistype_chance();

            if (keyboardType.equals("Mechanical")){
                typists[i].setSpeed(baseSpeed*2);
                typists[i].setMistype_chance(baseMistype*2);
            }else if (keyboardType.equals("Membrane")){
                typists[i].setSpeed(baseSpeed*1.5);
                typists[i].setMistype_chance(baseMistype*1.5);
            }else if (keyboardType.equals("Touchscreen")){
                typists[i].setSpeed(baseSpeed/1.5);
                typists[i].setMistype_chance(baseMistype/1.5);
            }else if (keyboardType.equals("Stenography")){
                typists[i].setSpeed(baseSpeed/2);
                typists[i].setMistype_chance(baseMistype/2);
            }

            if (wrist_support){
                typists[i].setWrist_support(wrist_support);
            }
            if (energy_drink){
                typists[i].setEnergy_drink(energy_drink);
            }
            if (headphones){
                typists[i].setMistype_chance(typists[i].getMistype_chance() - 0.1);
            }

            boolean nightshift = (boolean) obj.configData.get(5);
            if (nightshift){
                typists[i].setAccuracy(typists[i].getAccuracy() / 1.5);
            }
            boolean caffeine = (boolean) obj.configData.get(4);
            if (caffeine){
                typists[i].setCaffeineTurns(10);
            }

            TypistData stats = new TypistData();
            double oldAccuracy = typists[i].getAccuracy();
            stats.oldAccuracy = oldAccuracy;
            stats.allAccuracy.add(oldAccuracy);
            obj.typistStats.put(typists[i], stats);
        }
        obj.typist_array = typists;
    }
    public static String[] getTypistNameArray (int number){
        String[] typist_names = new String[number];
        for (int i=0; i<typist_names.length; i++){
            typist_names[i] = "Typist " + (i+1);
        }
        return typist_names;
    }
    public static JPanel getTypistPanel(){
        //Name, Symbol and Color
        JLabel typist_name = new JLabel("Name: ");
        JTextField name = new JTextField(15);
        JPanel nameContainer = new JPanel(new FlowLayout());
        nameContainer.add(typist_name);
        nameContainer.add(name);

        JLabel typist_symbol = new JLabel("Symbol: ");
        JTextField symbol = new JTextField(1);
        JPanel symbolContainer = new JPanel(new FlowLayout());
        symbolContainer.add(typist_symbol);
        symbolContainer.add(symbol);

        JLabel typist_color = new JLabel("Color: ");
        String[] colors = {"Red", "Blue", "Yellow", "Orange", "Pink", "Green"};
        JComboBox<String> color = new JComboBox<>(colors);
        JPanel colorContainer = new JPanel(new FlowLayout());
        colorContainer.add(typist_color);
        colorContainer.add(color);

        JPanel nsc_container = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        nsc_container.add(nameContainer);
        nsc_container.add(symbolContainer);
        nsc_container.add(colorContainer);

        //Keyboard Type
        String[] keyboard_types = {"Mechanical", "Membrane", "Touchscreen", "Stenography"};
        JComboBox<String> keyboard_type = new JComboBox<>(keyboard_types);
        JLabel keyboard_type_label = new JLabel("Keyboard Type: ");

        JPanel keyboardTypeContainer = new JPanel(new FlowLayout());
        keyboardTypeContainer.add(keyboard_type_label);
        keyboardTypeContainer.add(keyboard_type);

        //Typing style
        String[] typing_styles = {"Touch Typist", "Hunt & Peck", "Phone Thumbs", "Voice-To-Text"};
        JComboBox<String> typing_style = new JComboBox<>(typing_styles);
        JLabel typing_Style_label = new JLabel("Typing Style: ");

        JPanel typingStyleContainer = new JPanel(new FlowLayout());
        typingStyleContainer.add(typing_Style_label);
        typingStyleContainer.add(typing_style);

        //Accessories
        JPanel accessoriesContainer = new JPanel(new FlowLayout());
        JPanel optionsContainer = new JPanel(new FlowLayout());

        JLabel accessories_label = new JLabel("Accessories: ");
        JCheckBox wrist = new JCheckBox("Wrist Support");
        JCheckBox energy = new JCheckBox("Energy Drink");
        JCheckBox headphones = new JCheckBox("Noise Cancelling Headphones");

        optionsContainer.add(wrist);
        optionsContainer.add(energy);
        optionsContainer.add(headphones);
        accessoriesContainer.add(accessories_label);
        accessoriesContainer.add(optionsContainer);

        //Main panel
        JPanel main = new JPanel(new GridLayout(4,1));
        main.add(nsc_container);
        main.add(typingStyleContainer);
        main.add(keyboardTypeContainer);
        main.add(accessoriesContainer);

        return main;
    }
    //ArrayList Structure: Name, Symbol, Color, TypingStyle, KeyboardType, Accessories(3)
    public static ArrayList<Object> getTypistArrayList (JPanel panel){
        ArrayList<Object> list = new ArrayList<>();

        JPanel nsc_container = (JPanel) panel.getComponent(0);
        JPanel typingStyleContainer = (JPanel) panel.getComponent(1);
        JPanel keyboardTypeContainer = (JPanel) panel.getComponent(2);
        JPanel accessoriesContainer = (JPanel) panel.getComponent(3);

        //nsc containers and vars
        JPanel nameContainer = (JPanel) nsc_container.getComponent(0);
        JPanel symbolContainer = (JPanel) nsc_container.getComponent(1);
        JPanel colorContainer = (JPanel) nsc_container.getComponent(2);

        String name = ((JTextField) nameContainer.getComponent(1)).getText();
        String symbol = ((JTextField) symbolContainer.getComponent(1)).getText();
        String color = (String) ((JComboBox<String>) colorContainer.getComponent(1)).getSelectedItem();

        //Typing styles
        String typing_style = (String) ((JComboBox<String>) typingStyleContainer.getComponent(1)).getSelectedItem();

        //Keyboard Type
        String keyboard_type = (String) ((JComboBox<String>) keyboardTypeContainer.getComponent(1)).getSelectedItem();

        //Accessories
        JPanel optionsContainer = (JPanel) accessoriesContainer.getComponent(1);
        boolean wrist_support = ((JCheckBox) optionsContainer.getComponent(0)).isSelected();
        boolean energy_drink =  ((JCheckBox) optionsContainer.getComponent(1)).isSelected();
        boolean headphones =((JCheckBox) optionsContainer.getComponent(2)).isSelected();

        //ArrayList
        list.add(name);
        list.add(symbol);
        list.add(color);
        list.add(typing_style);
        list.add(keyboard_type);
        list.add(wrist_support);
        list.add(energy_drink);
        list.add(headphones);

        return list;
    }
    public static void printRace(Typist[] typists, ArrayList<Object> configData, RaceAndTypistData obj){
        HashMap<Typist, JPanel> map = new HashMap<>();
        for (int i=0; i<typists.length; i++){
            map.put(typists[i], getTypistRacePanel(typists[i], configData));
        }


        JFrame frame = new JFrame();
        frame.setLayout(new GridLayout(typists.length, 1));
        frame.setSize(500, 800);
        for (JPanel panel: map.values()){
            frame.add(panel);
        }
        frame.revalidate();
        frame.repaint();
        frame.setVisible(true);
        obj.frame = frame;
        obj.map = map;
    }
    public static void updateRace(JFrame raceFrame, HashMap<Typist, JPanel> map, RaceAndTypistData obj){

        for (Map.Entry<Typist, JPanel> entry: map.entrySet()){
            Typist typist = entry.getKey();
            JPanel panel = entry.getValue();

            String typist_color = typist.getColor();
            Color color = getColorObject(typist_color);
            int progress = typist.getProgress();

            JTextPane text = (JTextPane) panel.getComponent(1);

            if (progress >= text.getText().length()){
                if (!obj.hasFinished.get(typist)){
                    obj.finishedCount++;
                    obj.hasFinished.put(typist, true);
                    long endTime = System.currentTimeMillis();
                    obj.typistStats.get(typist).endTime = endTime;

                    obj.positions.put(typist, obj.nextPosition);
                    obj.nextPosition++;

                    typist.setFinished(true);
                }
                if (obj.winner == null){
                    obj.winner = typist;
                }
            }else {
                StyledDocument doc = text.getStyledDocument();
                SimpleAttributeSet attributeSet = new SimpleAttributeSet();
                StyleConstants.setBackground(attributeSet, color);

                doc.setCharacterAttributes(0, progress, attributeSet, false);

                SimpleAttributeSet cursorStyle = new SimpleAttributeSet();
                StyleConstants.setBackground(cursorStyle, Color.LIGHT_GRAY);

                doc.setCharacterAttributes(progress, 1, cursorStyle, false);
            }

            if (obj.finishedCount == obj.typist_array.length){
                obj.finished = true;
            }
        }
    }
    public static void startRaceLoop(RaceAndTypistData obj){
        obj.finished = false;
        obj.finishedCount = 0;
        obj.hasFinished = new HashMap<>();
        obj.positions = new HashMap<>();
        obj.nextPosition = 1;
        obj.winner = null;
        long startTime = System.currentTimeMillis();

        for (Typist typist: obj.typist_array){
            typist.resetToStart();

            obj.hasFinished.put(typist, false);
            TypistData stats = obj.typistStats.get(typist);
            stats.startTime = startTime;
        }

        new Timer(200, e -> {
            if (!obj.finished){
                for (Typist typist: obj.typist_array){
                    TypingRace.advanceTypistGUI(typist, (boolean) obj.configData.get(3), (boolean) obj.configData.get(4));
                }
                updateRace(obj.frame, obj.map, obj);
            } else {
                ((Timer) e.getSource()).stop();
                addToTypistStatsAfterRace(obj);
                gameOverUpdate(obj.frame, obj);
            }
        }).start();
    }
    public static JPanel getTypistRacePanel(Typist typist, ArrayList<Object> configData){
        String[] texts = {"Fast typing wins races and builds strong keyboard skills over time, helping you become more efficient and confident when working or competing in any typing challenge.",
        "Practice daily to improve your typing speed, accuracy, and overall confidence when using a keyboard, as consistent effort leads to noticeable progress and smoother performance in both casual and competitive typing scenarios.",
        "Consistent practice builds speed, accuracy, and confidence while developing long-term mastery of efficient typing skills, allowing you to handle complex tasks, reduce errors, and perform well under pressure in any typing race or real-world situation."};

        JPanel panel = new JPanel(new GridLayout(2, 1));
        JTextField name = new JTextField(typist.getName());
        name.setEditable(false);

        JTextPane text = new JTextPane();
        text.setPreferredSize(new Dimension(400, 100));
        text.setEditable(false);
        if ((int) configData.get(0) == 0){
            text.setText(texts[0]);
        }else if ((int) configData.get(0) == 1){
            text.setText(texts[1]);
        }else if ((int) configData.get(0) == 2){
            text.setText(texts[2]);
        }else if ((int) configData.get(0) == 3){
            text.setText((String) configData.get(1));
        }

        panel.add(name);
        panel.add(text);
        return panel;
    }
    public static Color getColorObject(String color){
        String color1 = color.toUpperCase();
        if (color1.equals("RED")){
            return Color.RED;
        }else if (color1.equals("BLUE")){
            return Color.BLUE;
        }else if (color1.equals("YELLOW")){
            return Color.YELLOW;
        }else if (color1.equals("ORANGE")){
            return Color.ORANGE;
        }else if (color1.equals("PINK")){
            return Color.PINK;
        }else{
            return Color.GREEN;
        }
    }
    public static JMenuBar getMenuBar(JFrame frame, RaceAndTypistData obj){
        JMenuBar menuBar = new JMenuBar();
        JMenuItem play_again = new JMenuItem("Play Again");
        menuBar.add(play_again);

        play_again.addActionListener(e -> {
            frame.dispose();
            addToTypistStats(obj);
            printRace(obj.typist_array, obj.configData, obj);
            startRaceLoop(obj);
        });
        return menuBar;
    }
    public static JPanel getWinnerPanel(Typist theTypist){
        Typist winner = theTypist;

        JPanel winner_panel = new JPanel();
        JTextField winner_text = new JTextField("Winner is " + winner.getName());
        winner_text.setEditable(false);
        winner_panel.add(winner_text);

        return winner_panel;
    }
    public static void gameOverUpdate(JFrame frame, RaceAndTypistData obj){
        frame.getContentPane().removeAll();
        frame.setLayout(new BorderLayout());

        //Menu
        JMenuBar menuBar = getMenuBar(frame, obj);
        JMenuItem statistics = new JMenuItem("| Statistics");
        JMenuItem comparisonView = new JMenuItem("| Comparison View");
        JMenuItem leaderboards = new JMenuItem("| Leaderboards");
        menuBar.add(statistics);
        menuBar.add(comparisonView);
        menuBar.add(leaderboards);

        //Winner Panel
        JPanel winner_panel = getWinnerPanel(obj.winner);

        //Statistics card - Typists stats after race
        String[] columns = {"Name", "WPM", "Accuracy %", "Burnout", "Change %"};
        DefaultTableModel model = new DefaultTableModel(columns, 0);

        for (Typist typist: obj.typist_array){
            TypistData statsObject = obj.typistStats.get(typist);
            double accuracy_change = Math.round((typist.getAccuracy() - statsObject.oldAccuracy) * 100.0) / 100.0;
            double WPM_rounded = Math.round(statsObject.WPM * 10.0) / 10.0;

            model.addRow(new Object[]{
                    typist.getName(),
                    WPM_rounded,
                    statsObject.accuracyPercentage,
                    statsObject.burnoutCount,
                    accuracy_change
            });
        }
        JTable table = new JTable(model);
        table.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(table);
        winner_panel.add(scrollPane);

        //Comparison View
        String[] metrics = {"Positions", "WPM", "Accuracy", "Burnouts"};
        JComboBox<String> metric_menu = new JComboBox<>(metrics);
        JLabel metric_label = new JLabel("Metric: ");

        JPanel metric_container = new JPanel(new FlowLayout());
        metric_container.add(metric_label);
        metric_container.add(metric_menu);

        JPanel typist_checkbox = new JPanel(new FlowLayout());
        HashMap<Typist, JCheckBox> checkBoxHashMap = new HashMap<>();
        for (Typist typist: obj.typist_array){
            JCheckBox temp = new JCheckBox(typist.getName());
            checkBoxHashMap.put(typist, temp);
            typist_checkbox.add(temp);
        }

        JButton submit = new JButton("Submit");

        JPanel mainComparisonPanel = new JPanel(new GridLayout(4, 1));
        mainComparisonPanel.add(metric_container);
        mainComparisonPanel.add(typist_checkbox);
        mainComparisonPanel.add(submit);


        // Leaderboard
        JTextArea leaderboard_text = new JTextArea("\nLeaderboards: \n\n");
        for (Typist typist: obj.typist_array){
            int points = obj.typistStats.get(typist).getPoints();
            typist.setPoints(points);
            boolean speedDemon = obj.typistStats.get(typist).hasSpeedDemon();
            boolean ironFingers = obj.typistStats.get(typist).hasIronFingers();
            if (speedDemon){
                typist.addToArrayList("Speed Demon");
            }
            if (ironFingers){
                typist.addToArrayList("Iron Fingers");
            }
        }
        for (int i=0; i<obj.typist_array.length - 1; i++){
            for (int j=0; j<obj.typist_array.length - 1 - i; j++){
                if (obj.typist_array[j].getPoints() < obj.typist_array[j+1].getPoints()){
                    Typist temp = obj.typist_array[j];
                    obj.typist_array[j] = obj.typist_array[j+1];
                    obj.typist_array[j+1] = temp;
                }
            }
        }

        for (int k=0; k<obj.typist_array.length; k++){
            String ranking = "";
            ranking = (k+1) + ". " + obj.typist_array[k].getName() + " - " + obj.typist_array[k].getPoints() + " points\n";
            leaderboard_text.append(ranking);
        }

        JTextArea titles = new JTextArea("Titles and Awards: \n\n");
        String speedDemonString = "Speed Demon  -  This title is awarded to those who win 3 times in a row\n ------ Held By ";
        String ironFingerString = "Iron Fingers -  This title is awarded to who have not burned out in 5 consecutive games\n ------ Held By ";
        boolean speedDemonExists = false;
        boolean ironFingersExists = false;
        for (Typist typist: obj.typist_array){
            if (typist.containsTitle("Speed Demon")){
                speedDemonExists = true;
                String whoHasTitle = typist.getName() + "------ ";
                speedDemonString = speedDemonString + whoHasTitle;
            }
            if (typist.containsTitle("Iron Fingers")){
                ironFingersExists = true;
                String whoHasTitle = typist.getName() + "------ ";
                ironFingerString = ironFingerString + whoHasTitle;
            }
        }
        if (!speedDemonExists){
            speedDemonString = speedDemonString + "No-one.";
        }
        if (!ironFingersExists){
            ironFingerString = ironFingerString + "No-one.";
        }
        speedDemonString = speedDemonString + "\n";
        ironFingerString = ironFingerString + "\n";
        titles.append(speedDemonString);
        titles.append(ironFingerString);

        JPanel mainLeaderboardPanel = new JPanel(new GridLayout(2, 1));
        mainLeaderboardPanel.add(leaderboard_text);
        mainLeaderboardPanel.add(titles);


        //Card Layout
        CardLayout main_cards = new CardLayout();
        JPanel main_cardContainer = new JPanel(main_cards);
        main_cardContainer.add(winner_panel, "winner_display");
        main_cardContainer.add(mainComparisonPanel, "comparison_view");
        main_cardContainer.add(mainLeaderboardPanel, "leaderboards");

        frame.add(menuBar, BorderLayout.NORTH);
        frame.add(main_cardContainer, BorderLayout.CENTER);

        frame.revalidate();
        frame.repaint();

        //Action listeners
        statistics.addActionListener(e -> {
            main_cards.show(main_cardContainer, "winner_display");
        });
        comparisonView.addActionListener(e -> {
            main_cards.show(main_cardContainer, "comparison_view");
        });
        leaderboards.addActionListener(e -> {
            main_cards.show(main_cardContainer, "leaderboards");
        });
        submit.addActionListener(e -> {
            boolean submitted = false;
            for (Map.Entry<Typist, JCheckBox> entry: checkBoxHashMap.entrySet()){
                Typist typist = entry.getKey();
                JCheckBox checkBox = entry.getValue();
                if (checkBox.isSelected()){
                    submitted = true;
                }
            }
            if (submitted) {
                JScrollPane newScrollPane = generateTable((String) metric_menu.getSelectedItem(), checkBoxHashMap, obj);
                mainComparisonPanel.removeAll();

                mainComparisonPanel.add(metric_container);
                mainComparisonPanel.add(typist_checkbox);
                mainComparisonPanel.add(submit);
                mainComparisonPanel.add(newScrollPane);

                mainComparisonPanel.revalidate();
                mainComparisonPanel.repaint();;
            }else{
                JOptionPane.showMessageDialog(null, "Please select a Typists/s");
                return;
            }
        });
    }
    public static void addToTypistStats(RaceAndTypistData obj){
        for (Typist typist: obj.typist_array){
            double oldAccuracy = typist.getAccuracy();
            obj.typistStats.get(typist).oldAccuracy = oldAccuracy;
            obj.typistStats.get(typist).allAccuracy.add(oldAccuracy);
        }
    }
    public static void addToTypistStatsAfterRace(RaceAndTypistData obj){
        for (Typist typist: obj.typist_array){
            TypistData stats = obj.typistStats.get(typist);

            //Update burnoutCount
            stats.burnoutCount = typist.getBurnoutCount();
            stats.allBurnoutCount.add(typist.getBurnoutCount());

            //Update accuracy percentage
            int correctCharacters = typist.getCorrectCharacterCount();
            int totalCharactersTyped = typist.getTotalCharacterTyped();
            int percentage = (int) (((double) correctCharacters / totalCharactersTyped) * 100);

            stats.accuracyPercentage = percentage;

            //Update WPM
            int passageLength = 0;

            if ((int) obj.configData.get(0) == 0){
                passageLength = 166;
            }else if ((int) obj.configData.get(0) == 1){
                passageLength = 224;
            }else if ((int) obj.configData.get(0) == 2){
                passageLength = 250;
            }else{
                String passage = (String) obj.configData.get(1);
                passageLength = passage.length();
            }

            long duration = stats.endTime - stats.startTime;
            double minutes = duration / 60000.0;
            double WPM = (passageLength / 5) / minutes;
            stats.WPM = WPM;
            stats.allWPM.add(WPM);

            //Update position;
            stats.position = obj.positions.get(typist);
            stats.allPositions.add(obj.positions.get(typist));
        }
    }
    public static JScrollPane generateTable(String metric, HashMap<Typist, JCheckBox> checkBoxHashMap, RaceAndTypistData obj){
        String[] columns = {"Name", metric};
        DefaultTableModel model = new DefaultTableModel(columns, 0);
        for (Typist typist: obj.typist_array){
            if (checkBoxHashMap.get(typist).isSelected()){
                model.addRow(new Object[]{
                        typist.getName(),
                        getStringFromMetric(metric, typist, obj)
                });
            }
        }

        JTable table = new JTable(model);
        table.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(table);
        return scrollPane;
    }
    public static String getStringFromMetric(String metric, Typist typist, RaceAndTypistData obj){
        TypistData data = obj.typistStats.get(typist);
        String result ="";
        if (metric.equals("Positions")){
            for (int i=0; i<data.allPositions.size(); i++){
                result = result + data.allPositions.get(i) + " | ";
            }
        }else if (metric.equals("WPM")){
            for (int j=0; j<data.allWPM.size(); j++){
                double WPM_rounded = Math.round(data.allWPM.get(j) * 10.0) / 10.0;
                result = result + WPM_rounded + " | ";
            }
        }else if (metric.equals("Accuracy")){
            for (int k=0; k<data.allAccuracy.size(); k++){
                double accuracy_rounded = Math.round(data.allAccuracy.get(k) * 100.0) / 100.0;
                result = result + accuracy_rounded + " | ";
            }
        }else{
            for (int l=0; l<data.allBurnoutCount.size(); l++){
                result = result + data.allBurnoutCount.get(l) + " | ";
            }
        }
        return result;
    }
}

