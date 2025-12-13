package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

import static GUI.AssetManager.resizeButton;
import static GUI.AssetManager.styleButton;

public class PlayerField{
    JPanel field, scorer, cards;
    JLabel name, pcIndicator, inflicted;
    JButton start, lock;

    Stack[] scoreStack = new Stack[3];
    InteractiveCard[] playerCards = new InteractiveCard[5];
    InteractiveCard previewCard = new InteractiveCard(2.5);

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
                pcIndicator = new JLabel();
                    pcIndicator.setPreferredSize(new Dimension(195, 90));
                    pcIndicator.setHorizontalTextPosition(SwingConstants.CENTER);
                    pcIndicator.setHorizontalAlignment(SwingConstants.CENTER);
                    pcIndicator.setOpaque(false);

                previewGroup.add(lock, ig);
                previewGroup.add(pcIndicator, ig);
                ig.gridy++;
                ig.insets = new Insets(0,0,40,0);
                previewGroup.add(previewCard.cardContainer, ig);

            areas.add(previewGroup, gbc); gbc.gridy++;

            name = new JLabel();
                name.setFont(AssetManager.fun.deriveFont(Font.PLAIN, 16));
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

                        inflicted = new JLabel();
                            inflicted.setPreferredSize(new Dimension(90, 200));
                            inflicted.setVerticalTextPosition(SwingConstants.TOP);
                            inflicted.setVerticalAlignment(SwingConstants.TOP);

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
                    handSection.add(inflicted);
                }else{
                    handSection.add(inflicted);
                    handSection.add(cardLayers);
                }
            areas.add(handSection, gbc);

        field.add(areas, BorderLayout.PAGE_END);

        styleButton(AssetManager.basic, 24, lock, start);
        resizeButton(new Dimension(120, 40), lock, start);

        scorer = new JPanel();
            scorer.setPreferredSize(new Dimension(450, 600));
            scorer.setBorder(new EmptyBorder(25,0,0,0));

        for(int x=0; x<3; x++){
            scoreStack[x] = new Stack();
            scorer.add(scoreStack[x].container);
        }
    }

    static class Stack{
        JLayeredPane container;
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