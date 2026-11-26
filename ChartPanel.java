import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JPanel;

/**
 * The simple DRAWING part of the project. It draws one of two charts:
 * "mood"  = a line graph of mood on every day
 * "corr"  = a bar graph of how strongly each factor is linked to mood
 */
public class ChartPanel extends JPanel {

    private String chartType;
    private ArrayList<DayEntry> entries = new ArrayList<DayEntry>();

    /**
     * Creates a chart panel.
     *
     * @param chartType either "mood" or "corr"
     */
    public ChartPanel(String chartType) {
        this.chartType = chartType;
        setBackground(Color.WHITE);
    }

    /**
     * Gives the panel new data and redraws it.
     *
     * @param entries the days to draw
     */
    public void setEntries(ArrayList<DayEntry> entries) {
        this.entries = entries;
        repaint();
    }

    /**
     * Swing calls this whenever the panel needs to be drawn.
     *
     * @param g the pen used to draw
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // If there is no data, print an error message instead of drawing.
        if (entries.size() == 0) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("ERROR: no data found in the file, so there is nothing to draw.", 30, 60);
            return;
        }

        if (chartType.equals("mood")) {
            drawMoodLine(g);
        } else {
            drawCorrelationBars(g);
        }
    }

    /** Draws the heading in a big, bold, colored font. */
    private void drawHeading(Graphics g, String title) {
        g.setColor(new Color(30, 60, 130));
        g.setFont(new Font("Georgia", Font.BOLD | Font.ITALIC, 26));
        g.drawString(title, 40, 45);
    }

    /** Line graph: x = day number, y = mood from -2 to 2. */
    private void drawMoodLine(Graphics g) {
        drawHeading(g, "My Mood Each Day (-2 tired to +2 energetic)");

        int left = 70;
        int top = 90;
        int width = getWidth() - 120;
        int height = getHeight() - 160;

        // Draw one horizontal line for each mood value, with a label on the left.
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        for (int mood = -2; mood <= 2; mood++) {
            int y = top + (2 - mood) * height / 4;
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(left, y, left + width, y);
            g.setColor(Color.BLACK);
            g.drawString("" + mood, 40, y + 5);
        }

        // Draw the mood line and a dot for each day.
        int count = entries.size();
        int lastX = 0;
        int lastY = 0;
        for (int i = 0; i < count; i++) {
            DayEntry e = entries.get(i);
            int x = left;
            if (count > 1) {
                x = left + i * width / (count - 1);
            }
            int y = top + (2 - e.getMood()) * height / 4;

            if (i > 0) {
                g.setColor(new Color(200, 60, 60));
                g.drawLine(lastX, lastY, x, y);
            }
            g.setColor(new Color(200, 60, 60));
            g.fillOval(x - 5, y - 5, 10, 10);

            // Label every date, small and tilted-free, just the month-day part.
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.PLAIN, 10));
            g.drawString(e.getDate().substring(5), x - 14, top + height + 25);
            lastX = x;
            lastY = y;
        }
    }

    /** Bar graph: one bar for each factor. Up = positive correlation, down = negative. */
    private void drawCorrelationBars(Graphics g) {
        drawHeading(g, "How Strongly Each Factor Links to Mood");

        DataAnalyzer analyzer = new DataAnalyzer(entries);
        HashMap<String, Double> corr = analyzer.correlationsWithMood();

        int left = 70;
        int top = 90;
        int width = getWidth() - 120;
        int height = getHeight() - 160;
        int middleY = top + height / 2;          // the zero line
        int slot = width / DataAnalyzer.FACTORS.length;

        g.setColor(Color.BLACK);
        g.drawLine(left, middleY, left + width, middleY);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        g.drawString("+1", 40, top + 5);
        g.drawString("0", 50, middleY + 5);
        g.drawString("-1", 42, top + height + 5);

        for (int i = 0; i < DataAnalyzer.FACTORS.length; i++) {
            String factor = DataAnalyzer.FACTORS[i];
            double value = corr.get(factor);
            int barHeight = (int) (value * height / 2);   // positive goes up, negative goes down
            int x = left + i * slot + slot / 4;
            int barWidth = slot / 2;

            if (value >= 0) {
                g.setColor(new Color(40, 150, 80));       // green for positive
                g.fillRect(x, middleY - barHeight, barWidth, barHeight);
            } else {
                g.setColor(new Color(200, 60, 60));       // red for negative
                g.fillRect(x, middleY, barWidth, -barHeight);
            }
            g.setColor(Color.BLACK);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(factor, x, top + height + 25);
            g.drawString(String.format("%.2f", value), x, top - 8);
        }
    }
}
