package hospitaladmissionsystem;

// An inpatient is a normal patient plus two extra things:
// which ward they are in and which bed they are lying in.
// "extends Patient" means we get all seven patient details for free.
public class Inpatient extends Patient {

    private int wardNumber;
    private String bedNumber;   // looks like "B07", stays null until a bed is given

    public Inpatient(String id, String name, String surname, int age,
                     String gender, String condition) {

        // super() hands the shared details up to the Patient constructor
        // so we are not repeating that code down here.
        super(id, name, surname, age, gender, condition,
                PatientCategory.INPATIENT);

        // There is only one ward in this system, so it is always 1.
        this.wardNumber = 1;
        this.bedNumber = null;
    }

    public int getWardNumber() {
        return wardNumber;
    }

    public String getBedNumber() {
        return bedNumber;
    }

    // Called when a bed is allocated, and again with null when it is released.
    public void setBedNumber(String bedNumber) {
        this.bedNumber = bedNumber;
    }

    // This is the override.
    // super.displayDetails() prints the normal patient row first,
    // then we add the ward and bed line underneath it.
    @Override
    public void displayDetails() {

        super.displayDetails();

        if (bedNumber == null)
            System.out.println("       Ward " + wardNumber + " | Bed: not allocated yet");
        else
            System.out.println("       Ward " + wardNumber + " | Bed " + bedNumber);
    }
}