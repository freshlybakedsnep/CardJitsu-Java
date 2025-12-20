package GUI.Behaviors;

import GUI.CardVariants.*;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class AssetManager {
    // basically just using dictionaries to store our raw assets (program start) and cached assets (runtime)

    // preloaded
    private static final Map<String, BufferedImage> RAW_IMG = new HashMap<>();
    private static final Map<String, Font> fonts = new HashMap<>();
    private static final Map<String, Color> COLORS = new HashMap<>();

    // on-request
    private static final Map<String, ImageIcon> GEN_IMG = new HashMap<>();
    private static final Map<String, Border> BORDERS = new HashMap<>();

    // just a fixed string colors and associated HexMe values
    private static final String[][] cols = {
            {"red", "blue", "yellow", "green", "orange", "purple"},
            {"#e23c26", "#1148a1", "#fbeb2d", "#61b946", "#f7952b", "#a399ca"}
    };

    // static initializer
    static {
        fetch("deck", "/assets/deck.png");

        fetch("fire", "/assets/fire.png");
        fetch("snow", "/assets/snow.png");
        fetch("water", "/assets/water.png");

        fetch("block_f", "/assets/block_f.png");
        fetch("block_w", "/assets/block_w.png");
        fetch("block_s", "/assets/block_s.png");

        fetch("change_f", "/assets/change_f.png");
        fetch("change_w", "/assets/change_w.png");
        fetch("change_s", "/assets/change_s.png");

        fetch("discard_f", "/assets/discard_f.png");
        fetch("discard_w", "/assets/discard_w.png");
        fetch("discard_s", "/assets/discard_s.png");

        fetch("discard_r", "/assets/discard_r.png");
        fetch("discard_y", "/assets/discard_y.png");
        fetch("discard_b", "/assets/discard_b.png");
        fetch("discard_g", "/assets/discard_g.png");
        fetch("discard_o", "/assets/discard_o.png");
        fetch("discard_p", "/assets/discard_p.png");

        fetch("discard_rs", "/assets/discard_rs.png");
        fetch("discard_ys", "/assets/discard_ys.png");
        fetch("discard_bs", "/assets/discard_bs.png");
        fetch("discard_gs", "/assets/discard_gs.png");
        fetch("discard_os", "/assets/discard_os.png");
        fetch("discard_ps", "/assets/discard_ps.png");

        fetch("decrease", "/assets/decrease.png");
        fetch("increase", "/assets/increase.png");
        fetch("reverse", "/assets/reverse.png");

        fetch("t01", "/assets/t01.png");
        fetch("t02", "/assets/t02.png");
        fetch("t03", "/assets/t03.png");
        fetch("t04", "/assets/t04.png");
        fetch("t05", "/assets/t05.png");
        fetch("t06", "/assets/t06.png");
        fetch("t07", "/assets/t07.png");
        fetch("t08", "/assets/t08.png");
        fetch("t09", "/assets/t09.png");
        fetch("t10", "/assets/t10.png");
        fetch("t11", "/assets/t11.png");
        fetch("t12", "/assets/t12.png");
        fetch("t13", "/assets/t13.png");

        fetch("null", "/assets/null.png");
        fetch("logo", "/assets/logo.png");
        fetch("cardBack", "/assets/cardback.png");

        for(int x=0; x<cols[0].length; x++){
            COLORS.put(cols[0][x], Color.decode(cols[1][x]));
        }

        patch("UI", "/assets/burbankbigcondensed_bold.otf");
        patch("Styled", "/assets/candombe.ttf");
        patch("Pop", "/assets/A.C.M.E. Explosive.ttf");
        patch("Modern", "/assets/Helvetica.ttf");
    }

    // attempts to source assets, then puts it into dictionary
    // method names were arbitrarily decided lmao
    private static void fetch(String item, String path){
        try{
            RAW_IMG.put(item, ImageIO.read(Objects.requireNonNull(AssetManager.class.getResource(path))));
        } catch (IOException e){
            throw new RuntimeException();
        }
    }
    private static void patch(String item, String path){
        try {
            InputStream is = AssetManager.class.getResourceAsStream(path);
            assert is != null;
            fonts.put(item, Font.createFont(Font.TRUETYPE_FONT, is));
        } catch (FontFormatException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    // attempts to return a border from any already existing ones,
    // if it cannot, create it and store it so that it doesn't need to be created again
    public static Border GetBorder(String key, int margin, boolean disabled){
        String cacheKey = key + ':' + margin + ':' + disabled;
        Border cached = BORDERS.get(cacheKey);
        if(cached != null){
            return cached;
        }
        Color base = COLORS.get(key);
        Color color = disabled
                ? desaturate(base)
                : base;

        Border bor = new RoundedBorder(color, margin, 0.1) ;
        BORDERS.put(cacheKey, bor);
        COLORS.put(key+disabled, color);
        return bor;
    }

    // basically just a method that returns a desaturated version of the color provided
    public static Color desaturate(Color c) {
        float[] hsb = Color.RGBtoHSB(
                c.getRed(),
                c.getGreen(),
                c.getBlue(),
                null
        );

        hsb[1] *= (float) 0.0;
        hsb[2] *= (float) 0.75;

        return Color.getHSBColor(hsb[0], hsb[1], hsb[2]);
    }

    // same logic as GetBorder, but with images,
    // in addition to resizing it prior to storing and returning it as an Icon ready for use
    public static ImageIcon GetImage(String key, int maxW, int maxH){
        String cacheKey = key + maxW + 'x' + maxH;
        ImageIcon cached = GEN_IMG.get(cacheKey);
        if (cached != null){
            return cached;
        }

        BufferedImage src = RAW_IMG.getOrDefault(key, RAW_IMG.get("null"));
        BufferedImage scaled = scaleImage(src, maxW, maxH);
        ImageIcon icon = new ImageIcon(scaled);

        GEN_IMG.put(cacheKey, icon);
        return icon;
    }

    // resizes images by logarithmic steps until it fits, then resize to match required dimensions
    private static BufferedImage scaleImage(BufferedImage src, int maxW, int maxH){
        int currW = src.getWidth();
        int currH = src.getHeight();

        double scale = Math.min(maxW / (double) currW, maxH / (double) currH);
        int targetW = (int)(src.getWidth() * scale);
        int targetH = (int)(src.getHeight() * scale);

        while(currW / 2 > targetW && currH / 2 > targetH){
            currW /= 2;
            currH /= 2;

            BufferedImage tmp = new BufferedImage(currW, currH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = tmp.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(src, 0, 0, currW, currH, null);
            g2.dispose();

            src = tmp;
        }

        BufferedImage scaled = new BufferedImage(targetW, targetH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = scaled.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(src, 0, 0, targetW, targetH, null);
        g2.dispose();

        return scaled;
    }

    // gets the color object of the string provided
    public static Color HexMe(String key){
        return COLORS.getOrDefault(key, Color.white);
    }

    // same as above but with font
    public static Font getGameFont(String key){
        return fonts.get(key);
    }

    // constructs the string key from the object provided
    public static String GetKey(Object card){
        // uses StringBuilder as it is dynamically updated from all its characteristics
        StringBuilder key = new StringBuilder();

        key.append (switch(card){
            case Blockers b -> "block";
            case Morphers b -> "change";
            case Discards b -> "discard";
            case NumberChange b ->
                switch(b.shift){
                    case 0 -> "reverse";
                    case -2 -> "decrease";
                    case 2 -> "increase";
                    default -> "null";
                };
            default -> "null";
        });

        if(card instanceof Targeting x){
            key.append("_").append(x.GetTarget().substring(0, 1).toLowerCase());
        }
        if(card instanceof Discards d && d.focus == Discards.range.AOE){
            key.append("s");
        }

        return key.toString();
    }

    // overloading methods + method chaining since only certain values are modified (== is defaulted unless otherwise)
    public static void styleButton(Font font, int size, AbstractButton... buttons){
        for(AbstractButton button : buttons) {
            styleButton(font, size, 4, button.getBackground(), button.getForeground(),button);
        }
    }
    public static void styleButton(Font font, int size, Color bg, Color border, AbstractButton button){
        styleButton(font, size, 4, bg, border, button);
    }
    public static void styleButton(Font font, int size, int thickness, Color bg, Color border, AbstractButton button){
        int elevation = 4;
        button.setFont(font.deriveFont(Font.PLAIN, size));
        button.setHorizontalTextPosition(SwingConstants.CENTER);
        button.setVerticalTextPosition(SwingConstants.CENTER);
        button.setFocusable(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setMargin(new Insets(button.isEnabled()? 0 : elevation,0, button.isEnabled()? elevation: 0,0));
        button.setOpaque(false);
        ButtonModel m = button.getModel();
        button.addChangeListener(e -> {
            if(button instanceof JToggleButton){
                button.setText("ON");
                if(!m.isSelected() ) button.setText("OFF");
            }
            if(!m.isEnabled() || m.isPressed()) button.setMargin(new Insets(elevation,0, 0,0));
            else button.setMargin(new Insets(0,0, elevation,0));
        });

        // alters the look and feel of our button
        // essentially a generic button feel regardless of it being a simple button or jtoggle,
        // as long as it is run with this method
        button.setUI(new BasicButtonUI(){
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                ButtonModel m = button.getModel();
                int cornerRadius = (int) (Math.min(button.getWidth(), button.getHeight()) * 0.4);

                Shape roundRect = new RoundRectangle2D.Float(0, 0, button.getWidth(), button.getHeight(), cornerRadius, cornerRadius);
                g2.setClip(roundRect);

                // picking color of the whole button
                Color background = bg, borderColor = border;
                if(button instanceof JToggleButton){
                    if (!m.isSelected()) {
                        background = new Color(251, 113, 0);
                        borderColor = background.darker();
                    }
                }

                // draws the shadows
                g2.setColor(background.darker());
                g2.fillRoundRect(0, 0, button.getWidth(), button.getHeight(), cornerRadius, cornerRadius);

                roundRect = new RoundRectangle2D.Float(0, 0, button.getWidth(), button.getHeight()-2*elevation, cornerRadius, cornerRadius);
                g2.setColor(background);

                // decide the color again
                if(!m.isEnabled()) {
                    background = Color.white.darker();
                    g2.setColor(background.darker());
                    g2.fill(roundRect);

                    roundRect = new RoundRectangle2D.Float(0, 2+elevation, button.getWidth(), button.getHeight(), cornerRadius, cornerRadius);
                    g2.setColor(background);
                    borderColor = Color.black;
                }
                else if(m.isPressed()) {
                    g2.setColor(background.darker());
                    g2.fill(roundRect);

                    roundRect = new RoundRectangle2D.Float(0, elevation, button.getWidth(), button.getHeight(), cornerRadius, cornerRadius);
                    g2.setColor(background);
                }
                else if(m.isRollover()) {
                    g2.setColor(background.brighter());
                }
                // filling the bright parts
                g2.fill(roundRect);

                // determining border position
                roundRect = new RoundRectangle2D.Float(0, 0, button.getWidth(), button.getHeight(), cornerRadius, cornerRadius);
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(thickness));
                g2.draw(roundRect);

                g2.dispose();
                super.paint(g,c);
            }
        });
    }

    // just resizes whatever buttons are passed
    // uses varargs so that it can accommodate any number of buttons, reducing code redundancy
    public static void resizeButton(Dimension size, AbstractButton... buttons){
        for(AbstractButton button : buttons){
            button.setMaximumSize(size);
            button.setPreferredSize(size);
        }
    }

    // uses nested classes since it is only ever run when we need to use this AssetManager class
    // basically to create the custom look and feel of our tabs
    public static class CustomWindow extends JPanel{
        @Override
        public Dimension getPreferredSize(){
            return super.getPreferredSize();
        }

        @Override
        protected void paintComponent(Graphics g){
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape roundRect = new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 30, 30);
            g2.setClip(roundRect);
            g2.setColor(new Color(2, 128, 204));
            g2.fill(roundRect);
            g2.setColor(new Color(5, 84, 153));
            g2.setStroke(new BasicStroke(10));
            g2.draw(roundRect);
            g2.dispose();
        }

        public CustomWindow(){
            setLayout(new GridBagLayout());
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    requestFocusInWindow();
                }
            });
        }
    }

    // just draws a rounded border around our object
    public static class RoundedBorder implements Border{
        private final int thickness;
        private final Color color;
        private final double mult;

        public RoundedBorder(Color color, int thickness, double mult){
            this.color = color;
            this.thickness = thickness;
            this.mult = mult;
        }

        @Override public Insets getBorderInsets(Component c){
            return new Insets(thickness, thickness, thickness, thickness);
        }

        @Override public boolean isBorderOpaque() {
            return false;
        }

        @Override public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            int radius = (int) (Math.min(c.getWidth(), c.getHeight()) * mult);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Shape roundRect = new RoundRectangle2D.Float(0, 0, c.getWidth(), c.getHeight(), radius, radius);

            g2.setClip(roundRect);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(thickness));

            int offset = thickness / 2;
            g2.drawRoundRect(x + offset, y + offset, width - thickness, height - thickness, radius, radius);
            g2.dispose();
        }
    }
}
