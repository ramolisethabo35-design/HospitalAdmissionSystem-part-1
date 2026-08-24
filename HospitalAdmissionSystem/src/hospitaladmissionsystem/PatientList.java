package hospitaladmissionsystem;

// This class looks after the list of patients.
// All the adding, finding, deleting and sorting lives here so the
// menu class stays clean, and so the JUnit tests can call these
// methods directly without anybody typing anything.
public class PatientList {

    private Patient[] patients = new Patient[100];
    private int count = 0;   // how many slots are actually used

    // Adds a patient.
    // Returns false if the ID is already taken or the list is full,
    // and the menu turns that false into a message on screen.
    public boolean add(Patient patient) {

        if (patient == null)
            return false;

        if (search(patient.getId()) != null)
            return false;               // duplicate ID, refuse it

        if (count >= patients.length)
            return false;               // no space left

        patients[count] = patient;
        count++;

        return true;
    }

    // Finds a patient by ID. Returns null when there is no match.
    public Patient search(String id) {

        if (id == null)
            return null;

        for (int i = 0; i < count; i++) {

            if (patients[i].getId().equalsIgnoreCase(id))
                return patients[i];
        }

        return null;
    }

    // Deletes a patient and closes the gap behind them,
    // so the array never ends up with holes in the middle.
    public boolean delete(String id) {

        for (int i = 0; i < count; i++) {

            if (patients[i].getId().equalsIgnoreCase(id)) {

                for (int j = i; j < count - 1; j++)
                    patients[j] = patients[j + 1];

                patients[count - 1] = null;
                count--;

                return true;
            }
        }

        return false;
    }

    public int getCount() {
        return count;
    }

    // Lets the tests and the menu look at one patient by position.
    public Patient get(int index) {

        if (index < 0 || index >= count)
            return null;

        return patients[index];
    }

    // Plain bubble sort on surname.
    // Because delete() closes the gaps, there are no nulls to trip over.
    public void sortBySurname() {

        for (int i = 0; i < count - 1; i++) {

            for (int j = 0; j < count - 1 - i; j++) {

                if (patients[j].getSurname()
                        .compareToIgnoreCase(patients[j + 1].getSurname()) > 0) {

                    Patient temp = patients[j];
                    patients[j] = patients[j + 1];
                    patients[j + 1] = temp;
                }
            }
        }
    }

    // Same idea, but sorting on the ID instead.
    public void sortById() {

        for (int i = 0; i < count - 1; i++) {

            for (int j = 0; j < count - 1 - i; j++) {

                if (patients[j].getId()
                        .compareToIgnoreCase(patients[j + 1].getId()) > 0) {

                    Patient temp = patients[j];
                    patients[j] = patients[j + 1];
                    patients[j + 1] = temp;
                }
            }
        }
    }

    // Prints the whole list with a heading row on top.
    public void displayAll() {

        System.out.println();
        System.out.println("===== REGISTERED PATIENTS =====");

        if (count == 0) {
            System.out.println("No patients registered yet.");
            return;
        }

        System.out.printf("%-6s %-12s %-12s %-4s %-8s %-18s %s%n",
                "ID", "NAME", "SURNAME", "AGE", "GENDER", "CONDITION", "CATEGORY");

        System.out.println("--------------------------------------------------------------------------");

        for (int i = 0; i < count; i++)
            patients[i].displayDetails();

        System.out.println("Total patients: " + count);
    }
}