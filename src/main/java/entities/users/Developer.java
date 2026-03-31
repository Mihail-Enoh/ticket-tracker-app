package entities.users;

public final class Developer extends User {
    private static final double BONUS_JR = 5.0;
    private static final double BONUS_MID = 15.0;
    private static final double BONUS_SR = 30.0;

    private static final double CLOSED = 0.5;
    private static final double PRIO_MID = 0.7;
    private static final double PRIO_SR = 1.0;
    private static final double TIME_MID = 0.3;
    private static final double TIME_SR = 0.5;

    private static final double THREE = 3.0;

    private String expertiseArea;
    private String seniority;
    private String hireDate;
    private double lastPerformanceScore = 0.0;

    public Developer() {
    }

    public String getExpertiseArea() {
        return expertiseArea;
    }

    public String getSeniority() {
        return seniority;
    }

    public String getHireDate() {
        return hireDate;
    }

    public double getLastPerformanceScore() {
        return lastPerformanceScore;
    }

    public void setExpertiseArea(final String expertiseArea) {
        this.expertiseArea = expertiseArea;
    }

    public void setSeniority(final String seniority) {
        this.seniority = seniority;
    }

    public void setHireDate(final String hireDate) {
        this.hireDate = hireDate;
    }

    public void setLastPerformanceScore(final double score) {
        this.lastPerformanceScore = score;
    }

    @Override
    public boolean isDeveloper() {
        return true;
    }

    /**
     * calculeaza scorul
     * @param closed tichete inchise
     * @param highPrio tichete cu prioritate mare
     * @param avgResTime timpul mediu de rezolvare
     * @param bug numar bug-uri
     * @param feat numar feature-uri
     * @param ui numar tichete ui
     * @return scorul calculat
     */
    public double calculateScore(final int closed, final int highPrio,
                                 final double avgResTime, final int bug,
                                 final int feat, final int ui) {
        double bonus = getSeniorityBonus();
        double score = 0.0;

        switch (this.getSeniority()) {
            case "JUNIOR":
                double diversity = calculateDiversity(bug, feat, ui);
                score = Math.max(0, CLOSED * closed - diversity) + bonus;
                break;
            case "MID":
                score = Math.max(0, CLOSED * closed
                        + PRIO_MID * highPrio
                        - TIME_MID * avgResTime) + bonus;
                break;
            case "SENIOR":
                score = Math.max(0, CLOSED * closed
                        + PRIO_SR * highPrio
                        - TIME_SR * avgResTime) + bonus;
                break;
            default:
                score = 0.0;
                break;
        }
        return score;
    }

    private double getSeniorityBonus() {
        if (this.getSeniority() == null) {
            return 0.0;
        }
        switch (this.getSeniority()) {
            case "JUNIOR": return BONUS_JR;
            case "MID": return BONUS_MID;
            case "SENIOR": return BONUS_SR;
            default: return 0.0;
        }
    }

    private double calculateDiversity(final int bug, final int feature, final int ui) {
        double mean = (bug + feature + ui) / THREE;
        if (mean == 0.0) {
            return 0.0;
        }
        double variance = (Math.pow(bug - mean, 2)
                + Math.pow(feature - mean, 2)
                + Math.pow(ui - mean, 2)) / THREE;
        return Math.sqrt(variance) / mean;
    }
}
