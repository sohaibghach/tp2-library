package library.model;

import java.util.Objects;

public class TeacherMember extends Member {
    private final String department;

    public TeacherMember(String memberNumber, String name, String email, String department) {
        super(memberNumber, name, email);
        this.department = Objects.requireNonNull(department, "Department must not be null");
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public int maxLoans() {
        return 10;
    }
}
