package hospitaladmissionsystem;

import java.util.Scanner;
// This is the class you run.



// It owns the menu, asks all the questions, and then hands the
// real work to PatientList and Ward. Keeping the typing separate
// from the logic is what makes the other classes testable.
public class HospitalAdmissionSystem {

    static Scanner input = new Scanner(System.in);

    static PatientList patientList = new PatientList();
    static Ward ward = new Ward();

    // ---------- input helpers ----------
    // Each one keeps asking until it gets something usable,
    // so the rest of the program never has to worry about bad input.

    // Words only-ish. Digits, apostrophes and dashes are allowed too,
    // because "Type 2 Diabetes" and "O'Brien" are real answers.
    static String getText(String message) {

        while (true) {

            System.out.print(message);
            String text = input.nextLine().trim();

            if (!text.isEmpty() && text.matches("[a-zA-Z0-9 '\\-]+"))
                return text;

            System.out.println("Please type something valid.");
        }
    }

    static String getID(String message) {

        while (true) {

            System.out.print(message);
            String id = input.nextLine().trim();

            if (!id.isEmpty() && id.matches("[A-Za-z0-9]+")) 
                return id;

            System.out.println("Enter a valid ID using letters and numbers.");
        }
    }

    static int getNumber(String message, int min, int max) {

        while (true) {

            System.out.print(message);
            String line = input.nextLine().trim();

            try {

                int number = Integer.parseInt(line);

                if (number >= min && number <= max)
                    return number;

            } catch (NumberFormatException e) {
                // not a number at all, fall through to the message below
            }

            System.out.println("Enter a number from " + min + " to " + max + ".");
        }
    }

    // Used by the update screen, where an empty answer is allowed
    // and simply means "leave this one alone".
    static String getOptional(String message) {

        System.out.print(message);
        return input.nextLine().trim();
    }

    static boolean confirm(String message) {

        while (true) {

            System.out.print(message + " (Y/N): ");
            String answer = input.nextLine().trim();

            if (answer.equalsIgnoreCase("Y"))
                return true;

            if (answer.equalsIgnoreCase("N"))
                return false;

            System.out.println("Please answer Y or N.");
        }
    }

    // ---------- feature 1: patients ----------

    static void registerPatient() {

        System.out.println();
        System.out.println("--- REGISTER PATIENT ---");

        String id = getID("Patient ID: ");

        // Check the ID before asking for anything else. No point
        // capturing six answers and then throwing them away.
        if (patientList.search(id) != null) {
            System.out.println("That Patient ID already exists.");
            return;
        }

        String name = getText("First name: ");
        String surname = getText("Surname: ");
        int age = getNumber("Age: ", 0, 120);

        String gender;

        while (true) {

            gender = getText("Gender (Male/Female): ");

            if (gender.equalsIgnoreCase("Male") || gender.equalsIgnoreCase("Female"))
                break;

            System.out.println("Please enter Male or Female.");
        }

        String condition = getText("Condition: ");

        int choice = getNumber(
                "Category (1 Outpatient / 2 Inpatient / 3 Emergency): ", 1, 3);

        boolean added;

        // Inpatients get the subclass because they need a ward and bed.
        // The other two are plain Patient objects.
        if (choice == 2) {

            added = patientList.add(new Inpatient(
                    id, name, surname, age, gender, condition));

        } else {

            PatientCategory category;

            if (choice == 1)
                category = PatientCategory.OUTPATIENT;
            else
                category = PatientCategory.EMERGENCY;

            added = patientList.add(new Patient(
                    id, name, surname, age, gender, condition, category));
        }

        if (added) {

            System.out.println("Patient " + id + " registered successfully.");

            if (choice == 2)
                System.out.println("Use option 6 to give this inpatient a bed.");

        } else {
            System.out.println("Could not register. The list may be full.");
        }
    }

