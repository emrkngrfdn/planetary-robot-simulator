package com.gezegen.ui;

import com.gezegen.exception.InvalidInputException;
import com.gezegen.io.CommandParser;
import com.gezegen.io.MapParser;
import com.gezegen.model.Direction;
import com.gezegen.model.RobotStatus;
import com.gezegen.model.command.Command;
import com.gezegen.model.terrain.Terrain;
import com.gezegen.simulation.GridMap;
import com.gezegen.simulation.SimulationStepSnapshot;
import com.gezegen.simulation.Simulator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.geom.GeneralPath;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * Gezegen Postacıları simülasyonu için karanlık temalı etkileşimli Swing arayüzü.
 */
public class SimulationFrame extends JFrame {

    private static final Color BG_DARK = new Color(15, 19, 28);
    private static final Color PANEL_BG = new Color(22, 27, 38);
    private static final Color BORDER_COLOR = new Color(42, 50, 68);
    private static final Color TEXT_PRIMARY = new Color(236, 240, 248);
    private static final Color TEXT_MUTED = new Color(148, 160, 184);
    private static final Color ACCENT_ORANGE = new Color(245, 158, 11);
    private static final Color ACCENT_GREEN = new Color(34, 197, 94);
    private static final Color ACCENT_RED = new Color(239, 68, 68);

    private static final Color[] ROBOT_COLORS = {
            new Color(236, 72, 153),  // R1 Pembe
            new Color(59, 130, 246),  // R2 Mavi
            new Color(20, 184, 166),  // R3 Turkuaz/Yeşil
            new Color(245, 158, 11),  // R4 Turuncu
            new Color(168, 85, 247),  // R5 Mor
            new Color(239, 68, 68),   // R6 Kırmızı
            new Color(132, 204, 22),  // R7 Açık Yeşil
            new Color(6, 182, 212),   // R8 Camgöbeği
            new Color(251, 191, 36)   // R9 Altın
    };

    private Simulator simulator;
    private List<SimulationStepSnapshot> snapshots;
    private int currentFrameIndex = 0;

    private MapPanel mapPanel;
    private JLabel frameCounterLabel;
    private JLabel deliveredCountLabel;
    private JLabel totalEnergyLabel;
    private JLabel eventLabel;
    private JPanel commandPillsPanel;
    private JPanel robotsListPanel;
    private JButton playPauseButton;
    private JSlider speedSlider;
    private Timer playTimer;

    public SimulationFrame(Simulator simulator) {
        this.simulator = simulator;
        this.snapshots = simulator.getSnapshots();
        initUI();
        refreshView();
    }

