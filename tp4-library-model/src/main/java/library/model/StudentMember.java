package library.model;

import java.util.Objects;

public class StudentMember extends Member {
    private final String level;

    public StudentMember(String memberNumber, String name, String email, String level) {
        super(memberNumber, name, email);
        this.level = Objects.requireNonNull(level, "Level must not be null");
    }

    public String getLevel() {
        return level;
    }

    @Override
    public int maxLoans() {
        return 5;
    }
}
