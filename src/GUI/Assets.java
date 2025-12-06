package GUI;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Assets {
    private static final Map<String, BufferedImage> IMAGES = new HashMap<>();
    public static Font styled, basic, fun;

    static {
        try {
            InputStream is = Assets.class.getResourceAsStream("/assets/A.C.M.E. Explosive.ttf");
            assert is != null;
            fun = Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (FontFormatException | IOException e) {
            throw new RuntimeException(e);
        }
        try {
            InputStream is = Assets.class.getResourceAsStream("/assets/burbankbigcondensed_bold.otf");
            assert is != null;
            basic = Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (FontFormatException | IOException e) {
            throw new RuntimeException(e);
        }
        try {
            InputStream is = Assets.class.getResourceAsStream("/assets/candombe.ttf");
            assert is != null;
            styled = Font.createFont(Font.TRUETYPE_FONT, is);
        } catch (FontFormatException | IOException e) {
            throw new RuntimeException(e);
        }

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

        fetch("null", "/assets/null.png");
        fetch("logo", "/assets/logo.png");
        fetch("cardBack", "/assets/cardback.png");
    }

    private static void fetch(String item, String path){
        try{
            IMAGES.put(item, ImageIO.read(Objects.requireNonNull(Assets.class.getResource(path))));
        } catch (IOException e){
            throw new RuntimeException();
        }
    }

    public static BufferedImage getImage(String key, int maxW, int maxH){
        BufferedImage src = IMAGES.get(key);

        if(src == null) src = IMAGES.get("null");

        int currW = src.getWidth();
        int currH = src.getHeight();

        double wRatio = maxW / (double) currW;
        double hRatio = maxH / (double) currH;

        double scale = Math.min(wRatio, hRatio);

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

    public static Color hex(String input){
        return Color.decode(switch (input){
            case "red" -> "#e23c26";
            case "blue" -> "#1148a1";
            case "yellow" -> "#fbeb2d";
            case "green" -> "#61b946";
            case "orange" -> "#f7952b";
            case "purple" -> "#a399ca";
            default -> "";
        });
    }

    public static String getKey(Object card){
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

        if(card instanceof hasTarget x){
            key.append("_").append(x.getTarget().substring(0, 1).toLowerCase());
        }
        if(card instanceof Discards d && d.focus == Discards.range.AOE){
            key.append("s");
        }

        return key.toString();
    }

}
