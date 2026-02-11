import java.io.*;
import java.time.*;
import java.time.temporal.*;
import java.util.*;

// ============================================================
// STORE
// ============================================================
// Responsibilities:
// - Hold all in-memory data lists
// - Find/search helpers
// - CSV load/save
// - Scheduling logic (shift generation, conflict checks, views)
// ============================================================
class Store {

    // --------------------------
    // In-memory collections
    // --------------------------
    ArrayList<Wing> wings = new ArrayList<>();
    ArrayList<Group> groups = new ArrayList<>();
    ArrayList<Squadron> squadrons = new ArrayList<>();
    ArrayList<Section> sections = new ArrayList<>();
    ArrayList<Employee> employees = new ArrayList<>();

    ArrayList<ShiftTemplate> shifts = new ArrayList<>();
    ArrayList<CalendarEvent> events = new ArrayList<>();

    // --------------------------
    // CSV file names
    // --------------------------
    final String WINGS = "wings.csv";
    final String GROUPS = "groups.csv";
    final String SQUADS = "squadrons.csv";
    final String SECTS = "sections.csv";
    final String EMPS = "employees.csv";
    final String SHIFTS = "shifts.csv";
    final String EVENTS = "events.csv";

    // --------------------------
    // ID + Text normalization
    // --------------------------
    String normId(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.isEmpty()) return "";
        return t.replaceAll("\\s+", "").toUpperCase(Locale.US);
    }

    String normText(String s) {
        if (s == null) return null;
        String t = s.trim();
        // Remove characters that break CSV or pipe encodings
        t = t.replace(",", " ");
        t = t.replace("|", "/");
        t = t.replace("\n", " ").replace("\r", " ");
        return t.trim();
    }

    static String newId() {
        return UUID.randomUUID().toString();
    }

    // --------------------------
    // Find helpers
    // --------------------------
    Wing findWing(String id) { for (Wing w : wings) if (w.wingId.equalsIgnoreCase(id)) return w; return null; }
    Group findGroup(String id) { for (Group g : groups) if (g.groupId.equalsIgnoreCase(id)) return g; return null; }
    Squadron findSquadron(String id) { for (Squadron s : squadrons) if (s.squadronId.equalsIgnoreCase(id)) return s; return null; }
    Section findSection(String id) { for (Section s : sections) if (s.sectionId.equalsIgnoreCase(id)) return s; return null; }
    Employee findEmployee(String id) { for (Employee e : employees) if (e.employeeId.equalsIgnoreCase(id)) return e; return null; }
    ShiftTemplate findShift(String id) { for (ShiftTemplate s : shifts) if (s.shiftId.equalsIgnoreCase(id)) return s; return null; }

    // --------------------------
    // Duty helpers
    // --------------------------
    DutyDefinition findDutyDef(Section sec, String dutyName) {
        for (DutyDefinition d : sec.duties) if (d.name.equalsIgnoreCase(dutyName)) return d;
        return null;
    }

    boolean sectionHasDuty(String sectionId, String dutyName) {
        Section sec = findSection(sectionId);
        if (sec == null) return false;
        return findDutyDef(sec, dutyName) != null;
    }

    boolean employeeHasDuty(Employee e, String sectionId, String dutyName) {
        for (DutyAssign a : e.dutyAssignments) {
            if (a.sectionId.equalsIgnoreCase(sectionId) && a.dutyName.equalsIgnoreCase(dutyName)) return true;
        }
        return false;
    }

    List<Employee> getEmployeesAssignedToDuty(String sectionId, String dutyName) {
        ArrayList<Employee> out = new ArrayList<>();
        for (Employee e : employees) {
            for (DutyAssign a : e.dutyAssignments) {
                if (a.sectionId.equalsIgnoreCase(sectionId) && a.dutyName.equalsIgnoreCase(dutyName)) { out.add(e); break; }
            }
        }
        return out;
    }

    // --------------------------
    // Common list helpers
    // --------------------------
    boolean containsIgnoreCase(List<String> list, String value) {
        for (String s : list) if (s.equalsIgnoreCase(value)) return true;
        return false;
    }

    static int indexOfIgnoreCase(List<String> list, String value) {
        if (value == null) return -1;
        for (int i = 0; i < list.size(); i++) if (list.get(i).equalsIgnoreCase(value)) return i;
        return -1;
    }

    // --------------------------
    // Organization chain formatting
    // --------------------------
    String formatSectionChain(String sectionId) {
        Section sec = findSection(sectionId);
        if (sec == null) return sectionId + " (missing section)";

        String squadPart = "UNASSIGNED";
        String groupPart = "UNASSIGNED";
        String wingPart = "UNASSIGNED";

        if (!sec.squadronId.isEmpty()) {
            Squadron sq = findSquadron(sec.squadronId);
            if (sq != null) {
                squadPart = sq.squadronId + " " + sq.name;
                if (!sq.groupId.isEmpty()) {
                    Group g = findGroup(sq.groupId);
                    if (g != null) {
                        groupPart = g.groupId + " " + g.name;
                        if (!g.wingId.isEmpty()) {
                            Wing w = findWing(g.wingId);
                            if (w != null) wingPart = w.wingId + " " + w.name;
                        }
                    }
                }
            }
        }

        return sec.sectionId + " " + sec.name + " | Sq: " + squadPart + " | Gp: " + groupPart + " | Wg: " + wingPart;
    }

    // ============================================================
    // SHIFT BLOCK GENERATION
    // ============================================================

    ShiftGenerateResult generateShiftBlocks(String employeeId, ShiftTemplate sh, LocalDate start, LocalDate end, String teamForRotation) {
        ShiftGenerateResult r = new ShiftGenerateResult();

        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            String teamToUse = teamForRotation == null ? "" : teamForRotation;
            boolean workday = sh.isWorkday(d, teamToUse);

            if (!workday) continue;

            LocalDateTime sdt = d.atTime(sh.startTime);
            LocalDateTime edt = d.atTime(sh.endTime);
            if (!edt.isAfter(sdt)) edt = edt.plusDays(1);

            // SHIFT vs SHIFT is a hard conflict; skip if already scheduled
            boolean shiftOverlap = false;
            for (CalendarEvent existing : events) {
                if (!existing.employeeId.equalsIgnoreCase(employeeId)) continue;
                if (existing.type != EventType.SHIFT) continue;

                if (overlaps(sdt, edt, existing.start, existing.end)) { shiftOverlap = true; break; }
            }

            if (shiftOverlap) {
                r.skippedConflicts.add(d + " " + sh.name);
                continue;
            }

            String title = sh.name;
            if (sh.patternType == ShiftPatternType.ROTATION_TEAMS && !teamToUse.isEmpty()) title += " (" + teamToUse + ")";

            events.add(new CalendarEvent(newId(), employeeId, EventType.SHIFT, sdt, edt, title));
            r.createdCount++;
        }

        return r;
    }

    // ============================================================
    // EVENT CONFLICT CHECKING
    // ============================================================

    static boolean overlaps(LocalDateTime aStart, LocalDateTime aEnd, LocalDateTime bStart, LocalDateTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    static final EnumSet<EventType> HARD_BLOCK_TYPES = EnumSet.of(
            EventType.LEAVE,
            EventType.TDY,
            EventType.DEPLOYMENT
    );

    // Returns:
    // - hardConflicts: blocks save
    // - softConflicts: warning; allow override
    // - outsideShiftWarnings: warning; allow override
    ConflictCheck checkEventConflicts(String employeeId, EventType newType, LocalDateTime start, LocalDateTime end, String ignoreEventId) {
        ConflictCheck out = new ConflictCheck();

        // 1) Overlap against other NON-SHIFT events
        for (CalendarEvent ev : events) {
            if (!ev.employeeId.equalsIgnoreCase(employeeId)) continue;
            if (ev.type == EventType.SHIFT) continue;
            if (ev.employeeId.equals("*")) continue; // global markers don't conflict
            if (ignoreEventId != null && ev.eventId.equals(ignoreEventId)) continue;

            if (!overlaps(start, end, ev.start, ev.end)) continue;

            String msg = ev.type + " (" + ev.start + " -> " + ev.end + "): " + ev.title;

            boolean hard = HARD_BLOCK_TYPES.contains(newType) || HARD_BLOCK_TYPES.contains(ev.type);
            if (hard) out.hardConflicts.add(msg);
            else out.softConflicts.add(msg);
        }

        // 2) Check if outside shift hours (only a warning)
        //    If there is NO overlapping SHIFT block during this event window, warn.
        boolean hasAnyShiftOverlap = false;
        for (CalendarEvent ev : events) {
            if (!ev.employeeId.equalsIgnoreCase(employeeId)) continue;
            if (ev.type != EventType.SHIFT) continue;
            if (overlaps(start, end, ev.start, ev.end)) { hasAnyShiftOverlap = true; break; }
        }
        if (!hasAnyShiftOverlap) {
            out.outsideShiftWarnings.add("Event does not overlap any assigned shift block (outside normal duty hours / off day).");
        }

        return out;
    }

    // ============================================================
    // EVENT QUERIES
    // ============================================================

    List<CalendarEvent> getEventsForEmployee(String employeeId, boolean includeShift) {
        ArrayList<CalendarEvent> out = new ArrayList<>();
        for (CalendarEvent ev : events) {
            if (!ev.employeeId.equalsIgnoreCase(employeeId)) continue;
            if (!includeShift && ev.type == EventType.SHIFT) continue;
            if (ev.type == EventType.DRILL_DAY || ev.type == EventType.ALT_DRILL_DAY) continue;
            out.add(ev);
        }
        out.sort(Comparator.comparing(a -> a.start));
        return out;
    }

    List<CalendarEvent> getEventsForEmployeeOnDate(String employeeId, LocalDate date, boolean includeShift) {
        ArrayList<CalendarEvent> out = new ArrayList<>();
        for (CalendarEvent ev : events) {
            if (!ev.employeeId.equalsIgnoreCase(employeeId)) continue;
            if (!includeShift && ev.type == EventType.SHIFT) continue;

            // event intersects date if any part overlaps [date 00:00, date+1 00:00)
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.plusDays(1).atStartOfDay();

            if (overlaps(dayStart, dayEnd, ev.start, ev.end)) out.add(ev);
        }
        out.sort(Comparator.comparing(a -> a.start));
        return out;
    }

    void printEventList(List<CalendarEvent> list) {
        int i = 1;
        for (CalendarEvent ev : list) {
            System.out.println(i + ") " + ev.type + " | " + ev.start + " -> " + ev.end + " | " + ev.title);
            i++;
        }
    }

    boolean hasGlobalDayEvent(LocalDate date, EventType type) {
        for (CalendarEvent ev : events) {
            if (!ev.employeeId.equals("*")) continue;
            if (ev.type != type) continue;
            if (ev.start.toLocalDate().equals(date)) return true;
        }
        return false;
    }

    // ============================================================
    // DAILY SUMMARY / AVAILABILITY LOGIC
    // ============================================================

    EmployeeDaySummary buildEmployeeDaySummary(String employeeId, LocalDate date) {
        Employee e = findEmployee(employeeId);
        EmployeeDaySummary sum = new EmployeeDaySummary();

        if (e == null) return sum;

        List<CalendarEvent> all = getEventsForEmployeeOnDate(employeeId, date, true);

        for (CalendarEvent ev : all) {
            if (ev.type == EventType.SHIFT) sum.shiftBlocks.add(ev);
            else if (ev.type != EventType.DRILL_DAY && ev.type != EventType.ALT_DRILL_DAY) sum.otherEvents.add(ev);
        }

        boolean drill = hasGlobalDayEvent(date, EventType.DRILL_DAY) || hasGlobalDayEvent(date, EventType.ALT_DRILL_DAY);

        // Unavailable if a hard-blocking event is present on that day
        boolean hasHardBlock = false;
        for (CalendarEvent ev : sum.otherEvents) {
            if (HARD_BLOCK_TYPES.contains(ev.type)) { hasHardBlock = true; break; }
        }

        if (hasHardBlock) {
            sum.availabilityStatus = AvailabilityStatus.UNAVAILABLE;
            return sum;
        }

        if (e.type == EmploymentType.TRADITIONAL && !drill) {
            // Traditionals are considered not available unless drill day is marked.
            sum.availabilityStatus = AvailabilityStatus.TRADITIONAL_NOT_DRILL;
            return sum;
        }

        if (sum.shiftBlocks.isEmpty()) {
            sum.availabilityStatus = AvailabilityStatus.NOT_SCHEDULED;
            return sum;
        }

        sum.availabilityStatus = AvailabilityStatus.AVAILABLE;
        return sum;
    }

    int countEmployeesScheduled(LocalDate date) {
        int c = 0;
        for (Employee e : employees) {
            EmployeeDaySummary s = buildEmployeeDaySummary(e.employeeId, date);
            if (!s.shiftBlocks.isEmpty()) c++;
        }
        return c;
    }

    int countEmployeesUnavailable(LocalDate date) {
        int c = 0;
        for (Employee e : employees) {
            EmployeeDaySummary s = buildEmployeeDaySummary(e.employeeId, date);
            if (s.availabilityStatus == AvailabilityStatus.UNAVAILABLE) c++;
        }
        return c;
    }

    // ============================================================
    // LOAD / SAVE
    // ============================================================

    void loadAll() {
        ensureFileExists(WINGS);
        ensureFileExists(GROUPS);
        ensureFileExists(SQUADS);
        ensureFileExists(SECTS);
        ensureFileExists(EMPS);
        ensureFileExists(SHIFTS);
        ensureFileExists(EVENTS);

        loadWings();
        loadGroups();
        loadSquadrons();
        loadSections();
        loadEmployees();
        loadShifts();
        loadEvents();
        reconcile();
    }

    void saveAll() {
        saveWings();
        saveGroups();
        saveSquadrons();
        saveSections();
        saveEmployees();
        saveShifts();
        saveEvents();
    }

    void ensureFileExists(String file) {
        File f = new File(file);
        if (f.exists()) return;

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            // Create empty file
        } catch (Exception ignored) {}
    }

    void reconcile() {
        // Remove references to missing org records
        for (Employee e : employees) {
            e.sectionIds.removeIf(sid -> findSection(sid) == null);
            e.dutyAssignments.removeIf(a -> findSection(a.sectionId) == null);
            e.dutyAssignments.removeIf(a -> !containsIgnoreCase(e.sectionIds, a.sectionId));
            e.dutyAssignments.removeIf(a -> !sectionHasDuty(a.sectionId, a.dutyName));

            if (!e.raterEmployeeId.isEmpty() && findEmployee(e.raterEmployeeId) == null) e.raterEmployeeId = "";
            if (e.raterEmployeeId.equalsIgnoreCase(e.employeeId)) e.raterEmployeeId = "";
        }

        // Remove non-existing employees from events
        events.removeIf(ev -> !ev.employeeId.equals("*") && findEmployee(ev.employeeId) == null);
    }

    // --------------------------
    // CSV encode/decode helpers
    // --------------------------

    static ArrayList<String[]> readCsv(String file) {
        ArrayList<String[]> rows = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                rows.add(line.split(",", -1));
            }
        } catch (Exception ignored) {}
        return rows;
    }

    static void writeCsv(String file, ArrayList<String[]> rows) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (String[] r : rows) {
                for (int i = 0; i < r.length; i++) {
                    bw.write(cleanCsv(r[i]));
                    if (i < r.length - 1) bw.write(",");
                }
                bw.newLine();
            }
        } catch (Exception ignored) {}
    }

    static String cleanCsv(String s) {
        if (s == null) return "";
        String t = s.trim().replace(",", " ").replace("\n", " ").replace("\r", " ");
        return t;
    }

    static String joinPipe(List<String> list) {
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            sb.append(cleanCsv(list.get(i)));
            if (i < list.size() - 1) sb.append("|");
        }
        return sb.toString();
    }

    static ArrayList<String> splitPipe(String s) {
        ArrayList<String> out = new ArrayList<>();
        if (s == null) return out;
        String t = s.trim();
        if (t.isEmpty()) return out;

        for (String p : t.split("\\|", -1)) {
            String v = p.trim();
            if (!v.isEmpty()) out.add(v);
        }
        return out;
    }

    static String encodeDuties(List<DutyDefinition> duties) {
        if (duties == null || duties.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < duties.size(); i++) {
            DutyDefinition d = duties.get(i);
            sb.append(cleanCsv(d.name)).append(":").append(d.requiredCount);
            if (i < duties.size() - 1) sb.append("|");
        }
        return sb.toString();
    }

    static ArrayList<DutyDefinition> decodeDuties(String s) {
        ArrayList<DutyDefinition> out = new ArrayList<>();
        if (s == null) return out;
        String t = s.trim();
        if (t.isEmpty()) return out;

        for (String item : t.split("\\|", -1)) {
            String x = item.trim();
            if (x.isEmpty()) continue;

            String[] parts = x.split(":", -1);
            String name = parts[0].trim();
            int cnt = 1;
            if (parts.length >= 2) {
                try { cnt = Integer.parseInt(parts[1].trim()); }
                catch (Exception ignored) {}
            }
            if (!name.isEmpty()) out.add(new DutyDefinition(name, cnt));
        }
        return out;
    }

    static String encodeShiftTeams(List<String> teams) {
        return joinPipe(teams);
    }

    // --------------------------
    // Load/Save: Org
    // --------------------------

    void loadWings() {
        wings.clear();
        for (String[] r : readCsv(WINGS)) {
            if (r.length >= 2) wings.add(new Wing(r[0].trim(), r[1].trim()));
        }
    }

    void saveWings() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Wing w : wings) rows.add(new String[]{w.wingId, w.name});
        writeCsv(WINGS, rows);
    }

    void loadGroups() {
        groups.clear();
        for (String[] r : readCsv(GROUPS)) {
            if (r.length >= 2) {
                Group g = new Group(r[0].trim(), r[1].trim());
                if (r.length >= 3) g.wingId = r[2].trim();
                groups.add(g);
            }
        }
    }

    void saveGroups() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Group g : groups) rows.add(new String[]{g.groupId, g.name, g.wingId});
        writeCsv(GROUPS, rows);
    }

    void loadSquadrons() {
        squadrons.clear();
        for (String[] r : readCsv(SQUADS)) {
            if (r.length >= 2) {
                Squadron s = new Squadron(r[0].trim(), r[1].trim());
                if (r.length >= 3) s.groupId = r[2].trim();
                squadrons.add(s);
            }
        }
    }

    void saveSquadrons() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Squadron s : squadrons) rows.add(new String[]{s.squadronId, s.name, s.groupId});
        writeCsv(SQUADS, rows);
    }

    void loadSections() {
        sections.clear();
        for (String[] r : readCsv(SECTS)) {
            if (r.length >= 2) {
                Section s = new Section(r[0].trim(), r[1].trim());
                if (r.length >= 3) s.squadronId = r[2].trim();
                if (r.length >= 4) s.duties = decodeDuties(r[3]);
                sections.add(s);
            }
        }
    }

    void saveSections() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Section s : sections) {
            rows.add(new String[]{
                    s.sectionId,
                    s.name,
                    s.squadronId,
                    encodeDuties(s.duties)
            });
        }
        writeCsv(SECTS, rows);
    }

    // --------------------------
    // Load/Save: Employees
    // --------------------------

    void loadEmployees() {
        employees.clear();
        for (String[] r : readCsv(EMPS)) {
            // employeeId, rank, first, last, type, skill, team, rater, sectionIds, dutyAssign
            if (r.length >= 6) {
                Employee e = new Employee(r[0].trim());
                e.rank = safeGet(r, 1);
                e.firstName = safeGet(r, 2);
                e.lastName = safeGet(r, 3);
                e.type = EmploymentType.safeParse(safeGet(r, 4));

                try { e.skillLevel = Integer.parseInt(safeGet(r, 5)); }
                catch (Exception ex) { e.skillLevel = 0; }

                if (r.length >= 7) e.teamName = safeGet(r, 6);
                if (r.length >= 8) e.raterEmployeeId = safeGet(r, 7);
                if (r.length >= 9) e.sectionIds = splitPipe(safeGet(r, 8));
                if (r.length >= 10) e.dutyAssignments = decodeDutyAssign(safeGet(r, 9));

                employees.add(e);
            }
        }
    }

    void saveEmployees() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (Employee e : employees) {
            rows.add(new String[]{
                    e.employeeId,
                    e.rank,
                    e.firstName,
                    e.lastName,
                    e.type.toString(),
                    String.valueOf(e.skillLevel),
                    e.teamName,
                    e.raterEmployeeId,
                    joinPipe(e.sectionIds),
                    encodeDutyAssign(e.dutyAssignments)
            });
        }
        writeCsv(EMPS, rows);
    }

    static String safeGet(String[] r, int idx) {
        if (idx < 0 || idx >= r.length) return "";
        return r[idx].trim();
    }

    static String encodeDutyAssign(List<DutyAssign> list) {
        if (list == null || list.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            DutyAssign a = list.get(i);
            sb.append(cleanCsv(a.sectionId)).append(":").append(cleanCsv(a.dutyName));
            if (i < list.size() - 1) sb.append("|");
        }
        return sb.toString();
    }

    static ArrayList<DutyAssign> decodeDutyAssign(String s) {
        ArrayList<DutyAssign> out = new ArrayList<>();
        if (s == null) return out;
        String t = s.trim();
        if (t.isEmpty()) return out;

        for (String item : t.split("\\|", -1)) {
            String x = item.trim();
            if (x.isEmpty()) continue;

            String[] kv = x.split(":", -1);
            if (kv.length >= 2) {
                String secId = kv[0].trim();
                String duty = kv[1].trim();
                if (!secId.isEmpty() && !duty.isEmpty()) out.add(new DutyAssign(secId, duty));
            }
        }
        return out;
    }

    // --------------------------
    // Load/Save: Shifts
    // --------------------------

    void loadShifts() {
        shifts.clear();
        // shiftId,name,start,end,patternType,weekStart,weekEnd,rotLen,workBlock,teams,anchorDate
        for (String[] r : readCsv(SHIFTS)) {
            if (r.length >= 4) {
                String id = safeGet(r, 0);
                String name = safeGet(r, 1);
                LocalTime start = Input.parseTimeFlexible(safeGet(r, 2));
                LocalTime end = Input.parseTimeFlexible(safeGet(r, 3));
                if (start == null) start = LocalTime.of(7, 0);
                if (end == null) end = LocalTime.of(17, 0);

                ShiftTemplate sh = new ShiftTemplate(id, name, start, end);

                if (r.length >= 5) {
                    try { sh.patternType = ShiftPatternType.valueOf(safeGet(r, 4)); }
                    catch (Exception ignored) {}
                }
                if (r.length >= 7) {
                    DayOfWeek ws = Input.parseDayOfWeek(safeGet(r, 5));
                    DayOfWeek we = Input.parseDayOfWeek(safeGet(r, 6));
                    if (ws != null) sh.weekStart = ws;
                    if (we != null) sh.weekEnd = we;
                }
                if (r.length >= 11) {
                    try { sh.rotationLengthDays = Integer.parseInt(safeGet(r, 7)); } catch (Exception ignored) {}
                    try { sh.workBlockDays = Integer.parseInt(safeGet(r, 8)); } catch (Exception ignored) {}
                    sh.rotationTeams = splitPipe(safeGet(r, 9));
                    LocalDate ad = Input.parseDateFlexible(safeGet(r, 10));
                    if (ad != null) sh.rotationAnchorDate = ad;
                }

                if (sh.rotationTeams.isEmpty()) sh.rotationTeams = new ArrayList<>(Arrays.asList("RED","WHITE","BLUE"));

                shifts.add(sh);
            }
        }
    }

    void saveShifts() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (ShiftTemplate sh : shifts) {
            rows.add(new String[]{
                    sh.shiftId,
                    sh.name,
                    sh.startTime.toString(),
                    sh.endTime.toString(),
                    sh.patternType.toString(),
                    sh.weekStart.toString(),
                    sh.weekEnd.toString(),
                    String.valueOf(sh.rotationLengthDays),
                    String.valueOf(sh.workBlockDays),
                    encodeShiftTeams(sh.rotationTeams),
                    sh.rotationAnchorDate.toString()
            });
        }
        writeCsv(SHIFTS, rows);
    }

    // --------------------------
    // Load/Save: Events
    // --------------------------

    void loadEvents() {
        events.clear();
        // eventId,employeeId,type,start,end,title
        for (String[] r : readCsv(EVENTS)) {
            if (r.length >= 6) {
                String id = safeGet(r, 0);
                String emp = safeGet(r, 1);
                EventType type;
                try { type = EventType.valueOf(safeGet(r, 2)); }
                catch (Exception ex) { type = EventType.OTHER; }

                LocalDateTime start = Input.parseDateTimeFlexible(safeGet(r, 3));
                LocalDateTime end = Input.parseDateTimeFlexible(safeGet(r, 4));
                String title = safeGet(r, 5);

                if (start == null || end == null) continue;
                events.add(new CalendarEvent(id, emp, type, start, end, title));
            }
        }
    }

    void saveEvents() {
        ArrayList<String[]> rows = new ArrayList<>();
        for (CalendarEvent ev : events) {
            rows.add(new String[]{
                    ev.eventId,
                    ev.employeeId,
                    ev.type.toString(),
                    ev.start.toString(),
                    ev.end.toString(),
                    ev.title
            });
        }
        writeCsv(EVENTS, rows);
    }
}
