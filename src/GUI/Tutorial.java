package GUI;

import GUI.Behaviors.AssetManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import static GUI.Behaviors.AssetManager.*;

public class Tutorial {

    JPanel pane = new AssetManager.CustomWindow();

    // counter/tracker of current page being displayed
    int currPage = 0;

    // components for navigation of Tutorial
    JLabel ind = new JLabel();
    JButton next, prev;

    // holds the pages of our Tutorials
    CardLayout pages = new CardLayout();
    JPanel pageHolder = new JPanel(pages);

    // closes the Tutorial Panel
    JButton buttonExitTutorial = new JButton("X");

    // Flavor text basically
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

    ImageIcon[] images = {
            GetImage("t01", 500, 340),
            GetImage("t02", 500, 340),
            GetImage("t03", 500, 340),
            GetImage("t04", 500, 340),
            GetImage("t05", 500, 340),
            GetImage("t06", 500, 340),
            GetImage("t07", 500, 340),
            GetImage("t08", 500, 340),
            GetImage("t09", 500, 340),
            GetImage("t10", 500, 340),
            GetImage("t11", 500, 340),
            GetImage("t12", 500, 340),
            GetImage("t13", 500, 340)
    };

    public Tutorial(){
        // Basically just to make sure that clicking on our pane deselects from our last interacted object
        pane.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                pane.requestFocusInWindow();
            }
        });

        buttonExitTutorial.setFocusable(false);
        styleButton(getGameFont("Pop"), 24, buttonExitTutorial);
        resizeButton(new Dimension(40, 40), buttonExitTutorial);

        // to control placement of our components
        GridBagConstraints gbc = new GridBagConstraints();
            gbc.gridx = gbc.gridy = 0;
            gbc.weighty = 1;
            gbc.anchor = GridBagConstraints.CENTER;
            gbc.insets = new Insets(5,5,5,5);

        // creating our pages, starting with laying out text
        for(int x=0; x<haiku.length; x++){
            // creating a new page each iteration
            JPanel page = new JPanel(new GridBagLayout());
                page.setOpaque(false);
                gbc.gridy = 0;

            // text
            for(String line : haiku[x]){
                JLabel l = new JLabel(line);
                stylized(l);
                page.add(l, gbc);
                gbc.gridy++;
            }

            // accompanying image
            JPanel contentBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
                contentBox.setPreferredSize(new Dimension(500, 340));
                contentBox.setBackground(Color.orange);
                JLabel imgh = new JLabel(images[x]);
                    imgh.setHorizontalAlignment(SwingConstants.CENTER);
                contentBox.add(imgh);
            page.add(contentBox, gbc);

            // adding page to our pages
            pageHolder.add(page, Integer.toString(x));
        }
        // ensures that its transparent
        pageHolder.setOpaque(false);

        // reset layout positions
        gbc.gridy = 0;

        // basically just creating our navigator for Tutorial
        // go to previous page
        JPanel navigation = new JPanel(new GridBagLayout());
            navigation.setOpaque(false);
            prev = new JButton("<");
                prev.setFocusable(false);
                prev.setEnabled(false);
                prev.addActionListener(e -> Traverse(Math.max(0, --currPage)));
        navigation.add(prev, gbc);  gbc.gridx++;

        // slay
            stylized(ind);
            ind.setPreferredSize(new Dimension(75, 40));
            ind.setHorizontalAlignment(SwingConstants.CENTER);
            ind.setBorder(new RoundedBorder(Color.black, 2, 0.7));
        navigation.add(ind, gbc);   gbc.gridx++;

        // go to next page
            next = new JButton(">");
                next.setFocusable(false);
                next.addActionListener(e -> Traverse(Math.min(++currPage, haiku.length)));
        navigation.add(next, gbc);

        // customizing our initial placements
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = gbc.gridy = 0;
        gbc.weightx = 0;
        gbc.anchor = GridBagConstraints.NORTHEAST;

        // customizing our buttons
        styleButton(getGameFont("UI"), 24, prev, next);
        resizeButton(new Dimension(40, 40), prev, next);

        // then the following is just a repeat of adding component with placement settings
        // then modifying the placement settings which the next added component will be placed with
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

    // basically just controls which page to display after being called
    public void Traverse(int pageNum){
        currPage = pageNum;
        ind.setText("%d/%d".formatted(currPage + 1, haiku.length));
        pages.show(pageHolder, Integer.toString(currPage));

        // disables if page cannot go backward/forward anymore
        prev.setEnabled(currPage != 0);
        next.setEnabled(currPage != haiku.length-1);
    }

    // slay
    private void stylized(JLabel txt){
        txt.setFont(getGameFont("UI").deriveFont(Font.PLAIN, 24));
        txt.setHorizontalTextPosition(SwingConstants.CENTER);
        txt.setOpaque(false);
    }

}
