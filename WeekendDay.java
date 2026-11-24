/**
 * A weekend day. This file uses inheritance because this class extends DayEntry, so it reuses all of its
 * fields, getters, setters, and CSV code without copying any of it.
 * 
 * I made two types of days to be recorded when the user enters data: schoolday and weekend. This file is for the WeekendDay class, and it is an extension (child class) of the DayEntry class, meaning it INHERITS all the fields and methods that DayEntry has.
 */
public class WeekendDay extends DayEntry {

    /**
     * Creates a school day. It passes all these values up to the superclass's (DayEntry) constructor.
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
    public WeekendDay(String date, double parentsHrs, double friendsHrs, int meals, double sleepHrs, double homeworkHrs, int mood, String notes)
            throws InvalidEntryException {
        super(date, parentsHrs, friendsHrs, meals, sleepHrs, homeworkHrs, mood, notes); // super used to call method from parent class, which in this case is DayEntry
    }

    /**
     * polymorphism: overrides the abstract method of getDayType from DayEntry to return SCHOOL.
     *
     * @return the text WEEKEND
     */
    @Override
    public String getDayType() {
        return "WEEKEND";
    }

    /**
     * polymorphism: overrides describe() and adds the homework hours to the description.
     *
     * @return a summary of this weekend day
     */
    @Override
    public String describe() {
        return "Weekend day " + super.describe() + ", friends " + getFriendsHrs() + " hr";
    }
}