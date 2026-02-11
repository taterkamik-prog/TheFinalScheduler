import java.util.*;
import java.time.*;
import java.time.temporal.*;

class ScheduleActions {

    // ============================================================
    // SHIFT TEMPLATE + SHIFT GENERATION
    // ============================================================

    static void createShiftTemplate(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Shift Template ID: "));
        if (id == null) return;
        if (st.findShift(id) != null) { System.out.println("Shift ID exists."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Shift Name: "));
        if (name == null) return;

        LocalTime start = Input.readTimeOrBack(sc, "Start Time: ");
        if (start == null) return;

        LocalTime end = Input.readTimeOrBack(sc, "End Time: ");
        if (end == null) return;

        ShiftPatternType patternType = chooseShiftPattern(sc);

        ShiftTemplate sh = new ShiftTemplate(id, name, start, end);
        sh.patternType = patternType;

        if (patternType == ShiftPatternType.WEEKDAY_RANGE) {
            DayOfWeek s = Input.readDayOfWeekOrBack(sc, "Work Start Day (ex Monday): ");
            if (s == null) return;
            DayOfWeek e = Input.readDayOfWeekOrBack(sc, "Work End Day (ex Friday): ");
            if (e == null) return;
            sh.weekStart = s;
            sh.weekEnd = e;
        }

        if (patternType == ShiftPatternType.ROTATION_TEAMS) {
            Integer rotLen = Input.readIntOrBack(sc, "Rotation Length Days (ex 6): ");
            if (rotLen == null) return;
            Integer block = Input.readIntOrBack(sc, "Work Block Days per Team (ex 2): ");
            if (block == null) return;

            String teams = st.normText(Input.readNonEmptyStringOrBack(sc, "Team Names (pipe-separated, ex RED|WHITE|BLUE): "));
            if (teams == null) return;

            LocalDate anchor = Input.readDateOrBack(sc, "Rotation Anchor Date (cycle start, ex 2026-02-01): ");
            if (anchor == null) return;

            sh.rotationLengthDays = Math.max(1, rotLen);
            sh.workBlockDays = Math.max(1, block);
            sh.rotationTeams = Store.splitPipe(teams);
            sh.rotationAnchorDate = anchor;

            if (sh.rotationTeams.isEmpty()) sh.rotationTeams = new ArrayList<>(Arrays.asList("TEAM1", "TEAM2", "TEAM3"));
        }

        st.shifts.add(sh);
        System.out.println("Created.");
    }

    static ShiftPatternType chooseShiftPattern(Scanner sc) {
        while (true) {
            System.out.println("\nShift Pattern Type:");
            System.out.println("1) Every Day (no pattern filtering)");
            System.out.println("2) Weekday Range (ex Monday -> Friday)");
            System.out.println("3) Rotation Teams (ex RED/WHITE/BLUE 6-day rotation)");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;
            if (c == 1) return ShiftPatternType.EVERY_DAY;
            if (c == 2) return ShiftPatternType.WEEKDAY_RANGE;
            if (c == 3) return ShiftPatternType.ROTATION_TEAMS;
            System.out.println("Invalid choice.");
        }
    }

    static void editShiftTemplate(Scanner sc, Store st) {
        listShiftTemplates(st);

        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Shift Template ID: "));
        if (id == null) return;
        ShiftTemplate sh = st.findShift(id);
        if (sh == null) { System.out.println("Shift not found."); return; }

        System.out.println("1) Name");
        System.out.println("2) Start Time");
        System.out.println("3) End Time");
        System.out.println("4) Pattern Type & Pattern Details");

        Integer f = Input.readIntOrBack(sc, "Field: ");
        if (f == null) return;

        if (f == 1) {
            String name = st.normText(Input.readNonEmptyStringOrBack(sc, "New Name: "));
            if (name == null) return;
            sh.name = name;
        } else if (f == 2) {
            LocalTime t = Input.readTimeOrBack(sc, "New Start Time: ");
            if (t == null) return;
            sh.startTime = t;
        } else if (f == 3) {
            LocalTime t = Input.readTimeOrBack(sc, "New End Time: ");
            if (t == null) return;
            sh.endTime = t;
        } else if (f == 4) {
            ShiftPatternType pt = chooseShiftPattern(sc);
            sh.patternType = pt;

            // Reset pattern defaults
            sh.weekStart = DayOfWeek.MONDAY;
            sh.weekEnd = DayOfWeek.FRIDAY;
            sh.rotationLengthDays = 6;
            sh.workBlockDays = 2;
            sh.rotationTeams = new ArrayList<>(Arrays.asList("RED","WHITE","BLUE"));
            sh.rotationAnchorDate = LocalDate.now();

            if (pt == ShiftPatternType.WEEKDAY_RANGE) {
                DayOfWeek s = Input.readDayOfWeekOrBack(sc, "Work Start Day: ");
                if (s == null) return;
                DayOfWeek e = Input.readDayOfWeekOrBack(sc, "Work End Day: ");
                if (e == null) return;
                sh.weekStart = s;
                sh.weekEnd = e;
            }

            if (pt == ShiftPatternType.ROTATION_TEAMS) {
                Integer rotLen = Input.readIntOrBack(sc, "Rotation Length Days (ex 6): ");
                if (rotLen == null) return;
                Integer block = Input.readIntOrBack(sc, "Work Block Days per Team (ex 2): ");
                if (block == null) return;
                String teams = st.normText(Input.readNonEmptyStringOrBack(sc, "Team Names (pipe-separated): "));
                if (teams == null) return;
                LocalDate anchor = Input.readDateOrBack(sc, "Rotation Anchor Date: ");
                if (anchor == null) return;

                sh.rotationLengthDays = Math.max(1, rotLen);
                sh.workBlockDays = Math.max(1, block);
                sh.rotationTeams = Store.splitPipe(teams);
                if (sh.rotationTeams.isEmpty()) sh.rotationTeams = new ArrayList<>(Arrays.asList("TEAM1", "TEAM2", "TEAM3"));
                sh.rotationAnchorDate = anchor;
            }
        } else {
            System.out.println("Invalid field.");
            return;
        }

        System.out.println("Updated.");
    }

    static void deleteShiftTemplate(Scanner sc, Store st) {
        listShiftTemplates(st);

        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Shift Template ID: "));
        if (id == null) return;
        ShiftTemplate sh = st.findShift(id);
        if (sh == null) { System.out.println("Shift not found."); return; }

        st.shifts.remove(sh);
        System.out.println("Deleted.");
    }

    static void listShiftTemplates(Store st) {
        System.out.println("\nSHIFT TEMPLATES");
        if (st.shifts.isEmpty()) { System.out.println("(None)"); return; }

        for (ShiftTemplate sh : st.shifts) {
            System.out.println(sh.shiftId + " | " + sh.name + " | " + sh.startTime + " -> " + sh.endTime + " | Pattern: " + sh.patternType);
            if (sh.patternType == ShiftPatternType.WEEKDAY_RANGE) {
                System.out.println("   Workdays: " + sh.weekStart + " -> " + sh.weekEnd);
            }
            if (sh.patternType == ShiftPatternType.ROTATION_TEAMS) {
                System.out.println("   Rotation: len=" + sh.rotationLengthDays + " block=" + sh.workBlockDays +
                        " teams=" + String.join("|", sh.rotationTeams) + " anchor=" + sh.rotationAnchorDate);
            }
        }
    }

    static void generateShiftSchedule(Scanner sc, Store st) {
        if (st.shifts.isEmpty()) { System.out.println("No shift templates. Create one first."); return; }
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }

        listShiftTemplates(st);
        String shiftId = st.normId(Input.readNonEmptyStringOrBack(sc, "Shift Template ID: "));
        if (shiftId == null) return;
        ShiftTemplate sh = st.findShift(shiftId);
        if (sh == null) { System.out.println("Shift not found."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        LocalDate start = Input.readDateOrBack(sc, "Start Date: ");
        if (start == null) return;
        LocalDate end = Input.readDateOrBack(sc, "End Date: ");
        if (end == null) return;
        if (end.isBefore(start)) { System.out.println("End date must be >= start date."); return; }

        String teamForRotation = "";
        if (sh.patternType == ShiftPatternType.ROTATION_TEAMS) {
            // One team per employee: use employee.teamName if it matches, otherwise ask
            if (!e.teamName.isEmpty() && st.containsIgnoreCase(sh.rotationTeams, e.teamName)) {
                teamForRotation = e.teamName;
            } else {
                System.out.println("Rotation Teams: " + String.join(", ", sh.rotationTeams));
                teamForRotation = st.normText(Input.readNonEmptyStringOrBack(sc, "Team Name for this employee: "));
                if (teamForRotation == null) return;
                if (!st.containsIgnoreCase(sh.rotationTeams, teamForRotation)) {
                    System.out.println("Team name must match the shift template's rotation teams.");
                    return;
                }
            }
        }

        ShiftGenerateResult r = st.generateShiftBlocks(empId, sh, start, end, teamForRotation);

        System.out.println("Generated shift blocks: " + r.createdCount);
        if (!r.skippedConflicts.isEmpty()) {
            System.out.println("\nSkipped due to existing SHIFT overlap:");
            for (String msg : r.skippedConflicts) System.out.println(" - " + msg);
        }
    }

    static void deleteShiftBlocks(Scanner sc, Store st) {
        if (st.events.isEmpty()) { System.out.println("No events."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        if (st.findEmployee(empId) == null) { System.out.println("Employee not found."); return; }

        LocalDate start = Input.readDateOrBack(sc, "Start Date: ");
        if (start == null) return;
        LocalDate end = Input.readDateOrBack(sc, "End Date: ");
        if (end == null) return;
        if (end.isBefore(start)) { System.out.println("End date must be >= start date."); return; }

        int before = st.events.size();

        st.events.removeIf(ev ->
                ev.type == EventType.SHIFT &&
                ev.employeeId.equalsIgnoreCase(empId) &&
                !ev.start.toLocalDate().isBefore(start) &&
                !ev.start.toLocalDate().isAfter(end));

        int after = st.events.size();
        System.out.println("Deleted SHIFT blocks: " + (before - after));
    }

    // ============================================================
    // EVENT ACTIONS
    // ============================================================

    static void createEmployeeEvent(Scanner sc, Store st) {
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        EventType type = chooseNonShiftEventType(sc);
        if (type == null) return;

        String title = st.normText(Input.readNonEmptyStringOrBack(sc, "Title/Notes: "));
        if (title == null) return;

        LocalDateTime start = Input.readDateTimeOrBack(sc, "Start DateTime: ");
        if (start == null) return;

        LocalDateTime end = Input.readDateTimeOrBack(sc, "End DateTime: ");
        if (end == null) return;

        if (!end.isAfter(start)) { System.out.println("End must be after start."); return; }

        ConflictCheck check = st.checkEventConflicts(empId, type, start, end, null);

        if (!check.hardConflicts.isEmpty()) {
            System.out.println("Hard conflict(s) detected:");
            for (String msg : check.hardConflicts) System.out.println(" - " + msg);
            return;
        }

        boolean hasWarnings = !check.softConflicts.isEmpty() || !check.outsideShiftWarnings.isEmpty();
        if (hasWarnings) {
            System.out.println("Warning(s):");
            for (String msg : check.softConflicts) System.out.println(" - " + msg);
            for (String msg : check.outsideShiftWarnings) System.out.println(" - " + msg);

            boolean ok = Input.confirmYesNo(sc, "Continue anyway? (y/n): ");
            if (!ok) { System.out.println("Canceled."); return; }
        }

        st.events.add(new CalendarEvent(Store.newId(), empId, type, start, end, title));
        System.out.println("Created.");
    }

    static void editEmployeeEvent(Scanner sc, Store st) {
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        if (st.findEmployee(empId) == null) { System.out.println("Employee not found."); return; }

        List<CalendarEvent> events = st.getEventsForEmployee(empId, false);
        if (events.isEmpty()) { System.out.println("No employee events."); return; }

        st.printEventList(events);

        Integer idx = Input.readIntOrBack(sc, "Event # to edit: ");
        if (idx == null) return;
        if (idx < 1 || idx > events.size()) { System.out.println("Invalid selection."); return; }

        CalendarEvent ev = events.get(idx - 1);

        System.out.println("1) Type");
        System.out.println("2) Title");
        System.out.println("3) Start DateTime");
        System.out.println("4) End DateTime");

        Integer field = Input.readIntOrBack(sc, "Field: ");
        if (field == null) return;

        EventType newType = ev.type;
        String newTitle = ev.title;
        LocalDateTime newStart = ev.start;
        LocalDateTime newEnd = ev.end;

        if (field == 1) {
            EventType t = chooseNonShiftEventType(sc);
            if (t == null) return;
            newType = t;
        } else if (field == 2) {
            String t = st.normText(Input.readNonEmptyStringOrBack(sc, "New Title: "));
            if (t == null) return;
            newTitle = t;
        } else if (field == 3) {
            LocalDateTime t = Input.readDateTimeOrBack(sc, "New Start DateTime: ");
            if (t == null) return;
            newStart = t;
        } else if (field == 4) {
            LocalDateTime t = Input.readDateTimeOrBack(sc, "New End DateTime: ");
            if (t == null) return;
            newEnd = t;
        } else {
            System.out.println("Invalid field.");
            return;
        }

        if (!newEnd.isAfter(newStart)) { System.out.println("End must be after start."); return; }

        ConflictCheck check = st.checkEventConflicts(empId, newType, newStart, newEnd, ev.eventId);

        if (!check.hardConflicts.isEmpty()) {
            System.out.println("Hard conflict(s) detected:");
            for (String msg : check.hardConflicts) System.out.println(" - " + msg);
            return;
        }

        boolean hasWarnings = !check.softConflicts.isEmpty() || !check.outsideShiftWarnings.isEmpty();
        if (hasWarnings) {
            System.out.println("Warning(s):");
            for (String msg : check.softConflicts) System.out.println(" - " + msg);
            for (String msg : check.outsideShiftWarnings) System.out.println(" - " + msg);

            boolean ok = Input.confirmYesNo(sc, "Continue anyway? (y/n): ");
            if (!ok) { System.out.println("Canceled."); return; }
        }

        ev.type = newType;
        ev.title = newTitle;
        ev.start = newStart;
        ev.end = newEnd;

        System.out.println("Updated.");
    }

    static void deleteEmployeeEvent(Scanner sc, Store st) {
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        if (st.findEmployee(empId) == null) { System.out.println("Employee not found."); return; }

        List<CalendarEvent> events = st.getEventsForEmployee(empId, false);
        if (events.isEmpty()) { System.out.println("No employee events."); return; }

        st.printEventList(events);

        Integer idx = Input.readIntOrBack(sc, "Event # to delete: ");
        if (idx == null) return;
        if (idx < 1 || idx > events.size()) { System.out.println("Invalid selection."); return; }

        CalendarEvent ev = events.get(idx - 1);
        st.events.removeIf(x -> x.eventId.equals(ev.eventId));

        System.out.println("Deleted.");
    }

    static void listEmployeeEvents(Scanner sc, Store st) {
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }

        StaffActions.listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        if (st.findEmployee(empId) == null) { System.out.println("Employee not found."); return; }

        LocalDate start = Input.readDateOrBack(sc, "Start Date: ");
        if (start == null) return;
        LocalDate end = Input.readDateOrBack(sc, "End Date: ");
        if (end == null) return;
        if (end.isBefore(start)) { System.out.println("End date must be >= start date."); return; }

        List<CalendarEvent> list = st.getEventsForEmployee(empId, true);
        list.removeIf(ev -> ev.start.toLocalDate().isBefore(start) || ev.start.toLocalDate().isAfter(end));

        if (list.isEmpty()) { System.out.println("(None)"); return; }

        st.printEventList(list);
    }

    static void createGlobalDayEvent(Scanner sc, Store st, EventType type) {
        LocalDate d = Input.readDateOrBack(sc, "Date: ");
        if (d == null) return;

        // Global events are stored with employeeId "*"
        LocalDateTime start = d.atStartOfDay();
        LocalDateTime end = d.plusDays(1).atStartOfDay();

        // Allow duplicates? Usually no.
        boolean exists = st.events.stream().anyMatch(ev ->
                ev.employeeId.equals("*") &&
                ev.type == type &&
                ev.start.toLocalDate().equals(d)
        );
        if (exists) { System.out.println("That day is already set."); return; }

        st.events.add(new CalendarEvent(Store.newId(), "*", type, start, end, type.toString()));
        System.out.println("Created.");
    }

    static EventType chooseNonShiftEventType(Scanner sc) {
        // Excludes SHIFT because shift blocks come from shift scheduling
        List<EventType> allowed = Arrays.asList(
                EventType.APPOINTMENT,
                EventType.TRAINING,
                EventType.TDY,
                EventType.LEAVE,
                EventType.IN_PROCESSING,
                EventType.OUT_PROCESSING,
                EventType.ORDERS,
                EventType.DEPLOYMENT,
                EventType.OTHER
        );

        while (true) {
            System.out.println("\nEvent Type:");
            for (int i = 0; i < allowed.size(); i++) {
                System.out.println((i + 1) + ") " + allowed.get(i));
            }

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) return null;

            if (c >= 1 && c <= allowed.size()) return allowed.get(c - 1);
            System.out.println("Invalid choice.");
        }
    }

    // ============================================================
    // VIEWS
    // ============================================================

    static void viewDaily(Scanner sc, Store st) {
        LocalDate date = Input.readDateOrBack(sc, "Date (ex 2026-02-01): ");
        if (date == null) return;

        boolean holiday = HolidayRules.isFederalHolidayObserved(date);

        System.out.println("\n=== DAILY VIEW: " + date + (holiday ? " (HOLIDAY)" : "") + " ===");

        // Drill indicators
        boolean drill = st.hasGlobalDayEvent(date, EventType.DRILL_DAY);
        boolean altDrill = st.hasGlobalDayEvent(date, EventType.ALT_DRILL_DAY);
        if (drill) System.out.println("DRILL DAY");
        if (altDrill) System.out.println("ALT DRILL DAY");

        if (st.employees.isEmpty()) { System.out.println("(No employees)"); return; }

        for (Employee e : st.employees) {
            EmployeeDaySummary sum = st.buildEmployeeDaySummary(e.employeeId, date);

            System.out.println("\n" + e.employeeId + " | " + e.rank + " " + e.lastName + ", " + e.firstName +
                    " | " + e.type +
                    " | Team: " + (e.teamName.isEmpty() ? "(blank)" : e.teamName));

            System.out.println("Status: " + sum.availabilityStatus);

            if (!sum.shiftBlocks.isEmpty()) {
                System.out.println("Shift:");
                for (CalendarEvent sh : sum.shiftBlocks) {
                    System.out.println(" - " + sh.start.toLocalTime() + " -> " + sh.end.toLocalTime() + " (" + sh.title + ")");
                }
            } else {
                System.out.println("Shift: (none)");
            }

            if (!sum.otherEvents.isEmpty()) {
                System.out.println("Events:");
                for (CalendarEvent ev : sum.otherEvents) {
                    System.out.println(" - " + ev.type + " | " + ev.start.toLocalTime() + " -> " + ev.end.toLocalTime() + " | " + ev.title);
                }
            } else {
                System.out.println("Events: (none)");
            }
        }
    }

    static void viewWeekly(Scanner sc, Store st) {
        LocalDate start = Input.readDateOrBack(sc, "Week Start Date (any day): ");
        if (start == null) return;

        // Normalize to Monday for display
        LocalDate monday = start.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);

        System.out.println("\n=== WEEKLY VIEW: " + monday + " to " + sunday + " ===");
        if (st.employees.isEmpty()) { System.out.println("(No employees)"); return; }

        for (Employee e : st.employees) {
            System.out.println("\n" + e.employeeId + " | " + e.rank + " " + e.lastName + " | " + e.type + " | Team: " + (e.teamName.isEmpty() ? "(blank)" : e.teamName));
            for (int i = 0; i < 7; i++) {
                LocalDate d = monday.plusDays(i);
                EmployeeDaySummary sum = st.buildEmployeeDaySummary(e.employeeId, d);

                String hol = HolidayRules.isFederalHolidayObserved(d) ? " HOL" : "";
                System.out.println(d.getDayOfWeek() + " " + d + hol + " | " + sum.availabilityStatus + " | shifts: " + sum.shiftBlocks.size() + " | events: " + sum.otherEvents.size());
            }
        }
    }

    static void viewMonthly(Scanner sc, Store st) {
        Integer y = Input.readIntOrBack(sc, "Year (ex 2026): ");
        if (y == null) return;
        Integer m = Input.readIntOrBack(sc, "Month (1-12): ");
        if (m == null) return;

        YearMonth ym;
        try { ym = YearMonth.of(y, m); }
        catch (Exception ex) { System.out.println("Invalid year/month."); return; }

        LocalDate first = ym.atDay(1);
        LocalDate last = ym.atEndOfMonth();

        System.out.println("\n=== MONTHLY CALENDAR SUMMARY: " + ym + " ===");
        System.out.println("Legend: S=# scheduled shifts, A=# unavailable (leave/tdy/deployment), D=drill, H=holiday");

        LocalDate cursor = first.with(TemporalAdjusters.previousOrSame(DayOfWeek.SUNDAY));
        LocalDate endGrid = last.with(TemporalAdjusters.nextOrSame(DayOfWeek.SATURDAY));

        System.out.println("Sun | Mon | Tue | Wed | Thu | Fri | Sat");
        while (!cursor.isAfter(endGrid)) {
            StringBuilder row = new StringBuilder();
            for (int i = 0; i < 7; i++) {
                LocalDate d = cursor.plusDays(i);

                int scheduled = st.countEmployeesScheduled(d);
                int unavailable = st.countEmployeesUnavailable(d);

                boolean drill = st.hasGlobalDayEvent(d, EventType.DRILL_DAY);
                boolean alt = st.hasGlobalDayEvent(d, EventType.ALT_DRILL_DAY);
                boolean hol = HolidayRules.isFederalHolidayObserved(d);

                String flags = "";
                if (drill || alt) flags += "D";
                if (hol) flags += "H";

                String cell = String.format("%2d S%02d A%02d %2s", d.getDayOfMonth(), scheduled, unavailable, flags);
                if (d.getMonth() != ym.getMonth()) cell = "   (prev/next)";
                row.append(cell);
                if (i < 6) row.append(" | ");
            }
            System.out.println(row);
            cursor = cursor.plusWeeks(1);
        }
    }

    static void viewHourlyEmployee(Scanner sc, Store st) {
        if (st.employees.isEmpty()) { System.out.println("No employees."); return; }
        StaffActions.listEmployees(st);

        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        if (st.findEmployee(empId) == null) { System.out.println("Employee not found."); return; }

        LocalDate date = Input.readDateOrBack(sc, "Date: ");
        if (date == null) return;

        List<CalendarEvent> list = st.getEventsForEmployeeOnDate(empId, date, true);

        System.out.println("\n=== HOURLY VIEW: " + empId + " on " + date + " ===");
        if (list.isEmpty()) { System.out.println("(No shifts/events)"); return; }

        // Show each event as a block first
        for (CalendarEvent ev : list) {
            System.out.println(ev.type + " | " + ev.start.toLocalTime() + " -> " + ev.end.toLocalTime() + " | " + ev.title);
        }

        // Then show a simple per-hour timeline
        System.out.println("\nHourly timeline (00-23):");
        for (int h = 0; h < 24; h++) {
            LocalDateTime hourStart = date.atTime(h, 0);
            LocalDateTime hourEnd = hourStart.plusHours(1);

            List<CalendarEvent> hits = new ArrayList<>();
            for (CalendarEvent ev : list) {
                if (Store.overlaps(hourStart, hourEnd, ev.start, ev.end)) hits.add(ev);
            }

            String label = hits.isEmpty() ? "" : hits.get(0).type.toString();
            System.out.println(String.format("%02d:00 - %02d:00 | %s", h, (h + 1) % 24, label));
        }
    }

    static void viewAvailabilityDashboard(Scanner sc, Store st) {
        LocalDate start = Input.readDateOrBack(sc, "Start Date: ");
        if (start == null) return;
        LocalDate end = Input.readDateOrBack(sc, "End Date: ");
        if (end == null) return;
        if (end.isBefore(start)) { System.out.println("End date must be >= start date."); return; }

        System.out.println("\n=== AVAILABILITY DASHBOARD: " + start + " to " + end + " ===");

        if (st.employees.isEmpty()) { System.out.println("(No employees)"); return; }

        long days = ChronoUnit.DAYS.between(start, end) + 1;

        for (Employee e : st.employees) {
            int availableDays = 0;
            for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
                EmployeeDaySummary sum = st.buildEmployeeDaySummary(e.employeeId, d);
                if (sum.availabilityStatus == AvailabilityStatus.AVAILABLE) availableDays++;
            }

            double pct = (days == 0) ? 0 : (100.0 * availableDays / days);
            System.out.println(e.employeeId + " " + e.rank + " " + e.lastName + " | Available " + availableDays + "/" + days + " (" + String.format(Locale.US, "%.1f", pct) + "%)");
        }
    }
}
