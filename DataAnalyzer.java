import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.TreeSet;
import java.util.function.Predicate;


//Finds averages, best and worst days, correlations, and grouping.
public class DataAnalyzer {

    /** This array contains the names of the factors that I evaluated to be impacting mood. */
    public static final String[] FACTORS = {"parents", "friends", "meals", "sleep", "homework"};

    private ArrayList<DayEntry> entries;
    /**
     * Creates an analyzer to analyze the entries.
     * @param entries --> the days to analyze
     */
    public DataAnalyzer(ArrayList<DayEntry> entries) {
        this.entries = entries;
    }

    /**
     * Method overloading: average of one field over ALL days.
     *
     * @param field one of parents, friends, meals, sleep, homework, mood
     * @return the average, or 0 if there is no data
     */
    public double average(String field) {
        if (entries.size() == 0) {
            return 0;
        }
        double total = 0;
        for (DayEntry e : entries) {
            total = total + e.getValue(field);
        }
        return total / entries.size();
    }

    /**
     * METHOD OVERLOADING: same name, but added a parameter.
     * Average of one field for only one day type.
     *
     * @param field   the field name
     * @param dayType SCHOOL or WEEKEND
     * @return the average, or 0 if no days match
     */
    public double average(String field, String dayType) {
        double total = 0;
        int count = 0;
        for (DayEntry e : entries) {
            if (e.getDayType().equals(dayType)) {
                total = total + e.getValue(field);
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        return total / count;
    }

    /**
     * This method finds the days with the highest moods.
     * @return all days tied for best
     */
    public ArrayList<DayEntry> bestDays() {
        int highest = -2;
        for (DayEntry e : entries) {
            if (e.getMood() > highest) {
                highest = e.getMood();
            }
        }
        ArrayList<DayEntry> result = new ArrayList<DayEntry>();
        for (DayEntry e : entries) {
            if (e.getMood() == highest) {
                result.add(e);
            }
        }
        return result;
    }

    /**
     * This method finds all the days with the lowest mood.
     *
     * @return all days tied for worst
     */
    public ArrayList<DayEntry> worstDays() {
        int lowest = 2;
        for (DayEntry e : entries) {
            if (e.getMood() < lowest) {
                lowest = e.getMood();
            }
        }
        ArrayList<DayEntry> result = new ArrayList<DayEntry>();
        for (DayEntry e : entries) {
            if (e.getMood() == lowest) {
                result.add(e);
            }
        }
        return result;
    }

    /**
     * Calculates Pearson correlation between two fields. The answer is between -1 and 1.
     * Close to 1 means they rise together, close to -1 means one rises while the other falls, close to 0 means no straight-line relationship.
     *
     * @param a name of the first field
     * @param b name of the second field
     * @return the correlation, or 0 if it cannot be calculated
     */
    public double correlation(String a, String b) {
        if (entries.size() < 2) {
            return 0;
        }
        double meanA = average(a);
        double meanB = average(b);
        double top = 0; // adds up (a - meanA) * (b - meanB)
        double sumA = 0; // adds up (a - meanA) squared
        double sumB = 0; // adds up (b - meanB) squared
        for (DayEntry e : entries) {
            double diffA = e.getValue(a) - meanA;
            double diffB = e.getValue(b) - meanB;
            top = top + diffA * diffB;
            sumA = sumA + diffA * diffA;
            sumB = sumB + diffB * diffB;
        }
        if (sumA == 0 || sumB == 0) {
            return 0; // a field that never changes has no correlation
        }
        return top / Math.sqrt(sumA * sumB);
    }

    /**
     * Correlation of every factor with mood.
     * hashmap is used to look up the values by their name
     *
     * @return map from factor name to its correlation with mood
     */
    public HashMap<String, Double> correlationsWithMood() {
        HashMap<String, Double> map = new HashMap<String, Double>();
        for (String factor : FACTORS) {
            map.put(factor, correlation(factor, "mood"));
        }
        return map;
    }

    /**
     * LAMBDA + STREAM: average mood of only the days that pass a test. lambda code assisted by AI
     *
     * @param test a lambda that returns true for the days we want
     * @return the average mood of those days, or 0 if none match
     */
    public double averageMoodWhere(Predicate<DayEntry> test) {
        return entries.stream()
                .filter(test)
                .mapToInt(e -> e.getMood())
                .average()
                .orElse(0);
    }

    /**
     * How many days pass a test (also uses a stream).
     *
     * @param test a lambda that returns true for the days we want
     * @return the number of matching days
     */
    public int countWhere(Predicate<DayEntry> test) {
        return (int) entries.stream().filter(test).count();
    }

    /**
     * I used Hashset because we only want to know about which day types exist.
     * Hashsets never hold duplicates, and we don't have to worry about following an order. 
     *
     * @return the set of day types in the data
     */
    public HashSet<String> dayTypes() {
        HashSet<String> types = new HashSet<String>();
        for (DayEntry e : entries) {
            types.add(e.getDayType());
        }
        return types;
    }

    /**
     * Using a treeset was a good choice because it doesn't allow duplicates and keeps the dates in order.
     * @return the sorted set of dates
     */
    public TreeSet<String> sortedDates() {
        TreeSet<String> dates = new TreeSet<String>();
        for (DayEntry e : entries) {
            dates.add(e.getDate());
        }
        return dates;
    }

    /** Makes a number into text with 2 decimals. */
    private String fmt(double number) {
        return String.format("%.2f", number);
    }

    /**
     * Builds the full text report shown in the Analysis tab and in --report mode.
     *
     * @return the report, or an error message if there is no data
     */
    // printed format design was assisted by AI to make the output look unifom
    public String report() {
        if (entries.size() == 0) {
            return "ERROR: no data was found in the file, so there is nothing to analyze.";
        }
        String text = "";
        text += "Days analyzed: " + entries.size() + " (" + sortedDates().first()
                + " to " + sortedDates().last() + ")\n";
        text += "Day types found: " + dayTypes() + "\n\n";

        text += "AVERAGES\n";
        text += "  Time with parents: " + fmt(average("parents")) + " hr\n";
        text += "  Time with friends: " + fmt(average("friends")) + " hr\n";
        text += "  Meals eaten:       " + fmt(average("meals")) + "\n";
        text += "  Sleep:             " + fmt(average("sleep")) + " hr\n";
        text += "  Homework:          " + fmt(average("homework")) + " hr\n";
        text += "  Mood:              " + fmt(average("mood")) + "\n\n";

        text += "BEST DAYS (highest mood)\n";
        for (DayEntry e : bestDays()) {
            text += "  " + e.describe() + "\n";
        }
        text += "WORST DAYS (lowest mood)\n";
        Iterator<DayEntry> it = worstDays().iterator();   // ITERATOR
        while (it.hasNext()) {
            text += "  " + it.next().describe() + "\n";
        }

        text += "\nCORRELATION WITH MOOD (-1 to 1)\n";
        HashMap<String, Double> corr = correlationsWithMood();
        for (String factor : FACTORS) {
            text += "  " + factor + " vs mood: " + fmt(corr.get(factor)) + "\n";
        }
        text += "  sleep vs homework: " + fmt(correlation("sleep", "homework")) + "\n";
        text += "  parents vs meals:  " + fmt(correlation("parents", "meals")) + "\n";

        text += "\nGROUPED AVERAGES (average mood)\n";
        text += "  Under 1 hr with parents: " + fmt(averageMoodWhere(e -> e.getParentsHrs() < 1))
                + "  (" + countWhere(e -> e.getParentsHrs() < 1) + " days)\n";
        text += "  1 to 3 hr with parents:  " + fmt(averageMoodWhere(e -> e.getParentsHrs() >= 1 && e.getParentsHrs() < 3))
                + "  (" + countWhere(e -> e.getParentsHrs() >= 1 && e.getParentsHrs() < 3) + " days)\n";
        text += "  3+ hr with parents:      " + fmt(averageMoodWhere(e -> e.getParentsHrs() >= 3))
                + "  (" + countWhere(e -> e.getParentsHrs() >= 3) + " days)\n";
        text += "  2 meals:                 " + fmt(averageMoodWhere(e -> e.getMeals() == 2)) + "\n";
        text += "  3 meals:                 " + fmt(averageMoodWhere(e -> e.getMeals() == 3)) + "\n";
        text += "  School days:             " + fmt(averageMoodWhere(e -> e.getDayType().equals("SCHOOL"))) + "\n";
        text += "  Weekend days:            " + fmt(averageMoodWhere(e -> e.getDayType().equals("WEEKEND"))) + "\n";
        text += "  Average sleep on school days:  " + fmt(average("sleep", "SCHOOL")) + " hr\n";
        text += "  Average sleep on weekend days: " + fmt(average("sleep", "WEEKEND")) + " hr\n";

        text += "\nWHAT THIS DOES NOT SHOW\n";
        text += "  With only " + entries.size() + " days, one odd day can change a correlation a lot.\n";
        text += "  Correlation is not causation. Two things can move together because of a third\n";
        text += "  cause, like a holiday break that changed my sleep, food, and family time at once.\n";
        return text;
    }
}