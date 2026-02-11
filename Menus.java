import java.util.*;

// ============================================================
// MENUS
// ============================================================
// Responsibilities:
// - Each menu stays in a loop until user chooses Back
// - Each menu calls Store methods for data operations
// ============================================================
class Menus {

    // ------------------------------------------------------------
    // Organization Menu
    // ------------------------------------------------------------
    static void organizationMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- ORGANIZATION ---");
            System.out.println("1) Create Wing");
            System.out.println("2) Create Group");
            System.out.println("3) Create Squadron");
            System.out.println("4) Create Section");
            System.out.println("5) Edit Wing");
            System.out.println("6) Edit Group");
            System.out.println("7) Edit Squadron");
            System.out.println("8) Edit Section");
            System.out.println("9) Delete Wing");
            System.out.println("10) Delete Group");
            System.out.println("11) Delete Squadron");
            System.out.println("12) Delete Section");
            System.out.println("13) Assign Group -> Wing");
            System.out.println("14) Assign Squadron -> Group");
            System.out.println("15) Assign Section -> Squadron");
            System.out.println("16) List All");
            System.out.println("17) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) OrgActions.createWing(sc, st);
            else if (c == 2) OrgActions.createGroup(sc, st);
            else if (c == 3) OrgActions.createSquadron(sc, st);
            else if (c == 4) OrgActions.createSection(sc, st);
            else if (c == 5) OrgActions.editWing(sc, st);
            else if (c == 6) OrgActions.editGroup(sc, st);
            else if (c == 7) OrgActions.editSquadron(sc, st);
            else if (c == 8) OrgActions.editSection(sc, st);
            else if (c == 9) OrgActions.deleteWing(sc, st);
            else if (c == 10) OrgActions.deleteGroup(sc, st);
            else if (c == 11) OrgActions.deleteSquadron(sc, st);
            else if (c == 12) OrgActions.deleteSection(sc, st);
            else if (c == 13) OrgActions.assignGroupToWing(sc, st);
            else if (c == 14) OrgActions.assignSquadronToGroup(sc, st);
            else if (c == 15) OrgActions.assignSectionToSquadron(sc, st);
            else if (c == 16) OrgActions.listOrg(st);
            else if (c == 17) return;
            else System.out.println("Invalid choice.");
        }
    }

    // ------------------------------------------------------------
    // Employees Menu
    // ------------------------------------------------------------
    static void employeesMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- EMPLOYEES ---");
            System.out.println("1) Add Employee");
            System.out.println("2) Edit Employee");
            System.out.println("3) Delete Employee");
            System.out.println("4) List Employees");
            System.out.println("5) View Employee Details");
            System.out.println("6) Assign Employee to Section");
            System.out.println("7) Remove Employee from Section");
            System.out.println("8) Assign Additional Duty");
            System.out.println("9) Remove Additional Duty");
            System.out.println("10) Assign/Clear Rater");
            System.out.println("11) Duty Report for Employee");
            System.out.println("12) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) StaffActions.addEmployee(sc, st);
            else if (c == 2) StaffActions.editEmployee(sc, st);
            else if (c == 3) StaffActions.deleteEmployee(sc, st);
            else if (c == 4) StaffActions.listEmployees(st);
            else if (c == 5) StaffActions.viewEmployeeDetails(sc, st);
            else if (c == 6) StaffActions.assignEmployeeToSection(sc, st);
            else if (c == 7) StaffActions.removeEmployeeFromSection(sc, st);
            else if (c == 8) StaffActions.assignDutyToEmployee(sc, st);
            else if (c == 9) StaffActions.removeDutyFromEmployee(sc, st);
            else if (c == 10) StaffActions.assignOrClearRater(sc, st);
            else if (c == 11) StaffActions.reportDutiesByEmployee(sc, st);
            else if (c == 12) return;
            else System.out.println("Invalid choice.");
        }
    }

    // ------------------------------------------------------------
    // Additional Duties Menu
    // ------------------------------------------------------------
    static void dutiesMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- ADDITIONAL DUTIES (BY SECTION) ---");
            System.out.println("1) View Duties for Section");
            System.out.println("2) Add Duty to Section");
            System.out.println("3) Edit Duty Count");
            System.out.println("4) Rename Duty");
            System.out.println("5) Delete Duty");
            System.out.println("6) Duty Report (Who has what)");
            System.out.println("7) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) StaffActions.viewSectionDuties(sc, st);
            else if (c == 2) StaffActions.addDutyToSection(sc, st);
            else if (c == 3) StaffActions.editDutyCount(sc, st);
            else if (c == 4) StaffActions.renameDuty(sc, st);
            else if (c == 5) StaffActions.deleteDuty(sc, st);
            else if (c == 6) StaffActions.reportDutiesBySection(sc, st);
            else if (c == 7) return;
            else System.out.println("Invalid choice.");
        }
    }

    // ------------------------------------------------------------
    // Shifts Menu
    // ------------------------------------------------------------
    static void shiftsMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- SHIFT TEMPLATES & SHIFT SCHEDULING ---");
            System.out.println("1) Create Shift Template");
            System.out.println("2) Edit Shift Template");
            System.out.println("3) Delete Shift Template");
            System.out.println("4) List Shift Templates");
            System.out.println("5) Generate Shift Schedule (repeat pattern)");
            System.out.println("6) Delete Shift Blocks in Date Range");
            System.out.println("7) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) ScheduleActions.createShiftTemplate(sc, st);
            else if (c == 2) ScheduleActions.editShiftTemplate(sc, st);
            else if (c == 3) ScheduleActions.deleteShiftTemplate(sc, st);
            else if (c == 4) ScheduleActions.listShiftTemplates(st);
            else if (c == 5) ScheduleActions.generateShiftSchedule(sc, st);
            else if (c == 6) ScheduleActions.deleteShiftBlocks(sc, st);
            else if (c == 7) return;
            else System.out.println("Invalid choice.");
        }
    }

    // ------------------------------------------------------------
    // Events Menu
    // ------------------------------------------------------------
    static void eventsMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- EVENTS ---");
            System.out.println("1) Create Employee Event");
            System.out.println("2) Edit Employee Event");
            System.out.println("3) Delete Employee Event");
            System.out.println("4) List Employee Events (by date range)");
            System.out.println("5) Create Drill Day");
            System.out.println("6) Create Alternate Drill Day");
            System.out.println("7) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) ScheduleActions.createEmployeeEvent(sc, st);
            else if (c == 2) ScheduleActions.editEmployeeEvent(sc, st);
            else if (c == 3) ScheduleActions.deleteEmployeeEvent(sc, st);
            else if (c == 4) ScheduleActions.listEmployeeEvents(sc, st);
            else if (c == 5) ScheduleActions.createGlobalDayEvent(sc, st, EventType.DRILL_DAY);
            else if (c == 6) ScheduleActions.createGlobalDayEvent(sc, st, EventType.ALT_DRILL_DAY);
            else if (c == 7) return;
            else System.out.println("Invalid choice.");
        }
    }

    // ------------------------------------------------------------
    // Views Menu
    // ------------------------------------------------------------
    static void viewsMenu(Scanner sc, Store st) {
        while (true) {
            System.out.println("\n--- VIEWS & REPORTS ---");
            System.out.println("1) Daily Schedule & Availability View");
            System.out.println("2) Weekly Schedule & Availability View");
            System.out.println("3) Monthly Calendar Summary");
            System.out.println("4) Hourly Employee View (one day)");
            System.out.println("5) Availability Dashboard (date range)");
            System.out.println("6) Back");

            Integer c = Input.readIntOrBack(sc, "Choice: ");
            if (c == null) continue;

            if (c == 1) ScheduleActions.viewDaily(sc, st);
            else if (c == 2) ScheduleActions.viewWeekly(sc, st);
            else if (c == 3) ScheduleActions.viewMonthly(sc, st);
            else if (c == 4) ScheduleActions.viewHourlyEmployee(sc, st);
            else if (c == 5) ScheduleActions.viewAvailabilityDashboard(sc, st);
            else if (c == 6) return;
            else System.out.println("Invalid choice.");
        }
    }
}
