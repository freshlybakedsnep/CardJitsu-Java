package GUI.CardVariants;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

import GUI.Behaviors.AssetManager;

import static GUI.Behaviors.AssetManager.*;

public class InteractiveCard {
    // basically stores the card it is supposed to display
    public Card card;

    // the interactive card has two displays and is managed by
    private final CardLayout sides = new CardLayout();

    // both displays are added to
    public JPanel cardContainer;
    // which handles whether the card is visible or not

    // display1: cardFront
    public JToggleButton button;       // makes the card clickable
    public JLabel background;          // holds the border of the card and its power card effect
    public JLabel foreground;          // holds the card's type and number
    public JLabel powerEffect;         // holds whatever PowerCard effect it has (if any)

    // fields used in various methods
    private final int marginBorder;
    private final int typeIcon;
    private final int powIcon;

    public boolean isBlocked;

    public InteractiveCard(double mult){
        int width = (int) (78 * mult);
        int height = (int) (88 * mult);
        int font = (int) (24 * mult);

        marginBorder = (int) (5 * mult);
        typeIcon = (int) (26 * mult);
        powIcon = (int) (50 * mult);

        // linking the layout manager to the container
        cardContainer = new JPanel(sides);
        cardContainer.setOpaque(false);

        // creating the cardBack display
        JLabel cardBack = new JLabel((AssetManager.GetImage("cardBack", width, height)));

        // JLayeredPane to for layering each component
        JLayeredPane cardFront = new JLayeredPane();
            cardFront.setOpaque(false);
            cardFront.setPreferredSize(new Dimension(width, height));

        // setting up placeholders
        background = new JLabel(){
            @Override
            protected void paintComponent(Graphics g){
                int radius = (int) (Math.min(getWidth(), getHeight()) * 0.2);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Shape clip = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), radius, radius);

                g2.setClip(clip);
                g2.setColor(getBackground());
                g2.fill(clip);

                g2.dispose();
                super.paintComponent(g);
            }
        };
        background.setOpaque(false);
        background.setBounds(0,0, width, height);
        background.addPropertyChangeListener("enabled", evt ->  {
            boolean disabled = !(Boolean) evt.getNewValue();
            if (card == null) return;
            background.setBorder(GetBorder(card.getColor(), marginBorder, disabled));
        });

        // setting up placeholders (1)
        foreground = new JLabel();
        foreground.setOpaque(true);
        foreground.setBounds((int)(Math.pow(2, mult)),(int)(Math.pow(2, mult)), typeIcon, font+ typeIcon +4);
        foreground.setFont((getGameFont("UI").deriveFont(Font.PLAIN, font)));
        foreground.setVerticalTextPosition(SwingConstants.BOTTOM);
        foreground.setHorizontalTextPosition(SwingConstants.CENTER);
        foreground.setHorizontalAlignment(SwingConstants.LEFT);
        foreground.setVerticalAlignment(SwingConstants.TOP);
        foreground.addPropertyChangeListener("enabled", evt ->  {
            boolean disabled = !(Boolean) evt.getNewValue();
            if (card == null) return;
            Color c = HexMe(card.getColor());
            Color b = disabled
                    ? desaturate(c)
                    : c;
            foreground.setBackground(b);
        });

        // setting up placeholders (2)
        powerEffect = new JLabel();
        powerEffect.setBounds(0, marginBorder, width- marginBorder, height);
        powerEffect.setOpaque(false);
        powerEffect.setHorizontalAlignment(SwingConstants.RIGHT);
        powerEffect.setVerticalAlignment(SwingConstants.TOP);

        // setting up placeholders (3)
        button = new JToggleButton();
        button.setBounds(0,0, width, height);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusable(false);
        button.setOpaque(false);

        // adding the layers of cardFront
        cardFront.add(background, Integer.valueOf(0));
            cardFront.add(foreground, Integer.valueOf(1));
                cardFront.add(powerEffect, Integer.valueOf(2));
                    cardFront.add(button, Integer.valueOf(3));

        // adding each display
        sides.addLayoutComponent(cardFront, "face");
        sides.addLayoutComponent(cardBack, "back");
        cardContainer.add(cardFront, "face");
        cardContainer.add(cardBack, "back");

        // displaying the cardBack as the default display
        sides.show(cardContainer, "back");
    }

    public void SetCard(Card card){
        this.card = card;
        powerEffect.setToolTipText(card instanceof PowerCard p ? p.GetCardHint() : null);

        // changing the display's border color and adding the PowerCard information
        background.setBorder(GetBorder(card.getColor(), marginBorder, false));
        powerEffect.setIcon((GetImage(GetKey(card), powIcon, powIcon)));

        // changing the displayed type and number (and color)
        foreground.setBackground(HexMe(card.getColor()));
        foreground.setText(Integer.toString(card.getNumber()));
        foreground.setIcon((GetImage(Card.types[card.getType()], typeIcon, typeIcon)));
    }

    // enabled state of card
    public void Enable(){
        button.setEnabled(true);
        foreground.setEnabled(true);
        background.setEnabled(true);
        powerEffect.setEnabled(true);

        powerEffect.setToolTipText(card instanceof PowerCard p ? p.GetCardHint() : null);
    }

    // disabled state of card
    public void Disable(){
        button.setEnabled(false);
        foreground.setEnabled(false);
        background.setEnabled(false);
        powerEffect.setEnabled(false);
    }

    public Card GetCard(){
        return this.card;
    }

    // determines which face of the card is displayed (if not blank)
    public void FlipCard(boolean up){
        if(card == null){
            cardContainer.setVisible(false);
            return;
        }

        // flips between the two displays
        if(up){
            sides.show(cardContainer, "face");
        }else{
            sides.show(cardContainer, "back");
        }
    }
}
