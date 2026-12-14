/* Shimeji-ee Group, adapted from Neurolings.jar with CFR 0.152. See src/SHIMEJI-LICENSE.txt. */
package com.group_finity.mascot;

import com.group_finity.mascot.Main;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.ItemSelectable;
import java.awt.event.ActionEvent;
import java.awt.event.ItemEvent;
import java.net.URI;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.Properties;
import java.util.ResourceBundle;
import javax.swing.AbstractListModel;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.GroupLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.LayoutStyle;
import javax.swing.ListModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;

public class SettingsWindow
extends JDialog {
    private final ArrayList<String> listData = new ArrayList<>();
    private String filter = "nearest";
    private Boolean windowedMode = false;
    private Dimension windowSize = new Dimension(600, 500);
    private Color background = new Color(0, 255, 0);
    private Boolean imageReloadRequired = false;
    private Boolean interactiveWindowReloadRequired = false;
    private Boolean environmentReloadRequired = false;
    private JButton btnAddInteractiveWindow;
    private JButton btnBackgroundChange;
    private JButton btnCancel;
    private JButton btnDiscord;
    private JButton btnDone;
    private JButton btnPatreon;
    private JButton btnRemoveInteractiveWindow;
    private JButton btnWebsite;
    private JCheckBox chkWindowModeEnabled;
    private Box.Filler glue1;
    private ButtonGroup grpFilter;
    private JScrollPane jScrollPane1;
    private JLabel lblBackground;
    private JLabel lblDevelopedBy;
    private JLabel lblDimensions;
    private JLabel lblDimensionsX;
    private JLabel lblFilter;
    private JLabel lblIcon;
    private JLabel lblKilkakon;
    private JLabel lblScaling;
    private JLabel lblShimejiEE;
    private JLabel lblVersion;
    private JList<String> lstInteractiveWindows;
    private JPanel pnlAbout;
    private JPanel pnlAboutButtons;
    private JPanel pnlBackgroundPreview;
    private JPanel pnlFooter;
    private JPanel pnlGeneral;
    private JPanel pnlInteractiveButtons;
    private JPanel pnlInteractiveWindows;
    private JTabbedPane pnlTabs;
    private JPanel pnlWindowMode;
    private JRadioButton radFilterBicubic;
    private JRadioButton radFilterNearest;
    private Box.Filler rigid1;
    private Box.Filler rigid2;
    private Box.Filler rigid3;
    private Box.Filler rigid4;
    private JSlider sldScaling;
    private JSpinner spnWindowHeight;
    private JSpinner spnWindowWidth;
    private JTextField txtBackground;

    public SettingsWindow(Frame owner, boolean modal) {
        super(owner, modal);
        this.initComponents();
    }

    public boolean display() {
        this.setLocationRelativeTo(null);
        this.grpFilter.add(this.radFilterNearest);
        this.grpFilter.add(this.radFilterBicubic);
        Hashtable<Integer, JLabel> labelTable = new Hashtable<>();
        for (int percent : Manager.SCALE_PERCENTAGES) labelTable.put(percent, new JLabel(percent + "%"));
        this.sldScaling.setLabelTable(labelTable);
        this.sldScaling.setPaintLabels(true);
        this.sldScaling.setSnapToTicks(true);
        Properties properties = Main.getInstance().getProperties();
        String filterText = Main.getInstance().getProperties().getProperty("Filter", "false");
        this.filter = "nearest";
        if (filterText.equalsIgnoreCase("bicubic")) {
            this.filter = "bicubic";
        }
        this.windowedMode = properties.getProperty("Environment", "generic").equals("virtual");
        String[] windowArray = properties.getProperty("WindowSize", "600x500").split("x");
        this.windowSize = new Dimension(Integer.parseInt(windowArray[0]), Integer.parseInt(windowArray[1]));
        this.background = Color.decode(properties.getProperty("Background", "#00FF00"));
        if (this.filter.equals("bicubic")) {
            this.radFilterBicubic.setSelected(true);
        } else {
            this.radFilterNearest.setSelected(true);
        }
        this.sldScaling.setValue(Main.getInstance().getManager().getScalePercent());
        this.listData.addAll(Arrays.asList(properties.getProperty("InteractiveWindows", "").split("/")));
        this.lstInteractiveWindows.setListData((String[])this.listData.toArray(new String[0]));
        this.chkWindowModeEnabled.setSelected(this.windowedMode);
        this.spnWindowWidth.setBackground(this.txtBackground.getBackground());
        this.spnWindowHeight.setBackground(this.txtBackground.getBackground());
        this.spnWindowWidth.setEnabled(this.windowedMode);
        this.spnWindowHeight.setEnabled(this.windowedMode);
        this.spnWindowWidth.setValue(this.windowSize.width);
        this.spnWindowHeight.setValue(this.windowSize.height);
        this.txtBackground.setText(String.format("#%02X%02X%02X", this.background.getRed(), this.background.getGreen(), this.background.getBlue()));
        this.btnBackgroundChange.setEnabled(this.windowedMode);
        this.pnlBackgroundPreview.setBackground(this.background);
        ResourceBundle language = Main.getInstance().getLanguageBundle();
        this.setTitle(Main.NAME + " · " + language.getString("Settings"));
        this.pnlTabs.setTitleAt(0, language.getString("General"));
        this.pnlTabs.setTitleAt(1, language.getString("InteractiveWindows"));
        this.pnlTabs.setTitleAt(2, language.getString("WindowMode"));
        this.pnlTabs.setTitleAt(3, language.getString("About"));
        this.lblScaling.setText(language.getString("Scaling"));
        this.lblFilter.setText(language.getString("FilterOptions"));
        this.radFilterNearest.setText(language.getString("NearestNeighbour"));
        this.radFilterBicubic.setText(language.getString("BicubicFilter"));
        this.btnAddInteractiveWindow.setText(language.getString("Add"));
        this.btnRemoveInteractiveWindow.setText(language.getString("Remove"));
        this.chkWindowModeEnabled.setText(language.getString("WindowedModeEnabled"));
        this.lblDimensions.setText(language.getString("Dimensions"));
        this.lblBackground.setText(language.getString("Background"));
        this.btnBackgroundChange.setText(language.getString("Change"));
        this.lblShimejiEE.setText(Main.NAME);
        this.lblDevelopedBy.setText(language.getString("DevelopedBy"));
        this.btnWebsite.setText(language.getString("Website"));
        this.btnDone.setText(language.getString("Done"));
        this.btnCancel.setText(language.getString("Cancel"));
        float menuScaling = Float.parseFloat(properties.getProperty("MenuDPI", "96")) / 96.0f;
        this.getContentPane().setPreferredSize(new Dimension((int)(500.0f * menuScaling), (int)(360.0f * menuScaling)));
        this.sldScaling.setPreferredSize(new Dimension((int)((float)this.sldScaling.getPreferredSize().width * menuScaling), (int)((float)this.sldScaling.getPreferredSize().height * menuScaling)));
        this.btnAddInteractiveWindow.setPreferredSize(new Dimension((int)((float)this.btnAddInteractiveWindow.getPreferredSize().width * menuScaling), (int)((float)this.btnAddInteractiveWindow.getPreferredSize().height * menuScaling)));
        this.btnRemoveInteractiveWindow.setPreferredSize(new Dimension((int)((float)this.btnRemoveInteractiveWindow.getPreferredSize().width * menuScaling), (int)((float)this.btnRemoveInteractiveWindow.getPreferredSize().height * menuScaling)));
        this.pnlInteractiveButtons.setPreferredSize(new Dimension(this.pnlInteractiveButtons.getPreferredSize().width, this.btnAddInteractiveWindow.getPreferredSize().height + 6));
        this.spnWindowWidth.setPreferredSize(new Dimension((int)((float)this.spnWindowWidth.getPreferredSize().width * menuScaling), (int)((float)this.spnWindowWidth.getPreferredSize().height * menuScaling)));
        this.spnWindowHeight.setPreferredSize(new Dimension((int)((float)this.spnWindowHeight.getPreferredSize().width * menuScaling), (int)((float)this.spnWindowHeight.getPreferredSize().height * menuScaling)));
        this.txtBackground.setPreferredSize(new Dimension((int)((float)this.txtBackground.getPreferredSize().width * menuScaling), (int)((float)this.txtBackground.getPreferredSize().height * menuScaling)));
        this.pnlBackgroundPreview.setPreferredSize(new Dimension((int)((float)this.pnlBackgroundPreview.getPreferredSize().width * menuScaling), (int)((float)this.pnlBackgroundPreview.getPreferredSize().height * menuScaling)));
        this.lblIcon.setPreferredSize(new Dimension((int)((float)this.lblIcon.getPreferredSize().width * menuScaling), (int)((float)this.lblIcon.getPreferredSize().height * menuScaling)));
        this.lblIcon.setMaximumSize(this.lblIcon.getPreferredSize());
        if (!this.getIconImages().isEmpty()) {
            this.lblIcon.setIcon(new ImageIcon(this.getIconImages().get(0).getScaledInstance(this.lblIcon.getPreferredSize().width, this.lblIcon.getPreferredSize().height, 1)));
        }
        this.btnWebsite.setPreferredSize(new Dimension((int)((float)this.btnWebsite.getPreferredSize().width * menuScaling), (int)((float)this.btnWebsite.getPreferredSize().height * menuScaling)));
        this.btnDiscord.setPreferredSize(new Dimension((int)((float)this.btnDiscord.getPreferredSize().width * menuScaling), (int)((float)this.btnDiscord.getPreferredSize().height * menuScaling)));
        this.btnPatreon.setPreferredSize(new Dimension((int)((float)this.btnPatreon.getPreferredSize().width * menuScaling), (int)((float)this.btnPatreon.getPreferredSize().height * menuScaling)));
        this.pnlAboutButtons.setPreferredSize(new Dimension(this.pnlAboutButtons.getPreferredSize().width, this.btnWebsite.getPreferredSize().height + 6));
        this.btnDone.setPreferredSize(new Dimension((int)((float)this.btnDone.getPreferredSize().width * menuScaling), (int)((float)this.btnDone.getPreferredSize().height * menuScaling)));
        this.btnCancel.setPreferredSize(new Dimension((int)((float)this.btnCancel.getPreferredSize().width * menuScaling), (int)((float)this.btnCancel.getPreferredSize().height * menuScaling)));
        this.pnlFooter.setPreferredSize(new Dimension(this.pnlFooter.getPreferredSize().width, this.btnDone.getPreferredSize().height + 6));
        this.pack();
        this.setVisible(true);
        return true;
    }

    private void browseToUrl(String url) {
        try {
            Desktop desktop;
            Desktop desktop2 = desktop = Desktop.isDesktopSupported() ? Desktop.getDesktop() : null;
            if (desktop == null || !desktop.isSupported(Desktop.Action.BROWSE)) {
                throw new UnsupportedOperationException(Main.getInstance().getLanguageBundle().getString("FailedOpenWebBrowserErrorMessage") + " " + url);
            }
            desktop.browse(new URI(url));
        }
        catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", -1);
        }
    }

    public boolean getEnvironmentReloadRequired() {
        return this.environmentReloadRequired;
    }

    public boolean getImageReloadRequired() {
        return this.imageReloadRequired;
    }

    public boolean getInteractiveWindowReloadRequired() {
        return this.interactiveWindowReloadRequired;
    }

    private void initComponents() {
        this.grpFilter = new ButtonGroup();
        this.pnlTabs = new JTabbedPane();
        this.pnlGeneral = new JPanel();
        this.lblScaling = new JLabel();
        this.sldScaling = new JSlider();
        this.lblFilter = new JLabel();
        this.radFilterNearest = new JRadioButton();
        this.radFilterBicubic = new JRadioButton();
        this.pnlInteractiveWindows = new JPanel();
        this.pnlInteractiveButtons = new JPanel();
        this.btnAddInteractiveWindow = new JButton();
        this.btnRemoveInteractiveWindow = new JButton();
        this.jScrollPane1 = new JScrollPane();
        this.lstInteractiveWindows = new JList<>();
        this.pnlWindowMode = new JPanel();
        this.chkWindowModeEnabled = new JCheckBox();
        this.pnlBackgroundPreview = new JPanel();
        this.lblDimensions = new JLabel();
        this.lblDimensionsX = new JLabel();
        this.lblBackground = new JLabel();
        this.txtBackground = new JTextField();
        this.btnBackgroundChange = new JButton();
        this.spnWindowWidth = new JSpinner();
        this.spnWindowHeight = new JSpinner();
        this.pnlAbout = new JPanel();
        this.glue1 = new Box.Filler(new Dimension(0, 0), new Dimension(0, 0), new Dimension(0, Short.MAX_VALUE));
        this.lblIcon = new JLabel();
        this.rigid1 = new Box.Filler(new Dimension(0, 10), new Dimension(0, 10), new Dimension(0, 10));
        this.lblShimejiEE = new JLabel();
        this.rigid2 = new Box.Filler(new Dimension(0, 5), new Dimension(0, 5), new Dimension(0, 5));
        this.lblVersion = new JLabel();
        this.rigid3 = new Box.Filler(new Dimension(0, 15), new Dimension(0, 15), new Dimension(0, 15));
        this.lblDevelopedBy = new JLabel();
        this.lblKilkakon = new JLabel();
        this.rigid4 = new Box.Filler(new Dimension(0, 15), new Dimension(0, 15), new Dimension(0, 15));
        this.pnlAboutButtons = new JPanel();
        this.btnWebsite = new JButton();
        this.btnDiscord = new JButton();
        this.btnPatreon = new JButton();
        this.pnlFooter = new JPanel();
        this.btnDone = new JButton();
        this.btnCancel = new JButton();
        this.setDefaultCloseOperation(2);
        this.lblScaling.setText("Scaling");
        this.sldScaling.setMinimum(20);
        this.sldScaling.setMaximum(120);
        this.sldScaling.setMajorTickSpacing(20);
        this.sldScaling.setPaintLabels(true);
        this.sldScaling.setPaintTicks(true);
        this.sldScaling.setSnapToTicks(true);
        this.sldScaling.setValue(100);
        this.sldScaling.setPreferredSize(new Dimension(300, 45));
        this.lblFilter.setText("Filter");
        this.radFilterNearest.setText("Nearest");
        this.radFilterNearest.addItemListener(this::radFilterItemStateChanged);
        this.radFilterBicubic.setText("Bicubic");
        this.radFilterBicubic.addItemListener(this::radFilterItemStateChanged);
        GroupLayout pnlGeneralLayout = new GroupLayout(this.pnlGeneral);
        this.pnlGeneral.setLayout(pnlGeneralLayout);
        pnlGeneralLayout.setHorizontalGroup(pnlGeneralLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(pnlGeneralLayout.createSequentialGroup().addContainerGap().addGroup(pnlGeneralLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.lblScaling).addComponent(this.lblFilter).addGroup(pnlGeneralLayout.createSequentialGroup().addGap(10, 10, 10).addGroup(pnlGeneralLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.radFilterNearest).addComponent(this.sldScaling, -2, -1, -2).addComponent(this.radFilterBicubic)))).addContainerGap(-1, Short.MAX_VALUE)));
        pnlGeneralLayout.setVerticalGroup(pnlGeneralLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(pnlGeneralLayout.createSequentialGroup().addContainerGap().addComponent(this.lblScaling).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.sldScaling, -2, -1, -2).addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED).addComponent(this.lblFilter).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.radFilterNearest).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.radFilterBicubic).addContainerGap(-1, Short.MAX_VALUE)));
        this.pnlTabs.addTab("General", this.pnlGeneral);
        this.pnlInteractiveButtons.setPreferredSize(new Dimension(380, 36));
        this.pnlInteractiveButtons.setLayout(new FlowLayout(1, 10, 5));
        this.btnAddInteractiveWindow.setText("Add");
        this.btnAddInteractiveWindow.setMaximumSize(new Dimension(130, 26));
        this.btnAddInteractiveWindow.setMinimumSize(new Dimension(95, 23));
        this.btnAddInteractiveWindow.setName("");
        this.btnAddInteractiveWindow.setPreferredSize(new Dimension(130, 26));
        this.btnAddInteractiveWindow.addActionListener(this::btnAddInteractiveWindowActionPerformed);
        this.pnlInteractiveButtons.add(this.btnAddInteractiveWindow);
        this.btnRemoveInteractiveWindow.setText("Remove");
        this.btnRemoveInteractiveWindow.setMaximumSize(new Dimension(130, 26));
        this.btnRemoveInteractiveWindow.setMinimumSize(new Dimension(95, 23));
        this.btnRemoveInteractiveWindow.setPreferredSize(new Dimension(130, 26));
        this.btnRemoveInteractiveWindow.addActionListener(this::btnRemoveInteractiveWindowActionPerformed);
        this.pnlInteractiveButtons.add(this.btnRemoveInteractiveWindow);
        this.lstInteractiveWindows.setModel((ListModel<String>)new AbstractListModel<String>(){
            String[] strings = new String[]{"Item 1", "Item 2", "Item 3", "Item 4", "Item 5"};

            @Override
            public int getSize() {
                return this.strings.length;
            }

            @Override
            public String getElementAt(int index) {
                return this.strings[index];
            }
        });
        this.jScrollPane1.setViewportView(this.lstInteractiveWindows);
        GroupLayout pnlInteractiveWindowsLayout = new GroupLayout(this.pnlInteractiveWindows);
        this.pnlInteractiveWindows.setLayout(pnlInteractiveWindowsLayout);
        pnlInteractiveWindowsLayout.setHorizontalGroup(pnlInteractiveWindowsLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(GroupLayout.Alignment.TRAILING, pnlInteractiveWindowsLayout.createSequentialGroup().addContainerGap().addGroup(pnlInteractiveWindowsLayout.createParallelGroup(GroupLayout.Alignment.TRAILING).addComponent(this.jScrollPane1).addComponent(this.pnlInteractiveButtons, -1, -1, Short.MAX_VALUE)).addContainerGap()));
        pnlInteractiveWindowsLayout.setVerticalGroup(pnlInteractiveWindowsLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(GroupLayout.Alignment.TRAILING, pnlInteractiveWindowsLayout.createSequentialGroup().addContainerGap().addComponent(this.jScrollPane1).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.pnlInteractiveButtons, -2, -1, -2).addContainerGap()));
        this.pnlTabs.addTab("InteractiveWindows", this.pnlInteractiveWindows);
        this.chkWindowModeEnabled.setText("Enable Windowed Mode");
        this.chkWindowModeEnabled.addItemListener(this::chkWindowModeEnabledItemStateChanged);
        this.pnlBackgroundPreview.setBorder(BorderFactory.createEtchedBorder());
        this.pnlBackgroundPreview.setPreferredSize(new Dimension(40, 40));
        GroupLayout pnlBackgroundPreviewLayout = new GroupLayout(this.pnlBackgroundPreview);
        this.pnlBackgroundPreview.setLayout(pnlBackgroundPreviewLayout);
        pnlBackgroundPreviewLayout.setHorizontalGroup(pnlBackgroundPreviewLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGap(0, 36, Short.MAX_VALUE));
        pnlBackgroundPreviewLayout.setVerticalGroup(pnlBackgroundPreviewLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGap(0, 36, Short.MAX_VALUE));
        this.lblDimensions.setText("Dimensions");
        this.lblDimensionsX.setText("x");
        this.lblBackground.setText("Background");
        this.txtBackground.setEditable(false);
        this.txtBackground.setText("#00FF00");
        this.txtBackground.setPreferredSize(new Dimension(70, 24));
        this.btnBackgroundChange.setText("Change");
        this.btnBackgroundChange.addActionListener(this::btnBackgroundChangeActionPerformed);
        this.spnWindowWidth.setModel(new SpinnerNumberModel(0, 0, 10000, 1));
        this.spnWindowWidth.setPreferredSize(new Dimension(60, 24));
        this.spnWindowWidth.addChangeListener(this::spnWindowWidthStateChanged);
        this.spnWindowHeight.setModel(new SpinnerNumberModel(0, 0, 10000, 1));
        this.spnWindowHeight.setMinimumSize(new Dimension(30, 20));
        this.spnWindowHeight.setPreferredSize(new Dimension(60, 24));
        this.spnWindowHeight.addChangeListener(this::spnWindowHeightStateChanged);
        GroupLayout pnlWindowModeLayout = new GroupLayout(this.pnlWindowMode);
        this.pnlWindowMode.setLayout(pnlWindowModeLayout);
        pnlWindowModeLayout.setHorizontalGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(pnlWindowModeLayout.createSequentialGroup().addContainerGap().addGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.chkWindowModeEnabled).addGroup(pnlWindowModeLayout.createSequentialGroup().addGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.lblDimensions).addComponent(this.lblBackground)).addPreferredGap(LayoutStyle.ComponentPlacement.UNRELATED).addGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.pnlBackgroundPreview, -2, -1, -2).addGroup(pnlWindowModeLayout.createSequentialGroup().addComponent(this.spnWindowWidth, -2, -1, -2).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.lblDimensionsX).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.spnWindowHeight, -2, -1, -2)).addGroup(pnlWindowModeLayout.createSequentialGroup().addComponent(this.txtBackground, -2, -1, -2).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.btnBackgroundChange))))).addContainerGap(-1, Short.MAX_VALUE)));
        pnlWindowModeLayout.setVerticalGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(pnlWindowModeLayout.createSequentialGroup().addContainerGap().addComponent(this.chkWindowModeEnabled).addGap(18, 18, 18).addGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(this.lblDimensions).addComponent(this.lblDimensionsX).addComponent(this.spnWindowWidth, -2, -1, -2).addComponent(this.spnWindowHeight, -2, -1, -2)).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addGroup(pnlWindowModeLayout.createParallelGroup(GroupLayout.Alignment.BASELINE).addComponent(this.txtBackground, -2, -1, -2).addComponent(this.lblBackground).addComponent(this.btnBackgroundChange)).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.pnlBackgroundPreview, -2, -1, -2).addContainerGap(-1, Short.MAX_VALUE)));
        this.pnlTabs.addTab("WindowMode", this.pnlWindowMode);
        this.pnlAbout.setLayout(new BoxLayout(this.pnlAbout, 1));
        this.pnlAbout.add(this.glue1);
        this.lblIcon.setAlignmentX(0.5f);
        this.lblIcon.setMinimumSize(new Dimension(64, 64));
        this.lblIcon.setPreferredSize(new Dimension(64, 64));
        this.pnlAbout.add(this.lblIcon);
        this.pnlAbout.add(this.rigid1);
        this.lblShimejiEE.setFont(this.lblShimejiEE.getFont().deriveFont(this.lblShimejiEE.getFont().getStyle() | 1, this.lblShimejiEE.getFont().getSize() + 10));
        this.lblShimejiEE.setText(Main.NAME);
        this.lblShimejiEE.setAlignmentX(0.5f);
        this.pnlAbout.add(this.lblShimejiEE);
        this.pnlAbout.add(this.rigid2);
        this.lblVersion.setFont(this.lblVersion.getFont().deriveFont((float)this.lblVersion.getFont().getSize() + 4.0f));
        this.lblVersion.setText(Main.VERSION);
        this.lblVersion.setAlignmentX(0.5f);
        this.pnlAbout.add(this.lblVersion);
        this.pnlAbout.add(this.rigid3);
        this.lblDevelopedBy.setText("developed by");
        this.lblDevelopedBy.setAlignmentX(0.5f);
        this.pnlAbout.add(this.lblDevelopedBy);
        this.lblKilkakon.setText("Kilkakon");
        this.lblKilkakon.setAlignmentX(0.5f);
        this.pnlAbout.add(this.lblKilkakon);
        this.pnlAbout.add(this.rigid4);
        this.pnlAboutButtons.setLayout(new FlowLayout(1, 10, 5));
        this.btnWebsite.setText("Website");
        this.btnWebsite.setAlignmentX(0.5f);
        this.btnWebsite.setMaximumSize(new Dimension(130, 26));
        this.btnWebsite.setPreferredSize(new Dimension(100, 26));
        this.btnWebsite.addActionListener(this::btnWebsiteActionPerformed);
        this.pnlAboutButtons.add(this.btnWebsite);
        this.btnDiscord.setText("Discord");
        this.btnDiscord.setAlignmentX(0.5f);
        this.btnDiscord.setMaximumSize(new Dimension(130, 26));
        this.btnDiscord.setPreferredSize(new Dimension(100, 26));
        this.btnDiscord.addActionListener(this::btnDiscordActionPerformed);
        this.pnlAboutButtons.add(this.btnDiscord);
        this.btnPatreon.setText("Patreon");
        this.btnPatreon.setAlignmentX(0.5f);
        this.btnPatreon.setMaximumSize(new Dimension(130, 26));
        this.btnPatreon.setPreferredSize(new Dimension(100, 26));
        this.btnPatreon.addActionListener(this::btnPatreonActionPerformed);
        this.pnlAboutButtons.add(this.btnPatreon);
        this.pnlAbout.add(this.pnlAboutButtons);
        this.pnlTabs.addTab("About", this.pnlAbout);
        this.pnlFooter.setPreferredSize(new Dimension(380, 36));
        this.pnlFooter.setLayout(new FlowLayout(1, 10, 5));
        this.btnDone.setText("Done");
        this.btnDone.setMaximumSize(new Dimension(130, 26));
        this.btnDone.setMinimumSize(new Dimension(95, 23));
        this.btnDone.setName("");
        this.btnDone.setPreferredSize(new Dimension(130, 26));
        this.btnDone.addActionListener(this::btnDoneActionPerformed);
        this.pnlFooter.add(this.btnDone);
        this.btnCancel.setText("Cancel");
        this.btnCancel.setMaximumSize(new Dimension(130, 26));
        this.btnCancel.setMinimumSize(new Dimension(95, 23));
        this.btnCancel.setPreferredSize(new Dimension(130, 26));
        this.btnCancel.addActionListener(this::btnCancelActionPerformed);
        this.pnlFooter.add(this.btnCancel);
        GroupLayout layout = new GroupLayout(this.getContentPane());
        this.getContentPane().setLayout(layout);
        layout.setHorizontalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addContainerGap().addGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addComponent(this.pnlTabs).addComponent(this.pnlFooter, GroupLayout.Alignment.TRAILING, -1, -1, Short.MAX_VALUE)).addContainerGap()));
        layout.setVerticalGroup(layout.createParallelGroup(GroupLayout.Alignment.LEADING).addGroup(layout.createSequentialGroup().addContainerGap().addComponent(this.pnlTabs).addPreferredGap(LayoutStyle.ComponentPlacement.RELATED).addComponent(this.pnlFooter, -2, -1, -2).addContainerGap()));
        this.pack();
    }

    private void btnDoneActionPerformed(ActionEvent evt) {
        try {
            Properties properties = Main.getInstance().getProperties();
            String interactiveWindows = this.listData.toString().replace("[", "").replace("]", "").replace(", ", "/");
            String[] windowArray = properties.getProperty("WindowSize", "600x500").split("x");
            Dimension window = new Dimension(Integer.parseInt(windowArray[0]), Integer.parseInt(windowArray[1]));
            this.environmentReloadRequired = properties.getProperty("Environment", "generic").equals("virtual") != this.windowedMode.booleanValue() || !window.equals(this.windowSize) || !Color.decode(properties.getProperty("Background", "#00FF00")).equals(this.background);
            this.imageReloadRequired = !properties.getProperty("Filter", "nearest").equalsIgnoreCase(this.filter);
            this.interactiveWindowReloadRequired = !properties.getProperty("InteractiveWindows", "").equals(interactiveWindows);
            properties.setProperty("Filter", this.filter);
            properties.setProperty("InteractiveWindows", interactiveWindows);
            properties.setProperty("Environment", this.windowedMode != false ? "virtual" : "generic");
            if (this.windowedMode.booleanValue()) {
                properties.setProperty("WindowSize", this.windowSize.width + "x" + this.windowSize.height);
                properties.setProperty("Background", String.format("#%02X%02X%02X", this.background.getRed(), this.background.getGreen(), this.background.getBlue()));
            }
            var app = Main.getInstance();
            var manager = app.getManager();
            int percent = sldScaling.getValue();
            if (percent != manager.getScalePercent()) manager.setScalePercent(percent);
            else app.updateConfigFile();
        }
        catch (Exception e) {
            e.printStackTrace();
        }
        this.dispose();
    }

    private void btnCancelActionPerformed(ActionEvent evt) {
        this.dispose();
    }

    private void btnAddInteractiveWindowActionPerformed(ActionEvent evt) {
        String inputValue = JOptionPane.showInputDialog(this.rootPane, Main.getInstance().getLanguageBundle().getString("InteractiveWindowHintMessage"), Main.getInstance().getLanguageBundle().getString("AddInteractiveWindow"), 3);
        if (inputValue == null) return;
        inputValue = inputValue.trim();
        if (!inputValue.isEmpty() && !inputValue.contains("/")) {
            this.listData.add(inputValue);
            this.lstInteractiveWindows.setListData((String[])this.listData.toArray(new String[0]));
        }
    }

    private void btnRemoveInteractiveWindowActionPerformed(ActionEvent evt) {
        if (this.lstInteractiveWindows.getSelectedIndex() != -1) {
            this.listData.remove(this.lstInteractiveWindows.getSelectedIndex());
            this.lstInteractiveWindows.setListData((String[])this.listData.toArray(new String[0]));
        }
    }

    private void radFilterItemStateChanged(ItemEvent evt) {
        if (evt.getStateChange() == 1) {
            ItemSelectable source = evt.getItemSelectable();
            this.filter = source == this.radFilterNearest ? "nearest" : "bicubic";
        }
    }

    private void btnBackgroundChangeActionPerformed(ActionEvent evt) {
        Color color = JColorChooser.showDialog(this, "Choose Background Color", this.background);
        if (color != null) {
            this.background = color;
            this.txtBackground.setText(String.format("#%02X%02X%02X", this.background.getRed(), this.background.getGreen(), this.background.getBlue()));
            this.pnlBackgroundPreview.setBackground(this.background);
        }
    }

    private void chkWindowModeEnabledItemStateChanged(ItemEvent evt) {
        this.windowedMode = evt.getStateChange() == 1;
        this.spnWindowWidth.setEnabled(this.windowedMode);
        this.spnWindowHeight.setEnabled(this.windowedMode);
        this.btnBackgroundChange.setEnabled(this.windowedMode);
    }

    private void spnWindowHeightStateChanged(ChangeEvent evt) {
        this.windowSize.height = ((SpinnerNumberModel)this.spnWindowHeight.getModel()).getNumber().intValue();
    }

    private void spnWindowWidthStateChanged(ChangeEvent evt) {
        this.windowSize.width = ((SpinnerNumberModel)this.spnWindowWidth.getModel()).getNumber().intValue();
    }

    private void btnWebsiteActionPerformed(ActionEvent evt) {
        this.browseToUrl("http://kilkakon.com/");
    }

    private void btnDiscordActionPerformed(ActionEvent evt) {
        this.browseToUrl("https://discord.gg/NBq3zqfA2B");
    }

    private void btnPatreonActionPerformed(ActionEvent evt) {
        this.browseToUrl("https://patreon.com/kilkakon");
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> new SettingsWindow((Frame)new JFrame(), true).display());
    }
}
