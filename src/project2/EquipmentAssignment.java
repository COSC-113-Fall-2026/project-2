package project2;

public abstract class EquipmentAssignment {
    public abstract void assignEquipment(Student student, FacultyMember supervisor);
    public abstract void returnEquipment(String condition);
    public abstract boolean isAvailable();
}
class Student { }
class FacultyMember { }
