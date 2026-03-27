package LesThreads;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

public class Animation extends JInternalFrame {

    // ===== ORANGE BALL =====
    int x1 = 10, y1 = 100;
    int x1_start = 10, y1_start = 100;

    // ===== BLUE BALL =====
    int x2 = 500, y2 = 100;
    int x2_start = 500, y2_start = 100;

    // ===== RECTANGLE TARGET =====
    Rectangle targetRect;
    boolean targetSet = false;

    // Ball speeds
    int speed1 = 3;
    int speed2 = 5;

    // Movement flags
    boolean isrunning = false;
    boolean movingToTarget1 = false;
    boolean movingToTarget2 = false;
    boolean movingBack1 = false;
    boolean movingBack2 = false;

    // Arrival flags for synchronization
    boolean ball1Arrived = false;
    boolean ball2Arrived = false;

    // Target position (top-left corner of rectangle)
    int targetX, targetY;
    final int RECT_WIDTH = 60;
    final int RECT_HEIGHT = 60;

    // For linear movement calculation
    double a1 = 0, b1 = 0;
    double a2 = 0, b2 = 0;
    int x1_targetCenter, y1_targetCenter;
    int x2_targetCenter, y2_targetCenter;

    JButton start, stop, reset;
    JSlider speedSlider1, speedSlider2;
    JLabel speedLabel1, speedLabel2, statusLabel;
    PanelAnimation pa;
    private final Object lock = new Object();

    // Thread references for resuming
    BallThread ball1Thread;
    BallThread ball2Thread;

    // UI Colors
    private final Color ORANGE_COLOR = new Color(255, 140, 0);
    private final Color BLUE_COLOR = new Color(70, 130, 200);
    private final Color BACKGROUND_COLOR = new Color(245, 245, 250);

    public Animation() {
        super("Ball Animation - Synchronized Movement", true, true, true, true);

        try {
            UIManager.setLookAndFeel(new NimbusLookAndFeel());
        } catch (Exception e) {
            e.printStackTrace();
        }

        setSize(900, 650);
        setLayout(new BorderLayout());
        getContentPane().setBackground(BACKGROUND_COLOR);

        // Create main panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(BACKGROUND_COLOR);

        // ===== TOP CONTROL PANEL =====
        JPanel controlPanel = createControlPanel();
        mainPanel.add(controlPanel, BorderLayout.NORTH);

        // ===== CENTER ANIMATION PANEL =====
        pa = new PanelAnimation();
        pa.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 2),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        mainPanel.add(pa, BorderLayout.CENTER);

        // ===== BOTTOM STATUS PANEL =====
        JPanel statusPanel = createStatusPanel();
        mainPanel.add(statusPanel, BorderLayout.SOUTH);

        getContentPane().add(mainPanel);

        // Setup action listeners
        setupActionListeners();