    private void initUI() {
        setTitle("Gezegen Postacıları - Simülasyon");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBackground(BG_DARK);
        getContentPane().setBackground(BG_DARK);
        setLayout(new BorderLayout(14, 14));
        ((JComponent) getContentPane()).setBorder(new EmptyBorder(14, 14, 14, 14));

        add(createHeaderPanel(), BorderLayout.NORTH);
        add(createCenterPanel(), BorderLayout.CENTER);
        add(createSidebarPanel(), BorderLayout.EAST);

        playTimer = new Timer(350, e -> stepForwardOrStop());

        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
    }

    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG_DARK);

        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        titles.setBackground(BG_DARK);

        JLabel title = new JLabel("Gezegen Postacıları");
        title.setFont(new Font("SansSerif", Font.BOLD, 22));
        title.setForeground(TEXT_PRIMARY);

        JLabel subtitle = new JLabel("Aynı komut listesi, farklı robot gövdeleri. Amaç: paketleri sağ kenardaki teslim rampasına ulaştırmak.");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitle.setForeground(TEXT_MUTED);

        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);

        JButton loadBtn = createStyledButton("Dosya Seç", PANEL_BG, TEXT_PRIMARY);
        loadBtn.addActionListener(e -> chooseAndReloadFiles());

        header.add(titles, BorderLayout.WEST);
        header.add(loadBtn, BorderLayout.EAST);
        return header;
    }

    private JPanel createCenterPanel() {
        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setBackground(BG_DARK);

        mapPanel = new MapPanel();
        JPanel mapWrapper = new JPanel(new BorderLayout());
        mapWrapper.setBackground(PANEL_BG);
        mapWrapper.setBorder(new LineBorder(BORDER_COLOR, 1, true));
        mapWrapper.add(mapPanel, BorderLayout.CENTER);

        center.add(mapWrapper, BorderLayout.CENTER);
        center.add(createBottomControlsAndStats(), BorderLayout.SOUTH);
        return center;
    }

    private JPanel createBottomControlsAndStats() {
        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        bottom.setBackground(BG_DARK);

        // Oynatma kontrolleri
        JPanel controlsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controlsRow.setBackground(BG_DARK);

        JButton firstBtn = createStyledButton("Başa", PANEL_BG, TEXT_PRIMARY);
        JButton prevBtn = createStyledButton("Geri", PANEL_BG, TEXT_PRIMARY);
        playPauseButton = createStyledButton("Oynat", ACCENT_ORANGE, Color.BLACK);
        JButton nextBtn = createStyledButton("İleri", PANEL_BG, TEXT_PRIMARY);
        JButton nextCmdBtn = createStyledButton("Sonraki komut", PANEL_BG, TEXT_PRIMARY);
        JButton lastBtn = createStyledButton("Sona", PANEL_BG, TEXT_PRIMARY);

        firstBtn.addActionListener(e -> {
            stopPlayback();
            currentFrameIndex = 0;
            refreshView();
        });
        prevBtn.addActionListener(e -> {
            stopPlayback();
            if (currentFrameIndex > 0) {
                currentFrameIndex--;
                refreshView();
            }
        });
        playPauseButton.addActionListener(e -> togglePlayback());
        nextBtn.addActionListener(e -> {
            stopPlayback();
            if (currentFrameIndex < snapshots.size() - 1) {
                currentFrameIndex++;
                refreshView();
            }
        });
        nextCmdBtn.addActionListener(e -> {
            stopPlayback();
            jumpToNextCommand();
        });
        lastBtn.addActionListener(e -> {
            stopPlayback();
            currentFrameIndex = snapshots.size() - 1;
            refreshView();
        });

        JLabel speedLabel = new JLabel("Hız");
        speedLabel.setForeground(TEXT_MUTED);
        speedLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        speedSlider = new JSlider(80, 900, 350);
        speedSlider.setInverted(true);
        speedSlider.setBackground(BG_DARK);
        speedSlider.setPreferredSize(new Dimension(100, 24));
        speedSlider.addChangeListener(e -> playTimer.setDelay(speedSlider.getValue()));

        controlsRow.add(firstBtn);
        controlsRow.add(prevBtn);
        controlsRow.add(playPauseButton);
        controlsRow.add(nextBtn);
        controlsRow.add(nextCmdBtn);
        controlsRow.add(lastBtn);
        controlsRow.add(Box.createHorizontalStrut(8));
        controlsRow.add(speedLabel);
        controlsRow.add(speedSlider);

        frameCounterLabel = new JLabel();
        frameCounterLabel.setForeground(TEXT_MUTED);
        frameCounterLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        frameCounterLabel.setBorder(new EmptyBorder(2, 8, 6, 0));

        JPanel frameInfoRow = new JPanel(new BorderLayout());
        frameInfoRow.setBackground(BG_DARK);
        frameInfoRow.add(frameCounterLabel, BorderLayout.WEST);

        // Alt istatistik ve komut listesi kartı
        JPanel statsCard = new JPanel(new BorderLayout(16, 8));
        statsCard.setBackground(PANEL_BG);
        statsCard.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        JPanel countersPanel = new JPanel(new GridLayout(1, 2, 18, 0));
        countersPanel.setBackground(PANEL_BG);

        deliveredCountLabel = new JLabel();
        deliveredCountLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        deliveredCountLabel.setForeground(TEXT_PRIMARY);
        JLabel deliveredSub = new JLabel("teslim edilen paket");
        deliveredSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        deliveredSub.setForeground(TEXT_MUTED);
        JPanel deliveredBox = new JPanel();
        deliveredBox.setLayout(new BoxLayout(deliveredBox, BoxLayout.Y_AXIS));
        deliveredBox.setBackground(PANEL_BG);
        deliveredBox.add(deliveredCountLabel);
        deliveredBox.add(deliveredSub);

        totalEnergyLabel = new JLabel();
        totalEnergyLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        totalEnergyLabel.setForeground(TEXT_PRIMARY);
        JLabel energySub = new JLabel("kalan enerji toplamı");
        energySub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        energySub.setForeground(TEXT_MUTED);
        JPanel energyBox = new JPanel();
        energyBox.setLayout(new BoxLayout(energyBox, BoxLayout.Y_AXIS));
        energyBox.setBackground(PANEL_BG);
        energyBox.add(totalEnergyLabel);
        energyBox.add(energySub);

        countersPanel.add(deliveredBox);
        countersPanel.add(energyBox);

        JPanel cmdSection = new JPanel();
        cmdSection.setLayout(new BoxLayout(cmdSection, BoxLayout.Y_AXIS));
        cmdSection.setBackground(PANEL_BG);

        JLabel cmdHeader = new JLabel("Komut listesi");
        cmdHeader.setForeground(TEXT_PRIMARY);
        cmdHeader.setFont(new Font("SansSerif", Font.BOLD, 12));

        commandPillsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        commandPillsPanel.setBackground(PANEL_BG);

        eventLabel = new JLabel(" ");
        eventLabel.setForeground(TEXT_MUTED);
        eventLabel.setFont(new Font("SansSerif", Font.PLAIN, 11));

        cmdSection.add(cmdHeader);
        cmdSection.add(commandPillsPanel);
        cmdSection.add(eventLabel);

        statsCard.add(countersPanel, BorderLayout.WEST);
        statsCard.add(cmdSection, BorderLayout.CENTER);

        bottom.add(controlsRow);
        bottom.add(frameInfoRow);
        bottom.add(statsCard);
        return bottom;
    }

    private JPanel createSidebarPanel() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(PANEL_BG);
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(14, 14, 14, 14)));
        sidebar.setPreferredSize(new Dimension(320, 0));

        JLabel legendTitle = new JLabel("Zemin rehberi");
        legendTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        legendTitle.setForeground(TEXT_PRIMARY);
        legendTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(legendTitle);
        sidebar.add(Box.createVerticalStrut(8));

        addLegendItem(sidebar, '.', "Düz zemin", "Her gövde için 1 enerji.");
        addLegendItem(sidebar, 'T', "Toz fırtınası", "2 enerji. Havalı 1 enerjiyle girer ama savrulur.");
        addLegendItem(sidebar, 'K', "Kraterli kaya", "Paletli/kızaklı 3, havalı 1, sıçrayan atlar (2).");
        addLegendItem(sidebar, '~', "Metan gölü", "Havalı ve yüzen 1 enerjiyle geçer; diğerleri durur.");
        addLegendItem(sidebar, 'I', "Buz kabuğu", "Kızaklı 1 enerjiyle kayar; havalı 1, diğerleri 2.");
        addLegendItem(sidebar, 'L', "Lav akıntısı (Özel)", "Havalı 1 enerjiyle uçar; diğerleri 3 enerji öder.");
        addLegendItem(sidebar, 'X', "Engel", "Hiçbir robot geçemez.");
        addLegendItem(sidebar, 'H', "Teslim rampası", "Giren robot 1 enerji öder, paketi teslim eder.");

        sidebar.add(Box.createVerticalStrut(14));
        JSeparator sep = new JSeparator();
        sep.setForeground(BORDER_COLOR);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(sep);
        sidebar.add(Box.createVerticalStrut(12));

        JLabel robotsTitle = new JLabel("Robotlar");
        robotsTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        robotsTitle.setForeground(TEXT_PRIMARY);
        robotsTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(robotsTitle);
        sidebar.add(Box.createVerticalStrut(8));

        robotsListPanel = new JPanel();
        robotsListPanel.setLayout(new BoxLayout(robotsListPanel, BoxLayout.Y_AXIS));
        robotsListPanel.setBackground(PANEL_BG);
        robotsListPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JScrollPane scroll = new JScrollPane(robotsListPanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(PANEL_BG);
        scroll.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(scroll);

        return sidebar;
    }

    private void addLegendItem(JPanel parent, char symbol, String title, String desc) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        row.setBackground(PANEL_BG);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        row.setBorder(new EmptyBorder(3, 0, 3, 0));

        JPanel icon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                drawTerrainCell(g2, symbol, 0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        icon.setPreferredSize(new Dimension(26, 26));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setBackground(PANEL_BG);

        JLabel titleLbl = new JLabel(title);
        titleLbl.setForeground(TEXT_PRIMARY);
        titleLbl.setFont(new Font("SansSerif", Font.BOLD, 11));

        JLabel descLbl = new JLabel(desc);
        descLbl.setForeground(TEXT_MUTED);
        descLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));

        text.add(titleLbl);
        text.add(descLbl);

        row.add(icon, BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        parent.add(row);
    }

    private void refreshView() {
        SimulationStepSnapshot snap = snapshots.get(currentFrameIndex);
        int totalCommands = simulator.getCommands().size();

        frameCounterLabel.setText(String.format("Kare %d / %d (komut %d / %d)",
                currentFrameIndex, snapshots.size() - 1, snap.getCommandIndex(), totalCommands));

        deliveredCountLabel.setText(snap.getDeliveredCount() + " / " + snap.getRobotStates().size());
        totalEnergyLabel.setText(String.valueOf(snap.getTotalRemainingEnergy()));
        eventLabel.setText(snap.getEventDescription());

        // Komut listesi pill'leri
        commandPillsPanel.removeAll();
        List<Command> cmds = simulator.getCommands();
        for (int i = 0; i < cmds.size(); i++) {
            boolean active = (i + 1) == snap.getCommandIndex();
            JLabel pill = new JLabel((i + 1) + " " + cmds.get(i).getDisplayText());
            pill.setOpaque(true);
            pill.setFont(new Font("SansSerif", Font.BOLD, 11));
            pill.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(active ? ACCENT_ORANGE : BORDER_COLOR, 1, true),
                    new EmptyBorder(3, 8, 3, 8)));
            pill.setBackground(active ? ACCENT_ORANGE : BG_DARK);
            pill.setForeground(active ? Color.BLACK : TEXT_PRIMARY);
            commandPillsPanel.add(pill);
        }
        commandPillsPanel.revalidate();
        commandPillsPanel.repaint();

        // Robotlar listesi
        robotsListPanel.removeAll();
        for (SimulationStepSnapshot.RobotState rs : snap.getRobotStates()) {
            JPanel card = new JPanel(new BorderLayout(8, 0));
            card.setBackground(PANEL_BG);
            card.setBorder(new EmptyBorder(4, 2, 4, 2));
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

            Color rColor = ROBOT_COLORS[(rs.getId() - 1) % ROBOT_COLORS.length];
            JLabel badge = new JLabel("R" + rs.getId(), SwingConstants.CENTER);
            badge.setOpaque(true);
            badge.setBackground(rColor);
            badge.setForeground(Color.WHITE);
            badge.setFont(new Font("SansSerif", Font.BOLD, 11));
            badge.setPreferredSize(new Dimension(26, 26));

            JPanel info = new JPanel();
            info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
            info.setBackground(PANEL_BG);

            JLabel nameLbl = new JLabel("R" + rs.getId() + " " + rs.getBodyType());
            nameLbl.setForeground(TEXT_PRIMARY);
            nameLbl.setFont(new Font("SansSerif", Font.BOLD, 12));

            JLabel abilLbl = new JLabel(rs.getAbilityDescription());
            abilLbl.setForeground(TEXT_MUTED);
            abilLbl.setFont(new Font("SansSerif", Font.PLAIN, 10));

            info.add(nameLbl);
            info.add(abilLbl);

            JPanel right = new JPanel();
            right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
            right.setBackground(PANEL_BG);

            JLabel energyLbl = new JLabel("enerji " + rs.getEnergy(), SwingConstants.RIGHT);
            energyLbl.setForeground(TEXT_PRIMARY);
            energyLbl.setFont(new Font("SansSerif", Font.BOLD, 11));
            energyLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);

            String statusText;
            Color statusColor;
            if (rs.getStatus() == RobotStatus.TESLIM) {
                statusText = "paketi teslim etti";
                statusColor = ACCENT_GREEN;
            } else if (rs.getStatus() == RobotStatus.ENERJISIZ) {
                statusText = "enerjisi bitti";
                statusColor = ACCENT_RED;
            } else {
                statusText = "yolda";
                statusColor = TEXT_MUTED;
            }
            JLabel statusLbl = new JLabel(statusText, SwingConstants.RIGHT);
            statusLbl.setForeground(statusColor);
            statusLbl.setFont(new Font("SansSerif", Font.BOLD, 10));
            statusLbl.setAlignmentX(Component.RIGHT_ALIGNMENT);

            right.add(energyLbl);
            right.add(statusLbl);

            card.add(badge, BorderLayout.WEST);
            card.add(info, BorderLayout.CENTER);
            card.add(right, BorderLayout.EAST);
            robotsListPanel.add(card);
        }
        robotsListPanel.revalidate();
        robotsListPanel.repaint();

        mapPanel.repaint();
    }

    private void togglePlayback() {
        if (playTimer.isRunning()) {
            stopPlayback();
        } else {
            if (currentFrameIndex >= snapshots.size() - 1) {
                currentFrameIndex = 0;
            }
            playPauseButton.setText("Duraklat");
            playTimer.start();
        }
    }

    private void stopPlayback() {
        if (playTimer.isRunning()) {
            playTimer.stop();
        }
        playPauseButton.setText("Oynat");
    }

    private void stepForwardOrStop() {
        if (currentFrameIndex < snapshots.size() - 1) {
            currentFrameIndex++;
            refreshView();
        } else {
            stopPlayback();
        }
    }

    private void jumpToNextCommand() {
        int currentCmd = snapshots.get(currentFrameIndex).getCommandIndex();
        for (int i = currentFrameIndex + 1; i < snapshots.size(); i++) {
            if (snapshots.get(i).getCommandIndex() > currentCmd) {
                currentFrameIndex = i;
                refreshView();
                return;
            }
        }
        currentFrameIndex = snapshots.size() - 1;
        refreshView();
    }

    private void chooseAndReloadFiles() {
        stopPlayback();
        JFileChooser chooser = new JFileChooser(new File("."));
        chooser.setDialogTitle("harita.txt dosyasını seçin");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File mapFile = chooser.getSelectedFile();

        chooser.setDialogTitle("komutlar.txt dosyasını seçin");
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File cmdFile = chooser.getSelectedFile();

        try {
            MapParser.ParsedMap parsedMap = new MapParser().parse(mapFile.getAbsolutePath());
            List<Command> commands = new CommandParser().parse(cmdFile.getAbsolutePath());
            Simulator newSim = new Simulator(parsedMap.getMap(), parsedMap.getRobots(), commands);
            newSim.run();
            this.simulator = newSim;
            this.snapshots = newSim.getSnapshots();
            this.currentFrameIndex = 0;
            refreshView();
        } catch (InvalidInputException | IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Girdi Hatası", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setFont(new Font("SansSerif", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                new EmptyBorder(6, 12, 6, 12)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private static void drawTerrainCell(Graphics2D g2, char symbol, int x, int y, int w, int h) {
        switch (symbol) {
            case 'T':
                g2.setColor(new Color(66, 48, 28));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(217, 155, 67, 160));
                g2.fillOval(x + w / 4, y + h / 3, 4, 4);
                g2.fillOval(x + w / 2, y + h / 2, 3, 3);
                g2.fillOval(x + (2 * w) / 3, y + h / 4, 4, 4);
                break;
            case 'K':
                g2.setColor(new Color(49, 54, 63));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(74, 81, 94));
                g2.fillOval(x + w / 4, y + h / 4, w / 2, h / 2);
                g2.setColor(new Color(32, 36, 44));
                g2.fillOval(x + w / 3, y + h / 3, w / 3, h / 3);
                break;
            case '~':
                g2.setColor(new Color(14, 62, 74));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(56, 189, 248, 170));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawArc(x + 4, y + h / 3, w / 2 - 4, h / 4, 0, 180);
                g2.drawArc(x + w / 2, y + h / 3, w / 2 - 4, h / 4, 180, 180);
                break;
            case 'I':
                g2.setColor(new Color(118, 165, 194));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(219, 238, 250, 180));
                g2.setStroke(new BasicStroke(1.6f));
                g2.drawLine(x + 5, y + h - 6, x + w / 2, y + 5);
                g2.drawLine(x + w / 2, y + h - 6, x + w - 5, y + 6);
                break;
            case 'L':
                g2.setColor(new Color(82, 26, 24));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(249, 115, 22, 190));
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawLine(x + 5, y + h / 2, x + w / 2, y + h / 3);
                g2.drawLine(x + w / 2, y + h / 3, x + w - 5, y + (2 * h) / 3);
                break;
            case 'X':
                g2.setColor(new Color(36, 40, 50));
                g2.fillRect(x, y, w, h);
                g2.setColor(new Color(100, 110, 130));
                g2.setStroke(new BasicStroke(2f));
                g2.drawLine(x + 6, y + 6, x + w - 6, y + h - 6);
                g2.drawLine(x + w - 6, y + 6, x + 6, y + h - 6);
                break;
            case 'H':
                g2.setColor(new Color(22, 62, 44));
                g2.fillRect(x, y, w, h);
                g2.setColor(ACCENT_GREEN);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRect(x + 2, y + 2, w - 4, h - 4);
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, h / 3)));
                FontMetrics fm = g2.getFontMetrics();
                String hStr = "H";
                g2.drawString(hStr, x + (w - fm.stringWidth(hStr)) / 2,
                        y + (h + fm.getAscent()) / 2 - 2);
                break;
            default:
                g2.setColor(new Color(23, 29, 41));
                g2.fillRect(x, y, w, h);
                break;
        }
    }

    private class MapPanel extends JPanel {

        MapPanel() {
            setBackground(PANEL_BG);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            GridMap map = simulator.getMap();
            SimulationStepSnapshot snap = snapshots.get(currentFrameIndex);

            int cols = map.getWidth();
            int rows = map.getHeight();
            int padLeft = 30;
            int padTop = 28;
            int padRight = 14;
            int padBottom = 14;

            int availW = getWidth() - padLeft - padRight;
            int availH = getHeight() - padTop - padBottom;
            int cellSize = Math.max(20, Math.min(availW / cols, availH / rows));

            int gridW = cellSize * cols;
            int gridH = cellSize * rows;
            int originX = padLeft + (availW - gridW) / 2;
            int originY = padTop + (availH - gridH) / 2;

            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Eksen etiketleri
            g2.setColor(TEXT_MUTED);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
            for (int c = 0; c < cols; c++) {
                String lbl = String.valueOf(c);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lbl, originX + c * cellSize + (cellSize - fm.stringWidth(lbl)) / 2, originY - 8);
            }
            for (int r = 0; r < rows; r++) {
                String lbl = String.valueOf(r);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(lbl, originX - fm.stringWidth(lbl) - 8,
                        originY + r * cellSize + (cellSize + fm.getAscent()) / 2 - 2);
            }

            // Zemin hücreleri
            for (int y = 0; y < rows; y++) {
                for (int x = 0; x < cols; x++) {
                    Terrain t = map.getTerrain(x, y);
                    int cx = originX + x * cellSize;
                    int cy = originY + y * cellSize;
                    drawTerrainCell(g2, t.getSymbol(), cx, cy, cellSize, cellSize);
                    g2.setColor(new Color(34, 41, 56));
                    g2.setStroke(new BasicStroke(1f));
                    g2.drawRect(cx, cy, cellSize, cellSize);
                }
            }

            // Robotlar
            for (SimulationStepSnapshot.RobotState rs : snap.getRobotStates()) {
                int cx = originX + rs.getX() * cellSize;
                int cy = originY + rs.getY() * cellSize;
                Color baseColor = ROBOT_COLORS[(rs.getId() - 1) % ROBOT_COLORS.length];

                int margin = Math.max(4, cellSize / 7);
                int d = cellSize - 2 * margin;
                int rx = cx + margin;
                int ry = cy + margin;

                if (rs.getStatus() == RobotStatus.TESLIM) {
                    g2.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(), 130));
                } else if (rs.getStatus() == RobotStatus.ENERJISIZ) {
                    g2.setColor(new Color(120, 125, 138));
                } else {
                    g2.setColor(baseColor);
                }
                g2.fillOval(rx, ry, d, d);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawOval(rx, ry, d, d);

                // Numara
                g2.setFont(new Font("SansSerif", Font.BOLD, Math.max(10, cellSize / 3)));
                FontMetrics fm = g2.getFontMetrics();
                String idStr = String.valueOf(rs.getId());
                g2.drawString(idStr, rx + (d - fm.stringWidth(idStr)) / 2,
                        ry + (d + fm.getAscent()) / 2 - 2);

                // Yön üçgeni
                drawDirectionMarker(g2, rs.getDirection(), rx + d / 2, ry + d / 2, d / 2 + 3);
            }

            g2.dispose();
        }

        private void drawDirectionMarker(Graphics2D g2, Direction dir, int centerX, int centerY, int radius) {
            int tipX = centerX + dir.getDx() * (radius + 4);
            int tipY = centerY + dir.getDy() * (radius + 4);
            int perpX = -dir.getDy() * 4;
            int perpY = dir.getDx() * 4;
            int baseX = centerX + dir.getDx() * (radius - 1);
            int baseY = centerY + dir.getDy() * (radius - 1);

            GeneralPath arrow = new GeneralPath();
            arrow.moveTo(tipX, tipY);
            arrow.lineTo(baseX + perpX, baseY + perpY);
            arrow.lineTo(baseX - perpX, baseY - perpY);
            arrow.closePath();

            g2.setColor(Color.WHITE);
            g2.fill(arrow);
        }
    }
}
