/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot.virtual;

import com.group_finity.mascot.Main;
import com.group_finity.mascot.environment.Area;
import com.group_finity.mascot.environment.Environment;
import com.group_finity.mascot.virtual.VirtualTranslucentPanel;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

class VirtualEnvironment
extends Environment {
    private final JFrame display = new JFrame();
    private final Area activeIE = new Area();

    VirtualEnvironment() {
    }

    @Override
    public Area getWorkArea() {
        return this.getScreen();
    }

    @Override
    public Area getActiveIE() {
        return this.activeIE;
    }

    @Override
    public String getActiveIETitle() {
        return null;
    }

    @Override
    public void moveActiveIE(Point point) {
    }

    @Override
    public void restoreIE() {
    }

    @Override
    public void refreshCache() {
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void init() {
        this.display.addWindowListener(new WindowListener(){

            @Override
            public void windowOpened(WindowEvent e) {
            }

            @Override
            public void windowClosing(WindowEvent e) {
                Main.getInstance().exit();
            }

            @Override
            public void windowClosed(WindowEvent e) {
            }

            @Override
            public void windowIconified(WindowEvent e) {
            }

            @Override
            public void windowDeiconified(WindowEvent e) {
            }

            @Override
            public void windowActivated(WindowEvent e) {
            }

            @Override
            public void windowDeactivated(WindowEvent e) {
            }
        });
        this.display.setTitle(Main.NAME);
        String[] windowArray = Main.getInstance().getProperties().getProperty("WindowSize", "600x500").split("x");
        this.display.getContentPane().setPreferredSize(new Dimension(Integer.parseInt(windowArray[0]), Integer.parseInt(windowArray[1])));
        this.display.getContentPane().setLayout(null);
        this.display.getContentPane().setBackground(Color.decode(Main.getInstance().getProperties().getProperty("Background", "#00FF00")));
        this.display.setBackground(Color.decode(Main.getInstance().getProperties().getProperty("Background", "#00FF00")));
        this.display.setAutoRequestFocus(false);
        BufferedImage image = null;
        try {
            image = ImageIO.read(new File("./img/icon.png"));
        }
        catch (Exception exception) {
        }
        finally {
            if (image == null) {
                image = new BufferedImage(16, 16, 1);
            }
        }
        this.display.setIconImage(image);
        SwingUtilities.invokeLater(() -> {
            this.display.pack();
            this.display.setVisible(true);
            this.display.toFront();
        });
        this.activeIE.set(new Rectangle(-500, -500, 0, 0));
        this.tick();
    }

    @Override
    public void tick() {
        screenRect.setBounds(this.display.getContentPane().getBounds());
        this.screen.set(screenRect);
        PointerInfo info = MouseInfo.getPointerInfo();
        Point point = new Point(0, 0);
        if (info != null) {
            point = info.getLocation();
            SwingUtilities.convertPointFromScreen(point, this.display.getContentPane());
        }
        this.cursor.set(point);
    }

    @Override
    public void dispose() {
        this.display.dispose();
    }

    public void addShimeji(VirtualTranslucentPanel shimeji) {
        SwingUtilities.invokeLater(() -> {
            if (this.display.getContentPane().getSize().width > 0 && this.display.getContentPane().getSize().height > 0) {
                this.display.setPreferredSize(this.display.getSize());
                this.display.getRootPane().setPreferredSize(this.display.getRootPane().getSize());
                this.display.getContentPane().setPreferredSize(this.display.getContentPane().getSize());
            }
            shimeji.setOpaque(false);
            this.display.getContentPane().add(shimeji);
        });
    }
}
