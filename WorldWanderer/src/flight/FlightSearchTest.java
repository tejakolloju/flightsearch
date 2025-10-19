package flight;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class FlightSearchTest {

    private FlightSearch fs;
    private static final DateTimeFormatter DTF = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    @BeforeEach
    void setUp() {
        fs = new FlightSearch();
    }

    // Helper to format LocalDate to dd/MM/yyyy
    private String fmt(LocalDate d) {
        return d.format(DTF);
    }

    // Valid base inputs (modify per test)
    private final String validDepAirport = "mel";
    private final String validDestAirport = "pvg";
    private final String validClass = "economy";

    // 1. Condition 1: total passengers must be between 1 and 9
    @Test
    void testTotalPassengersZero() {
        LocalDate dep = LocalDate.now().plusDays(5);
        LocalDate ret = dep.plusDays(3);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, validClass,
                0, 0, 0);
        assertFalse(ok);
    }

    @Test
    void testTotalPassengersTooMany() {
        LocalDate dep = LocalDate.now().plusDays(10);
        LocalDate ret = dep.plusDays(3);
        // total 10
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, validClass,
                5, 4, 1);
        assertFalse(ok);
    }

    // 2. Condition 2: children cannot be in emergency row or first class
    @Test
    void testChildrenInEmergencyRow() {
        LocalDate dep = LocalDate.now().plusDays(7);
        LocalDate ret = dep.plusDays(2);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, true, fmt(ret), validDestAirport, "economy",
                2, 1, 0);
        assertFalse(ok);
    }

    @Test
    void testChildrenInFirstClass() {
        LocalDate dep = LocalDate.now().plusDays(8);
        LocalDate ret = dep.plusDays(2);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "first",
                2, 1, 0);
        assertFalse(ok);
    }

    // 3. Condition 3: infants cannot be in emergency row or business class
    @Test
    void testInfantsInEmergencyRow() {
        LocalDate dep = LocalDate.now().plusDays(6);
        LocalDate ret = dep.plusDays(2);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, true, fmt(ret), validDestAirport, "economy",
                2, 0, 1);
        assertFalse(ok);
    }

    @Test
    void testInfantsInBusinessClass() {
        LocalDate dep = LocalDate.now().plusDays(9);
        LocalDate ret = dep.plusDays(2);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "business",
                2, 0, 1);
        assertFalse(ok);
    }

    // 4. Condition 4: up to 2 children per adult
    @Test
    void testChildrenTooManyPerAdult() {
        LocalDate dep = LocalDate.now().plusDays(4);
        LocalDate ret = dep.plusDays(2);
        // 1 adult, 3 children -> invalid
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "economy",
                1, 3, 0);
        assertFalse(ok);
    }

    @Test
    void testChildrenBoundary2PerAdult() {
        LocalDate dep = LocalDate.now().plusDays(4);
        LocalDate ret = dep.plusDays(2);
        // 2 adults, 4 children -> should be valid (boundary)
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "economy",
                2, 4, 0);
        assertTrue(ok);
        // attributes initialised
        assertEquals("economy", fs.getSeatingClass());
        assertEquals(2, fs.getAdultPassengerCount());
        assertEquals(4, fs.getChildPassengerCount());
    }

    // 5. Condition 5: one infant per adult
    @Test
    void testInfantTooManyPerAdult() {
        LocalDate dep = LocalDate.now().plusDays(6);
        LocalDate ret = dep.plusDays(2);
        // 1 adult, 2 infants
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "economy",
                1, 0, 2);
        assertFalse(ok);
    }

    // 6. Condition 6: departure date cannot be in the past
    @Test
    void testDepartureDateInPast() {
        LocalDate dep = LocalDate.now().minusDays(1);
        LocalDate ret = LocalDate.now().plusDays(5);
        boolean ok = fs.runFlightSearch(fmt(dep), validDepAirport, false, fmt(ret), validDestAirport, "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    // 7. Condition 7: strict date validation (e.g., invalid leap-day)
    @Test
    void testInvalidDateStrictValidation() {
        // 29/02/2026 is invalid (2026 not leap)
        boolean ok = fs.runFlightSearch("29/02/2026", "mel", false, "05/03/2026", "pvg", "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    @Test
    void testInvalidDateFormat() {
        boolean ok = fs.runFlightSearch("2025-11-23", "mel", false, "25/11/2025", "pvg", "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    // 8. Condition 8: return date cannot be before departure
    @Test
    void testReturnBeforeDeparture() {
        LocalDate dep = LocalDate.now().plusDays(10);
        LocalDate ret = dep.minusDays(1);
        boolean ok = fs.runFlightSearch(fmt(dep), "mel", false, fmt(ret), "pvg", "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    // 9. Condition 9: seating class must be one of allowed
    @Test
    void testInvalidSeatingClass() {
        LocalDate dep = LocalDate.now().plusDays(7);
        LocalDate ret = dep.plusDays(4);
        boolean ok = fs.runFlightSearch(fmt(dep), "mel", false, fmt(ret), "pvg", "ultra-economy",
                1, 0, 0);
        assertFalse(ok);
    }

    // 10. Condition 10: only economy class can have emergency row (non-economy can be non-emergency)
    @Test
    void testEmergencyRowNotAllowedForNonEconomy() {
        LocalDate dep = LocalDate.now().plusDays(7);
        LocalDate ret = dep.plusDays(3);
        boolean ok = fs.runFlightSearch(fmt(dep), "mel", true, fmt(ret), "pvg", "premium economy",
                2, 0, 0);
        assertFalse(ok);
    }

    // 11. Condition 11: airports allowed and cannot be same
    @Test
    void testInvalidAirportCode() {
        LocalDate dep = LocalDate.now().plusDays(9);
        LocalDate ret = dep.plusDays(3);
        boolean ok = fs.runFlightSearch(fmt(dep), "aaa", false, fmt(ret), "pvg", "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    @Test
    void testSameDepartureAndDestination() {
        LocalDate dep = LocalDate.now().plusDays(9);
        LocalDate ret = dep.plusDays(4);
        boolean ok = fs.runFlightSearch(fmt(dep), "mel", false, fmt(ret), "mel", "economy",
                1, 0, 0);
        assertFalse(ok);
    }

    // Combined valid tests (need at least 4 valid data combos)
    @Test
    void testValidSearchSimple() {
        LocalDate dep = LocalDate.now().plusDays(5);
        LocalDate ret = dep.plusDays(3);
        boolean ok = fs.runFlightSearch(fmt(dep), "syd", false, fmt(ret), "lax", "economy",
                1, 0, 0);
        assertTrue(ok);
        // attributes initialised
        assertEquals(fmt(dep), fs.getDepartureDate());
        assertEquals(fmt(ret), fs.getReturnDate());
        assertEquals("syd", fs.getDepartureAirportCode());
        assertEquals("lax", fs.getDestinationAirportCode());
        assertEquals("economy", fs.getSeatingClass());
    }

    @Test
    void testValidWithChildrenAndInfantBoundaries() {
        LocalDate dep = LocalDate.now().plusDays(15);
        LocalDate ret = dep.plusDays(7);
        // 2 adults, 4 children (2 per adult), 2 infants (1 per adult) -> valid
        boolean ok = fs.runFlightSearch(fmt(dep), "mel", false, fmt(ret), "cdg", "economy",
                2, 4, 2);
        assertTrue(ok);
        assertEquals(2, fs.getAdultPassengerCount());
        assertEquals(4, fs.getChildPassengerCount());
        assertEquals(2, fs.getInfantPassengerCount());
    }

    @Test
    void testValidPremiumClassNoEmergency() {
        LocalDate dep = LocalDate.now().plusDays(20);
        LocalDate ret = dep.plusDays(5);
        boolean ok = fs.runFlightSearch(fmt(dep), "doh", false, fmt(ret), "pvg", "premium economy",
                2, 0, 0);
        assertTrue(ok);
        assertEquals("premium economy", fs.getSeatingClass());
        assertFalse(fs.isEmergencyRowSeating());
    }

    @Test
    void testValidBusinessNoChildrenOrInfants() {
        LocalDate dep = LocalDate.now().plusDays(25);
        LocalDate ret = dep.plusDays(5);
        boolean ok = fs.runFlightSearch(fmt(dep), "syd", false, fmt(ret), "del", "business",
                2, 0, 0);
        assertTrue(ok);
        assertEquals("business", fs.getSeatingClass());
    }
}
