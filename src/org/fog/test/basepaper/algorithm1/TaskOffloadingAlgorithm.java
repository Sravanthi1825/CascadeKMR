
package org.fog.test.basepaper.algorithm1;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import org.fog.test.basepaper.model.Task;

public class TaskOffloadingAlgorithm {

	public enum Decision {
	    LOCAL, FOG, CLOUD
	}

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
    private final double omega;

    private final Random random = new Random(42);

    private final List<Decision[]> strategies =
            new ArrayList<Decision[]>();

    private double[] strategyCosts;
    private double[] strategyUtilities;

    private int[] occurrences;
    private double[] empiricalFrequencies;

    private Decision[] currentStrategy;
    private Decision[] optimalStrategy;

    private double optimalUtility =
            Double.NEGATIVE_INFINITY;

    private double optimalCost;
    private double utilityConstant;

    private int completedIterations;

    public TaskOffloadingAlgorithm(
            Task[] tasks,
            double beta,
            double tau,
            int iterations,
            double omega) {

        if (tasks == null || tasks.length == 0) {
            throw new IllegalArgumentException(
                    "Task list cannot be empty.");
        }

        if (beta < 0 || beta > 1) {
            throw new IllegalArgumentException(
                    "Beta must be between 0 and 1.");
        }

        if (tau <= 0 || iterations <= 0 || omega <= 0) {
            throw new IllegalArgumentException(
                    "Tau, iterations and omega must be positive.");
        }

        if (tasks.length >= 31) {
            throw new IllegalArgumentException(
                    "Too many tasks for strategy enumeration.");
        }

        this.tasks = tasks.clone();
        this.beta = beta;
        this.tau = tau;
        this.iterations = iterations;
        this.omega = omega;

        generateFeasibleStrategies();
        calculateStrategyUtilities();
        validateTransitionProbabilities();
    }

    /*
     * Generate all feasible LOCAL/FOG strategies.
     * Number of strategies = 2^N.
     */
    private void generateFeasibleStrategies() {

        int numberOfStrategies = 1 << tasks.length;

        for (int mask = 0;
             mask < numberOfStrategies;
             mask++) {

            Decision[] allocation =
                    new Decision[tasks.length];

            for (int n = 0; n < tasks.length; n++) {

                allocation[n] =
                        ((mask & (1 << n)) == 0)
                        ? Decision.LOCAL
                        : Decision.FOG;
            }

            strategies.add(allocation);
        }

        strategyCosts =
                new double[numberOfStrategies];

        strategyUtilities =
                new double[numberOfStrategies];

        occurrences =
                new int[numberOfStrategies];

        empiricalFrequencies =
                new double[numberOfStrategies];
    }

    // Equation (1): T_n^l = c_n / f_n
    private double calculateLocalDelay(Task task) {

        return task.getCpuCycles()
                / task.getLocalFrequency();
    }

    // Equation (2): E_n^l = omega * c_n * (f_n)^2
    private double calculateLocalEnergy(Task task) {

        return omega
                * task.getCpuCycles()
                * Math.pow(task.getLocalFrequency(), 2);
    }

    // Equation (3): T_trans^(f,n) = b_n / r_n^f
    private double calculateFogTransmissionDelay(Task task) {

        return task.getDataBits()
                / task.getFogRate();
    }

    // Equation (4): E_trans^(f,n) = p_n^f * T_trans^(f,n)
    private double calculateFogTransmissionEnergy(Task task) {

        return task.getFogPower()
                * calculateFogTransmissionDelay(task);
    }

    // Equation (5): T_comp^(f,n) = c_n / f_n^f
    private double calculateFogComputationDelay(Task task) {

        return task.getCpuCycles()
                / task.getFogFrequency();
    }

    // Equation (6): T_trans^(c,n) = b_n / r_n^c
    public double calculateCloudTransmissionDelay(Task task) {

        return task.getDataBits()
                / task.getCloudRate();
    }

    // Equation (7): E_trans^(c,n) = p_n^c * T_trans^(c,n)
    public double calculateCloudTransmissionEnergy(Task task) {

        return task.getCloudPower()
                * calculateCloudTransmissionDelay(task);
    }

    /*
     * Equation (8).
     *
     * Algorithm 1 assumes fog service availability:
     * alpha_n^f = 1.
     *
     * Cloud allocation is considered in Algorithm 3.
     */
    private double calculateTaskDelay(
            Task task,
            Decision decision) {

        if (decision == Decision.LOCAL) {
            return calculateLocalDelay(task);
        }

        double alphaFog = 1.0;

        return alphaFog *
                (calculateFogTransmissionDelay(task)
                + calculateFogComputationDelay(task));
    }

