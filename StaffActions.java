import java.util.*;

class StaffActions {

    // ============================================================
    // EMPLOYEE ACTIONS
    // ============================================================

    static void addEmployee(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (id == null) return;
        if (st.findEmployee(id) != null) { System.out.println("Employee ID exists."); return; }

        Employee e = new Employee(id);

        e.rank = st.normText(Input.readNonEmptyStringOrBack(sc, "Rank: "));
        if (e.rank == null) return;

        e.firstName = st.normText(Input.readNonEmptyStringOrBack(sc, "First Name: "));
        if (e.firstName == null) return;

        e.lastName = st.normText(Input.readNonEmptyStringOrBack(sc, "Last Name: "));
        if (e.lastName == null) return;

        String t = Input.readNonEmptyStringOrBack(sc, "Employment Type (FULL_TIME/TRADITIONAL): ");
        if (t == null) return;
        e.type = EmploymentType.safeParse(t);

        Integer sl = Input.readIntOrBack(sc, "Skill Level (number): ");
        if (sl == null) return;
        e.skillLevel = sl;

        e.teamName = st.normText(Input.readStringOrBack(sc, "Team Name (ex: DAYS, NIGHTS, RED): "));
        if (e.teamName == null) return;

        st.employees.add(e);
        System.out.println("Added.");
    }

    static void editEmployee(Scanner sc, Store st) {
        listEmployees(st);

        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (id == null) return;
        Employee e = st.findEmployee(id);
        if (e == null) { System.out.println("Employee not found."); return; }

        System.out.println("1) Rank");
        System.out.println("2) First Name");
        System.out.println("3) Last Name");
        System.out.println("4) Employment Type");
        System.out.println("5) Skill Level");
        System.out.println("6) Team Name");

        Integer f = Input.readIntOrBack(sc, "Field: ");
        if (f == null) return;

        if (f == 1) { String v = st.normText(Input.readNonEmptyStringOrBack(sc, "New Rank: ")); if (v != null) e.rank = v; }
        else if (f == 2) { String v = st.normText(Input.readNonEmptyStringOrBack(sc, "New First Name: ")); if (v != null) e.firstName = v; }
        else if (f == 3) { String v = st.normText(Input.readNonEmptyStringOrBack(sc, "New Last Name: ")); if (v != null) e.lastName = v; }
        else if (f == 4) {
            String v = Input.readNonEmptyStringOrBack(sc, "Employment Type (FULL_TIME/TRADITIONAL): ");
            if (v != null) e.type = EmploymentType.safeParse(v);
        }
        else if (f == 5) {
            Integer v = Input.readIntOrBack(sc, "New Skill Level: ");
            if (v != null) e.skillLevel = v;
        }
        else if (f == 6) {
            String v = st.normText(Input.readStringOrBack(sc, "New Team Name (blank ok): "));
            if (v != null) e.teamName = v;
        }
        else { System.out.println("Invalid field."); return; }

        System.out.println("Updated.");
    }

    static void deleteEmployee(Scanner sc, Store st) {
        listEmployees(st);

        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (id == null) return;
        Employee e = st.findEmployee(id);
        if (e == null) { System.out.println("Employee not found."); return; }

        // Clear rater pointers to this employee
        for (Employee other : st.employees) {
            if (other.raterEmployeeId.equalsIgnoreCase(id)) other.raterEmployeeId = "";
        }

        // Remove employee events
        st.events.removeIf(ev -> ev.employeeId.equalsIgnoreCase(id));

        st.employees.remove(e);
        System.out.println("Deleted.");
    }

    static void listEmployees(Store st) {
        System.out.println("\nEMPLOYEES");
        if (st.employees.isEmpty()) { System.out.println("(None)"); return; }
        for (Employee e : st.employees) {
            System.out.println(e.employeeId + " | " + e.rank + " " + e.lastName + ", " + e.firstName +
                    " | " + e.type + " | Skill " + e.skillLevel +
                    " | Team: " + (e.teamName.isEmpty() ? "(blank)" : e.teamName));
        }
    }

