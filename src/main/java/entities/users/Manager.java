package entities.users;

import java.util.List;

public final class Manager extends User {
    private String hireDate;
    private List<String> subordinates;

    public Manager() {
    }

    public String getHireDate() {
        return hireDate;
    }

    public List<String> getSubordinates() {
        return subordinates;
    }

    @Override
    public boolean isManager() {
        return true;
    }

    @Override
    public List<String> getSubordinatesList() {
        return this.subordinates;
    }
}