    /*
     * Equation (9).
     *
     * Algorithm 1 assumes fog service availability:
     * alpha_n^f = 1.
     */
    private double calculateTaskEnergy(
            Task task,
            Decision decision) {

        if (decision == Decision.LOCAL) {
            return calculateLocalEnergy(task);
        }

        double alphaFog = 1.0;

        return alphaFog *
                calculateFogTransmissionEnergy(task);
    }

    // Calculate total system delay T(A).
    private double calculateTotalDelay(
            Decision[] allocation) {

        double totalDelay = 0.0;

        for (int n = 0; n < tasks.length; n++) {

            totalDelay += calculateTaskDelay(
                    tasks[n], allocation[n]);
        }

        return totalDelay;
    }

    // Calculate total system energy E(A).
    private double calculateTotalEnergy(
            Decision[] allocation) {

        double totalEnergy = 0.0;

        for (int n = 0; n < tasks.length; n++) {

            totalEnergy += calculateTaskEnergy(
                    tasks[n], allocation[n]);
        }

        return totalEnergy;
    }

    /*
     * Equations (10) and (14):
     *
     * f(A) = beta*T(A) + (1-beta)*E(A)
     */
    private double calculateSystemCost(
            Decision[] allocation) {

        return beta * calculateTotalDelay(allocation)
                + (1.0 - beta)
                * calculateTotalEnergy(allocation);
    }

    /*
     * Equation (13):
     *
     * U(A) = F - f(A)
     *
     * F is selected to make all utilities positive.
     * The paper does not specify its numerical value.
     */
    private void calculateStrategyUtilities() {

        double maximumCost = 0.0;

        for (int i = 0; i < strategies.size(); i++) {

            strategyCosts[i] =
                    calculateSystemCost(strategies.get(i));

            maximumCost = Math.max(
                    maximumCost, strategyCosts[i]);
        }

        utilityConstant = maximumCost + 1.0;

        for (int i = 0; i < strategies.size(); i++) {

            strategyUtilities[i] =
                    utilityConstant - strategyCosts[i];
        }
    }

    // Convert an allocation into its strategy index.
    private int getStrategyIndex(Decision[] allocation) {

        int index = 0;

        for (int n = 0; n < allocation.length; n++) {

            if (allocation[n] == Decision.FOG) {
                index |= (1 << n);
            }
        }

        return index;
    }

    /*
     * Construct a unilateral alternative:
     * one task changes its decision while other
     * task decisions remain unchanged.
     */
    private int getAlternativeStrategy(
            Decision[] current,
            int taskIndex) {

        Decision[] alternative = current.clone();

        alternative[taskIndex] =
                current[taskIndex] == Decision.LOCAL
                ? Decision.FOG
                : Decision.LOCAL;

        return getStrategyIndex(alternative);
    }

    /*
     * Equation (15):
     *
     * R(A_i,A_j) =
     * max{U(A_i,A_-i)-U(A_j,A_-j),0}
     *
     * The unilateral-deviation mapping here is an
     * implementation interpretation of the paper's notation.
     */
    private double calculateRegret(
            int alternativeIndex,
            int currentIndex) {

        double regret =
                strategyUtilities[alternativeIndex]
                - strategyUtilities[currentIndex];

        return Math.max(regret, 0.0);
    }

    /*
     * Equations (16) and (17):
     *
     * P(A_i) = R(A_i,A_j)/tau
     *
     * P(A_j) = 1 - sum(P(A_i))
     */
    private List<Candidate> calculateCandidateStrategies(
            int currentIndex) {

        Decision[] current =
                strategies.get(currentIndex);

        List<Candidate> candidates =
                new ArrayList<Candidate>();

        double totalAlternativeProbability = 0.0;

        for (int n = 0; n < tasks.length; n++) {

            int alternativeIndex =
                    getAlternativeStrategy(current, n);

            double regret =
                    calculateRegret(
                            alternativeIndex,
                            currentIndex);

            double probability = regret / tau;

            if (probability > 0.0) {

                candidates.add(
                        new Candidate(
                                alternativeIndex,
                                probability));

                totalAlternativeProbability += probability;
            }
        }

        if (totalAlternativeProbability > 1.0 + 1.0E-12) {

            throw new IllegalStateException(
                    "Transition probabilities exceed 1. "
                    + "Increase tau.");
        }

        double currentProbability =
                1.0 - totalAlternativeProbability;

        candidates.add(
                new Candidate(
                        currentIndex,
                        Math.max(0.0, currentProbability)));

        return candidates;
    }