    static void searchPatient() {

        System.out.println();
        System.out.println("--- SEARCH PATIENT ---");

        String id = getID("Patient ID: ");
        Patient p = patientList.search(id);

        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        System.out.printf("%-6s %-12s %-12s %-4s %-8s %-18s %s%n",
                "ID", "NAME", "SURNAME", "AGE", "GENDER", "CONDITION", "CATEGORY");

        p.displayDetails();
    }

    static void updatePatient() {

        System.out.println();
        System.out.println("--- UPDATE PATIENT ---");

        String id = getID("Patient ID: ");
        Patient p = patientList.search(id);

        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        p.displayDetails();
        System.out.println("Press ENTER on its own to keep a value.");

        String name = getOptional("First name [" + p.getName() + "]: ");
        if (!name.isEmpty())
            p.setName(name);

        String surname = getOptional("Surname [" + p.getSurname() + "]: ");
        if (!surname.isEmpty())
            p.setSurname(surname);

        String age = getOptional("Age [" + p.getAge() + "]: ");
        if (!age.isEmpty()) {

            try {

                int newAge = Integer.parseInt(age);

                if (newAge >= 0 && newAge <= 120)
                    p.setAge(newAge);
                else
                    System.out.println("Age ignored, it must be 0 to 120.");

            } catch (NumberFormatException e) {
                System.out.println("Age ignored, that was not a number.");
            }
        }

        String condition = getOptional("Condition [" + p.getCondition() + "]: ");
        if (!condition.isEmpty())
            p.setCondition(condition);

        System.out.println("Patient " + p.getId() + " updated.");
    }

    static void deletePatient() {

        System.out.println();
        System.out.println("--- DELETE PATIENT ---");

        String id = getID("Patient ID: ");
        Patient p = patientList.search(id);

        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        p.displayDetails();

        if (!confirm("Delete this patient?")) {
            System.out.println("Cancelled.");
            return;
        }

        // If they were lying in a bed, free it on the way out.
        // Forgetting this leaves a ghost patient in the ward.
        int bedNumber = ward.findBedOf(id);

        if (bedNumber != 0) {
            ward.release(bedNumber);
            System.out.println("Bed " + ward.bedLabel(bedNumber) + " released.");
        }

        patientList.delete(id);
        System.out.println("Patient " + id + " deleted.");
    }

    // ---------- feature 2: beds ----------

    static void allocateBed() {

        System.out.println();
        System.out.println("--- ALLOCATE BED ---");

        String id = getID("Patient ID: ");
        Patient p = patientList.search(id);

        if (p == null) {
            System.out.println("Patient not found.");
            return;
        }

        // Rule one: only inpatients sleep here.
        if (p.getCategory() != PatientCategory.INPATIENT) {
            System.out.println("Only INPATIENT patients can be given a bed.");
            return;
        }

        // Rule two: nobody gets two beds.
        if (ward.findBedOf(id) != 0) {
            System.out.println("This patient already has bed "
                    + ward.bedLabel(ward.findBedOf(id)) + ".");
            return;
        }

        // Rule three: if the ward is full, say so and stop.
        if (ward.isFull()) {
            System.out.println("The ward is full. No beds available.");
            return;
        }

        ward.displayAvailableBeds();

        int bedNumber = getNumber("Choose a bed (1-20): ", 1, 20);

        // allocate() returns false when the bed is already taken,
        // so the check and the message live in one place.
        if (!ward.allocate(bedNumber, id)) {
            System.out.println("Bed " + ward.bedLabel(bedNumber)
                    + " is occupied by " + ward.getPatientInBed(bedNumber) + ".");
            return;
        }

        // Store the bed on the object too, not just in the array,
        // so displayDetails() can show it.
        Inpatient inpatient = (Inpatient) p;
        inpatient.setBedNumber(ward.bedLabel(bedNumber));

        System.out.println("Bed " + ward.bedLabel(bedNumber)
                + " allocated to " + id + ".");

        System.out.printf("Ward: %d/20 occupied (%.1f%%)%n",
                ward.getOccupiedCount(), ward.getOccupancyPercentage());
    }