    static void viewEmployeeDetails(Scanner sc, Store st) {
        listEmployees(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (id == null) return;

        Employee e = st.findEmployee(id);
        if (e == null) { System.out.println("Employee not found."); return; }

        System.out.println("\nDETAILS: " + e.employeeId);
        System.out.println("Name: " + e.rank + " " + e.firstName + " " + e.lastName);
        System.out.println("Type: " + e.type);
        System.out.println("Skill: " + e.skillLevel);
        System.out.println("Team: " + (e.teamName.isEmpty() ? "(blank)" : e.teamName));

        if (e.raterEmployeeId.isEmpty()) System.out.println("Rater: (None)");
        else {
            Employee r = st.findEmployee(e.raterEmployeeId);
            System.out.println("Rater: " + e.raterEmployeeId + (r == null ? " (missing record)" : " (" + r.rank + " " + r.lastName + ")"));
        }

        System.out.println("\nSections:");
        if (e.sectionIds.isEmpty()) System.out.println("(None)");
        else for (String sid : e.sectionIds) System.out.println(" - " + st.formatSectionChain(sid));

        System.out.println("\nAdditional Duties:");
        if (e.dutyAssignments.isEmpty()) System.out.println("(None)");
        else for (DutyAssign a : e.dutyAssignments) System.out.println(" - " + st.formatSectionChain(a.sectionId) + " => " + a.dutyName);
    }

    static void assignEmployeeToSection(Scanner sc, Store st) {
        listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }

        if (st.containsIgnoreCase(e.sectionIds, secId)) { System.out.println("Already assigned."); return; }
        e.sectionIds.add(sec.sectionId);
        System.out.println("Assigned.");
    }

    static void removeEmployeeFromSection(Scanner sc, Store st) {
        listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        if (e.sectionIds.isEmpty()) { System.out.println("Employee has no sections."); return; }

        System.out.println("Sections:");
        for (String sid : e.sectionIds) System.out.println(" - " + st.formatSectionChain(sid));

        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID to remove: "));
        if (secId == null) return;

        boolean removed = e.sectionIds.removeIf(x -> x.equalsIgnoreCase(secId));
        e.dutyAssignments.removeIf(a -> a.sectionId.equalsIgnoreCase(secId));

        if (!removed) { System.out.println("Not a member of that section."); return; }
        System.out.println("Removed.");
    }

    static void assignDutyToEmployee(Scanner sc, Store st) {
        listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        if (e.sectionIds.isEmpty()) { System.out.println("Employee has no section memberships."); return; }

        System.out.println("Employee Sections:");
        for (String sid : e.sectionIds) System.out.println(" - " + st.formatSectionChain(sid));

        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;

        if (!st.containsIgnoreCase(e.sectionIds, secId)) { System.out.println("Employee is not in that section."); return; }

        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }
        if (sec.duties.isEmpty()) { System.out.println("Section has no duties. Add in Duties menu."); return; }

        System.out.println("Duties:");
        for (DutyDefinition d : sec.duties) System.out.println(" - " + d.name + " (required: " + d.requiredCount + ")");

        String dutyName = st.normText(Input.readNonEmptyStringOrBack(sc, "Duty Name (exact): "));
        if (dutyName == null) return;

        if (!st.sectionHasDuty(secId, dutyName)) { System.out.println("Duty not defined for that section."); return; }
        if (st.employeeHasDuty(e, secId, dutyName)) { System.out.println("Already assigned."); return; }