    // Select the next strategy using transition probabilities.
    private int selectNextStrategy(
            List<Candidate> candidates) {

        double randomValue = random.nextDouble();
        double cumulativeProbability = 0.0;

        for (Candidate candidate : candidates) {

            cumulativeProbability += candidate.probability;

            if (randomValue < cumulativeProbability) {
                return candidate.profileIndex;
            }
        }

        return candidates.get(candidates.size() - 1)
                .profileIndex;
    }

    // Retain the strategy with maximum utility found so far.
    private void updateOptimalStrategy(int index) {

        if (strategyUtilities[index] > optimalUtility) {

            optimalUtility = strategyUtilities[index];
            optimalCost = strategyCosts[index];

            optimalStrategy =
                    strategies.get(index).clone();
        }
    }

    // Check probability distributions for every strategy.
    private void validateTransitionProbabilities() {

        for (int currentIndex = 0;
             currentIndex < strategies.size();
             currentIndex++) {

            List<Candidate> candidates =
                    calculateCandidateStrategies(currentIndex);

            double probabilitySum = 0.0;

            for (Candidate candidate : candidates) {
                probabilitySum += candidate.probability;
            }

            if (Math.abs(probabilitySum - 1.0) > 1.0E-9) {

                throw new IllegalArgumentException(
                        "Invalid probability distribution for strategy A"
                        + currentIndex);
            }
        }
    }

    /*
     * Algorithm 1 execution.
     */
    public Decision[] executeAlgorithm1() {

        int currentIndex =
                random.nextInt(strategies.size());

        currentStrategy =
                strategies.get(currentIndex).clone();

        updateOptimalStrategy(currentIndex);

        for (int iteration = 0;
             iteration < iterations;
             iteration++) {

            List<Candidate> candidates =
                    calculateCandidateStrategies(currentIndex);

            currentIndex =
                    selectNextStrategy(candidates);

            currentStrategy =
                    strategies.get(currentIndex).clone();

            occurrences[currentIndex]++;

            updateOptimalStrategy(currentIndex);

            completedIterations++;
        }

        calculateEmpiricalFrequencies();

        return optimalStrategy.clone();
    }

    /*
     * Equation (18):
     *
     * rho_xi(A_i) = S_xi(A_i)/xi
     */
    private void calculateEmpiricalFrequencies() {

        if (completedIterations == 0) {
            return;
        }

        for (int i = 0; i < strategies.size(); i++) {

            empiricalFrequencies[i] =
                    (double) occurrences[i]
                    / completedIterations;
        }
    }

    public Decision[] getOptimalStrategy() {

        return optimalStrategy == null
                ? null : optimalStrategy.clone();
    }

    public double getOptimalCost() {
        return optimalCost;
    }

    public double getOptimalUtility() {
        return optimalUtility;
    }

    public double[] getEmpiricalFrequencies() {
        return empiricalFrequencies.clone();
    }

    // Display Algorithm 1 results.
    public void displayResults() {

        System.out.println(
                "\n========== ALGORITHM 1 RESULTS ==========");

        System.out.println("Number of tasks: " + tasks.length);

        System.out.println(
                "Number of feasible strategies: "
                + strategies.size());

        System.out.println(
                "Completed iterations: " + completedIterations);

        System.out.println("Beta = " + beta);
        System.out.println("Tau = " + tau);
        System.out.println("Omega = " + omega);

        System.out.println(
                "\n---------- STRATEGY UTILITIES ----------");

        for (int i = 0; i < strategies.size(); i++) {

            System.out.printf(
                    "A%d | Cost = %.10f | Utility = %.10f%n",
                    i,
                    strategyCosts[i],
                    strategyUtilities[i]);
        }

        System.out.println(
                "\n---------- EMPIRICAL FREQUENCIES ----------");

        double totalFrequency = 0.0;

        for (int i = 0; i < strategies.size(); i++) {

            totalFrequency += empiricalFrequencies[i];

            System.out.printf(
                    "A%d | Occurrences = %d | Frequency = %.6f%n",
                    i,
                    occurrences[i],
                    empiricalFrequencies[i]);
        }

        System.out.printf(
                "Total empirical frequency = %.6f%n",
                totalFrequency);

        System.out.println(
                "\n---------- OPTIMAL STRATEGY ----------");

        System.out.println(
                "Selected allocation: "
                + Arrays.toString(optimalStrategy));

        System.out.println("Optimal cost: " + optimalCost);
        System.out.println("Optimal utility: " + optimalUtility);

        System.out.println(
                "==========================================");
    }
}
