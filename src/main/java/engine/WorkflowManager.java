package engine;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public final class WorkflowManager {
    private static WorkflowManager instance;

    private boolean running = true;
    private LocalDate testingPhaseStartDate = null;
    private static final int TESTING_PHASE_DURATION = 12;

    private WorkflowManager() {
    }

    /**
     * @return instanta workflowului
     */
    public static WorkflowManager getInstance() {
        if (instance == null) {
            instance = new WorkflowManager();
        }
        return instance;
    }

    public boolean isRunning() {
        return running;
    }

    /**
     *  opreste aplicatia
     */
    public void stopApplication() {
        this.running = false;
    }

    /**
     * @param timestampString verificam daca suntem in faza de testare, altfel e jale cu raportatul
     * @return true daca suntem, false daca nu
     */
    public boolean isTestingPhase(final String timestampString) {
        LocalDate commandDate = LocalDate.parse(timestampString);

        if (testingPhaseStartDate == null) {
            testingPhaseStartDate = commandDate;
        }

        long daysBetween = ChronoUnit.DAYS.between(testingPhaseStartDate, commandDate) + 1;
        return daysBetween <= TESTING_PHASE_DURATION && daysBetween >= 1;
    }

    /**
     * @param timestampString deschidem faza de testare
     */
    public void startNewTestingPhase(final String timestampString) {
        this.testingPhaseStartDate = LocalDate.parse(timestampString);
    }

    /**
     * Reseteaza tot, o apelam la inceputul fiecarui test ca sa nu retina datele testului precedent
     */
    public void reset() {
        this.running = true;
        this.testingPhaseStartDate = null;
    }
    // ce imi place cum scriu comentariile a.i. sa nu depaseasca lungimea ca e greu sa dau un enter
}
