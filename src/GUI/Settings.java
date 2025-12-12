package GUI;

import javax.swing.*;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.text.NumberFormat;
import java.text.ParseException;
import java.util.*;

import static GUI.UIManager.resizeButton;
import static GUI.UIManager.styleButton;

public class Settings {
    JPanel window = new UIManager.CustomWindow(new Dimension(1000, 700));
    JButton buttonSave;

    public Settings(CardPool deck){
        JPanel pane = new JPanel(new GridBagLayout());
            pane.setOpaque(false);
            pane.setSize(1000, 700);

        GridBagConstraints gbc = new GridBagConstraints();
            gbc.anchor = GridBagConstraints.CENTER;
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
                basicCardOptions.add(slider);
                basicCardOptions.add(Box.createHorizontalStrut(5));

                JToggleButton toggle = new JToggleButton();
                    resizeButton(new Dimension(40, 40), toggle);
                    styleButton(UIManager.basic, 24, new Color(0, 111, 194), new Color(5, 84, 153), toggle);
                    toggle.setSelected(true);
                    toggle.addChangeListener(e -> {
                        deck.pcEnabled = toggle.isSelected();
                        slider.setEnabled(toggle.isSelected());
                    });
            basicCardOptions.add(toggle);
            basicCardOptions.add(Box.createHorizontalStrut(5));

            JLabel basicCardLabel = new JLabel("Power Cards Enabled");
                basicCardLabel.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));
            basicCardOptions.add(basicCardLabel);
        pane.add(basicCardOptions, gbc); gbc.gridy++;

        for(CardPool.Deck d : deck.cards){
            PowerCardSettings pcVariant = new PowerCardSettings(d);
            pane.add(pcVariant.panel, gbc);
            toggle.addChangeListener(e-> pcVariant.toggle.setEnabled(toggle.isSelected()));
            gbc.gridy++;
        }

        buttonSave = new JButton("Save");
            styleButton(UIManager.basic, 24, new Color(2, 128, 204), new Color(5, 84, 153), buttonSave);
            resizeButton(new Dimension(80, 40), buttonSave);
            buttonSave.addActionListener(e-> deck.updateTotalPower());

        gbc.insets = new Insets(20, 20, 0, 20);
        window.add(pane, gbc); gbc.gridy++;
        gbc.insets.top = 0; gbc.insets.bottom = 20;
        window.add(buttonSave, gbc);

    }

    static class PowerCardSettings {
        JToggleButton toggle;
        JFormattedTextField field;
        JPanel panel = new JPanel();

        public PowerCardSettings(CardPool.Deck deck){
            panel.setPreferredSize(new Dimension(720,50));
            panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

            JLabel name = new JLabel(deck.name);
                name.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));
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
                field.setPreferredSize(new Dimension(50,35));
                field.setMaximumSize(new Dimension(50,35));
                field.setHorizontalAlignment(SwingConstants.CENTER);
                field.setValue(deck.weight);
                field.setFont(UIManager.basic.deriveFont(Font.PLAIN, 18));
                field.setColumns(1);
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
            styleButton(UIManager.basic, 18, v);
            resizeButton(new Dimension(40, 25), v);

            toggle = new JToggleButton();
            resizeButton(new Dimension(40, 40), toggle);
            styleButton(UIManager.basic, 24, new Color(0, 111, 194), new Color(5, 84, 153), toggle);
            toggle.addChangeListener(e -> {
                deck.isActive = (toggle.isEnabled() && toggle.isSelected());
                field.setEnabled(toggle.isEnabled() && toggle.isSelected());
                for(JButton b : v){
                    b.setEnabled(toggle.isEnabled() && toggle.isSelected());
                }
                name.setForeground(toggle.isEnabled()? Color.BLACK: Color.gray);
            });
            toggle.setSelected(deck.isActive);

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
