import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/**
 * The window has 5 tabs in its "navbar" with places to add a tab, see the data table, and see analysis text, and the two charts.
 * GUI components used (9): JLabel, JTextField, JButton, JComboBox, JRadioButton,
 * JSlider, JTextArea, JTable, JTabbedPane.
 */
public class WellnessGUI extends JFrame {

    private String filePath;
    private ArrayList<DayEntry> entries;

    // Input parts
    private JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private JComboBox<String> typeBox = new JComboBox<String>(new String[]{"SCHOOL", "WEEKEND"});
    private JTextField parentsField = new JTextField("0", 6);
    private JTextField friendsField = new JTextField("0", 6);
    private JTextField sleepField = new JTextField("7", 6);
    private JTextField homeworkField = new JTextField("0", 6);
    private JSlider mealsSlider = new JSlider(0, 6, 3);
    private JRadioButton[] moodButtons = new JRadioButton[5];   // ARRAY of radio buttons
    private ButtonGroup moodGroup = new ButtonGroup();
    private JTextArea notesArea = new JTextArea(3, 20);
    private JLabel statusLabel = new JLabel(" ");

    // Output components
    private DefaultTableModel tableModel = new DefaultTableModel(new String[]{"Date", "Type", "Parents hr", "Friends hr", "Meals", "Sleep hr", "Homework hr", "Mood", "Notes"}, 0);
    private JTextArea reportArea = new JTextArea();
    private ChartPanel moodChart = new ChartPanel("mood");
    private ChartPanel corrChart = new ChartPanel("corr");

    /**
     * creates the window
     * @param filePath the CSV file to save into
     * @param entries  the entries that were already loaded
     */
    public WellnessGUI(String filePath, ArrayList<DayEntry> entries) {
        super("Student Mood Tracker");
        this.filePath = filePath;
        this.entries = entries;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 650);
        setLocationRelativeTo(null);

        reportArea.setEditable(false);
        reportArea.setFont(new Font("Monospaced", Font.PLAIN, 13));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Add a Day", buildFormPanel());
        tabs.addTab("Data", new JScrollPane(new JTable(tableModel)));
        tabs.addTab("Analysis", new JScrollPane(reportArea));
        tabs.addTab("Mood Chart", moodChart);
        tabs.addTab("Correlations", corrChart);
        add(tabs);

        refresh();
    }

    // creates the "Add a Day" tab.
    private JPanel buildFormPanel() {
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        form.add(new JLabel("Date (yyyy-MM-dd):"));
        form.add(dateField);
        form.add(new JLabel("Day type:"));
        form.add(typeBox);
        form.add(new JLabel("Hours talking to parents:"));
        form.add(parentsField);
        form.add(new JLabel("Hours with friends:"));
        form.add(friendsField);
        form.add(new JLabel("Hours of sleep last night:"));
        form.add(sleepField);
        form.add(new JLabel("Hours of homework:"));
        form.add(homeworkField);

        form.add(new JLabel("Meals eaten:"));
        mealsSlider.setMajorTickSpacing(1);
        mealsSlider.setPaintTicks(true);
        mealsSlider.setPaintLabels(true);
        form.add(mealsSlider);

        form.add(new JLabel("Mood:"));
        JPanel moodPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        String[] names = {"-2 sad/tired", "-1 slightly tired", "0 neutral", "1 slightly energetic", "2 very energetic"};
        for (int i = 0; i < 5; i++) {
            moodButtons[i] = new JRadioButton(names[i]);
            moodGroup.add(moodButtons[i]);
            moodPanel.add(moodButtons[i]);
        }
        moodButtons[2].setSelected(true);       // start on 0
        form.add(moodPanel);

        form.add(new JLabel("Notes (optional):"));
        form.add(new JScrollPane(notesArea));

        JButton saveButton = new JButton("Save Day");
        saveButton.addActionListener(e -> saveDay());
        form.add(saveButton);
        form.add(statusLabel);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        return wrapper;
    }

    // save day button method
    private void saveDay() {
        try {
            // Turn the text boxes into numbers, a badly formatted number throws an exception.
            double parents = Double.parseDouble(parentsField.getText().trim());
            double friends = Double.parseDouble(friendsField.getText().trim());
            double sleep = Double.parseDouble(sleepField.getText().trim());
            double homework = Double.parseDouble(homeworkField.getText().trim());
            int meals = mealsSlider.getValue();

            // Find which mood radio button is selected: index 0 means -2, index 4 means 2.
            int mood = 0;
            for (int i = 0; i < 5; i++) {
                if (moodButtons[i].isSelected()) {
                    mood = i - 2;
                }
            }

            String date = dateField.getText().trim();
            String type = (String) typeBox.getSelectedItem();
            String notes = notesArea.getText();

            // Polymorphism: the variable is DayEntry, but object is weekend or schoolday.
            DayEntry entry;
            if (type.equals("WEEKEND")) {
                entry = new WeekendDay(date, parents, friends, meals, sleep, homework, mood, notes);
            } else {
                entry = new SchoolDay(date, parents, friends, meals, sleep, homework, mood, notes);
            }

            // not allowing same date more than once.
            for (DayEntry existing : entries) {
                if (existing.getDate().equals(entry.getDate())) {
                    throw new InvalidEntryException("There is already an entry for " + date + ".");
                }
            }

            entries.add(entry);
            FileManager.save(entries, filePath);
            refresh();
            statusLabel.setForeground(new Color(0, 130, 0));
            statusLabel.setText("Saved " + date);
            notesArea.setText("");

        } catch (NumberFormatException ex) {
            showError("Please type numbers only (like 1.5) in the hour boxes.");
        } catch (InvalidEntryException ex) {
            showError(ex.getMessage());
        } catch (IOException ex) {
            showError("Could not write the file: " + ex.getMessage());
        }
    }

    // red error message
    private void showError(String message) {
        statusLabel.setForeground(Color.RED);
        statusLabel.setText("Not saved");
        JOptionPane.showMessageDialog(this, message, "Please fix this", JOptionPane.ERROR_MESSAGE);
    }

    // refreshes the whole window
    private void refresh() {
        tableModel.setRowCount(0);
        for (DayEntry e : entries) {
            tableModel.addRow(new Object[]{e.getDate(), e.getDayType(), e.getParentsHrs(), e.getFriendsHrs(),
                    e.getMeals(), e.getSleepHrs(), e.getHomeworkHrs(), e.getMood(), e.getNotes()});
        }
        reportArea.setText(new DataAnalyzer(entries).report());
        reportArea.setCaretPosition(0);
        moodChart.setEntries(entries);
        corrChart.setEntries(entries);
    }
}