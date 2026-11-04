
package org.fog.test.basep;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class TaskOffloadingAlgorithm {

    public enum Strategy {
        LOCAL, FOG
    }

    // Individual AIoT task parameters
    public static class Task {

        public int taskId;

        public double bn;       // Task data bits
        public double cn;       // Required CPU cycles

        public double fn;        // Local allocated CPU frequency
        public double fnf;       // Fog allocated CPU frequency

        public double fnMax;     // Maximum local CPU frequency
        public double fnfMax;    // Maximum fog CPU frequency

        public double rnf;       // Device-to-fog transmission rate
        public double rnc;       // Device-to-cloud transmission rate

        public double pfn;       // Transmission power to fog
        public double pcn;       // Transmission power to cloud

        public Task(
                int taskId,
                double bn,
                double cn,
                double fn,
                double fnf,
                double fnMax,
                double fnfMax,
                double rnf,
                double rnc,
                double pfn,
                double pcn) {

            this.taskId = taskId;
            this.bn = bn;
            this.cn = cn;
            this.fn = fn;
            this.fnf = fnf;
            this.fnMax = fnMax;
            this.fnfMax = fnfMax;
            this.rnf = rnf;
            this.rnc = rnc;
            this.pfn = pfn;
            this.pcn = pcn;

            validateTaskParameters();
        }

        private void validateTaskParameters() {

            if (bn <= 0 || cn <= 0 ||
                fn <= 0 || fnf <= 0 ||
                fnMax <= 0 || fnfMax <= 0 ||
                rnf <= 0 || rnc <= 0 ||
                pfn < 0 || pcn < 0) {

                throw new IllegalArgumentException(
                        "Invalid parameters for task " + taskId);
            }

            if (fn > fnMax) {
                throw new IllegalArgumentException(
                        "Local CPU frequency exceeds maximum for task "
                                + taskId);
            }

            if (fnf > fnfMax) {
                throw new IllegalArgumentException(
                        "Fog CPU frequency exceeds maximum for task "
                                + taskId);
            }
        }
    }

    // Complete allocation profile for all AIoT devices
    public static class AllocationStrategy {

        public final int strategyId;
        public final Strategy[] decisions;

        public AllocationStrategy(
                int strategyId,
                Strategy[] decisions) {

            this.strategyId = strategyId;
            this.decisions = decisions.clone();
        }

        @Override
        public String toString() {
            return "A" + strategyId + " "
                    + Arrays.toString(decisions);
        }
    }

    // A candidate strategy and its probability
    private static class Candidate {

        int profileIndex;
        double probability;

        Candidate(int profileIndex, double probability) {
            this.profileIndex = profileIndex;
            this.probability = probability;
        }
    }

    private final Task[] tasks;

    private final double beta;
    private final double tau;
    private final int iterations;
    private final double energyCoefficient;

    private final Random random;

    private List<AllocationStrategy> allProfiles;

    private double[] profileCosts;
    private double[] profileUtilities;

    private int[] profileOccurrences;
    private double[] empiricalFrequencies;

    private double utilityConstant;

    private AllocationStrategy currentProfile;
    private AllocationStrategy optimalProfile;

    private double optimalUtility =
            Double.NEGATIVE_INFINITY;

    private int completedIterations = 0;

    // Constructor
    public TaskOffloadingAlgorithm(
            Task[] tasks,
            double beta,
            double tau,
            int iterations,
            double energyCoefficient) {

        if (tasks == null || tasks.length == 0) {
            throw new IllegalArgumentException(
                    "At least one task is required.");
        }

        if (beta < 0 || beta > 1) {
            throw new IllegalArgumentException(
                    "Beta must be between 0 and 1.");
        }

        if (tau <= 0 || iterations <= 0 ||
                energyCoefficient <= 0) {

            throw new IllegalArgumentException(
                    "Tau, iterations and energy coefficient "
                            + "must be positive.");
        }

        if (tasks.length >= 31) {
            throw new IllegalArgumentException(
                    "Too many tasks for exhaustive profile enumeration.");
        }

        this.tasks = tasks.clone();
        this.beta = beta;
        this.tau = tau;
        this.iterations = iterations;
        this.energyCoefficient = energyCoefficient;

        // Fixed seed makes the test repeatable.
        this.random = new Random(42);

        generateAllProfiles();
        calculateAllCostsAndUtilities();
        validateTau();
    }

    /*
     * Generate all feasible LOCAL/FOG joint profiles.
     * Number of profiles = 2^N.
     */
    private void generateAllProfiles() {

        int numberOfProfiles = 1 << tasks.length;

        allProfiles = new ArrayList<>();

        for (int mask = 0;
             mask < numberOfProfiles;
             mask++) {

            Strategy[] decisions =
                    new Strategy[tasks.length];

            for (int i = 0; i < tasks.length; i++) {

                if ((mask & (1 << i)) == 0) {
                    decisions[i] = Strategy.LOCAL;
                } else {
                    decisions[i] = Strategy.FOG;
                }
            }

            allProfiles.add(
                    new AllocationStrategy(mask, decisions));
        }

        profileCosts = new double[numberOfProfiles];
        profileUtilities = new double[numberOfProfiles];

        profileOccurrences = new int[numberOfProfiles];
        empiricalFrequencies = new double[numberOfProfiles];
    }

    /*
     * Validate a joint allocation.
     *
     * Equation (11c): each task selects one processor.
     * Equation (11d): per-task CPU frequencies respect
     * their maximum limits.
     *
     * No aggregate fog CPU constraint is added here,
     * because it is not explicitly written in Equation (11d).
     */
    private void validateAllocation(
            AllocationStrategy profile) {

        if (profile == null ||
            profile.decisions == null ||
            profile.decisions.length != tasks.length) {

            throw new IllegalArgumentException(
                    "Invalid allocation profile.");
        }

        for (int i = 0; i < tasks.length; i++) {

            Task task = tasks[i];
            Strategy decision = profile.decisions[i];

            if (decision != Strategy.LOCAL &&
                decision != Strategy.FOG) {

                throw new IllegalStateException(
                        "Task " + task.taskId
                                + " must select exactly one processor.");
            }

            if (task.fn > task.fnMax) {
                throw new IllegalStateException(
                        "Local CPU constraint violated for task "
                                + task.taskId);
            }

            if (task.fnf > task.fnfMax) {
                throw new IllegalStateException(
                        "Fog CPU constraint violated for task "
                                + task.taskId);
            }
        }
    }

    // Equation (1): Local computation delay
    private double localDelay(Task task) {
        return task.cn / task.fn;
    }

    // Equation (2): Local computation energy
    private double localEnergy(Task task) {
        return energyCoefficient
                * task.cn
                * task.fn
                * task.fn;
    }

    // Equation (3): Fog transmission delay
    private double fogTransmissionDelay(Task task) {
        return task.bn / task.rnf;
    }

    // Equation (4): Fog transmission energy
    private double fogTransmissionEnergy(Task task) {
        return task.pfn * fogTransmissionDelay(task);
    }

    // Equation (5): Fog computation delay
    private double fogComputationDelay(Task task) {
        return task.cn / task.fnf;
    }

    // Equation (6): Cloud transmission delay
    // Used later in Algorithm 3.
    public double cloudTransmissionDelay(Task task) {
        return task.bn / task.rnc;
    }

    // Equation (7): Cloud transmission energy
    // Used later in Algorithm 3.
    public double cloudTransmissionEnergy(Task task) {
        return task.pcn * cloudTransmissionDelay(task);
    }

    // Equation (8): Task delay for Algorithm 1.
    private double taskDelay(
            Task task,
            Strategy decision) {

        if (decision == Strategy.LOCAL) {
            return localDelay(task);
        }

        return fogTransmissionDelay(task)
                + fogComputationDelay(task);
    }

    // Equation (9): Task energy for Algorithm 1.
    private double taskEnergy(
            Task task,
            Strategy decision) {

        if (decision == Strategy.LOCAL) {
            return localEnergy(task);
        }

        return fogTransmissionEnergy(task);
    }

    /*
     * Equations (10) and (14):
     * f(A) = beta*T(A) + (1-beta)*E(A)
     */
    private double calculateSystemCost(
            AllocationStrategy profile) {

        validateAllocation(profile);

        double totalDelay = 0;
        double totalEnergy = 0;

        for (int i = 0; i < tasks.length; i++) {

            totalDelay += taskDelay(
                    tasks[i], profile.decisions[i]);

            totalEnergy += taskEnergy(
                    tasks[i], profile.decisions[i]);
        }

        return beta * totalDelay
                + (1.0 - beta) * totalEnergy;
    }

    /*
     * Equation (13):
     * U(A) = F - f(A)
     *
     * F is selected as maximum feasible cost + 1.
     * The paper requires positive utility but does not
     * specify a numerical value for F.
     */
    private void calculateAllCostsAndUtilities() {

        double maximumCost = 0;

        for (int i = 0; i < allProfiles.size(); i++) {

            profileCosts[i] =
                    calculateSystemCost(allProfiles.get(i));

            maximumCost = Math.max(
                    maximumCost, profileCosts[i]);
        }

        utilityConstant = maximumCost + 1.0;

        for (int i = 0; i < allProfiles.size(); i++) {

            profileUtilities[i] =
                    utilityConstant - profileCosts[i];
        }
    }

    /*
     * Find the joint profile after one device changes
     * its action while all other devices remain unchanged.
     */
    private int unilateralDeviationIndex(
            AllocationStrategy profile,
            int player) {

        Strategy[] changed = profile.decisions.clone();

        if (changed[player] == Strategy.LOCAL) {
            changed[player] = Strategy.FOG;
        } else {
            changed[player] = Strategy.LOCAL;
        }

        int index = 0;

        for (int i = 0; i < changed.length; i++) {

            if (changed[i] == Strategy.FOG) {
                index |= (1 << i);
            }
        }

        return index;
    }

    /*
     * Equation (15):
     *
     * R(Ai, Aj) =
     * max{U(Ai, A-i) - U(Aj, A-j), 0}
     */
    private double calculateRegret(
            int alternativeIndex,
            int currentIndex) {

        double regret =
                profileUtilities[alternativeIndex]
                - profileUtilities[currentIndex];

        return Math.max(regret, 0.0);
    }

    /*
     * Validate tau.
     *
     * Equation (17) requires the sum of alternative
     * probabilities not to exceed 1.
     */
    private void validateTau() {

        double requiredTau = 0;

        for (int currentIndex = 0;
             currentIndex < allProfiles.size();
             currentIndex++) {

            AllocationStrategy current =
                    allProfiles.get(currentIndex);

            double totalRegret = 0;

            for (int player = 0;
                 player < tasks.length;
                 player++) {

                int alternativeIndex =
                        unilateralDeviationIndex(current, player);

                totalRegret += calculateRegret(
                        alternativeIndex, currentIndex);
            }

            requiredTau = Math.max(
                    requiredTau, totalRegret);
        }

        if (tau < requiredTau) {

            throw new IllegalArgumentException(
                    "Tau is too small for Equation (17). "
                    + "Required tau >= " + requiredTau
                    + ", provided tau = " + tau);
        }
    }

    /*
     * Calculate the candidate strategies and their
     * probabilities for the current profile.
     *
     * Equation (16): P(Ai) = R(Ai, Aj)/tau
     * Equation (17): P(Aj) = 1 - sum P(Ai)
     */
    private List<Candidate> calculateCandidates(
            int currentIndex) {

        List<Candidate> candidates = new ArrayList<>();

        AllocationStrategy current =
                allProfiles.get(currentIndex);

        double totalAlternativeProbability = 0;

        // Evaluate each device's unilateral alternative.
        for (int player = 0;
             player < tasks.length;
             player++) {

            int alternativeIndex =
                    unilateralDeviationIndex(current, player);

            double regret = calculateRegret(
                    alternativeIndex, currentIndex);

            double probability = regret / tau;

            if (probability > 0) {

                candidates.add(
                        new Candidate(alternativeIndex, probability));

                totalAlternativeProbability += probability;
            }
        }

        // Equation (17): probability of retaining current profile.
        double currentProbability =
                1.0 - totalAlternativeProbability;

        if (currentProbability < -1.0E-12) {
            throw new IllegalStateException(
                    "Negative probability from Equation (17). "
                    + "Increase tau.");
        }

        currentProbability =
                Math.max(0.0, currentProbability);

        candidates.add(
                new Candidate(currentIndex, currentProbability));

        return candidates;
    }

    // Select a strategy from the candidate set.
    private int selectNextStrategy(
            List<Candidate> candidates) {

        double randomValue = random.nextDouble();
        double cumulativeProbability = 0;

        for (Candidate candidate : candidates) {

            cumulativeProbability += candidate.probability;

            if (randomValue <= cumulativeProbability) {
                return candidate.profileIndex;
            }
        }

        // Floating-point rounding protection.
        return candidates.get(candidates.size() - 1).profileIndex;
    }

    // Retain the maximum-utility strategy found so far.
    private void updateOptimalStrategy(int profileIndex) {

        if (profileUtilities[profileIndex] > optimalUtility) {

            optimalUtility = profileUtilities[profileIndex];

            optimalProfile =
                    allProfiles.get(profileIndex);
        }
    }

    /*
     * Algorithm 1:
     * 1. Calculate utilities for all feasible strategies.
     * 2. Choose an initial strategy randomly.
     * 3. Calculate regret.
     * 4. Identify candidate strategies.
     * 5. Calculate probabilities.
     * 6. Select a new candidate.
     * 7. Retain the best strategy found so far.
     */
    public AllocationStrategy executeAlgorithm1() {

        // Initial strategy selection.
        int currentIndex =
                random.nextInt(allProfiles.size());

        currentProfile =
                allProfiles.get(currentIndex);

        validateAllocation(currentProfile);
        updateOptimalStrategy(currentIndex);

        for (int iteration = 0;
             iteration < iterations;
             iteration++) {

            // Calculate regret and candidate strategies.
            List<Candidate> candidates =
                    calculateCandidates(currentIndex);

            // Select the next strategy.
            int nextIndex =
                    selectNextStrategy(candidates);

            currentIndex = nextIndex;

            currentProfile =
                    allProfiles.get(currentIndex);

            validateAllocation(currentProfile);

            // Record occurrence of the selected joint strategy.
            profileOccurrences[currentIndex]++;

            // Retain the best utility strategy.
            updateOptimalStrategy(currentIndex);

            completedIterations++;
        }

        calculateEmpiricalFrequencies();

        // Validate the returned best allocation.
        validateAllocation(optimalProfile);

        return optimalProfile;
    }

    /*
     * Equation (18):
     * rho_xi(Ai) = S_xi(Ai)/xi
     */
    private void calculateEmpiricalFrequencies() {

        if (completedIterations == 0) {
            return;
        }

        for (int i = 0; i < allProfiles.size(); i++) {

            empiricalFrequencies[i] =
                    (double) profileOccurrences[i]
                    / completedIterations;
        }
    }

    // Display Algorithm 1 results.
    public void displayResults() {

        System.out.println(
                "\n========== ALGORITHM 1 RESULTS ==========");

        System.out.println(
                "Number of AIoT devices: " + tasks.length);

        System.out.println(
                "Feasible joint strategies: " + allProfiles.size());

        System.out.println(
                "Iterations: " + completedIterations);

        System.out.println("Beta: " + beta);
        System.out.println("Tau: " + tau);

        System.out.println(
                "\n---------- STRATEGY COSTS AND UTILITIES ----------");

        for (int i = 0; i < allProfiles.size(); i++) {

            System.out.printf(
                    "A%d | Cost = %.10f | Utility = %.10f%n",
                    i,
                    profileCosts[i],
                    profileUtilities[i]);
        }

        System.out.println(
                "\n---------- BEST STRATEGY FOUND ----------");

        System.out.println(optimalProfile);

        System.out.printf(
                "Best utility: %.10f%n",
                optimalUtility);

        System.out.printf(
                "Best system cost: %.10f%n",
                profileCosts[optimalProfile.strategyId]);

        System.out.println(
                "\n---------- TASK ALLOCATIONS ----------");

        for (int i = 0; i < tasks.length; i++) {

            System.out.println(
                    "Task " + tasks[i].taskId
                    + " -> "
                    + optimalProfile.decisions[i]);
        }

        System.out.println(
                "\n---------- EMPIRICAL FREQUENCIES ----------");

        double frequencySum = 0;

        for (int i = 0; i < allProfiles.size(); i++) {

            frequencySum += empiricalFrequencies[i];

            System.out.printf(
                    "A%d | Occurrences = %d | Frequency = %.6f%n",
                    i,
                    profileOccurrences[i],
                    empiricalFrequencies[i]);
        }

        System.out.printf(
                "\nTotal empirical frequency = %.6f%n",
                frequencySum);

        System.out.println(
                "\n==========================================");
    }

    public AllocationStrategy getOptimalAllocation() {
        return optimalProfile;
    }

    public double getOptimalCost() {

        if (optimalProfile == null) {
            throw new IllegalStateException(
                    "Execute Algorithm 1 first.");
        }

        return profileCosts[optimalProfile.strategyId];
    }

    public double getOptimalUtility() {
        return optimalUtility;
    }

    public double[] getEmpiricalFrequencies() {
        return empiricalFrequencies.clone();
    }

    public List<AllocationStrategy> getAllProfiles() {
        return new ArrayList<>(allProfiles);
    }
}
