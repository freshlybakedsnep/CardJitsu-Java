package GUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PlayerField{
    JPanel field, scorer, previewGroup, cards;
    JLabel name, powerEffect, inflicted;
    JButton start, lock;

    Stack[] scoreStack = new Stack[3];
    InteractiveCard[] playerCards = new InteractiveCard[5];
    InteractiveCard previewCard = new InteractiveCard(2.5);;

    public PlayerField(FlowLayout orientation){
        field = new JPanel(new BorderLayout());
            field.setBorder(new EmptyBorder(0,0,0,0));
            field.setOpaque(false);

        JPanel areas = new JPanel();
            areas.setLayout(new BoxLayout(areas, BoxLayout.Y_AXIS));
            areas.setOpaque(false);

        JPanel handArea = new JPanel();
            handArea.setLayout(new BoxLayout(handArea, BoxLayout.Y_AXIS));
            handArea.setBorder(new EmptyBorder(5,20,5,20));
            handArea.setPreferredSize(new Dimension(600, 200));

            JPanel nameArea = new JPanel();
                nameArea.setLayout(orientation);
                nameArea.setBackground(Color.orange);
                    name = new JLabel();
                        name.setFont(Assets.fun.deriveFont(Font.PLAIN, 16));
                        name.setForeground(Color.BLACK);
                nameArea.add(name);
            handArea.add(nameArea);

            JPanel cardsArea = new JPanel();
                cardsArea.setBorder(new EmptyBorder(5,5,5,5));
                cardsArea.setBackground(Color.pink);
                cardsArea.setLayout(orientation);
            handArea.add(cardsArea);

            JLayeredPane cardLayers = new JLayeredPane();
                cardLayers.setPreferredSize(new Dimension(420, 200));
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
                            start.setFont(Assets.basic.deriveFont(Font.PLAIN, 16));
                            start.setAlignmentX(0.5f);
                            start.setAlignmentY(0.5f);
                            start.setFocusable(false);
                    startBox.add(start);
                cardLayers.add(startBox, Integer.valueOf(1));

        previewGroup = new JPanel();
            previewGroup.setLayout(new BoxLayout(previewGroup, BoxLayout.X_AXIS));
            previewGroup.setBorder(new EmptyBorder(0,0,40,0));
            previewGroup.setOpaque(false);

            powerEffect = new JLabel();
                powerEffect.setPreferredSize(new Dimension(135, 90));
                powerEffect.setAlignmentY(Component.TOP_ALIGNMENT);
                powerEffect.setAlignmentX(Component.CENTER_ALIGNMENT);
                powerEffect.setHorizontalTextPosition(SwingConstants.CENTER);
                powerEffect.setAlignmentX(Component.CENTER_ALIGNMENT);
                powerEffect.setOpaque(false);

            JPanel previewBox = new JPanel();
                previewBox.setLayout(new BoxLayout(previewBox, BoxLayout.Y_AXIS));
                previewBox.setOpaque(false);

                JPanel preview = new JPanel();
                    preview.setMaximumSize(new Dimension(210, 240));
                    preview.setAlignmentX(Component.CENTER_ALIGNMENT);
                    preview.add(previewCard.cardContainer);
                    previewBox.add(powerEffect);
                previewBox.add(preview);

            lock = new JButton("Lock Card");
            lock.setFont(Assets.basic.deriveFont(Font.PLAIN, 16));
            lock.setFocusable(false);
            lock.setPreferredSize(new Dimension(100, 30));
            lock.setMaximumSize(new Dimension(100, 30));
        areas.add(previewGroup);

        if(orientation.getAlignment() == FlowLayout.LEFT){
            previewGroup.setAlignmentX(Component.RIGHT_ALIGNMENT);
            previewGroup.add(previewBox);
            previewGroup.add(lock);
            cardsArea.add(cardLayers);
            cardsArea.add(inflicted);

        }else{
            previewGroup.setAlignmentX(Component.LEFT_ALIGNMENT);
            previewGroup.add(lock);
            previewGroup.add(previewBox);
            cardsArea.add(inflicted);
            cardsArea.add(cardLayers);
        }

        areas.add(handArea);
        field.add(areas, BorderLayout.SOUTH);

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