package org.example.cocktailcraft.view.style;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.geom.Arc2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Locale;
import javax.swing.Icon;

/** Draws a simple outline of the glass a cocktail is served in. Shapes are drawn on a 40 x 48 grid. */
public final class GlassIcon implements Icon {
    /** Families of serving glasses found in the recipe data. */
    public enum GlassType {
        LOWBALL, HIGHBALL, MARTINI, COUPE, WINE, FLUTE, HURRICANE, MUG
    }

    private static final Color OUTLINE = Theme.PRIMARY;
    private static final Color LIQUID = new Color(0xF4A259);

    private final GlassType type;
    private final int height;

    public GlassIcon(GlassType type, int height) {
        this.type = type;
        this.height = height;
    }

    /** Maps a glass name from the recipe data (for example "Nick and Nora") to a drawable family. */
    public static GlassType typeOf(String glass) {
        if (glass == null) {
            return GlassType.MARTINI;
        }
        String name = glass.toLowerCase(Locale.ROOT);
        if (name.contains("lowball") || name.contains("old fashioned") || name.contains("rocks")
                || name.contains("julep")) {
            return GlassType.LOWBALL;
        }
        if (name.contains("highball") || name.contains("collins") || name.contains("fizz")) {
            return GlassType.HIGHBALL;
        }
        if (name.contains("coupe") || name.contains("nick")) {
            return GlassType.COUPE;
        }
        if (name.contains("wine") || name.contains("goblet")) {
            return GlassType.WINE;
        }
        if (name.contains("champagne") || name.contains("flute")) {
            return GlassType.FLUTE;
        }
        if (name.contains("hurricane") || name.contains("tiki") || name.contains("poco")) {
            return GlassType.HURRICANE;
        }
        if (name.contains("mug") || name.contains("cup")) {
            return GlassType.MUG;
        }
        return GlassType.MARTINI;
    }

    public GlassType getType() {
        return type;
    }

    @Override
    public int getIconWidth() {
        return Math.round(height * 40f / 48f);
    }

    @Override
    public int getIconHeight() {
        return height;
    }

    @Override
    public void paintIcon(Component component, Graphics graphics, int x, int y) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate(x, y);
        double scale = height / 48.0;
        g.scale(scale, scale);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (type) {
            case LOWBALL:
                draw(g, new RoundRectangle2D.Double(8, 26, 24, 17, 3, 3), roundedBox(8, 14, 32, 44));
                break;
            case HIGHBALL:
                draw(g, new RoundRectangle2D.Double(13, 16, 14, 27, 3, 3), roundedBox(13, 3, 27, 44));
                break;
            case COUPE:
                draw(g, new Arc2D.Double(7, 6, 26, 22, 180, 180, Arc2D.CHORD),
                        new Arc2D.Double(4, 2, 32, 28, 180, 180, Arc2D.CHORD));
                stemAndFoot(g, 30, 44);
                break;
            case WINE:
                draw(g, new Arc2D.Double(11, 6, 18, 22, 180, 180, Arc2D.CHORD), wineBowl());
                stemAndFoot(g, 28, 44);
                break;
            case FLUTE:
                draw(g, flute(17, 23, 12, 27), flute(14, 26, 2, 29));
                stemAndFoot(g, 29, 44);
                break;
            case HURRICANE:
                draw(g, hurricane(true), hurricane(false));
                break;
            case MUG:
                draw(g, new RoundRectangle2D.Double(8, 20, 18, 23, 3, 3), roundedBox(8, 8, 26, 44));
                g.setColor(OUTLINE);
                g.draw(new Arc2D.Double(19, 16, 16, 18, -90, 180, Arc2D.OPEN));
                break;
            default:
                draw(g, triangle(10, 30, 12, 20), triangle(3, 37, 5, 27));
                stemAndFoot(g, 27, 44);
                break;
        }
        g.dispose();
    }

    private static void draw(Graphics2D g, Shape liquid, Shape outline) {
        g.setColor(LIQUID);
        g.fill(liquid);
        g.setColor(new Color(255, 255, 255, 90));
        g.fill(outline);
        g.setColor(OUTLINE);
        g.draw(outline);
    }

    private static void stemAndFoot(Graphics2D g, double top, double bottom) {
        g.setColor(OUTLINE);
        g.draw(new Line2D.Double(20, top, 20, bottom));
        g.draw(new Line2D.Double(12, bottom, 28, bottom));
    }

    private static Shape roundedBox(double left, double top, double right, double bottom) {
        Path2D path = new Path2D.Double();
        path.moveTo(left, top);
        path.lineTo(left + 1, bottom - 3);
        path.quadTo(left + 1, bottom, left + 4, bottom);
        path.lineTo(right - 4, bottom);
        path.quadTo(right - 1, bottom, right - 1, bottom - 3);
        path.lineTo(right, top);
        return path;
    }

    private static Shape triangle(double left, double right, double top, double tip) {
        Path2D path = new Path2D.Double();
        path.moveTo(left, top);
        path.lineTo(right, top);
        path.lineTo(20, tip);
        path.closePath();
        return path;
    }

    private static Shape wineBowl() {
        Path2D path = new Path2D.Double();
        path.moveTo(10, 2);
        path.curveTo(6, 16, 10, 28, 20, 28);
        path.curveTo(30, 28, 34, 16, 30, 2);
        return path;
    }

    private static Shape flute(double left, double right, double top, double bottom) {
        Path2D path = new Path2D.Double();
        path.moveTo(left, top);
        path.lineTo(right, top);
        path.curveTo(right, bottom - 4, right - 2, bottom, 20, bottom);
        path.curveTo(left + 2, bottom, left, bottom - 4, left, top);
        path.closePath();
        return path;
    }

    private static Shape hurricane(boolean liquid) {
        Path2D path = new Path2D.Double();
        double top = liquid ? 14 : 3;
        double inset = liquid ? 3 : 0;
        path.moveTo(11 + inset, top);
        path.curveTo(8 + inset, 14, 16, 22, 15 + inset, 30);
        path.curveTo(12 + inset, 36, 14, 40, 16, 40);
        path.lineTo(24, 40);
        path.curveTo(26, 40, 28 - inset, 36, 25 - inset, 30);
        path.curveTo(24 - inset, 22, 32 - inset, 14, 29 - inset, top);
        if (liquid) {
            path.closePath();
        } else {
            path.moveTo(16, 40);
            path.lineTo(15, 44);
            path.lineTo(25, 44);
            path.lineTo(24, 40);
        }
        return path;
    }
}
