import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * This is a superclass. https://www.w3schools.com/java/java_inheritance.asp
 */
// Acknowledgements: I used AI to help me format my @param @throws @return tag comments.
public abstract class DayEntry {

    private String date;
    private double parentsHrs;
    private double friendsHrs;
    private int meals;
    private double sleepHrs;
    private double homeworkHrs;
    private int mood;
    private String notes;

    /**
     * Create a data entry. Calls setter methods to assign values to fields.
     *
     * @param date is the date as text, like 2026-12-09
     * @param parentsHrs is the hours talking to parents
     * @param friendsHrs is hours with friends
     * @param meals is number of meals eaten
     * @param sleepHrs is hours of sleep the night before
     * @param homeworkHrs is hours of homework
     * @param mood is mood from -2 to 2 scale
     * @param notes is optional note
     * @throws InvalidEntryException if any value is not allowed
     */
    public DayEntry(String date, double parentsHrs, double friendsHrs, int meals,
                    double sleepHrs, double homeworkHrs, int mood, String notes)
            throws InvalidEntryException {
        setDate(date);
        setParentsHrs(parentsHrs);
        setFriendsHrs(friendsHrs);
        setMeals(meals);
        setSleepHrs(sleepHrs);
        setHomeworkHrs(homeworkHrs);
        setMood(mood);
        setNotes(notes);
    }

    /**
     * ABSTRACTION: the abstract method. Each subclass must write its own version.
     * @return the day type text, such as SCHOOL or WEEKEND
     */
    public abstract String getDayType();

    // Accessor methods are below

    /** @return the date text */
    public String getDate() {
        return date;
    }

    /** @return hours talking to parents */
    public double getParentsHrs() {
        return parentsHrs;
    }

    /** @return hours with friends */
    public double getFriendsHrs() {
        return friendsHrs;
    }

    /** @return meals eaten */
    public int getMeals() {
        return meals;
    }

    /** @return hours of sleep the night before */
    public double getSleepHrs() {
        return sleepHrs;
    }

    /** @return hours of homework */
    public double getHomeworkHrs() {
        return homeworkHrs;
    }

    /** @return mood from -2 to 2 */
    public int getMood() {
        return mood;
    }

    /** @return the note, never null */
    public String getNotes() {
        return notes;
    }

    // Mutator methods are below
    // This project uses encapsulation: each one checks the value first. This is shown below.

    /**
     * Mutates, and assigns the date. Has to be formatted as yyyy-MM-dd and is required to be a real date.
     * @param date --> the date text
     * @throws InvalidEntryException if the date is not valid using the InvalidEntryException class
     */
    public void setDate(String date) throws InvalidEntryException {
        try {
            LocalDate.parse(date.trim());   // if the date is bad, this will result in InvalidEntryException, as shown below
        } catch (DateTimeParseException e) {
            throw new InvalidEntryException("Date must look like 2026-12-09, but you typed: " + date);
        }
        this.date = date.trim(); // assigns formatted value to date field
    }

    /**
     * Assigns hours value with the time spent with parents variable. Number of hours can range from 0 to 24.
     * @param hours --> the hours
     * @throws InvalidEntryException if outside 0 to 24, or if a string
     */
    public void setParentsHrs(double hours) throws InvalidEntryException {
        checkHours(hours, "Time with parents");
        this.parentsHrs = hours;
    }

    /**
     * Assigns hours value with the time spent with friends variable. Number of hours can range from 0 to 24.
     * @param hours --> the hours
     * @throws InvalidEntryException if outside 0 to 24, or if a string
     */
    public void setFriendsHrs(double hours) throws InvalidEntryException {
        checkHours(hours, "Time with friends");
        this.friendsHrs = hours;
    }

    /**
     * Assigns integer value to the number of meals eaten (0 to 6).
     *
     * @param meals --> the number of meals
     * @throws InvalidEntryException if outside 0 to 6, or if string
     */
    public void setMeals(int meals) throws InvalidEntryException {
        if (meals < 0 || meals > 6) {
            throw new InvalidEntryException("Meals must be between 0 and 6, but you typed: " + meals);
        }
        this.meals = meals;
    }

    /**
     * Assigns integer value to the number of hours of sleep (0 to 24).
     * @param hours --> the hours
     * @throws InvalidEntryException if outside 0 to 24, or if string
     */
    public void setSleepHrs(double hours) throws InvalidEntryException {
        checkHours(hours, "Sleep");
        this.sleepHrs = hours;
    }

    /**
     * Assigns integer value to the number of hours of homework (0 to 24).
     *
     * @param hours --> the hours
     * @throws InvalidEntryException if outside 0 to 24, or if string
     */
    public void setHomeworkHrs(double hours) throws InvalidEntryException {
        checkHours(hours, "Homework");
        this.homeworkHrs = hours;
    }

    /**
     * Assigns an integer value to mood (-2 to 2), based on a subjective scale.
     *
     * @param mood --> the mood number, based on scale
     * @throws InvalidEntryException if outside -2 to 2, or if string
     */
    public void setMood(int mood) throws InvalidEntryException {
        if (mood < -2 || mood > 2) {
            throw new InvalidEntryException("Mood must be between -2 and 2, but you typed: " + mood);
        }
        this.mood = mood;
    }

    /**
     * Assigns string to note. Commas are replaced because commas separate columns in the CSV file, and cause formatting issues.
     *
     * @param notes --> the note, can be null, since it is optional
     */
    public void setNotes(String notes) {
        if (notes == null) {
            this.notes = "";
        } else {
            this.notes = notes.replace(",", ";").trim();
        }
    }

    /** checks to ensure that number of hours is within 24 (because that's how long the day is). */
    private void checkHours(double hours, String name) throws InvalidEntryException {
        if (hours < 0 || hours > 24) {
            throw new InvalidEntryException(name + " must be between 0 and 24 hours, but you typed: " + hours);
        }
    }

    /**
     * Accessor methods to get values of certain fields. The analyzer uses this to loop over fields.
     * @param field one of parents, friends, meals, sleep, homework, mood
     * @return the value of that field
     */
    public double getValue(String field) {
        switch (field) {
            case "parents":  return parentsHrs;
            case "friends":  return friendsHrs;
            case "meals":    return meals;
            case "sleep":    return sleepHrs;
            case "homework": return homeworkHrs;
            case "mood":     return mood;
            default:         return 0;
        }
    }

    /**
     * Turns this entry into one line for the CSV file.
     *
     * @return a comma separated line
     */
    public String toCsv() {
        return date + "," + getDayType() + "," + parentsHrs + "," + friendsHrs + "," + meals + "," + sleepHrs + "," + homeworkHrs + "," + mood + "," + notes;
    }

    /**
     * @return a summary sentence
     */
    public String describe() {
        return date + " mood " + mood + ", slept " + sleepHrs + " hr";
    }
}