        e.dutyAssignments.add(new DutyAssign(sec.sectionId, dutyName));
        System.out.println("Assigned.");
    }

    static void removeDutyFromEmployee(Scanner sc, Store st) {
        listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        if (e.dutyAssignments.isEmpty()) { System.out.println("No duty assignments."); return; }

        System.out.println("Current Assignments:");
        for (DutyAssign a : e.dutyAssignments) System.out.println(" - " + st.formatSectionChain(a.sectionId) + " => " + a.dutyName);

        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;

        String dutyName = st.normText(Input.readNonEmptyStringOrBack(sc, "Duty Name (exact): "));
        if (dutyName == null) return;

        boolean removed = e.dutyAssignments.removeIf(a -> a.sectionId.equalsIgnoreCase(secId) && a.dutyName.equalsIgnoreCase(dutyName));
        if (!removed) { System.out.println("Not assigned."); return; }

        System.out.println("Removed.");
    }

    static void assignOrClearRater(Scanner sc, Store st) {
        listEmployees(st);

        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID to update: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        System.out.println("Current rater: " + (e.raterEmployeeId.isEmpty() ? "(None)" : e.raterEmployeeId));
        String raterId = st.normId(Input.readStringOrBack(sc, "Rater Employee ID (blank to clear): "));
        if (raterId == null) return;

        if (raterId.isEmpty()) { e.raterEmployeeId = ""; System.out.println("Cleared."); return; }
        if (raterId.equalsIgnoreCase(empId)) { System.out.println("Cannot be own rater."); return; }
        if (st.findEmployee(raterId) == null) { System.out.println("Rater not found."); return; }

        e.raterEmployeeId = raterId;
        System.out.println("Assigned.");
    }

    static void reportDutiesByEmployee(Scanner sc, Store st) {
        listEmployees(st);
        String empId = st.normId(Input.readNonEmptyStringOrBack(sc, "Employee ID: "));
        if (empId == null) return;
        Employee e = st.findEmployee(empId);
        if (e == null) { System.out.println("Employee not found."); return; }

        System.out.println("\nDUTIES FOR " + e.rank + " " + e.lastName + ", " + e.firstName);
        if (e.dutyAssignments.isEmpty()) { System.out.println("(None)"); return; }

        for (DutyAssign a : e.dutyAssignments) {
            System.out.println(" - " + st.formatSectionChain(a.sectionId) + " => " + a.dutyName);
        }
    }

    // ============================================================
    // DUTY ACTIONS
    // ============================================================

    static void viewSectionDuties(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }

        System.out.println("\nDUTIES FOR " + sec.sectionId + " " + sec.name);
        if (sec.duties.isEmpty()) { System.out.println("(None)"); return; }

        for (DutyDefinition d : sec.duties) {
            System.out.println(" - " + d.name + " | required: " + d.requiredCount);
        }
    }

    static void addDutyToSection(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }

        String dutyName = st.normText(Input.readNonEmptyStringOrBack(sc, "Duty Name: "));
        if (dutyName == null) return;
        if (st.sectionHasDuty(secId, dutyName)) { System.out.println("Duty already exists."); return; }

        Integer cnt = Input.readIntOrBack(sc, "Required Count (number): ");
        if (cnt == null) return;

        sec.duties.add(new DutyDefinition(dutyName, Math.max(0, cnt)));
        System.out.println("Added.");
    }

    static void editDutyCount(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }
        if (sec.duties.isEmpty()) { System.out.println("No duties to edit."); return; }

        for (DutyDefinition d : sec.duties) System.out.println(" - " + d.name + " (required: " + d.requiredCount + ")");
        String dutyName = st.normText(Input.readNonEmptyStringOrBack(sc, "Duty Name (exact): "));
        if (dutyName == null) return;

        DutyDefinition dd = st.findDutyDef(sec, dutyName);
        if (dd == null) { System.out.println("Duty not found."); return; }

        Integer cnt = Input.readIntOrBack(sc, "New Required Count: ");
        if (cnt == null) return;
        dd.requiredCount = Math.max(0, cnt);

        System.out.println("Updated.");
    }

    static void renameDuty(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }
        if (sec.duties.isEmpty()) { System.out.println("No duties to rename."); return; }

        for (DutyDefinition d : sec.duties) System.out.println(" - " + d.name + " (required: " + d.requiredCount + ")");
        String oldName = st.normText(Input.readNonEmptyStringOrBack(sc, "Old Duty Name (exact): "));
        if (oldName == null) return;

        DutyDefinition dd = st.findDutyDef(sec, oldName);
        if (dd == null) { System.out.println("Duty not found."); return; }

        String newName = st.normText(Input.readNonEmptyStringOrBack(sc, "New Duty Name: "));
        if (newName == null) return;
        if (st.sectionHasDuty(secId, newName)) { System.out.println("New duty name already exists."); return; }

        dd.name = newName;

        // Update employee assignments that reference the old name
        for (Employee e : st.employees) {
            for (DutyAssign a : e.dutyAssignments) {
                if (a.sectionId.equalsIgnoreCase(secId) && a.dutyName.equalsIgnoreCase(oldName)) a.dutyName = newName;
            }
        }

        System.out.println("Renamed.");
    }

    static void deleteDuty(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }
        if (sec.duties.isEmpty()) { System.out.println("No duties to delete."); return; }

        for (DutyDefinition d : sec.duties) System.out.println(" - " + d.name + " (required: " + d.requiredCount + ")");
        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Duty Name to delete: "));
        if (name == null) return;

        DutyDefinition dd = st.findDutyDef(sec, name);
        if (dd == null) { System.out.println("Duty not found."); return; }

        sec.duties.remove(dd);

        // Remove employee assignments for this duty
        for (Employee e : st.employees) {
            e.dutyAssignments.removeIf(a -> a.sectionId.equalsIgnoreCase(secId) && a.dutyName.equalsIgnoreCase(name));
        }

        System.out.println("Deleted.");
    }

    static void reportDutiesBySection(Scanner sc, Store st) {
        OrgActions.listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }

        System.out.println("\nDUTY REPORT FOR " + sec.sectionId + " " + sec.name);

        if (sec.duties.isEmpty()) {
            System.out.println("(No duties defined)");
            return;
        }

        for (DutyDefinition d : sec.duties) {
            List<Employee> assigned = st.getEmployeesAssignedToDuty(secId, d.name);
            System.out.println("\n" + d.name + " | required: " + d.requiredCount + " | assigned: " + assigned.size());
            if (assigned.isEmpty()) System.out.println("  (none)");
            else for (Employee e : assigned) System.out.println("  - " + e.employeeId + " " + e.rank + " " + e.lastName);
        }
    }
}
