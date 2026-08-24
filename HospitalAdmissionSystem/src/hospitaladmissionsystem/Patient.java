package hospitaladmissionsystem;

// One patient record.
// Everything is private, so the only way in or out is through the
// getters and setters below. That is what "encapsulation" means.
public class Patient {

    private String id;
    private String name;
    private String surname;
    private int age;
    private String gender;
    private String condition;
    private PatientCategory category;

    // The constructor fills the object the moment it is created,
    // so you can never end up with a half-empty patient.
    public Patient(String id, String name, String surname, int age,
                   String gender, String condition,
                   PatientCategory category) {

        this.id = id;
        this.name = name;
        this.surname = surname;
        this.age = age;
        this.gender = gender;
        this.condition = condition;
        this.category = category;
    }

    // Getters - reading a value
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getSurname() {
        return surname;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getCondition() {
        return condition;
    }

    public PatientCategory getCategory() {
        return category;
    }

    // Setters - changing a value
    // There is no setId. The ID is how we find a patient, so it stays fixed.
    public void setName(String name) {
        this.name = name;
    }

    public void setSurname(String surname) {
        this.surname = surname;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    // Prints the patient as one tidy row.
    // printf lines the columns up. %-6s means "text, 6 wide, pushed left"
    // and %n is just a new line.
    public void displayDetails() {

        System.out.printf("%-6s %-12s %-12s %-4d %-8s %-18s %s%n",
                id, name, surname, age, gender, condition, category);
    }
}