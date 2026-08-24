package hospitaladmissionsystem;


import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

// The ten tests the brief asks for.
// Nothing here types anything into the console - we call the
// methods on PatientList and Ward directly and check what comes back.
public class HospitalAdmissionSystemTest {

    private PatientList list;
    private Ward ward;

    // @Before runs before every single test, so each test starts
    // with a clean empty hospital and they cannot affect each other.
    @Before
    public void setUp() {
        list = new PatientList();
        ward = new Ward();
    }

    // A little helper so the tests below stay short.
    private Patient makeOutpatient(String id, String surname) {
        return new Patient(id, "Test", surname, 30, "Male", "Flu",
                PatientCategory.OUTPATIENT);
    }

    private Inpatient makeInpatient(String id, String surname) {
        return new Inpatient(id, "Test", surname, 30, "Male", "Flu");
    }

    // 1. Register a patient
    @Test
    public void testRegisterPatient() {

        boolean added = list.add(makeOutpatient("P001", "Adams"));

        assertTrue(added);
        assertEquals(1, list.getCount());
    }

    // 2. Search for a patient
    @Test
    public void testSearchPatient() {

        list.add(makeOutpatient("P001", "Adams"));

        Patient found = list.search("P001");

        assertNotNull(found);
        assertEquals("Adams", found.getSurname());

        // and something that is not there should come back as null
        assertNull(list.search("P999"));
    }

    // 3. Update patient details
    @Test
    public void testUpdatePatient() {

        list.add(makeOutpatient("P001", "Adams"));

        Patient p = list.search("P001");
        p.setCondition("Pneumonia");
        p.setAge(41);

        assertEquals("Pneumonia", list.search("P001").getCondition());
        assertEquals(41, list.search("P001").getAge());
    }

    // 4. Delete a patient
    @Test
    public void testDeletePatient() {

        list.add(makeOutpatient("P001", "Adams"));

        assertTrue(list.delete("P001"));
        assertNull(list.search("P001"));
        assertEquals(0, list.getCount());
    }

    // 5. Allocate a bed
    @Test
    public void testAllocateBed() {

        assertTrue(ward.allocate(7, "P001"));
        assertEquals("P001", ward.getPatientInBed(7));
        assertEquals(1, ward.getOccupiedCount());
    }

    // 6. Release a bed
    @Test
    public void testReleaseBed() {

        ward.allocate(7, "P001");

        assertTrue(ward.release(7));
        assertNull(ward.getPatientInBed(7));
        assertEquals(0, ward.getOccupiedCount());
    }

    // 7. Prevent duplicate Patient IDs
    @Test
    public void testDuplicateIdIsRejected() {

        list.add(makeOutpatient("P001", "Adams"));

        boolean secondAdd = list.add(makeOutpatient("P001", "Botha"));

        assertFalse(secondAdd);
        assertEquals(1, list.getCount());
    }

    // 8. Prevent allocating an occupied bed
    @Test
    public void testOccupiedBedIsRejected() {

        ward.allocate(3, "P001");

        assertFalse(ward.allocate(3, "P002"));

        // the first patient must still be in there
        assertEquals("P001", ward.getPatientInBed(3));
    }

    // 9. Prevent bed allocation when all beds are occupied
    @Test
    public void testWardFullIsRejected() {

        for (int bed = 1; bed <= 20; bed++)
            ward.allocate(bed, "P" + bed);

        assertTrue(ward.isFull());
        assertEquals(0, ward.getAvailableCount());
        assertFalse(ward.allocate(1, "P021"));
    }

    // 10. Sort patients by surname
    @Test
    public void testSortBySurname() {

        list.add(makeOutpatient("P001", "Nkosi"));
        list.add(makeOutpatient("P002", "Adams"));
        list.add(makeOutpatient("P003", "Dlamini"));

        list.sortBySurname();

        assertEquals("Adams", list.get(0).getSurname());
        assertEquals("Dlamini", list.get(1).getSurname());
        assertEquals("Nkosi", list.get(2).getSurname());
    }

    // Extra: the occupancy sum, because it is easy to get wrong
    @Test
    public void testOccupancyPercentage() {

        ward.allocate(1, "P001");
        ward.allocate(2, "P002");

        assertEquals(10.0, ward.getOccupancyPercentage(), 0.01);
    }

    // Extra: an inpatient must remember its bed, not just the array
    @Test
    public void testInpatientRemembersItsBed() {

        Inpatient p = makeInpatient("P001", "Adams");
        list.add(p);

        ward.allocate(7, "P001");
        p.setBedNumber(ward.bedLabel(7));

        assertEquals("B07", p.getBedNumber());
        assertEquals(PatientCategory.INPATIENT, p.getCategory());
    }
}