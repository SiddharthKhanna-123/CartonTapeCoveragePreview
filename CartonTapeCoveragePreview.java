import javax.swing.*;
import java.awt.*;

public class CartonTapeCoveragePreview extends JFrame {
    private JSlider coverageSlider;
    private JLabel statusLabel;
    private CartonPanel cartonPanel;

    public CartonTapeCoveragePreview() {
        setTitle("Carton Tape Coverage Preview [Java Swing]");
        setSize(840, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        getContentPane().setBackground(new Color(240, 244, 248));
        setLayout(new BorderLayout());

        buildUI();
    }

    private void buildUI() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(240, 244, 248));
        header.setBorder(BorderFactory.createEmptyBorder(16, 20, 10, 20));

        JLabel title = new JLabel("Carton Tape Coverage Preview");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(30, 41, 59));

        JLabel subtitle = new JLabel("Adjust the tape strip length to ensure complete seal coverage across carton seams.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(new Color(100, 116, 139));

        JPanel box = new JPanel(new GridLayout(2, 1, 0, 2));
        box.setBackground(new Color(240, 244, 248));
        box.add(title);
        box.add(subtitle);
        header.add(box, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Main panel
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(203, 213, 225), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        // Carton graphic panel
        cartonPanel = new CartonPanel(70);
        cartonPanel.setPreferredSize(new Dimension(800, 220));
        panel.add(cartonPanel, BorderLayout.CENTER);

        // Slider row
        coverageSlider = new JSlider(50, 100, 70);
        coverageSlider.setMajorTickSpacing(10);
        coverageSlider.setPaintTicks(true);
        coverageSlider.setPaintLabels(true);
        coverageSlider.setBackground(Color.WHITE);
        coverageSlider.addChangeListener(e -> {
            cartonPanel.setCoverage(coverageSlider.getValue());
            updateStatus();
        });

        JPanel sliderRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        sliderRow.setBackground(Color.WHITE);
        sliderRow.add(new JLabel("Tape Coverage (%):"));
        sliderRow.add(coverageSlider);

        // Status label
        statusLabel = new JLabel("Status: Insufficient coverage.", JLabel.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        statusLabel.setForeground(new Color(220, 38, 38));

        JPanel bottomPanel = new JPanel(new GridLayout(2, 1, 4, 4));
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(sliderRow);
        bottomPanel.add(statusLabel);

        panel.add(bottomPanel, BorderLayout.SOUTH);
        add(panel, BorderLayout.CENTER);
    }

    private void updateStatus() {
        int val = coverageSlider.getValue();
        if (val >= 90) {
            statusLabel.setText("\uD83C\uDF89 Complete tape coverage achieved! Seam sealed.");
            statusLabel.setForeground(new Color(16, 185, 129));
        } else {
            statusLabel.setText("\u26A0\uFE0F Incomplete coverage (" + val + "%). Minimum 90% required.");
            statusLabel.setForeground(new Color(220, 38, 38));
        }
    }

    // Inner panel that draws the carton seam + tape graphic
    static class CartonPanel extends JPanel {
        private int coverage;

        CartonPanel(int coverage) {
            this.coverage = coverage;
            setBackground(Color.WHITE);
        }

        void setCoverage(int coverage) {
            this.coverage = coverage;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int cx = getWidth() / 2;
            int cy = getHeight() / 2;

            // Carton box
            g2.setColor(new Color(226, 232, 240));
            g2.fillRect(cx - 160, cy - 60, 320, 120);
            g2.setColor(new Color(148, 163, 184));
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(cx - 160, cy - 60, 320, 120);

            // Carton label
            g2.setColor(new Color(100, 116, 139));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            g2.drawString("Carton Seam", cx - 36, cy + 5);

            // Seam line (centre of box top)
            g2.setColor(new Color(71, 85, 105));
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{6, 4}, 0));
            g2.drawLine(cx - 160, cy - 60, cx + 160, cy - 60);
            g2.setStroke(new BasicStroke(1));

            // Tape strip (proportional to coverage)
            int seamWidth = 320;
            int tapeWidth = (int) (seamWidth * coverage / 100.0);
            int tapeX = cx - seamWidth / 2;
            boolean sufficient = coverage >= 90;
            g2.setColor(sufficient ? new Color(16, 185, 129, 160) : new Color(251, 191, 36, 180));
            g2.fillRect(tapeX, cy - 75, tapeWidth, 30);
            g2.setColor(sufficient ? new Color(16, 185, 129) : new Color(217, 119, 6));
            g2.setStroke(new BasicStroke(1.5f));
            g2.drawRect(tapeX, cy - 75, tapeWidth, 30);

            // Coverage label on tape
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            g2.setColor(new Color(30, 41, 59));
            g2.drawString(coverage + "%", tapeX + tapeWidth / 2 - 12, cy - 55);

            // Min-required marker
            int minX = tapeX + (int) (seamWidth * 0.9);
            g2.setColor(new Color(220, 38, 38));
            g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 1, new float[]{4, 3}, 0));
            g2.drawLine(minX, cy - 85, minX, cy - 40);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
            g2.drawString("90% min", minX + 3, cy - 78);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CartonTapeCoveragePreview().setVisible(true));
    }
}
