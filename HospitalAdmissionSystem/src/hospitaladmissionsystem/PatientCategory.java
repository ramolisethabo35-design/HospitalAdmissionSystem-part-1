package hospitaladmissionsystem;

// The three kinds of patient the hospital deals with.
// This is an enum instead of a String so nobody can type
// "inpatint" and quietly break the bed rules later on.
public enum PatientCategory {

    OUTPATIENT,
    INPATIENT,
    EMERGENCY
}