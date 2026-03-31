package entities.tickets;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = Bug.Builder.class)
public final class Bug extends Ticket {
    private static final double ONE_HUNDRED = 100.0;
    private static final double FORTY_EIGHT = 48.0;
    private static final double SEVENTY = 70.0;
    private static final double TWELVE = 12.0;
    private static final double TEN = 10.0;

    private String expectedBehavior;
    private String actualBehavior;
    private String frequency;
    private String severity;
    private String environment;
    private Integer errorCode;

    private Bug(final Builder builder) {
        super(builder);
        this.expectedBehavior = builder.expectedBehavior;
        this.actualBehavior = builder.actualBehavior;
        this.frequency = builder.frequency;
        this.severity = builder.severity;
        this.environment = builder.environment;
        this.errorCode = builder.errorCode;
    }

    @Override
    public double calculateImpactScore() {
        int freq = getFrequencyValue(this.frequency);
        int prio = getPriorityValue(this.getBusinessPriority());
        int sev = getSeverityValue(this.severity);
        return (freq * prio * sev * ONE_HUNDRED) / FORTY_EIGHT;
    }

    @Override
    public double calculateEfficiencyScore(final long days) {
        double score = (getFrequencyValue(this.frequency)
                + getSeverityValue(this.severity)) * TEN / days;
        return (score * ONE_HUNDRED) / SEVENTY;
    }

    @Override
    public double calculateRiskScore() {
        double raw = getFrequencyValue(this.frequency) * getSeverityValue(this.severity);
        return (raw * ONE_HUNDRED) / TWELVE;
    }

    /** @return comportamentul asteptat */
    public String getExpectedBehavior() {
        return expectedBehavior;
    }

    /** @return comportamentul actual */
    public String getActualBehavior() {
        return actualBehavior;
    }

    /** @return frecventa aparitiei */
    public String getFrequency() {
        return frequency;
    }

    /** @return severitatea bug-ului */
    public String getSeverity() {
        return severity;
    }

    /** @return mediul in care apare */
    public String getEnvironment() {
        return environment;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static final class Builder extends Ticket.Builder<Builder> {
        private String expectedBehavior;
        private String actualBehavior;
        private String frequency;
        private String severity;
        private String environment;
        private Integer errorCode;

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public Bug build() {
            return new Bug(this);
        }

        /** @param val comportamentul asteptat, @return builder curent */
        public Builder expectedBehavior(final String val) {
            this.expectedBehavior = val;
            return this;
        }

        /** @param val comportamentul actual, @return builder curent */
        public Builder actualBehavior(final String val) {
            this.actualBehavior = val;
            return this;
        }

        /** @param val frecventa, @return builder curent */
        public Builder frequency(final String val) {
            this.frequency = val;
            return this;
        }

        /** @param val severitatea, @return builder curent */
        public Builder severity(final String val) {
            this.severity = val;
            return this;
        }

        /** @param val mediul, @return builder curent */
        public Builder environment(final String val) {
            this.environment = val;
            return this;
        }

        /** @param val codul de eroare, @return builder curent */
        public Builder errorCode(final Integer val) {
            this.errorCode = val;
            return this;
        }
    }
}
