package entities.tickets;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.List;

@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "type",
        visible = true
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = Bug.class, name = "BUG"),
        @JsonSubTypes.Type(value = FeatureRequest.class, name = "FEATURE_REQUEST"),
        @JsonSubTypes.Type(value = UiFeedback.class, name = "UI_FEEDBACK")
})
public abstract class Ticket {
    private static final int THREE = 3;
    private static final int FOUR = 4;
    private static final int SIX = 6;
    private static final int TEN = 10;

    private int id;
    private String type;
    private String title;
    private String businessPriority;
    private String status;
    private String expertiseArea;
    private String description;
    private String reportedBy;
    private String createdAt = "";
    private String assignedAt = "";
    private String solvedAt = "";
    private String assignedTo = "";
    private String initialBusinessPriority;
    private List<ObjectNode> history = new ArrayList<>();
    private List<ObjectNode> comments = new ArrayList<>();
    private String closedAt = "";

    protected Ticket(final Builder<?> builder) {
        this.id = builder.id;
        this.type = builder.type;
        this.title = builder.title;
        this.businessPriority = builder.businessPriority;
        this.status = builder.status;
        this.expertiseArea = builder.expertiseArea;
        this.description = builder.description;
        this.reportedBy = builder.reportedBy;
    }

    /**
     * calculeaza "Customer Impact"
     * @return scorul
     */
    public abstract double calculateImpactScore();

    /**
     * calculeaza eficienta tichetului
     * @param days numarul de zile
     * @return scorul de eficienta calculat
     */
    public abstract double calculateEfficiencyScore(long days);

    /**
     * calculeaza scorul de risc al tichetului
     * @return scorul de risc calculat
     */
    public abstract double calculateRiskScore();

    /**
     * @param p prioritatea
     * @return valoarea prioritatii
     */
    protected final int getPriorityValue(final String p) {
        if (p == null) {
            return 0;
        }
        switch (p) {
            case "LOW": return 1;
            case "MEDIUM": return 2;
            case "HIGH": return THREE;
            case "CRITICAL": return FOUR;
            default: return 0;
        }
    }

    /**

     * @param v e un string ce ne ajuta sa alegem valoarea
     * @return valoarea corespunzatoare
     */
    protected final int getBusinessValue(final String v) {
        if (v == null) {
            return 0;
        }
        switch (v) {
            case "S": return 1;
            case "M": return THREE;
            case "L": return SIX;
            case "XL": return TEN;
            default: return 0;
        }
    }

    /**
     * @param f frecventa sub forma de string
     * @return valoarea frecventei
     */
    protected final int getFrequencyValue(final String f) {
        if (f == null) {
            return 0;
        }
        switch (f) {
            case "RARE": return 1;
            case "OCCASIONAL": return 2;
            case "FREQUENT": return THREE;
            case "ALWAYS": return FOUR;
            default: return 0;
        }
    }

    /**
     * @param s valoarea de severitate
     * @return valoarea severitatii
     */
    protected final int getSeverityValue(final String s) {
        if (s == null) {
            return 0;
        }
        switch (s) {
            case "MINOR": return 1;
            case "MODERATE": return 2;
            case "SEVERE": return THREE;
            default: return 0;
        }
    }

    /**
     * @param d cerea ca string
     * @return valoarea cererii
     */
    protected final int getCustomerDemandValue(final String d) {
        if (d == null) {
            return 0;
        }
        switch (d) {
            case "LOW": return 1;
            case "MEDIUM": return THREE;
            case "HIGH": return SIX;
            case "VERY_HIGH": return TEN;
            default: return 0;
        }
    }

    /** @return id-ul tichetului */
    public final int getId() {
        return id;
    }

    /** @return tipul tichetului */
    public final String getType() {
        return type;
    }

    /** @return titlul tichetului */
    public final String getTitle() {
        return title;
    }

    /** @return statusul tichetului */
    public final String getStatus() {
        return status;
    }

    /** @return ytilizatorul care a raportat tichetul */
    public final String getReportedBy() {
        return reportedBy;
    }

    /** @return prioritatea */
    public final String getBusinessPriority() {
        return businessPriority;
    }

