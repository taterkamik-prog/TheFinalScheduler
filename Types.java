import java.time.*;
import java.time.temporal.*;
import java.util.*;

// ============================================================
// DOMAIN TYPES
// ============================================================

enum EmploymentType {
    FULL_TIME, TRADITIONAL;

    static EmploymentType safeParse(String s) {
        if (s == null) return FULL_TIME;
        try { return EmploymentType.valueOf(s.trim().toUpperCase(Locale.US)); }
        catch (Exception ex) { return FULL_TIME; }
    }
}

enum EventType {
    SHIFT,
    APPOINTMENT,
    TRAINING,
    TDY,
    LEAVE,
    IN_PROCESSING,
    OUT_PROCESSING,
    ORDERS,
    DEPLOYMENT,
    DRILL_DAY,
    ALT_DRILL_DAY,
    OTHER
}

enum ShiftPatternType {
    EVERY_DAY,
    WEEKDAY_RANGE,
    ROTATION_TEAMS
}

enum AvailabilityStatus {
    AVAILABLE,
    UNAVAILABLE,
    NOT_SCHEDULED,
    TRADITIONAL_NOT_DRILL
}

// ============================================================
// ORG DATA
// ============================================================

class Wing {
    String wingId;
    String name;
    Wing(String id, String name) { this.wingId = id; this.name = name; }
}

class Group {
    String groupId;
    String name;
    String wingId = "";
    Group(String id, String name) { this.groupId = id; this.name = name; }
}

class Squadron {
    String squadronId;
    String name;
    String groupId = "";
    Squadron(String id, String name) { this.squadronId = id; this.name = name; }
}

class DutyDefinition {
    String name;
    int requiredCount;
    DutyDefinition(String name, int requiredCount) { this.name = name; this.requiredCount = requiredCount; }
}

class Section {
    String sectionId;
    String name;
    String squadronId = "";
    ArrayList<DutyDefinition> duties = new ArrayList<>();
    Section(String id, String name) { this.sectionId = id; this.name = name; }
}

// ============================================================
// EMPLOYEE + DUTIES
// ============================================================

class DutyAssign {
    String sectionId;
    String dutyName;
    DutyAssign(String sectionId, String dutyName) { this.sectionId = sectionId; this.dutyName = dutyName; }
}

class Employee {
    String employeeId;
    String rank = "";
    String firstName = "";
    String lastName = "";
    EmploymentType type = EmploymentType.FULL_TIME;
    int skillLevel = 0;

    // Team name used for rotations (example: RED, WHITE, BLUE)
    String teamName = "";

    // Rater relationship (stores employeeId of rater)
    String raterEmployeeId = "";

    // Section memberships (employee can be assigned to multiple sections)
    ArrayList<String> sectionIds = new ArrayList<>();

    // Duty assignments (each assignment is scoped to a Section)
    ArrayList<DutyAssign> dutyAssignments = new ArrayList<>();

    Employee(String id) { this.employeeId = id; }
}

// ============================================================
// SHIFT TEMPLATE + EVENT DATA
// ============================================================

class ShiftTemplate {
    String shiftId;
    String name;
    LocalTime startTime;
    LocalTime endTime;

    ShiftPatternType patternType = ShiftPatternType.EVERY_DAY;

    // Weekday range pattern
    DayOfWeek weekStart = DayOfWeek.MONDAY;
    DayOfWeek weekEnd = DayOfWeek.FRIDAY;

    // Rotation pattern (example: 6-day cycle; 3 teams; 2 days each)
    int rotationLengthDays = 6;
    int workBlockDays = 2;
    ArrayList<String> rotationTeams = new ArrayList<>(Arrays.asList("RED","WHITE","BLUE"));
    LocalDate rotationAnchorDate = LocalDate.now();

    ShiftTemplate(String id, String name, LocalTime start, LocalTime end) {
        this.shiftId = id;
        this.name = name;
        this.startTime = start;
        this.endTime = end;
    }

    boolean isWorkday(LocalDate date, String teamName) {
        if (patternType == ShiftPatternType.EVERY_DAY) return true;

        if (patternType == ShiftPatternType.WEEKDAY_RANGE) {
            int d = date.getDayOfWeek().getValue();
            int s = weekStart.getValue();
            int e = weekEnd.getValue();

            if (s <= e) return d >= s && d <= e;
            return d >= s || d <= e; // wrap-around range
        }

        if (patternType == ShiftPatternType.ROTATION_TEAMS) {
            if (rotationTeams.isEmpty()) return true;
            int teamIndex = Store.indexOfIgnoreCase(rotationTeams, teamName);
            if (teamIndex < 0) return false;

            long days = ChronoUnit.DAYS.between(rotationAnchorDate, date);
            int cycleDay = (int) Math.floorMod(days, rotationLengthDays);

            int start = teamIndex * workBlockDays;
            int end = start + workBlockDays - 1;

            return cycleDay >= start && cycleDay <= end;
        }

        return true;
    }
}

