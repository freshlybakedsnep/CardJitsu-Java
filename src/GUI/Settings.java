package GUI;

import GUI.Behaviors.AssetManager;
import GUI.Behaviors.CardPool;

import javax.swing.*;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;

import static GUI.Behaviors.AssetManager.*;

public class Settings {
    JPanel window = new AssetManager.CustomWindow();

    // saves the changes made and 'closes' the panel
    JButton buttonSave;

    // creating GUI components and alignments
    public Settings(CardPool deck){
        JPanel pane = new JPanel(new GridBagLayout());
            pane.setOpaque(false);

        // control placements of components
        GridBagConstraints gbc = new GridBagConstraints();
            gbc.anchor = GridBagConstraints.WEST;
            gbc.gridx = gbc.gridy = 0;
            gbc.insets = new Insets(5, 0, 2, 0);

            JPanel basicCardOptions = new JPanel();
                basicCardOptions.setLayout(new BoxLayout(basicCardOptions, BoxLayout.X_AXIS));
                basicCardOptions.setPreferredSize(new Dimension(720,50));
                basicCardOptions.setOpaque(false);

                JSlider slider = new JSlider(1, 99, (int)((1-deck.normalCardRate)*100));
                    slider.setMaximumSize(new Dimension(200, 40));
                    slider.addChangeListener(e -> deck.normalCardRate = 1- (double) (slider.getValue()) /100);
                        Hashtable<Integer, JLabel> label = new Hashtable<>();
                            label.put(1, new JLabel("0%"));
                            label.put(99, new JLabel("100%"));
                    slider.setLabelTable(label);
                    slider.setPaintLabels(true);

                JToggleButton toggle = new JToggleButton();
                    resizeButton(new Dimension(40, 40), toggle);
                    styleButton(getGameFont("UI"), 24, new Color(0, 111, 194), new Color(5, 84, 153), toggle);
                    toggle.setSelected(true);
                    toggle.addChangeListener(e -> {
                        deck.pcEnabled = toggle.isSelected();
                        slider.setEnabled(toggle.isSelected());
                    });

            JLabel basicCardLabel = new JLabel("Power Cards Enabled");
                basicCardLabel.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));

            basicCardOptions.add(basicCardLabel);
            basicCardOptions.add(Box.createHorizontalStrut(5));
            basicCardOptions.add(toggle);
            basicCardOptions.add(Box.createHorizontalStrut(5));
            basicCardOptions.add(slider);

        pane.add(basicCardOptions, gbc); gbc.gridy++;

        for(CardPool.Deck d : deck.cards){
            PowerCardSettings pcVariant = new PowerCardSettings(d);
            pane.add(pcVariant.panel, gbc);
            toggle.addChangeListener(e-> pcVariant.toggle.setEnabled(toggle.isSelected()));
            gbc.gridy++;
        }

        buttonSave = new JButton("Save");
            styleButton(getGameFont("UI"), 24, new Color(2, 128, 204), new Color(5, 84, 153), buttonSave);
            resizeButton(new Dimension(80, 40), buttonSave);
            buttonSave.addActionListener(e-> deck.UpdateTotalPower());

        gbc.insets = new Insets(20, 20, 0, 20);
        window.add(pane, gbc); gbc.gridy++;
        gbc.insets.top = 0; gbc.insets.bottom = 20; gbc.anchor = GridBagConstraints.CENTER;
        window.add(buttonSave, gbc);
    }

    // a strip for each power card variant
    private static class PowerCardSettings {
        JPanel panel = new JPanel();

        // whether the variant is active in gameplay
        JToggleButton toggle;

        // the weight
        JFormattedTextField field;

        public PowerCardSettings(CardPool.Deck deck){
            panel.setPreferredSize(new Dimension(720, 40));
            panel.setLayout(new BoxLayout(panel, BoxLayout.LINE_AXIS));

            JLabel name = new JLabel(deck.name);
                name.setFont(getGameFont("Modern").deriveFont(Font.PLAIN, 24));
                name.setForeground(new Color(247, 252, 254));
                name.setToolTipText(deck.hint);

            NumberFormat format = NumberFormat.getIntegerInstance();
            NumberFormatter formatter = new NumberFormatter(format){
                @Override
                public Object stringToValue(String text) throws ParseException {
                    return super.stringToValue(text.replace("%", ""));
                }
                @Override
                public String valueToString(Object value) throws ParseException {
                    return super.valueToString(value) + "%";
                }
            };
                formatter.setValueClass(Integer.class);
                formatter.setMinimum(0);
                formatter.setMaximum(999);
                formatter.setAllowsInvalid(false);

            field = new JFormattedTextField(formatter);
                field.setHorizontalAlignment(SwingConstants.RIGHT);
                field.setPreferredSize(new Dimension(50, 35));
                field.setMaximumSize(new Dimension(50, 35));
                field.setValue(deck.weight);
                field.setColumns(1);
                field.setBorder(new RoundedBorder(Color.black, 2, 0.7));
                field.setFont(getGameFont("UI").deriveFont(Font.PLAIN, 18));
                field.setDisabledTextColor(new Color(1, 77, 126));
                field.setForeground(new Color(0, 204, 0));
                field.setBackground(new Color(0, 82, 155));
                field.addPropertyChangeListener("value", evt -> deck.weight = ((Number) (field.getValue())).intValue());

            JButton[] v = new JButton[2];
            int[] vals = {-1, 1};
            for(int x = 0; x < vals.length; x++){
                int i = vals[x];
                v[x] = new JButton("%+d".formatted(Integer.signum(i)).substring(0,1));
                v[x].addActionListener(e->{
                    deck.weight = Math.min(Math.max(1, deck.weight + i), 999);
                    field.setText(Integer.toString(deck.weight));
                });
            }
            styleButton(getGameFont("UI"), 18, v);
            resizeButton(new Dimension(40, 25), v);

            toggle = new JToggleButton();
            resizeButton(new Dimension(40, 40), toggle);
            styleButton(getGameFont("UI"), 24, new Color(0, 111, 194), new Color(5, 84, 153), toggle);
            toggle.addChangeListener(e -> {
                deck.isActive = (toggle.isEnabled() && toggle.isSelected());
                field.setEnabled(deck.isActive);
                for(JButton b : v){
                    b.setEnabled(deck.isActive);
                }
            });
            toggle.setSelected(deck.isActive);

            panel.add(Box.createHorizontalStrut(125));
            panel.add(toggle);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(v[0]);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(field);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(v[1]);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(name);
            panel.setOpaque(false);
        }
    }
}
