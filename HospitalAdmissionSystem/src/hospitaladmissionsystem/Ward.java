package hospitaladmissionsystem;

// This class is the ward itself - the 20 beds.
// The beds are a two-dimensional array: 4 rows of 5.
// An empty slot (null) means the bed is free. If it holds a
// patient ID, that bed is taken by that patient.
public class Ward {

    private String[][] beds = new String[4][5];

    // The user thinks in bed numbers 1 to 20, but the array thinks
    // in rows and columns. These two little methods do the swap.
    // Bed 7 -> row 1, column 1.
    private int rowOf(int bedNumber) {
        return (bedNumber - 1) / 5;
    }

    private int colOf(int bedNumber) {
        return (bedNumber - 1) % 5;
    }

    // Turns 7 into "B07" so the printouts look neat.
    public String bedLabel(int bedNumber) {
        return "B" + String.format("%02d", bedNumber);
    }

    // Who is in this bed? null means nobody.
    public String getPatientInBed(int bedNumber) {

        if (bedNumber < 1 || bedNumber > 20)
            return null;

        return beds[rowOf(bedNumber)][colOf(bedNumber)];
    }

    // Gives a bed to a patient.
    // Returns false if the bed number is silly, the bed is taken,
    // or that patient is already lying in another bed.
    public boolean allocate(int bedNumber, String patientId) {

        if (patientId == null)
            return false;

        if (bedNumber < 1 || bedNumber > 20)
            return false;

        if (beds[rowOf(bedNumber)][colOf(bedNumber)] != null)
            return false;               // already occupied

        if (findBedOf(patientId) != 0)
            return false;               // this patient already has a bed

        beds[rowOf(bedNumber)][colOf(bedNumber)] = patientId;

        return true;
    }

    // Frees a bed by its number. False if it was empty anyway.
    public boolean release(int bedNumber) {

        if (bedNumber < 1 || bedNumber > 20)
            return false;

        if (beds[rowOf(bedNumber)][colOf(bedNumber)] == null)
            return false;

        beds[rowOf(bedNumber)][colOf(bedNumber)] = null;

        return true;
    }

    // Which bed is this patient in? Returns 0 when they have none.
    public int findBedOf(String patientId) {

        if (patientId == null)
            return 0;

        for (int r = 0; r < 4; r++) {

            for (int c = 0; c < 5; c++) {

                if (patientId.equalsIgnoreCase(beds[r][c]))
                    return (r * 5) + c + 1;
            }
        }

        return 0;
    }

    // Used when a patient is deleted - clear their bed, if they had one.
    public boolean releaseBedOf(String patientId) {

        int bedNumber = findBedOf(patientId);

        if (bedNumber == 0)
            return false;

        return release(bedNumber);
    }

    public int getOccupiedCount() {

        int total = 0;

        for (int r = 0; r < 4; r++)
            for (int c = 0; c < 5; c++)
                if (beds[r][c] != null)
                    total++;

        return total;
    }

    public int getAvailableCount() {
        return 20 - getOccupiedCount();
    }

    public boolean isFull() {
        return getOccupiedCount() == 20;
    }

    // 20.0 and not 20, otherwise Java does whole-number division
    // and every answer comes out as 0.
    public double getOccupancyPercentage() {
        return getOccupiedCount() / 20.0 * 100;
    }

    // Prints the ward as a grid.
    // Outer loop walks the rows, inner loop walks the columns.
    // That is the nested loop the brief asks for.
    public void displayLayout() {

        System.out.println();
        System.out.println("===== WARD LAYOUT =====");

        for (int r = 0; r < 4; r++) {

            // first line of the row: the bed numbers
            for (int c = 0; c < 5; c++)
                System.out.print("  " + bedLabel((r * 5) + c + 1) + " ");

            System.out.println();

            // second line: who is in them
            for (int c = 0; c < 5; c++) {

                if (beds[r][c] == null)
                    System.out.print("  ---- ");
                else
                    System.out.printf("  %-4s ", beds[r][c]);
            }

            System.out.println();
            System.out.println();
        }

        System.out.println("Occupied: " + getOccupiedCount()
                + "   Available: " + getAvailableCount());
    }

    public void displayAvailableBeds() {

        System.out.println();
        System.out.println("===== AVAILABLE BEDS =====");

        if (isFull()) {
            System.out.println("None. The ward is full.");
            return;
        }

        for (int r = 0; r < 4; r++)
            for (int c = 0; c < 5; c++)
                if (beds[r][c] == null)
                    System.out.print(bedLabel((r * 5) + c + 1) + "  ");

        System.out.println();
        System.out.println("(" + getAvailableCount() + " free)");
    }

    public void displayOccupiedBeds() {

        System.out.println();
        System.out.println("===== OCCUPIED BEDS =====");

        if (getOccupiedCount() == 0) {
            System.out.println("None. Every bed is free.");
            return;
        }

        for (int r = 0; r < 4; r++) {

            for (int c = 0; c < 5; c++) {

                if (beds[r][c] != null)
                    System.out.println(bedLabel((r * 5) + c + 1)
                            + "  ->  " + beds[r][c]);
            }
        }

        System.out.println("(" + getOccupiedCount() + " taken)");
    }
}