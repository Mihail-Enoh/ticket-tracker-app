package entities.tickets;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = UiFeedback.Builder.class)
public final class UiFeedback extends Ticket {
    private static final double ONE_HUNDRED = 100.0;
    private static final double TWENTY = 20.0;
    private static final int ELEVEN = 11;

    private String businessValue;
    private int usabilityScore;
    private String uiElementId;
    private String screenshotUrl;
    private String suggestedFix;

    private UiFeedback(final Builder builder) {
        super(builder);
        this.businessValue = builder.businessValue;
        this.usabilityScore = builder.usabilityScore;
        this.uiElementId = builder.uiElementId;
        this.screenshotUrl = builder.screenshotUrl;
        this.suggestedFix = builder.suggestedFix;
    }

    @Override
    public double calculateImpactScore() {
        return (double) (getBusinessValue(this.businessValue) * this.usabilityScore);
    }

    @Override
    public double calculateEfficiencyScore(final long days) {
        double score = (double) (this.usabilityScore
                + getBusinessValue(this.businessValue)) / days;
        return (score * ONE_HUNDRED) / TWENTY;
    }

    @Override
    public double calculateRiskScore() {
        double raw = (ELEVEN - this.usabilityScore)
                * getBusinessValue(this.getBusinessValue());
        return (raw * ONE_HUNDRED) / ONE_HUNDRED;
    }

    /** @return valoarea pentru business */
    public String getBusinessValue() {
        return businessValue;
    }

    /** @return scorul */
    public int getUsabilityScore() {
        return usabilityScore;
    }

    /** @return id */
    public String getUiElementId() {
        return uiElementId;
    }

    /** @return url */
    public String getScreenshotUrl() {
        return screenshotUrl;
    }

    /** @return solutia sugerata */
    public String getSuggestedFix() {
        return suggestedFix;
    }

    @JsonPOJOBuilder(withPrefix = "")
    public static final class Builder extends Ticket.Builder<Builder> {
        private String businessValue;
        private int usabilityScore;
        private String uiElementId;
        private String screenshotUrl;
        private String suggestedFix;

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public UiFeedback build() {
            return new UiFeedback(this);
        }

        /** @param val valoarea businessului, @return builder */
        public Builder businessValue(final String val) {
            this.businessValue = val;
            return this;
        }

        /** @param val scor, @return builder */
        public Builder usabilityScore(final int val) {
            this.usabilityScore = val;
            return this;
        }

        /** @param val id, @return builder */
        public Builder uiElementId(final String val) {
            this.uiElementId = val;
            return this;
        }

        /** @param val url, @return builder */
        public Builder screenshotUrl(final String val) {
            this.screenshotUrl = val;
            return this;
        }

        /** @param val solutia sugerata, @return builder */
        public Builder suggestedFix(final String val) {
            this.suggestedFix = val;
            return this;
        }
    }
}
