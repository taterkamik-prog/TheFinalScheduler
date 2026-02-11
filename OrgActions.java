import java.util.*;

class OrgActions {

    // ============================================================
    // ORGANIZATION ACTIONS
    // ============================================================

    static void createWing(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Wing ID: "));
        if (id == null) return;
        if (st.findWing(id) != null) { System.out.println("Wing ID exists."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Wing Name: "));
        if (name == null) return;

        st.wings.add(new Wing(id, name));
        System.out.println("Created.");
    }

    static void createGroup(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Group ID: "));
        if (id == null) return;
        if (st.findGroup(id) != null) { System.out.println("Group ID exists."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Group Name: "));
        if (name == null) return;

        st.groups.add(new Group(id, name));
        System.out.println("Created.");
    }

    static void createSquadron(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Squadron ID: "));
        if (id == null) return;
        if (st.findSquadron(id) != null) { System.out.println("Squadron ID exists."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Squadron Name: "));
        if (name == null) return;

        st.squadrons.add(new Squadron(id, name));
        System.out.println("Created.");
    }

    static void createSection(Scanner sc, Store st) {
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (id == null) return;
        if (st.findSection(id) != null) { System.out.println("Section ID exists."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "Section Name: "));
        if (name == null) return;

        st.sections.add(new Section(id, name));
        System.out.println("Created.");
    }

    static void editWing(Scanner sc, Store st) {
        listWings(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Wing ID: "));
        if (id == null) return;
        Wing w = st.findWing(id);
        if (w == null) { System.out.println("Wing not found."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "New Name: "));
        if (name == null) return;
        w.name = name;
        System.out.println("Updated.");
    }

    static void editGroup(Scanner sc, Store st) {
        listGroups(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Group ID: "));
        if (id == null) return;
        Group g = st.findGroup(id);
        if (g == null) { System.out.println("Group not found."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "New Name: "));
        if (name == null) return;
        g.name = name;
        System.out.println("Updated.");
    }

    static void editSquadron(Scanner sc, Store st) {
        listSquadrons(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Squadron ID: "));
        if (id == null) return;
        Squadron sq = st.findSquadron(id);
        if (sq == null) { System.out.println("Squadron not found."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "New Name: "));
        if (name == null) return;
        sq.name = name;
        System.out.println("Updated.");
    }

    static void editSection(Scanner sc, Store st) {
        listSections(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (id == null) return;
        Section sec = st.findSection(id);
        if (sec == null) { System.out.println("Section not found."); return; }

        String name = st.normText(Input.readNonEmptyStringOrBack(sc, "New Name: "));
        if (name == null) return;
        sec.name = name;
        System.out.println("Updated.");
    }

    static void deleteWing(Scanner sc, Store st) {
        listWings(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Wing ID: "));
        if (id == null) return;
        Wing w = st.findWing(id);
        if (w == null) { System.out.println("Wing not found."); return; }

        for (Group g : st.groups) if (g.wingId.equalsIgnoreCase(id)) g.wingId = "";
        st.wings.remove(w);
        System.out.println("Deleted. Groups unassigned.");
    }

    static void deleteGroup(Scanner sc, Store st) {
        listGroups(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Group ID: "));
        if (id == null) return;
        Group g = st.findGroup(id);
        if (g == null) { System.out.println("Group not found."); return; }

        for (Squadron sq : st.squadrons) if (sq.groupId.equalsIgnoreCase(id)) sq.groupId = "";
        st.groups.remove(g);
        System.out.println("Deleted. Squadrons unassigned.");
    }

    static void deleteSquadron(Scanner sc, Store st) {
        listSquadrons(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Squadron ID: "));
        if (id == null) return;
        Squadron sq = st.findSquadron(id);
        if (sq == null) { System.out.println("Squadron not found."); return; }

        for (Section sec : st.sections) if (sec.squadronId.equalsIgnoreCase(id)) sec.squadronId = "";
        st.squadrons.remove(sq);
        System.out.println("Deleted. Sections unassigned.");
    }

    static void deleteSection(Scanner sc, Store st) {
        listSections(st);
        String id = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (id == null) return;
        Section sec = st.findSection(id);
        if (sec == null) { System.out.println("Section not found."); return; }

        // Remove membership + duty assignments from employees
        for (Employee e : st.employees) {
            e.sectionIds.removeIf(x -> x.equalsIgnoreCase(id));
            e.dutyAssignments.removeIf(a -> a.sectionId.equalsIgnoreCase(id));
        }

        // Remove duties scoped to this section (employee assignments were removed above)
        st.sections.remove(sec);
        System.out.println("Deleted. Memberships and duties cleared.");
    }

    static void assignGroupToWing(Scanner sc, Store st) {
        listGroups(st);
        String gid = st.normId(Input.readNonEmptyStringOrBack(sc, "Group ID: "));
        if (gid == null) return;
        Group g = st.findGroup(gid);
        if (g == null) { System.out.println("Group not found."); return; }

        listWings(st);
        String wid = st.normId(Input.readStringOrBack(sc, "Wing ID (blank to unassign): "));
        if (wid == null) return;

        if (wid.isEmpty()) { g.wingId = ""; System.out.println("Unassigned."); return; }
        Wing w = st.findWing(wid);
        if (w == null) { System.out.println("Wing not found."); return; }

        g.wingId = w.wingId;
        System.out.println("Assigned.");
    }

    static void assignSquadronToGroup(Scanner sc, Store st) {
        listSquadrons(st);
        String sid = st.normId(Input.readNonEmptyStringOrBack(sc, "Squadron ID: "));
        if (sid == null) return;
        Squadron sq = st.findSquadron(sid);
        if (sq == null) { System.out.println("Squadron not found."); return; }

        listGroups(st);
        String gid = st.normId(Input.readStringOrBack(sc, "Group ID (blank to unassign): "));
        if (gid == null) return;

        if (gid.isEmpty()) { sq.groupId = ""; System.out.println("Unassigned."); return; }
        Group g = st.findGroup(gid);
        if (g == null) { System.out.println("Group not found."); return; }

        sq.groupId = g.groupId;
        System.out.println("Assigned.");
    }

    static void assignSectionToSquadron(Scanner sc, Store st) {
        listSections(st);
        String secId = st.normId(Input.readNonEmptyStringOrBack(sc, "Section ID: "));
        if (secId == null) return;
        Section sec = st.findSection(secId);
        if (sec == null) { System.out.println("Section not found."); return; }

        listSquadrons(st);
        String sqId = st.normId(Input.readStringOrBack(sc, "Squadron ID (blank to unassign): "));
        if (sqId == null) return;

        if (sqId.isEmpty()) { sec.squadronId = ""; System.out.println("Unassigned."); return; }
        Squadron sq = st.findSquadron(sqId);
        if (sq == null) { System.out.println("Squadron not found."); return; }

        sec.squadronId = sq.squadronId;
        System.out.println("Assigned.");
    }

    static void listOrg(Store st) {
        System.out.println("\nWINGS"); listWings(st);
        System.out.println("\nGROUPS"); listGroups(st);
        System.out.println("\nSQUADRONS"); listSquadrons(st);
        System.out.println("\nSECTIONS"); listSections(st);
    }

    static void listWings(Store st) {
        if (st.wings.isEmpty()) { System.out.println("(None)"); return; }
        for (Wing w : st.wings) System.out.println(w.wingId + " | " + w.name);
    }

    static void listGroups(Store st) {
        if (st.groups.isEmpty()) { System.out.println("(None)"); return; }
        for (Group g : st.groups) System.out.println(g.groupId + " | " + g.name + " | Wing: " + (g.wingId.isEmpty() ? "UNASSIGNED" : g.wingId));
    }

    static void listSquadrons(Store st) {
        if (st.squadrons.isEmpty()) { System.out.println("(None)"); return; }
        for (Squadron s : st.squadrons) System.out.println(s.squadronId + " | " + s.name + " | Group: " + (s.groupId.isEmpty() ? "UNASSIGNED" : s.groupId));
    }

    static void listSections(Store st) {
        if (st.sections.isEmpty()) { System.out.println("(None)"); return; }
        for (Section s : st.sections) System.out.println(s.sectionId + " | " + s.name + " | Squadron: " + (s.squadronId.isEmpty() ? "UNASSIGNED" : s.squadronId));
    }
}
