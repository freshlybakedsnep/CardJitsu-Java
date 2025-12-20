package GUI;

import GUI.CardVariants.InteractiveCard;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import static GUI.Behaviors.AssetManager.*;

public class PlayerField{
    // GUI components
    public JPanel field, scorer, cards;
    public JLabel name, cardAffected, handAffected;
    public JButton start, lock;

    // creates components required for gameplay
    public Stack[] scoreStack = new Stack[3];
    public InteractiveCard[] playerCards = new InteractiveCard[5];
    public InteractiveCard cardPreview = new InteractiveCard(2.5);

    // tldr: this just simply creates the GUI elements
    public PlayerField(FlowLayout orientation){
        field = new JPanel(new BorderLayout());
            field.setOpaque(false);
            field.setPreferredSize(new Dimension(630, 720));

        JPanel areas = new JPanel(new GridBagLayout());
            areas.setOpaque(false);
            GridBagConstraints gbc = new GridBagConstraints();
                gbc.gridx = gbc.gridy = 0;
                gbc.anchor = GridBagConstraints.PAGE_END;

            JPanel previewGroup = new JPanel(new GridBagLayout());
                previewGroup.setOpaque(false);
                GridBagConstraints ig = new GridBagConstraints();
                    ig.gridx = ig.gridy = 0; ig.anchor = GridBagConstraints.CENTER;

                lock = new JButton("Lock Card");
                cardAffected = new JLabel();
                    cardAffected.setPreferredSize(new Dimension(195, 90));
                    cardAffected.setHorizontalTextPosition(SwingConstants.CENTER);
                    cardAffected.setHorizontalAlignment(SwingConstants.CENTER);
                    cardAffected.setOpaque(false);

                previewGroup.add(lock, ig);
                previewGroup.add(cardAffected, ig);
                ig.gridy++;
                ig.insets = new Insets(0,0,40,0);
                previewGroup.add(cardPreview.cardContainer, ig);

            areas.add(previewGroup, gbc); gbc.gridy++;
            gbc.anchor = GridBagConstraints.WEST;

            name = new JLabel();
                name.setFont(getGameFont("Pop").deriveFont(Font.PLAIN, 16));
                name.setForeground(Color.BLACK);
                name.setBackground(Color.yellow);
                name.setHorizontalTextPosition(SwingConstants.LEADING);
                name.setPreferredSize(new Dimension(600, 40));

            areas.add(name, gbc); gbc.gridy++;

            JPanel handSection = new JPanel(new FlowLayout());
                handSection.setPreferredSize(new Dimension(600, 180));
                handSection.setBackground(Color.pink);

                JLayeredPane cardLayers = new JLayeredPane();
                    cardLayers.setOpaque(false);
                    cardLayers.setPreferredSize(new Dimension(420, 180));
                        cards = new JPanel(new GridLayout(1, 5, 4, 0));
                        cards.setBounds(0, 0, 410, 88);
                        cards.setOpaque(false);

                        handAffected = new JLabel();
                            handAffected.setPreferredSize(new Dimension(90, 200));
                            handAffected.setVerticalTextPosition(SwingConstants.TOP);
                            handAffected.setVerticalAlignment(SwingConstants.TOP);

                        for(int x=0; x<5; x++){
                            playerCards[x] = new InteractiveCard(1);
                            cards.add(playerCards[x].cardContainer);
                        }
                    cardLayers.add(cards, Integer.valueOf(0));

                    JPanel startBox = new JPanel();
                        startBox.setLayout(new OverlayLayout(startBox));
                        startBox.setBounds(0,0,410, 88);
                        startBox.setOpaque(false);
                            start = new JButton("Start Turn");
                            start.setAlignmentX(0.5f);
                            start.setAlignmentY(0.5f);
                        startBox.add(start);
                    cardLayers.add(startBox, Integer.valueOf(1));

                if(orientation.getAlignment() == FlowLayout.LEFT){
                    handSection.add(cardLayers);
                    handSection.add(handAffected);
                }else{
                    handSection.add(handAffected);
                    handSection.add(cardLayers);
                }
            areas.add(handSection, gbc);

        field.add(areas, BorderLayout.PAGE_END);

        styleButton(getGameFont("UI"), 24, lock, start);
        resizeButton(new Dimension(120, 40), lock, start);

        scorer = new JPanel();
            scorer.setPreferredSize(new Dimension(450, 600));
            scorer.setBorder(new EmptyBorder(25,0,0,0));

        for(int x=0; x<3; x++){
            scoreStack[x] = new Stack();
            scorer.add(scoreStack[x].container);
        }
    }

    // static class for GUI version of score tracker, for each element
    public static class Stack{
        JLayeredPane container;
        // to mimic the scorecard being stacked
        int depth;

        public Stack(){
            container = new JLayeredPane();
            container.setPreferredSize(new Dimension(75, 720));
        }

        public void add(Player.ScoreCard card){
            card.sc.setBounds(0, 25*depth, 75, 75);
            container.add(card.sc, Integer.valueOf(depth));
            depth++;
        }
    }
}