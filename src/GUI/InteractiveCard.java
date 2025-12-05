package GUI;

import javax.swing.*;
import java.awt.*;

import static GUI.Assets.hex;
import static GUI.Assets.getImage;
import static GUI.Assets.getKey;

public class InteractiveCard {
    // basically stores the card it is supposed to display
    Card card;

    // the interactive card has two displays and is managed by
    private final CardLayout sides = new CardLayout();

    // both displays are added to
    JPanel cardContainer;
    // which handles whether the card is visible or not

    // display1: cardFront
    JToggleButton button;       // makes the card clickable
    JLabel background;          // holds the border of the card and its power card effect
    JLabel foreground;          // holds the card's type and number

    // display2: cardBack
    static Image img = new ImageIcon("src\\assets\\cardback.png").getImage();

    private final int margin;
    private final int typeIcon;
    private final int powIcon;

    boolean isBlocked;

    public InteractiveCard(double mult){
        int width = (int) (78 * mult);
        int height = (int) (88 * mult);
        int font = (int) (24 * mult);

        margin = (int) (5 * mult);
        typeIcon = (int) (26 * mult);
        powIcon = (int) (50 * mult);

        // linking the layout manager to the container
        cardContainer = new JPanel(sides);
        cardContainer.setOpaque(false);

        // creating the cardBack display
        JLabel cardBack = new JLabel(new ImageIcon(img.getScaledInstance(width, height, Image.SCALE_AREA_AVERAGING)));

        // JLayeredPane to for layering each component
        JLayeredPane cardFront = new JLayeredPane();
            cardFront.setPreferredSize(new Dimension(width, height));

        // setting up placeholders
        background = new JLabel();
        background.setOpaque(true);
        background.setBounds(0,0, width, height);
        background.setHorizontalAlignment(SwingConstants.RIGHT);
        background.setVerticalAlignment(SwingConstants.TOP);

        // setting up placeholders (1)
        foreground = new JLabel();
        foreground.setOpaque(true);
        foreground.setBounds((int)(Math.pow(2, mult)-1),(int)(Math.pow(2, mult)-2), typeIcon, font+ typeIcon +4);
        foreground.setFont(new Font("Burbank Big Cd Bd", Font.PLAIN, font));
        foreground.setVerticalTextPosition(SwingConstants.BOTTOM);
        foreground.setHorizontalTextPosition(SwingConstants.CENTER);
        foreground.setHorizontalAlignment(SwingConstants.LEFT);
        foreground.setVerticalAlignment(SwingConstants.TOP);

        // setting up placeholders (2)
        button = new JToggleButton();
        button.setBounds(0,0, width, height);
        button.setFocusable(false);
        button.setContentAreaFilled(false);

        // adding the layers of cardFront
        cardFront.add(background, Integer.valueOf(0));
            cardFront.add(foreground, Integer.valueOf(1));
                cardFront.add(button, Integer.valueOf(2));

        // adding each display
        sides.addLayoutComponent(cardBack, "back");
        sides.addLayoutComponent(cardFront, "face");
        cardContainer.add(cardBack, "back");
        cardContainer.add(cardFront, "face");

        // displaying the cardBack as the default display
        sides.show(cardContainer, "back");
    }

    public void setCard(Card card){
        // this is where the display of the cardFront is updated to match the card's content

        // updating the card's information
        this.card = card;

        button.setToolTipText(null);
        if(card instanceof PowerCard p)
            button.setToolTipText(p.getCardHint());

        // changing the display's border color and adding the PowerCard information
        background.setBorder(BorderFactory.createMatteBorder(margin, margin, margin, margin,
                hex(card.getColor())));
        background.setIcon(new ImageIcon(getImage(getKey(card), powIcon, powIcon)));

        // changing the displayed type and number (and color)
        foreground.setBackground(hex(card.getColor()));
        foreground.setText(Integer.toString(card.getNumber()));

        foreground.setIcon(new ImageIcon(getImage(Card.types[card.getType()], typeIcon, typeIcon)));

    }

    public void enable(){
        button.setEnabled(true);
        foreground.setEnabled(true);
        background.setEnabled(true);

        if(card != null) {
            background.setBorder(BorderFactory.createMatteBorder(margin, margin, margin, margin,
                    hex(card.getColor())));
            foreground.setBackground(hex(card.getColor()));

            background.setBackground(Color.white);
        }

        button.setToolTipText(null);
        if(card instanceof PowerCard p){
            button.setToolTipText(p.getCardHint());
        }

    }

    public void disable(){
        button.setEnabled(false);
        foreground.setEnabled(false);
        background.setEnabled(false);

        Color color = foreground.getBackground();

        float[] hsb = new float[3];
        Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), hsb);

        hsb[1] = 0f;
        hsb[2] = 0.5f;

        Color desaturated = Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
        foreground.setBackground(desaturated);
        background.setBackground(Color.decode("#d7d7d7"));
        background.setBorder(BorderFactory.createMatteBorder(margin, margin, margin, margin,
                desaturated));
    }

    public Card getCard(){
        return this.card;
    }

    public void flipCard(boolean up){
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
        cardContainer.repaint();
    }
}
