package GUI;

import javax.swing.*;
import javax.swing.text.NumberFormatter;
import java.awt.*;
import java.awt.event.*;
import java.text.NumberFormat;
import java.util.Hashtable;

public class Settings {

    JPanel pane = new JPanel(new GridBagLayout());

    public Settings(CardPool deck){
        int i = 0;
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.gridx = 0;
        gbc.gridy = i;

        pane.setSize(new Dimension(800, 500));
        pane.setBackground(new Color(240, 235, 219, 247));

        JPanel base = new JPanel();
        base.setLayout(new BoxLayout(base, BoxLayout.X_AXIS));
        base.setPreferredSize(new Dimension(720,50));

        JLabel text = new JLabel("Power Cards Enabled");
        text.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));

        JSlider rate = new JSlider(1, 99, (int)((1-deck.normalCardRate)*100));
        rate.setMaximumSize(new Dimension(200, 40));
        rate.addChangeListener(e -> {
            deck.normalCardRate = (double) ((100 - rate.getValue())/100);
        });
        Hashtable<Integer, JLabel> label = new Hashtable<>();
        label.put(1, new JLabel("0%"));
        label.put(99, new JLabel("100%"));
        rate.setLabelTable(label);
        rate.setPaintLabels(true);

        JToggleButton baseActive = new JToggleButton();
        formatToggle(baseActive);
        baseActive.setSelected(true);
        baseActive.addChangeListener(e -> {
            deck.pcEnabled = baseActive.isSelected();
            rate.setEnabled(baseActive.isSelected());
        });

        base.add(rate);
        base.add(Box.createHorizontalStrut(5));
        base.add(baseActive);
        base.add(Box.createHorizontalStrut(5));
        base.add(text);
        base.setOpaque(false);

        pane.add(base, gbc);
        gbc.gridy = ++i;

        for(CardPool.Deck d : deck.cards){
            Rate type = new Rate(d);
            pane.add(type.panel, gbc);
            baseActive.addChangeListener(e->{
                type.toggle.setEnabled(baseActive.isSelected());
            });
            gbc.gridy = ++i;
        }

        JButton exit = new JButton("Save");
        exit.addActionListener(e->{
            pane.setVisible(false);
            deck.updateTotalPower();
        });
        exit.setAlignmentX(Component.CENTER_ALIGNMENT);
        exit.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));

        pane.add(exit, gbc);
        pane.setVisible(false);

        pane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pane.requestFocusInWindow();
            }
        });
    }

    static class Rate{
        JToggleButton toggle;
        JFormattedTextField field;
        JPanel panel = new JPanel();

        public Rate(CardPool.Deck deck){
            panel.setPreferredSize(new Dimension(720,50));
            panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));

            JLabel name = new JLabel(deck.name);
            name.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));
            name.setToolTipText(deck.hint);

            NumberFormat format = NumberFormat.getIntegerInstance();
            NumberFormatter formatter = new NumberFormatter(format);
            formatter.setValueClass(Integer.class);
            formatter.setMinimum(0);
            formatter.setAllowsInvalid(false);

            field = new JFormattedTextField(formatter);
            field.setPreferredSize(new Dimension(50,35));
            field.setMaximumSize(new Dimension(50,35));
            field.setHorizontalAlignment(SwingConstants.CENTER);
            field.setValue(deck.weight);
            field.setColumns(1);

            field.addPropertyChangeListener("value", evt -> {
                deck.weight = ((Number) (field.getValue())).intValue();
            });

            JButton[] v = new JButton[4];
            int x = 0;
            for(int i : new int[]{-10, -1, 1, 10}){
                v[x] = new JButton("%+d".formatted(i));
                v[x].setFocusable(false);
                v[x].setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 12));
                v[x++].addActionListener(e->{
                    deck.weight += i;
                    if(deck.weight <= 0) deck.weight = 1;
                    field.setText(Integer.toString(deck.weight));
                });
            }

            toggle = new JToggleButton();
            formatToggle(toggle);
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
            panel.add(v[1]);
            panel.add(field);
            panel.add(v[2]);
            panel.add(v[3]);
            panel.add(Box.createHorizontalStrut(5));
            panel.add(name);
            panel.setOpaque(false);
        }
    }

    static void formatToggle(JToggleButton btn){
        btn.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, 24));
        btn.setMaximumSize(new Dimension(50, 40));
        btn.setPreferredSize(new Dimension(50, 40));
        btn.setFocusable(false);
        btn.addChangeListener(e -> {
            if(!btn.isEnabled()){
                btn.setBackground(Color.gray);
                btn.setForeground(Color.gray);
            }else{
                btn.setForeground(Color.black);
                if(btn.isSelected()){
                    btn.setText("ON");
                    btn.setBorder(BorderFactory.createLoweredBevelBorder());
                    btn.setBackground(new Color(1, 111, 194));
                    btn.setOpaque(true);
                }else{
                    btn.setText("OFF");
                    btn.setBorder(BorderFactory.createRaisedBevelBorder());
                    btn.setBackground(new Color(251, 113, 0));
                }
            }
        });
    }

}
