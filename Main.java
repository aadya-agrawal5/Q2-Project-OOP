import java.util.ArrayList;
public class Main {

    public static void main(String[] args) {
        String path = "wellness_data.csv";
        boolean reportOnly = false;
        for (String arg : args) {
            if (arg.equals("--report")) {
                reportOnly = true;
            } else {
                path = arg;
            }
        }

        ArrayList<DayEntry> entries = FileManager.load(path);

        // polymorphism: entries holds DayEntry references, but each describe() call runs the SchoolDay or WeekendDay version of the method.
        for (DayEntry e : entries) {
            System.out.println(e.describe());
        }

        if (reportOnly) {
            System.out.println();
            System.out.println(new DataAnalyzer(entries).report());
        } else {
            WellnessGUI window = new WellnessGUI(path, entries);
            window.setVisible(true);
        }
    }
}