    static void releaseBed() {

        System.out.println();
        System.out.println("--- RELEASE BED ---");

        ward.displayOccupiedBeds();

        if (ward.getOccupiedCount() == 0)
            return;

        int bedNumber = getNumber("Bed number to release (1-20): ", 1, 20);

        String id = ward.getPatientInBed(bedNumber);

        if (id == null) {
            System.out.println("Bed " + ward.bedLabel(bedNumber) + " is already empty.");
            return;
        }

        System.out.println(ward.bedLabel(bedNumber) + " -> " + id);

        if (!confirm("Confirm discharge?")) {
            System.out.println("Cancelled.");
            return;
        }

        ward.release(bedNumber);

        // Clear the bed off the patient object as well.
        Patient p = patientList.search(id);

        if (p instanceof Inpatient)
            ((Inpatient) p).setBedNumber(null);

        System.out.println("Bed " + ward.bedLabel(bedNumber) + " is now free.");

        System.out.printf("Ward: %d/20 occupied (%.1f%%)%n",
                ward.getOccupiedCount(), ward.getOccupancyPercentage());
    }

    // ---------- feature 3: reports ----------

    static void report() {

        System.out.println();
        System.out.println("===== WARD REPORT =====");
        System.out.println("Registered patients : " + patientList.getCount());
        System.out.println("Occupied beds       : " + ward.getOccupiedCount());
        System.out.println("Available beds      : " + ward.getAvailableCount());
        System.out.println("Total beds          : 20");

        // %.1f rounds it to one decimal, otherwise you get
        // things like 34.99999999999999 on screen.
        System.out.printf("Occupancy           : %.1f%%%n",
                ward.getOccupancyPercentage());
    }

    static void sortPatients() {

        System.out.println();
        System.out.println("Sort by:  1 Surname   2 Patient ID");

        int choice = getNumber("Choose: ", 1, 2);

        if (choice == 1) {
            patientList.sortBySurname();
            System.out.println("Sorted by surname.");
        } else {
            patientList.sortById();
            System.out.println("Sorted by Patient ID.");
        }

        patientList.displayAll();
    }

    // ---------- the menu ----------

    public static void main(String[] args) {

        int choice;

        // do-while, so the menu always shows at least once
        // and keeps coming back until they choose 0.
        do {

            System.out.println();
            System.out.println("===== MEDICARE HOSPITAL - ADMISSION SYSTEM =====");
            System.out.println(" 1. Register patient");
            System.out.println(" 2. Search patient");
            System.out.println(" 3. Update patient");
            System.out.println(" 4. Delete patient");
            System.out.println(" 5. Display all patients");
            System.out.println(" 6. Allocate bed");
            System.out.println(" 7. Release bed");
            System.out.println(" 8. Display ward layout");
            System.out.println(" 9. Display available beds");
            System.out.println("10. Display occupied beds");
            System.out.println("11. Report");
            System.out.println("12. Sort patients");
            System.out.println(" 0. Exit");
            System.out.println("-----------------------------------------------");

            choice = getNumber("Choose an option: ", 0, 12);

            if (choice == 1)
                registerPatient();
            else if (choice == 2)
                searchPatient();
            else if (choice == 3)
                updatePatient();
            else if (choice == 4)
                deletePatient();
            else if (choice == 5)
                patientList.displayAll();
            else if (choice == 6)
                allocateBed();
            else if (choice == 7)
                releaseBed();
            else if (choice == 8)
                ward.displayLayout();
            else if (choice == 9)
                ward.displayAvailableBeds();
            else if (choice == 10)
                ward.displayOccupiedBeds();
            else if (choice == 11)
                report();
            else if (choice == 12)
                sortPatients();

        } while (choice != 0);

        System.out.println();
        System.out.println("Thank you. Goodbye.");
    }
}