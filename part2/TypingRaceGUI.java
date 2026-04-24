
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

public class TypingRaceGUI{
    public static void main(String[] args){
        List<Object> configData = raceConfig();

    }
    public static List<Object> raceConfig(){
        List<Object> raceData = new ArrayList<>();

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
            raceData.add(typistMenu.getSelectedIndex());
            raceData.add(autocorrect.isSelected());
            raceData.add(caffeine.isSelected());
            raceData.add(nightshift.isSelected());
            frame.dispose();
        });
        return raceData;
    }
}