    /** @return aria de expertiza */
    public final String getExpertiseArea() {
        return expertiseArea;
    }

    /** @return descrierea tichetului */
    public final String getDescription() {
        return description;
    }

    /** @return data in care a fost creat */
    public final String getCreatedAt() {
        return createdAt;
    }

    /** @return data cand a fost repartizat */
    public final String getAssignedAt() {
        return assignedAt;
    }

    /** @return data rezolvarii */
    public final String getSolvedAt() {
        return solvedAt;
    }

    /** @return utilizatorul caruia i-a fost repartizat */
    public final String getAssignedTo() {
        return assignedTo;
    }

    /** @return lista de comentarii */
    public final List<ObjectNode> getComments() {
        return comments;
    }

    /** @return prioritatea initiala */
    public final String getInitialBusinessPriority() {
        return initialBusinessPriority;
    }

    /** @return istoricul tichetului */
    public final List<ObjectNode> getHistory() {
        return history;
    }

    /** @return data inchiderii */
    public final String getClosedAt() {
        return closedAt;
    }

    /** @param closedAt data inchiderii */
    public final void setClosedAt(final String closedAt) {
        this.closedAt = closedAt;
    }

    /** @param id id-ul tichetului */
    public final void setId(final int id) {
        this.id = id;
    }

    /** @param status statusul tichetului */
    public final void setStatus(final String status) {
        this.status = status;
    }

    /** @param priority prioritatea de business */
    public final void setBusinessPriority(final String priority) {
        this.businessPriority = priority;
    }

    /** @param createdAt data crearii */
    public final void setCreatedAt(final String createdAt) {
        this.createdAt = createdAt;
    }

    /** @param assignedAt data asignarii */
    public final void setAssignedAt(final String assignedAt) {
        this.assignedAt = assignedAt;
    }

    /** @param solvedAt data rezolvarii */
    public final void setSolvedAt(final String solvedAt) {
        this.solvedAt = solvedAt;
    }

    /** @param assignedTo utilizatorul asignat */
    public final void setAssignedTo(final String assignedTo) {
        this.assignedTo = assignedTo;
    }

    /** @param comments lista de comentarii */
    public final void setComments(final List<ObjectNode> comments) {
        this.comments = comments;
    }

    /** @param priority prioritatea initiala */
    public final void setInitialBusinessPriority(final String priority) {
        this.initialBusinessPriority = priority;
    }

    /**
     * adaugam un log in istoricul tichetului
     * @param log json ul care contine log-ul.
     */
    public final void addHistoryLog(final ObjectNode log) {
        this.history.add(log);
    }

    public abstract static class Builder<T extends Builder<T>> {
        private int id;
        private String type;
        private String title;
        private String businessPriority;
        private String status = "OPEN";
        private String expertiseArea;
        private String description;
        private String reportedBy;

        protected abstract T self();

        /** @return ticketul construit */
        public abstract Ticket build();

        /** @param pId id-ul, @return builder-ul curent */
        public final T id(final int pId) {
            this.id = pId;
            return self();
        }

        /** @param pType tipul, @return builder-ul curent */
        public final T type(final String pType) {
            this.type = pType;
            return self();
        }

        /** @param pTitle titlul, @return builder-ul curent */
        public final T title(final String pTitle) {
            this.title = pTitle;
            return self();
        }

        /** @param priority prioritatea, @return builder-ul curent */
        public final T businessPriority(final String priority) {
            this.businessPriority = priority;
            return self();
        }

        /** @param pStatus statusul, @return builder-ul curent */
        public final T status(final String pStatus) {
            this.status = pStatus;
            return self();
        }

        /** @param area aria, @return builder-ul curent */
        public final T expertiseArea(final String area) {
            this.expertiseArea = area;
            return self();
        }

        /** @param desc descrierea, @return builder-ul curent */
        public final T description(final String desc) {
            this.description = desc;
            return self();
        }

        /** @param user reporterul, @return builder-ul curent */
        public final T reportedBy(final String user) {
            this.reportedBy = user;
            return self();
        }
    }
}