class CalendarEvent {
    String eventId;
    String employeeId; // "*" for global day markers
    EventType type;
    LocalDateTime start;
    LocalDateTime end;
    String title;

    CalendarEvent(String id, String employeeId, EventType type, LocalDateTime start, LocalDateTime end, String title) {
        this.eventId = id;
        this.employeeId = employeeId;
        this.type = type;
        this.start = start;
        this.end = end;
        this.title = title;
    }
}

// ============================================================
// CONFLICT CHECK TYPES
// ============================================================

class ConflictCheck {
    ArrayList<String> hardConflicts = new ArrayList<>();
    ArrayList<String> softConflicts = new ArrayList<>();
    ArrayList<String> outsideShiftWarnings = new ArrayList<>();
}

class ShiftGenerateResult {
    int createdCount = 0;
    ArrayList<String> skippedConflicts = new ArrayList<>();
}

// ============================================================
// EMPLOYEE DAILY SUMMARY HOLDER
// ============================================================
class EmployeeDaySummary {
    ArrayList<CalendarEvent> shiftBlocks = new ArrayList<>();
    ArrayList<CalendarEvent> otherEvents = new ArrayList<>();
    AvailabilityStatus availabilityStatus = AvailabilityStatus.NOT_SCHEDULED;
}

// ============================================================
// FEDERAL HOLIDAYS (Observed)
// ============================================================
class HolidayRules {

    static boolean isFederalHolidayObserved(LocalDate date) {
        int year = date.getYear();
        Set<LocalDate> hols = federalHolidaysObserved(year);
        return hols.contains(date);
    }

    static Set<LocalDate> federalHolidaysObserved(int year) {
        Set<LocalDate> hols = new HashSet<>();

        // Fixed-date holidays (observed adjustment handled below)
        hols.add(observed(LocalDate.of(year, 1, 1)));   // New Year's Day
        hols.add(observed(LocalDate.of(year, 6, 19)));  // Juneteenth
        hols.add(observed(LocalDate.of(year, 7, 4)));   // Independence Day
        hols.add(observed(LocalDate.of(year, 11, 11))); // Veterans Day
        hols.add(observed(LocalDate.of(year, 12, 25))); // Christmas Day

        // Nth weekday holidays
        hols.add(nthWeekdayOfMonth(year, Month.JANUARY, DayOfWeek.MONDAY, 3));   // MLK Day
        hols.add(nthWeekdayOfMonth(year, Month.FEBRUARY, DayOfWeek.MONDAY, 3));  // Presidents Day
        hols.add(lastWeekdayOfMonth(year, Month.MAY, DayOfWeek.MONDAY));         // Memorial Day
        hols.add(nthWeekdayOfMonth(year, Month.SEPTEMBER, DayOfWeek.MONDAY, 1)); // Labor Day
        hols.add(nthWeekdayOfMonth(year, Month.OCTOBER, DayOfWeek.MONDAY, 2));   // Columbus Day
        hols.add(nthWeekdayOfMonth(year, Month.NOVEMBER, DayOfWeek.THURSDAY, 4));// Thanksgiving

        return hols;
    }

    static LocalDate observed(LocalDate actual) {
        DayOfWeek dow = actual.getDayOfWeek();
        if (dow == DayOfWeek.SATURDAY) return actual.minusDays(1);
        if (dow == DayOfWeek.SUNDAY) return actual.plusDays(1);
        return actual;
    }

    static LocalDate nthWeekdayOfMonth(int year, Month month, DayOfWeek dow, int n) {
        LocalDate d = LocalDate.of(year, month, 1);
        int count = 0;
        while (d.getMonth() == month) {
            if (d.getDayOfWeek() == dow) {
                count++;
                if (count == n) return d;
            }
            d = d.plusDays(1);
        }
        return LocalDate.of(year, month, 1);
    }

    static LocalDate lastWeekdayOfMonth(int year, Month month, DayOfWeek dow) {
        LocalDate d = LocalDate.of(year, month, month.length(Year.isLeap(year)));
        while (d.getMonth() == month) {
            if (d.getDayOfWeek() == dow) return d;
            d = d.minusDays(1);
        }
        return LocalDate.of(year, month, 1);
    }
}
