package flight;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * FlightSearch - validates flight search parameters according to assignment conditions.
 * If runFlightSearch(...) returns true, all attributes are initialised from parameters.
 * If runFlightSearch(...) returns false, attributes are NOT modified.
 */
public class FlightSearch {
    private String  departureDate;
    private String  departureAirportCode;
    private boolean emergencyRowSeating;
    private String  returnDate;
    private String  destinationAirportCode;
    private String  seatingClass;
    private int     adultPassengerCount;
    private int     childPassengerCount;
    private int     infantPassengerCount;

    // allowed seating classes (lowercase)
    private static final Set<String> ALLOWED_CLASSES = new HashSet<>(Arrays.asList(
            "economy", "premium economy", "business", "first"
    ));

    // allowed airport codes (lowercase)
    private static final Set<String> ALLOWED_AIRPORTS = new HashSet<>(Arrays.asList(
            "syd", "mel", "lax", "cdg", "del", "pvg", "doh"
    ));

    // date formatter for DD/MM/YYYY with strict validation
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    /**
     * Validates parameters against conditions. If valid, initialise attributes and return true.
     * If invalid, leave attributes unchanged and return false.
     */
    public boolean runFlightSearch(String departureDate, String departureAirportCode, boolean emergencyRowSeating,
                                   String returnDate, String destinationAirportCode, String seatingClass,
                                   int adultPassengerCount, int childPassengerCount, int infantPassengerCount) {
        // Validate nulls
        if (departureDate == null || returnDate == null || departureAirportCode == null
                || destinationAirportCode == null || seatingClass == null) {
            return false;
        }

        // Normalize strings (spec says inputs are lowercase; still trim)
        String depDateStr = departureDate.trim();
        String retDateStr = returnDate.trim();
        String depAirport = departureAirportCode.trim().toLowerCase();
        String destAirport = destinationAirportCode.trim().toLowerCase();
        String seatClass = seatingClass.trim().toLowerCase();

        // Condition 1: total passengers between 1 and 9
        int total = adultPassengerCount + childPassengerCount + infantPassengerCount;
        if (total < 1 || total > 9) {
            return false;
        }

        // Condition 9: seating class must be valid
        if (!ALLOWED_CLASSES.contains(seatClass)) {
            return false;
        }

        // Condition 10: Only economy class seating can have an emergency row (other classes can still be non-emergency)
        if (emergencyRowSeating && !seatClass.equals("economy")) {
            return false;
        }

        // Condition 2: Children cannot be seated in emergency row seating or first class.
        if (childPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if (seatClass.equals("first")) return false;
        }

        // Condition 3: Infants cannot be seated in emergency row seating or business class.
        if (infantPassengerCount > 0) {
            if (emergencyRowSeating) return false;
            if (seatClass.equals("business")) return false;
        }

        // Condition 4: up to 2 children per adult
        if (childPassengerCount > adultPassengerCount * 2) {
            return false;
        }

        // Condition 5: one infant per adult
        if (infantPassengerCount > adultPassengerCount) {
            return false;
        }

        // Condition 11: airports allowed and cannot be the same
        if (!ALLOWED_AIRPORTS.contains(depAirport) || !ALLOWED_AIRPORTS.contains(destAirport)) {
            return false;
        }
        if (depAirport.equals(destAirport)) {
            return false;
        }

        // Condition 7 and 6 and 8: date parsing, strict validation, departure not in past, return >= departure
        LocalDate depDate;
        LocalDate retDate;
        try {
            depDate = LocalDate.parse(depDateStr, DTF);
            retDate = LocalDate.parse(retDateStr, DTF);
        } catch (DateTimeParseException ex) {
            return false;
        }

        LocalDate today = LocalDate.now();
        // departure cannot be in the past (i.e., depDate < today)
        if (depDate.isBefore(today)) {
            return false;
        }

        // return date cannot be before departure
        if (retDate.isBefore(depDate)) {
            return false;
        }

        // All validations passed -> initialise attributes
        this.departureDate = depDateStr;
        this.returnDate = retDateStr;
        this.departureAirportCode = depAirport;
        this.destinationAirportCode = destAirport;
        this.seatingClass = seatClass;
        this.emergencyRowSeating = emergencyRowSeating;
        this.adultPassengerCount = adultPassengerCount;
        this.childPassengerCount = childPassengerCount;
        this.infantPassengerCount = infantPassengerCount;

        return true;
    }

    // Getters for testing (attributes should be readable by unit tests)
    public String getDepartureDate() { return departureDate; }
    public String getReturnDate() { return returnDate; }
    public String getDepartureAirportCode() { return departureAirportCode; }
    public String getDestinationAirportCode() { return destinationAirportCode; }
    public String getSeatingClass() { return seatingClass; }
    public boolean isEmergencyRowSeating() { return emergencyRowSeating; }
    public int getAdultPassengerCount() { return adultPassengerCount; }
    public int getChildPassengerCount() { return childPassengerCount; }
    public int getInfantPassengerCount() { return infantPassengerCount; }
}