        setVisible(true);
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(BACKGROUND_COLOR);
        controlPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder(
                        BorderFactory.createLineBorder(new Color(180, 180, 180)),
                        "Control Panel",
                        TitledBorder.LEFT,
                        TitledBorder.TOP,
                        new Font("Arial", Font.BOLD, 14),
                        new Color(70, 70, 70)
                ),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);

        // Ball 1 (Orange) Controls
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        JLabel ball1Label = new JLabel("⚫ Orange Ball:");
        ball1Label.setFont(new Font("Arial", Font.BOLD, 12));
        ball1Label.setForeground(ORANGE_COLOR);
        controlPanel.add(ball1Label, gbc);

        gbc.gridx = 1;
        speedSlider1 = new JSlider(JSlider.HORIZONTAL, 1, 10, speed1);
        speedSlider1.setPreferredSize(new Dimension(150, 40));
        speedSlider1.setMajorTickSpacing(3);
        speedSlider1.setPaintTicks(true);
        speedSlider1.setPaintLabels(true);
        speedSlider1.setBackground(BACKGROUND_COLOR);
        controlPanel.add(speedSlider1, gbc);

        gbc.gridx = 2;
        speedLabel1 = new JLabel("Speed: " + speed1);
        speedLabel1.setFont(new Font("Arial", Font.PLAIN, 11));
        controlPanel.add(speedLabel1, gbc);

        // Ball 2 (Blue) Controls
        gbc.gridx = 3;
        gbc.gridy = 0;
        JLabel ball2Label = new JLabel("🔵 Blue Ball:");
        ball2Label.setFont(new Font("Arial", Font.BOLD, 12));
        ball2Label.setForeground(BLUE_COLOR);
        controlPanel.add(ball2Label, gbc);

        gbc.gridx = 4;
        speedSlider2 = new JSlider(JSlider.HORIZONTAL, 1, 10, speed2);
        speedSlider2.setPreferredSize(new Dimension(150, 40));
        speedSlider2.setMajorTickSpacing(3);
        speedSlider2.setPaintTicks(true);
        speedSlider2.setPaintLabels(true);
        speedSlider2.setBackground(BACKGROUND_COLOR);
        controlPanel.add(speedSlider2, gbc);

        gbc.gridx = 5;
        speedLabel2 = new JLabel("Speed: " + speed2);
        speedLabel2.setFont(new Font("Arial", Font.PLAIN, 11));
        controlPanel.add(speedLabel2, gbc);

        // Buttons Panel
        gbc.gridx = 6;
        gbc.gridy = 0;
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        buttonPanel.setBackground(BACKGROUND_COLOR);

        start = createStyledButton("▶ Start", new Color(50, 205, 50));
        stop = createStyledButton("⏹ Stop", new Color(220, 60, 50));
        reset = createStyledButton("🔄 Reset", new Color(255, 165, 0));

        buttonPanel.add(start);
        buttonPanel.add(stop);
        buttonPanel.add(reset);

        controlPanel.add(buttonPanel, gbc);

        // Add listeners for sliders
        speedSlider1.addChangeListener(e -> {
            speed1 = speedSlider1.getValue();
            speedLabel1.setText("Speed: " + speed1);
            if (ball1Thread != null && isrunning) {
                ball1Thread.updateSpeed(speed1);
            }
        });

        speedSlider2.addChangeListener(e -> {
            speed2 = speedSlider2.getValue();
            speedLabel2.setText("Speed: " + speed2);
            if (ball2Thread != null && isrunning) {
                ball2Thread.updateSpeed(speed2);
            }
        });

        return controlPanel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private JPanel createStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(BACKGROUND_COLOR);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));

        statusLabel = new JLabel("⚡ Click on the animation area to set the target rectangle ⚡");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 12));
        statusLabel.setForeground(new Color(100, 100, 100));
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        statusPanel.add(statusLabel, BorderLayout.CENTER);

        return statusPanel;
    }

    private void setupActionListeners() {
        start.addActionListener(e -> {
            if (!isrunning && targetSet) {
                startAnimation();
            } else if (!targetSet) {
                showMessage("Please click on the animation area to set a target rectangle first!",
                        "No Target Set", JOptionPane.WARNING_MESSAGE);
            } else if (isrunning) {
                showMessage("Animation is already running!", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        stop.addActionListener(e -> {
            if (isrunning) {
                stopAnimation();
                statusLabel.setText("⏸ Animation paused at current position");
                statusLabel.setForeground(new Color(255, 140, 0));
            } else {
                showMessage("No animation is currently running!", "Info", JOptionPane.INFORMATION_MESSAGE);
            }
        });

        reset.addActionListener(e -> {
            resetAnimation();
            statusLabel.setText("🔄 Animation reset. Click on the area to set a new target.");
            statusLabel.setForeground(new Color(100, 100, 100));
        });

        pa.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (!isrunning) {
                    setTargetRectangle(e.getX(), e.getY());
                } else {
                    showMessage("Stop the animation before setting a new target!",
                            "Animation Running", JOptionPane.WARNING_MESSAGE);
                }
            }
        });
    }

    private void setTargetRectangle(int mouseX, int mouseY) {
        targetX = mouseX - RECT_WIDTH/2;
        targetY = mouseY - RECT_HEIGHT/2;

        targetX = Math.max(10, Math.min(targetX, pa.getWidth() - RECT_WIDTH - 10));
        targetY = Math.max(10, Math.min(targetY, pa.getHeight() - RECT_HEIGHT - 50));

        targetRect = new Rectangle(targetX, targetY, RECT_WIDTH, RECT_HEIGHT);
        targetSet = true;

        statusLabel.setText("🎯 Target rectangle set! Press 'Start' to begin animation.");
        statusLabel.setForeground(new Color(50, 205, 50));
        pa.repaint();
    }

    private void startAnimation() {
        isrunning = true;

        boolean isResuming = (ball1Thread != null && ball2Thread != null &&
                !movingToTarget1 && !movingToTarget2 &&
                !movingBack1 && !movingBack2);

        if (!isResuming) {
            if (ball1Thread == null || ball2Thread == null) {
                x1 = x1_start;
                y1 = y1_start;
                x2 = x2_start;
                y2 = y2_start;
            }

            movingToTarget1 = true;
            movingToTarget2 = true;
            movingBack1 = false;
            movingBack2 = false;
            ball1Arrived = false;
            ball2Arrived = false;

            x1_targetCenter = targetX + RECT_WIDTH/2;
            y1_targetCenter = targetY + RECT_HEIGHT/2;
            x2_targetCenter = targetX + RECT_WIDTH/2;
            y2_targetCenter = targetY + RECT_HEIGHT/2;

            if (x1_targetCenter != x1_start) {
                a1 = (y1_targetCenter - y1_start) / (double)(x1_targetCenter - x1_start);
                b1 = y1_start - a1 * x1_start;
            }

            if (x2_targetCenter != x2_start) {
                a2 = (y2_targetCenter - y2_start) / (double)(x2_targetCenter - x2_start);
                b2 = y2_start - a2 * x2_start;
            }
        }

        if (ball1Thread == null || !ball1Thread.isAlive()) {
            ball1Thread = new BallThread(1, speed1);
            ball1Thread.start();
        } else {
            ball1Thread.resumeAnimation();
        }

        if (ball2Thread == null || !ball2Thread.isAlive()) {
            ball2Thread = new BallThread(2, speed2);
            ball2Thread.start();
        } else {
            ball2Thread.resumeAnimation();
        }

        statusLabel.setText("🏃 Animation running - " +
                (isResuming ? "Resuming from last position..." : "Moving to target..."));
        statusLabel.setForeground(new Color(50, 205, 50));
        start.setEnabled(false);
        reset.setEnabled(false);
    }

    private void stopAnimation() {
        isrunning = false;

        if (ball1Thread != null) {
            ball1Thread.pauseAnimation();
        }
        if (ball2Thread != null) {
            ball2Thread.pauseAnimation();
        }

        start.setEnabled(true);
        reset.setEnabled(true);
    }

    private void resetAnimation() {
        isrunning = false;
        targetSet = false;
        ball1Arrived = false;
        ball2Arrived = false;

        x1 = x1_start;
        y1 = y1_start;
        x2 = x2_start;
        y2 = y2_start;

        movingToTarget1 = true;
        movingToTarget2 = true;
        movingBack1 = false;
        movingBack2 = false;

        if (ball1Thread != null) {
            ball1Thread.stopAnimation();
            ball1Thread = null;
        }
        if (ball2Thread != null) {
            ball2Thread.stopAnimation();
            ball2Thread = null;
        }

        synchronized(lock) {
            lock.notifyAll();
        }

        start.setEnabled(true);
        reset.setEnabled(true);
        pa.repaint();
    }

    private void showMessage(String message, String title, int type) {
        JOptionPane.showMessageDialog(this, message, title, type);
    }

    class BallThread extends Thread {
        int ballNumber;
        int speed;
        private volatile boolean paused = false;
        private final Object pauseLock = new Object();

        public BallThread(int ballNumber, int speed) {
            this.ballNumber = ballNumber;
            this.speed = speed;
        }

        public void updateSpeed(int newSpeed) {
            this.speed = newSpeed;
        }

        public void pauseAnimation() {
            paused = true;
        }

        public void resumeAnimation() {
            synchronized(pauseLock) {
                paused = false;
                pauseLock.notifyAll();
            }
        }

        public void stopAnimation() {
            paused = false;
            this.interrupt();
        }

        private void checkPaused() {
            synchronized(pauseLock) {
                while (paused && isrunning) {
                    try {
                        pauseLock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }
                }
            }
        }

        public void run() {
            while (true) {
                checkPaused();

                if (isrunning) {
                    if (ballNumber == 1) {
                        moveBall1();
                    } else {
                        moveBall2();
                    }
                    pa.repaint();
                }

                try {
                    Thread.sleep(30);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        private void moveBall1() {
            if (movingToTarget1) {
                if (Math.abs(x1 - x1_targetCenter) <= speed) {
                    x1 = x1_targetCenter;
                    y1 = y1_targetCenter;
                    movingToTarget1 = false;

                    synchronized(lock) {
                        ball1Arrived = true;
                        pa.repaint();
                        statusLabel.setText("🟠 Orange ball reached the target! Waiting for blue ball...");

                        if (ball1Arrived && ball2Arrived) {
                            lock.notifyAll();
                        } else {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                return;
                            }
                        }

                        movingBack1 = true;
                        movingBack2 = true;
                        statusLabel.setText("✨ Both balls arrived! Returning to start...");

                        if (x1_start != x1_targetCenter) {
                            a1 = (y1_start - y1_targetCenter) / (double)(x1_start - x1_targetCenter);
                            b1 = y1_start - a1 * x1_start;
                        }
                    }
                } else {
                    if (x1 < x1_targetCenter) {
                        x1 += speed;
                    } else {
                        x1 -= speed;
                    }
                    y1 = (int)(a1 * x1 + b1);
                }
            } else if (movingBack1) {
                if (Math.abs(x1 - x1_start) <= speed) {
                    x1 = x1_start;
                    y1 = y1_start;
                    movingBack1 = false;

                    if (!movingBack1 && !movingBack2) {
                        ball1Arrived = false;
                        ball2Arrived = false;
                        isrunning = false;
                        statusLabel.setText("🏁 Animation completed! Both balls are back home.");
                        statusLabel.setForeground(new Color(50, 205, 50));
                        start.setEnabled(true);
                        reset.setEnabled(true);
                    }
                } else {
                    if (x1 < x1_start) {
                        x1 += speed;
                    } else {
                        x1 -= speed;
                    }
                    y1 = (int)(a1 * x1 + b1);
                }
            }
        }

        private void moveBall2() {
            if (movingToTarget2) {
                if (Math.abs(x2 - x2_targetCenter) <= speed) {
                    x2 = x2_targetCenter;
                    y2 = y2_targetCenter;
                    movingToTarget2 = false;

                    synchronized(lock) {
                        ball2Arrived = true;
                        pa.repaint();
                        statusLabel.setText("🔵 Blue ball reached the target! Waiting for orange ball...");

                        if (ball1Arrived && ball2Arrived) {
                            lock.notifyAll();
                        } else {
                            try {
                                lock.wait();
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                return;
                            }
                        }

                        movingBack1 = true;
                        movingBack2 = true;

                        if (x2_start != x2_targetCenter) {
                            a2 = (y2_start - y2_targetCenter) / (double)(x2_start - x2_targetCenter);
                            b2 = y2_start - a2 * x2_start;
                        }
                    }
                } else {
                    if (x2 < x2_targetCenter) {
                        x2 += speed;
                    } else {
                        x2 -= speed;
                    }
                    y2 = (int)(a2 * x2 + b2);
                }
            } else if (movingBack2) {
                if (Math.abs(x2 - x2_start) <= speed) {
                    x2 = x2_start;
                    y2 = y2_start;
                    movingBack2 = false;
                } else {
                    if (x2 < x2_start) {
                        x2 += speed;
                    } else {
                        x2 -= speed;
                    }
                    y2 = (int)(a2 * x2 + b2);
                }
            }
        }
    }

    class PanelAnimation extends JPanel {
        private Timer pulseTimer;
        private float pulseAlpha = 0.3f;
        private boolean pulseIncreasing = true;

        public PanelAnimation() {
            setBackground(new Color(250, 250, 255));

            pulseTimer = new Timer(50, e -> {
                if (targetSet && !isrunning) {
                    if (pulseIncreasing) {
                        pulseAlpha += 0.02f;
                        if (pulseAlpha >= 0.8f) pulseIncreasing = false;
                    } else {
                        pulseAlpha -= 0.02f;
                        if (pulseAlpha <= 0.3f) pulseIncreasing = true;
                    }
                    repaint();
                }
            });
            pulseTimer.start();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int d = 50;

            g2d.setColor(new Color(240, 240, 245));
            for (int i = 0; i < getWidth(); i += 30) {
                g2d.drawLine(i, 0, i, getHeight());
                g2d.drawLine(0, i, getWidth(), i);
            }

            g2d.setColor(ORANGE_COLOR);
            g2d.fillOval(x1_start - 5, y1_start - 25, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawString("Start", x1_start - 15, y1_start - 15);

            g2d.setColor(BLUE_COLOR);
            g2d.fillOval(x2_start - 5, y2_start - 25, 10, 10);
            g2d.setColor(Color.BLACK);
            g2d.drawString("Start", x2_start - 15, y2_start - 15);

            if (targetSet) {
                if (!isrunning) {
                    g2d.setColor(new Color(255, 100, 100, (int)(pulseAlpha * 255)));
                } else {
                    g2d.setColor(new Color(255, 100, 100, 150));
                }
                g2d.fillRect(targetX, targetY, RECT_WIDTH, RECT_HEIGHT);

                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(3));
                g2d.drawRect(targetX, targetY, RECT_WIDTH, RECT_HEIGHT);

                g2d.setColor(Color.RED);
                g2d.setStroke(new BasicStroke(2));
                int centerX = targetX + RECT_WIDTH/2;
                int centerY = targetY + RECT_HEIGHT/2;
                g2d.drawLine(centerX - 15, centerY, centerX + 15, centerY);
                g2d.drawLine(centerX, centerY - 15, centerX, centerY + 15);

                g2d.setColor(new Color(200, 0, 0));
                g2d.setFont(new Font("Arial", Font.BOLD, 12));
                g2d.drawString("TARGET", targetX + RECT_WIDTH/2 - 25, targetY - 5);
            }

            g2d.setColor(new Color(0, 0, 0, 50));
            g2d.fillOval(x1 + 5, y1 - d/2 + 5, d, d);
            g2d.fillOval(x2 + 5, y2 - d/2 + 5, d, d);

            RadialGradientPaint orangeGrad = new RadialGradientPaint(
                    x1 + d/3, y1 - d/2 + d/3, d/3,
                    new float[]{0f, 1f},
                    new Color[]{ORANGE_COLOR.brighter(), ORANGE_COLOR.darker()}
            );
            g2d.setPaint(orangeGrad);
            g2d.fillOval(x1, y1 - d/2, d, d);

            RadialGradientPaint blueGrad = new RadialGradientPaint(
                    x2 + d/3, y2 - d/2 + d/3, d/3,
                    new float[]{0f, 1f},
                    new Color[]{BLUE_COLOR.brighter(), BLUE_COLOR.darker()}
            );
            g2d.setPaint(blueGrad);
            g2d.fillOval(x2, y2 - d/2, d, d);

            g2d.setColor(new Color(255, 255, 255, 150));
            g2d.fillOval(x1 + 10, y1 - d/2 + 10, 15, 15);
            g2d.fillOval(x2 + 10, y2 - d/2 + 10, 15, 15);

            if (ball1Arrived && ball2Arrived && targetSet) {
                g2d.setColor(new Color(0, 255, 0, 100));
                g2d.fillRect(targetX, targetY, RECT_WIDTH, RECT_HEIGHT);
            }
        }
    }
}