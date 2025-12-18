package GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static GUI.AssetManager.*;

public class Tutorial {

    JPanel pane = new AssetManager.CustomWindow();
    int curr = 0;

    JLabel ind = new JLabel();
    JButton next, prev;
    CardLayout pages = new CardLayout();
    JPanel pageHolder = new JPanel(pages);
    JButton buttonExitTutorial = new JButton("X");

    String[][] haiku = {
            {"Each turn, both pupils", "Play a card to play. Secret.", "Quiet. Like a Ninja."},
            {"The peaceful water,", "Brings its soothing harmony,", "and defeats fire."},
            {"The white frigid snow,", "Brings with it the winter's chill,", "and freezes water."},
            {"Furious fire,", "Brings its mighty scorching heat,", "And will melt the snow."},
            {"When cards are the same,", "The math is not yet over.", "Highest number wins."},
            {"Much like the Forest,", "There are two paths you can walk,", "To reach victory."},
            {"The first way to win:", "Have three cards of the same type,", "In different colors."},
            {"The second path is:", "To have one of each card type,", "In different colors."},
            {"If you should forget,", "Visit me here once again,", "And all will be clear."},
            {"Greater cards bear strengths,", "To shift the tide of battle,", "And be the Victor."},
            {"Tilt the numbers' scale,", "Raise or lower what is played,", "The tide can reverse."},
            {"Elements may shift,", "Or halt a hand's advancement.", "Surprise guides the way."},
            {"Cards may drift away,", "Taken by unseen fingers,", "Fortune's whim is played."}
    };

    ImageIcon[][] images = {
            {getImage("t01", 500, 340)},
            {getImage("t02", 500, 340)},
            {getImage("t03", 500, 340)},
            {getImage("t04", 500, 340)},
            {getImage("t05", 500, 340)},
            {getImage("t06", 500, 340)},
            {getImage("t07", 500, 340)},
            {getImage("t08", 500, 340)},
            {getImage("t09", 500, 340)},
            {getImage("t10", 500, 340)},
            {getImage("t11", 500, 340)},
            {getImage("t12", 500, 340)},
            {getImage("t13", 500, 340)}
    };

    public Tutorial(){
        pane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pane.requestFocusInWindow();
            }
        });

        buttonExitTutorial.setFocusable(false);
        styleButton(getGameFont("Pop"), 24, buttonExitTutorial);
        resizeButton(new Dimension(40, 40), buttonExitTutorial);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = gbc.gridy = 0;
        gbc.weighty = 1;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.insets = new Insets(5,5,5,5);

        for(int x=0; x<haiku.length; x++){
            JPanel slide = new JPanel(new GridBagLayout());
            slide.setOpaque(false);
            gbc.gridy = 0;
            for(String line : haiku[x]){
                JLabel l = new JLabel(line);
                stylized(l);
                slide.add(l, gbc);
                gbc.gridy++;
            }
            JPanel contentBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
            contentBox.setPreferredSize(new Dimension(500, 340));
            slide.add(contentBox, gbc);
            contentBox.setBackground(Color.orange);
            for(ImageIcon img: images[x]){
                JLabel imgh = new JLabel(img);
                imgh.setHorizontalAlignment(SwingConstants.CENTER);
                contentBox.add(imgh);
            }

            pageHolder.add(slide, Integer.toString(x));
        }
        pageHolder.setOpaque(false);

        gbc.gridy = 0;

        JPanel navigation = new JPanel(new GridBagLayout());
            navigation.setOpaque(false);
            prev = new JButton("<");
                prev.setFocusable(false);
                prev.setEnabled(false);
                prev.addActionListener(e -> update(Math.max(0, --curr)));
        navigation.add(prev, gbc);  gbc.gridx++;

            stylized(ind);
            ind.setPreferredSize(new Dimension(75, 40));
            ind.setHorizontalAlignment(SwingConstants.CENTER);
            ind.setBorder(new RoundedBorder(Color.black, 2, 0.7));
        navigation.add(ind, gbc);   gbc.gridx++;

            next = new JButton(">");
                next.setFocusable(false);
                next.addActionListener(e -> update(Math.min(++curr, haiku.length)));
        navigation.add(next, gbc);

        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;

        styleButton(getGameFont("UI"), 24, prev, next);
        resizeButton(new Dimension(40, 40), prev, next);
        pane.add(buttonExitTutorial, gbc);

        gbc.insets = new Insets(20, 10, 0, 10);
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.weightx = 1;
        pane.add(pageHolder, gbc);

        gbc.insets = new Insets(0, 10, 20, 10);
        gbc.gridy++;
        gbc.anchor = GridBagConstraints.NORTH;
        pane.add(navigation, gbc);
    }

    public void update(int x){
        curr = x;
        ind.setText("%d/%d".formatted(curr + 1, haiku.length));
        pages.show(pageHolder, Integer.toString(curr));
        prev.setEnabled(curr != 0);
        next.setEnabled(curr != haiku.length-1);
    }

    private void stylized(JLabel txt){
        txt.setFont(getGameFont("UI").deriveFont(Font.PLAIN, 24));
        txt.setHorizontalTextPosition(SwingConstants.CENTER);
        txt.setOpaque(false);
    }

}
