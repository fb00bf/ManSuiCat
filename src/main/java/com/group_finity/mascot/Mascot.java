/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.ai.AiIndicator;
import com.group_finity.mascot.ai.AiMonitor;
import com.group_finity.mascot.ai.AiSettings;
import com.group_finity.mascot.ai.AiState;
import com.group_finity.mascot.behavior.Behavior;
import com.group_finity.mascot.environment.MascotEnvironment;
import com.group_finity.mascot.exception.CantBeAliveException;
import com.group_finity.mascot.hotspot.Hotspot;
import com.group_finity.mascot.image.MascotImage;
import com.group_finity.mascot.image.TranslucentWindow;
import com.group_finity.mascot.menu.PetMenu;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public class Mascot
implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger log = Logger.getLogger(Mascot.class.getName());
    private static AtomicInteger lastId = new AtomicInteger();
    private final int id;
    private final String imageSet;
    private final AiSettings ai = new AiSettings(this::preferencesChanged);
    private int arrivalDelay;
    private AiIndicator indicator;
    private final TranslucentWindow window = NativeFactory.getInstance().newTransparentWindow();
    private volatile Manager manager = null;
    private Point anchor = new Point(0, 0);
    private double remainderX, remainderY;
    private MascotImage image = null;
    private boolean lookRight = false;
    private Behavior behavior = null;
    private int time = 0;
    private volatile boolean disposed;
    private volatile boolean paused;
    private volatile boolean followingMouse;
    private volatile boolean glass;
    private volatile int normalOpacity = 100;
    private volatile int glassOpacity = 80;
    private boolean contextPress;
    private boolean dragging = false;
    private final MascotEnvironment environment = NativeFactory.getInstance().newMascotEnvironment(this);
    private volatile SplitAnimation split;
    private final ArrayList<Hotspot> hotspots = new ArrayList<>(5);
    private Point cursor = null;

    public Mascot(String imageSet) {
        this.id = lastId.incrementAndGet();
        this.imageSet = imageSet;
        log.log(Level.INFO, "Created a mascot ({0})", this);
        this.getWindow().setAlwaysOnTop(true);
        this.getWindow().asComponent().addMouseListener(new MouseAdapter(){

            @Override
            public void mousePressed(MouseEvent e) {
                Mascot.this.mousePressed(e);
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                Mascot.this.mouseReleased(e);
            }
        });
        this.getWindow().asComponent().addMouseMotionListener(new MouseMotionListener(){

            @Override
            public void mouseMoved(MouseEvent e) {
                if (Mascot.this.paused) {
                    Mascot.this.refreshCursor(false);
                } else if (Mascot.this.isHotspotClicked()) {
                    Mascot.this.setCursorPosition(e.getPoint());
                } else {
                    Mascot.this.refreshCursor(e.getPoint());
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (Mascot.this.paused) {
                    Mascot.this.refreshCursor(false);
                } else if (Mascot.this.isHotspotClicked()) {
                    Mascot.this.setCursorPosition(e.getPoint());
                } else {
                    Mascot.this.refreshCursor(e.getPoint());
                }
            }
        });
    }

    public String toString() {
        return "mascot" + this.id;
    }

    private void mousePressed(MouseEvent event) {
        // macOS can report a popup on press, Windows on release. Do not start a Ctrl-drag.
        contextPress = event.isPopupTrigger() || SwingUtilities.isRightMouseButton(event)
                || (SwingUtilities.isLeftMouseButton(event) && event.isControlDown());
        if (contextPress) return;
        if (!this.isPaused() && this.getBehavior() != null) {
            try {
                this.getBehavior().mousePressed(event);
            }
            catch (CantBeAliveException e) {
                log.log(Level.SEVERE, "Fatal Error", e);
                Main.showError(Main.getInstance().getLanguageBundle().getString("SevereShimejiErrorErrorMessage") + "\n" + e.getMessage() + "\n" + Main.getInstance().getLanguageBundle().getString("SeeLogForDetails"));
                this.dispose();
            }
        }
    }

    private void mouseReleased(MouseEvent event) {
        if (contextPress || event.isPopupTrigger() || SwingUtilities.isRightMouseButton(event)) {
            contextPress = false;
            showSettings(event);
        } else if (!this.isPaused() && this.getBehavior() != null) {
            try {
                this.getBehavior().mouseReleased(event);
            }
            catch (CantBeAliveException e) {
                log.log(Level.SEVERE, "Fatal Error", e);
                Main.showError(Main.getInstance().getLanguageBundle().getString("SevereShimejiErrorErrorMessage") + "\n" + e.getMessage() + "\n" + Main.getInstance().getLanguageBundle().getString("SeeLogForDetails"));
                this.dispose();
            }
        }
    }

    private void showSettings(MouseEvent event) {
        Manager owner = getManager();
        if (owner == null || disposed) return;
        PetMenu current = new PetMenu(event.getComponent(), this, owner);
        if (!disposed) current.open(event.getLocationOnScreen());
        else current.dispose();
    }

    void tick() {
        if (arrivalDelay > 0) {
            arrivalDelay--;
            return;
        }
        // A paused pet still has to return when its display is disconnected.
        if (!disposed && environment.recoverDisplay() && !isAnimating()) present();
        if (this.isAnimating()) {
            // The five-frame split temporarily covers the parent. Keep its previous
            // behavior clock, follow preference and grip on a wall or ceiling.
            var current = split;
            if (current != null) {
                if (current.advance(this)) return;
                if (manager != null) manager.finishSplit(this, current);
            }
            if (this.getBehavior() != null) {
                try {
                    this.getBehavior().next();
                }
                catch (CantBeAliveException e) {
                    log.log(Level.SEVERE, "Fatal Error.", e);
                    Main.showError(Main.getInstance().getLanguageBundle().getString("CouldNotGetNextBehaviourErrorMessage") + "\n" + e.getMessage() + "\n" + Main.getInstance().getLanguageBundle().getString("SeeLogForDetails"));
                    this.dispose();
                }
                this.setTime(this.getTime() + 1);
            }
        }
    }

    boolean isSplitting() { return split != null; }
    SplitAnimation getSplit() { return split; }
    void setSplit(SplitAnimation value) { split = value; }

    private void present() {
        var current = split;
        if (current != null) {
            getWindow().present(current.bounds(this), current.image().getImage());
        } else {
            MascotImage pose = getImage();
            getWindow().present(pose == null ? null : getBounds(), pose == null ? null : pose.getImage());
        }
    }

    public void apply() {
        if (isAnimating()) present();
    }

    public AiSettings ai() { return ai; }

    // Restore only persistent preferences, before joining the live population.
    void restore(PetStore.Entry entry, int delay) {
        arrivalDelay = delay;
        normalOpacity = entry.normalOpacity();
        glassOpacity = entry.glassOpacity();
        glass = entry.glass() && supportsGlass();
        window.setAppearance(glass, opacity(glass));
        followingMouse = entry.follow();
        ai.setClient(entry.client());
        ai.setShown(AiState.WORKING, entry.working());
        ai.setShown(AiState.ASKING, entry.asking());
        ai.setShown(AiState.UNREAD, entry.unread());
        ai.setEnabled(entry.aiEnabled());
    }

    private void preferencesChanged() {
        Manager owner = manager;
        if (owner != null) owner.petsChanged();
    }

    // Keep updating signals while a pet is paused or its menu is open.
    synchronized void updateSignal(AiMonitor monitor, java.util.List<Rectangle> occupied) {
        if (disposed) return;
        AiState state = ai.visible(monitor.state(ai.client()));
        if (state == AiState.IDLE || image == null) {
            if (indicator != null) {
                indicator.close();
                indicator = null;
            }
            return;
        }
        if (indicator == null) indicator = new AiIndicator(imageSet);
        var current = split;
        if (current == null) indicator.show(this, state, getBounds(), image, occupied);
        else indicator.show(this, state, current.bounds(this), current.image(), occupied);
    }

    private synchronized void closeSignal() {
        if (indicator != null) indicator.close();
        indicator = null;
    }

    public void dispose() {
        disposed = true;
        closeSignal();
        split = null;
        PetMenu.closeFor(this);
        log.log(Level.INFO, "destroy mascot ({0})", this);
        this.getWindow().dispose();
        Manager owner = getManager();
        if (owner != null) owner.remove(this);
    }

    private void refreshCursor(Point position) {
        boolean useHand = this.hotspots.stream().anyMatch(hotspot -> hotspot.contains(this, position));
        this.refreshCursor(useHand);
    }

    private void refreshCursor(Boolean useHand) {
        this.getWindow().asComponent().setCursor(Cursor.getPredefinedCursor(useHand != false ? 12 : 0));
    }

    public Manager getManager() {
        return this.manager;
    }

    public void setManager(Manager manager) {
        this.manager = manager;
    }

    public Point getAnchor() {
        return this.anchor;
    }

    public void setAnchor(Point anchor) {
        this.anchor = anchor;
    }

    // Poses are shared between pets. Carry fractional steps on the moving pet itself.
    public void moveByPose(int dx, int dy) {
        if (dx == 0 && dy == 0) return;
        double scale = Manager.scale();
        remainderX += dx * scale;
        remainderY += dy * scale;
        int x = (int) Math.round(remainderX);
        int y = (int) Math.round(remainderY);
        remainderX -= x;
        remainderY -= y;
        setAnchor(new Point(anchor.x + x, anchor.y + y));
    }

    void resizePose(MascotImage resized) {
        remainderX = remainderY = 0;
        setImage(resized);
        // A paused pet still needs one repaint, without advancing its animation.
        if (!disposed && getWindow().asComponent().isVisible()) present();
    }

    public MascotImage getImage() {
        return this.image;
    }

    public void setImage(MascotImage image) {
        this.image = image;
    }

    public boolean isLookRight() {
        return this.lookRight;
    }

    public void setLookRight(boolean lookRight) {
        this.lookRight = lookRight;
    }

    public Rectangle getBounds() {
        if (this.getImage() != null) {
            int top = this.getAnchor().y - this.getImage().getCenter().y;
            int left = this.getAnchor().x - this.getImage().getCenter().x;
            Rectangle bounds = new Rectangle(left, top, image.getSize().width, image.getSize().height);
            // Crossing a window edge mid-toss is not a new climbing grip.
            return CompanionActions.inFlight(this) ? bounds : environment.alignWindowPose(bounds);
        }
        return this.getWindow().asComponent().getBounds();
    }

    public int getTime() {
        return this.time;
    }

    private void setTime(int time) {
        this.time = time;
    }

    public Behavior getBehavior() {
        return this.behavior;
    }

    public void setBehavior(Behavior behavior) throws CantBeAliveException {
        split = null; // Dragging or a forced behavior replaces the pending split.
        this.behavior = behavior;
        this.behavior.init(this);
    }

    public int getCount() {
        return this.manager != null ? this.getManager().getCount(this.imageSet) : 0;
    }

    public int getTotalCount() {
        return this.manager != null ? this.getManager().getCount() : 0;
    }

    private boolean isAnimating() {
        return !disposed && !PetMenu.isOpenFor(this) && !paused;
    }

    private TranslucentWindow getWindow() {
        return this.window;
    }

    public MascotEnvironment getEnvironment() {
        return this.environment;
    }

    public ArrayList<Hotspot> getHotspots() {
        return this.hotspots;
    }

    public String getImageSet() {
        return this.imageSet;
    }

    public boolean isPaused() {
        return this.paused;
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public boolean supportsGlass() { return window.supportsGlass(); }

    public boolean isGlass() { return glass; }

    public int opacity(boolean forGlass) { return forGlass ? glassOpacity : normalOpacity; }

    /** A menu pauses motion, so apply appearance directly to the displayed frame. */
    public void setAppearance(boolean useGlass, int opacity) {
        if (disposed || (useGlass && !supportsGlass())) return;
        int percent = Math.max(10, Math.min(100, opacity));
        if (useGlass == glass && opacity(useGlass) == percent) return;
        if (useGlass) glassOpacity = percent;
        else normalOpacity = percent;
        glass = useGlass;
        window.setAppearance(useGlass, percent);
        preferencesChanged();
    }

    public boolean isFollowingMouse() {
        return followingMouse;
    }

    public void setFollowingMouse(boolean enabled) {
        if (followingMouse == enabled) return;
        followingMouse = enabled;
        preferencesChanged();
    }

    public boolean isDragging() {
        return this.dragging;
    }

    public void setDragging(boolean isDragging) {
        this.dragging = isDragging;
    }

    public boolean isHotspotClicked() {
        return this.cursor != null;
    }

    public Point getCursorPosition() {
        return this.cursor;
    }

    public void setCursorPosition(Point point) {
        this.cursor = point;
        if (point == null) {
            this.refreshCursor(false);
        } else {
            this.refreshCursor(point);
        }
    }
}
