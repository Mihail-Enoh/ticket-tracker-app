package entities.users;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.util.ArrayList;
import java.util.List;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "role",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Developer.class, name = "DEVELOPER"),
        @JsonSubTypes.Type(value = Manager.class, name = "MANAGER"),
        @JsonSubTypes.Type(value = Reporter.class, name = "REPORTER")
})
public abstract class User {
    private String username;
    private String email;
    private String role;

    private final List<String> notifications = new ArrayList<>();

    public User() {
    }

    /**
     * verifica daca utilizatorul e manager
     * @return false implicit
     */
    public boolean isManager() {
        return false;
    }

    /**
     * Verifica daca utilizatorul e developer
     * @return false implicit
     */
    public boolean isDeveloper() {
        return false;
    }

    /**
     * verifica daca utilizatorul e reporter
     * @return false implicit
     */
    public boolean isReporter() {
        return false;
    }

    /**
     * returneaza lista de subordonati, doar pt manageri
     * @return o lista goala implicit
     */
    public List<String> getSubordinatesList() {
        return new ArrayList<>();
    }

    /** @return numele de utilizator */
    public final String getUsername() {
        return username;
    }

    /** @return adresa de email */
    public final String getEmail() {
        return email;
    }

    /** @return rolul utilizatorului */
    public final String getRole() {
        return role;
    }

    /** @param username noul nume de utilizator */
    public final void setUsername(final String username) {
        this.username = username;
    }

    /** @param email noua adresa de email */
    public final void setEmail(final String email) {
        this.email = email;
    }

    /** @param role noul rol */
    public final void setRole(final String role) {
        this.role = role;
    }

    /**
     * adauga o notificare in lista utilizatorului
     * @param notification mesajul notificarii
     */
    public final void addNotification(final String notification) {
        this.notifications.add(notification);
    }

    /**
     * returneaza lista de notificari
     * @return lista de string-uri
     */
    public final List<String> getNotifications() {
        return notifications;
    }

    /**
     * sterge toate notificarile utilizatorului
     */
    public final void clearNotifications() {
        this.notifications.clear();
    }
}
