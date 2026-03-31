package entities.users;

public final class Reporter extends User {
    public Reporter() { }
    @Override
    public boolean isReporter() {
        return true;
    }
}
