import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        Store store = new Store();
        store.loadAll();

        while (true) {
            System.out.println("\n=== MAIN MENU ===");
            System.out.println("1) Organization");
            System.out.println("2) Employees");
            System.out.println("3) Additional Duties");
            System.out.println("4) Shift Templates & Shift Scheduling");
            System.out.println("5) Events (Appointments/TDY/Leave/etc)");
            System.out.println("6) Views & Reports");
            System.out.println("7) Save");
            System.out.println("8) Save & Exit");

            Integer choice = Input.readIntOrBack(sc, "Choice: ");
            if (choice == null) continue;

            if (choice == 1) Menus.organizationMenu(sc, store);
            else if (choice == 2) Menus.employeesMenu(sc, store);
            else if (choice == 3) Menus.dutiesMenu(sc, store);
            else if (choice == 4) Menus.shiftsMenu(sc, store);
            else if (choice == 5) Menus.eventsMenu(sc, store);
            else if (choice == 6) Menus.viewsMenu(sc, store);
            else if (choice == 7) { store.saveAll(); System.out.println("Saved."); }
            else if (choice == 8) { store.saveAll(); System.out.println("Saved. Exiting."); break; }
            else System.out.println("Invalid choice.");
        }

        sc.close();
    }
}
