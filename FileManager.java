import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

/**
 * Reads and writes the CSV file
 */
public class FileManager {

    /**
     * Reads the CSV file. If there is a bad line, the program returns a message rather than crashing.
     * @param path the file name
     * @return a list of entries (empty if the file is missing)
     */
    public static ArrayList<DayEntry> load(String path) {
        // I chose ArrayList because we do not know how many days there are, and ArrayList do not have a fixed size and are able to grow.
        ArrayList<DayEntry> list = new ArrayList<DayEntry>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(path));
            String line = reader.readLine(); // the first line is skipped because it is a header
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().equals("")) {
                    continue; // it skips any lines that are empty
                }
                try {
                    list.add(makeEntry(line));
                } catch (InvalidEntryException e) {
                    System.out.println("Skipped line " + lineNumber + ": " + e.getMessage());
                } catch (NumberFormatException e) {
                    System.out.println("Skipped line " + lineNumber + ": a number was not a number.");
                } catch (ArrayIndexOutOfBoundsException e) {
                    System.out.println("Skipped line " + lineNumber + ": not enough columns.");
                }
            }
            reader.close();
        } catch (IOException e) {
            System.out.println("ERROR: could not read " + path + " (" + e.getMessage() + ")");
        }
        return list;
    }

    /**
     * Turns CSV line into a one day type: SchoolDay or a WeekendDay.
     * @param line --> one line of the file
     * @return the new entry
     * @throws InvalidEntryException if a value is not allowed
     */
    private static DayEntry makeEntry(String line) throws InvalidEntryException {
        String[] parts = line.split(",", -1);
        String date = parts[0];
        String type = parts[1];
        double parents = Double.parseDouble(parts[2]);
        double friends = Double.parseDouble(parts[3]);
        int meals = Integer.parseInt(parts[4]);
        double sleep = Double.parseDouble(parts[5]);
        double homework = Double.parseDouble(parts[6]);
        int mood = Integer.parseInt(parts[7]);
        String notes = parts[8];

        // below is a representation of polymorphism because both branches give back a DayEntry reference, although different.
        if (type.equals("WEEKEND")) {
            return new WeekendDay(date, parents, friends, meals, sleep, homework, mood, notes);
        } else {
            return new SchoolDay(date, parents, friends, meals, sleep, homework, mood, notes);
        }
    }

    /**
     * Writes the header and every entry to the file.
     * @param entries --> the entries to save
     * @param path --> the file name
     * @throws IOException if the file cannot be written
     */
    public static void save(ArrayList<DayEntry> entries, String path) throws IOException {
        PrintWriter writer = new PrintWriter(new FileWriter(path));
        writer.println("date,dayType,parentsHrs,friendsHrs,meals,sleepHrs,homeworkHrs,mood,notes");
        for (DayEntry e : entries) {              // enhanced for-each loop
            writer.println(e.toCsv());
        }
        writer.close();
    }
}
