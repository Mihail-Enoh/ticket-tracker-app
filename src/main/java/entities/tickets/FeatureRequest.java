package entities.tickets;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonPOJOBuilder;

@JsonDeserialize(builder = FeatureRequest.Builder.class)
public final class FeatureRequest extends Ticket {
    private static final double ONE_HUNDRED = 100.0;
    private static final double TWENTY = 20.0;

    private String businessValue;
    private String customerDemand;

    private FeatureRequest(final Builder builder) {
        super(builder);
        this.businessValue = builder.businessValue;
        this.customerDemand = builder.customerDemand;
    }

    @Override
    public double calculateImpactScore() {
        int val = getBusinessValue(this.businessValue);
        int dem = getCustomerDemandValue(this.customerDemand);
        return (double) (val * dem);
    }

    @Override
    public double calculateEfficiencyScore(final long days) {
        double totalValue = getBusinessValue(this.businessValue)
                + getCustomerDemandValue(this.customerDemand);
        double score = totalValue / days;
        return (score * ONE_HUNDRED) / TWENTY;
    }

    @Override
    public double calculateRiskScore() {
        double raw = getBusinessValue(this.businessValue)
                + getCustomerDemandValue(this.customerDemand);
        return (raw * ONE_HUNDRED) / TWENTY;
    }

    /** @return valoarea de business */
    public String getBusinessValue() {
        return businessValue;
    }

    /** @return cererea clientului */
    public String getCustomerDemand() {
        return customerDemand;
    }


    @JsonPOJOBuilder(withPrefix = "")
    public static final class Builder extends Ticket.Builder<Builder> {
        private String businessValue;
        private String customerDemand;

        @Override
        protected Builder self() {
            return this;
        }

        @Override
        public FeatureRequest build() {
            return new FeatureRequest(this);
        }

        /** @param val valoarea de business, @return builderul */
        public Builder businessValue(final String val) {
            this.businessValue = val;
            return this;
        }

        /** @param val cererea clientului, @return builderul */
        public Builder customerDemand(final String val) {
            this.customerDemand = val;
            return this;
        }
    }
}
