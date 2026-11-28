package org.fog.test.cascade;







import java.util.List;







public class CascadeKMRAlgorithm {







    private double beta = 1.0;



    private double gamma = 0.5;



    private double delta = 2.0;



    private double eta = 1.0;



    private double lossProbability = 0.5;







    private double dataSize = 500;



    private double cpuLength = 1000;



    private double moduleSize = 500;







    private double cpuRequired = 1000;



    private double ramRequired = 1024;



    private double bandwidthRequired = 500;



    private double ttiThreshold = 5.0;







    private double slaLatency = 100.0;



    private double queueDelay = 5.0;







    private double migrationRiskThreshold = 0.28;



    private double replicationRiskThreshold = 0.55;



    private double criticalRiskThreshold = 0.75;



    private double failureReplicationThreshold = 0.80;



    private double mobilityThreshold = 6.0;







    private double migrationEnergy = 20.0;



    private double replicationEnergy = 15.0;







    private CascadeRiskModel riskModel = new CascadeRiskModel();







    public static class Decision {







        public String action;



        public FogNodeCreator.FogNode target;







        public double keepCost;



        public double migrateCost;



        public double replicateCost;



        public double latency;







        public double currentRisk;



        public double predictedRisk;



        public double neighbouringRisk;



        public double cascadingRisk;



        public double combinedRisk;



        public double mobilityRisk;



        public double timeToImpact;



        public double estimatedOverhead;







        public String reason;







        public Decision(



                String action,



                FogNodeCreator.FogNode target,



                double keepCost,



                double migrateCost,



                double replicateCost,



                double latency) {







            this.action = action;



            this.target = target;



            this.keepCost = keepCost;



            this.migrateCost = migrateCost;



            this.replicateCost = replicateCost;



            this.latency = latency;







            this.currentRisk = 0.0;



            this.predictedRisk = 0.0;



            this.neighbouringRisk = 0.0;



            this.cascadingRisk = 0.0;



            this.combinedRisk = 0.0;



            this.mobilityRisk = 0.0;



            this.timeToImpact = Double.POSITIVE_INFINITY;



            this.estimatedOverhead = 0.0;



            this.reason = "";



        }



    }







    public void setRiskModel(CascadeRiskModel model) {



        if (model != null) {



            riskModel = model;



        }



    }







    public void setParameters(



            double beta,



            double gamma,



            double delta,



            double eta,



            double lossProbability) {







        this.beta = beta;



        this.gamma = gamma;



        this.delta = delta;



        this.eta = eta;



        this.lossProbability = lossProbability;



    }







    public void setResourceRequirements(



            double cpu,



            double ram,



            double bandwidth,



            double tti) {







        cpuRequired = cpu;



        ramRequired = ram;



        bandwidthRequired = bandwidth;



        ttiThreshold = tti;



    }







    public void setServiceParameters(



            double dataSize,



            double cpuLength,



            double moduleSize,



            double stateTransferOverhead,



            double replicationBandwidthOverhead) {







        this.dataSize = dataSize;



        this.cpuLength = cpuLength;



        this.moduleSize = moduleSize;



    }







    public void setLatencyParameters(



            double queueDelay,



            double slaLatency) {


        this.queueDelay = queueDelay;



        this.slaLatency = slaLatency;



    }







    public void setFailureReplicationThreshold(double threshold) {

        if (threshold >= 0.0 && threshold <= 1.0) {

            failureReplicationThreshold = threshold;

        }

    }



    public void setDecisionThresholds(



            double migrationThreshold,



            double replicationThreshold,



            double criticalThreshold) {







        migrationRiskThreshold = clamp(migrationThreshold);



        replicationRiskThreshold = clamp(replicationThreshold);



        criticalRiskThreshold = clamp(criticalThreshold);



    }







    public double calculateLatency(FogNodeCreator.FogNode node) {







        if (node == null || !node.isAvailable()



                || node.getBandwidth() <= 0



                || node.getCpu() <= 0) {







            return Double.POSITIVE_INFINITY;



        }







        // Keep the existing congestion model unchanged.



        double networkDelay =



                node.getBandwidth() <= 200 ? 90.0 : 10.0;







        double transmissionDelay =



                dataSize / node.getBandwidth();







        double processingDelay =



                cpuLength / node.getCpu();







        return networkDelay



                + transmissionDelay



                + processingDelay



                + queueDelay;



    }







    private boolean isFeasible(



            FogNodeCreator.FogNode node,



            HazardModel hazard) {







        if (node == null || hazard == null || !node.isAvailable()) {



            return false;



        }







        return node.getAvailableCPU() >= cpuRequired



                && node.getAvailableRAM() >= ramRequired



                && node.getAvailableStorage() >= 0



                && node.getBandwidth() >= bandwidthRequired



                && hazard.calculateTTI(node) > ttiThreshold;



    }







    private boolean hasHealthyReplica(



            List<FogNodeCreator.FogNode> nodes,



            FogNodeCreator.FogNode current) {







        if (nodes == null) {



            return false;



        }







        for (FogNodeCreator.FogNode node : nodes) {







            if (node != null



                    && node != current



                    && node.isAvailable()



                    && node.isReplicaHosted()) {







                return true;



            }



        }







        return false;



    }







    private double calculateKeepCost(



            double latency,



            CascadeRiskModel.RiskProfile risk,



            MissionCriticality mission) {







        double missionWeight = mission.calculateWeight();







        double latencyCost =



                latency / Math.max(1.0, slaLatency);







        double riskCost =



                risk.combinedRisk * lossProbability;







        return missionWeight * latencyCost



                + delta * riskCost;



    }







    private double calculateMigrationCost(



            FogNodeCreator.FogNode target,



            CascadeRiskModel.RiskProfile targetRisk,



            double targetLatency,



            DroneMobility drone) {







        double transferTime =



                moduleSize / target.getBandwidth();







        double distanceCost = 0.0;







        if (drone != null) {



            distanceCost = drone.getDistance(target) / 100.0;



        }







        double transferCost = moduleSize / 1000.0;



        double energyCost = migrationEnergy / 100.0;



        double latencyCost = targetLatency / slaLatency;







        double hazardCost =



                targetRisk.combinedRisk * lossProbability;







        return beta * transferCost



                + gamma * energyCost



                + eta * (transferTime + latencyCost + distanceCost)



                + delta * hazardCost;



    }







    private double calculateReplicationCost(



            FogNodeCreator.FogNode target,



            CascadeRiskModel.RiskProfile targetRisk) {







        double transferCost = moduleSize / 1000.0;



        double energyCost = replicationEnergy / 100.0;



        double resourceCost = 0.10;







        double hazardCost =



                targetRisk.combinedRisk * lossProbability;







        return beta * transferCost



                + gamma * energyCost



                + eta * resourceCost



                + delta * hazardCost;



    }







    public Decision selectAction(



            FogNodeCreator.FogNode current,



            List<FogNodeCreator.FogNode> candidates,



            List<FogNodeCreator.FogNode> allNodes,



            DroneMobility drone,



            HazardModel hazard,



            MissionCriticality mission,



            double time) {







        if (current == null || hazard == null || mission == null) {







            Decision invalid = new Decision(



                    "NO_FEASIBLE_ACTION",



                    null,



                    Double.POSITIVE_INFINITY,



                    Double.POSITIVE_INFINITY,



                    Double.POSITIVE_INFINITY,



                    Double.POSITIVE_INFINITY);







            invalid.reason = "Invalid simulation input.";



            return invalid;



        }







        CascadeRiskModel.RiskProfile currentProfile =



                riskModel.evaluate(current, allNodes, hazard);







        double currentLatency = calculateLatency(current);







        boolean currentFeasible = isFeasible(current, hazard);







        double speed = drone == null ? 0.0 : drone.getSpeed();



        double mobilityRisk = clamp(speed / 10.0);







        double keepCost = currentFeasible



                ? calculateKeepCost(currentLatency, currentProfile, mission)



                : Double.POSITIVE_INFINITY;







        double migrateCost = Double.POSITIVE_INFINITY;



        double replicateCost = Double.POSITIVE_INFINITY;







        FogNodeCreator.FogNode migrationTarget = null;



        FogNodeCreator.FogNode replicationTarget = null;







        boolean replicaExists =



                hasHealthyReplica(allNodes, current);







        /*

         * Replication is triggered by significant predicted,

         * neighbouring or cascading risk, or by a node failure

         * probability that reaches the configured threshold.

         */

        boolean replicationRiskTrigger =

                currentProfile.predictedRisk >= replicationRiskThreshold

                || currentProfile.neighbouringRisk >= replicationRiskThreshold

                || currentProfile.cascadingRisk >= replicationRiskThreshold

                || current.getFailureProbability() >= failureReplicationThreshold;







        if (candidates != null) {







            for (FogNodeCreator.FogNode target : candidates) {







                if (target == null || target == current



                        || !isFeasible(target, hazard)) {



                    continue;



                }







                CascadeRiskModel.RiskProfile targetProfile =



                        riskModel.evaluate(target, allNodes, hazard);







                double targetLatency = calculateLatency(target);







                if (targetLatency > slaLatency) {



                    continue;



                }







                double candidateMigrationCost =



                        calculateMigrationCost(



                                target,



                                targetProfile,



                                targetLatency,



                                drone);







                if (candidateMigrationCost < migrateCost) {



                    migrateCost = candidateMigrationCost;



                    migrationTarget = target;



                }







                if (replicationRiskTrigger && !replicaExists) {







                    double candidateReplicationCost =



                            calculateReplicationCost(



                                    target,



                                    targetProfile);







                    if (candidateReplicationCost < replicateCost) {



                        replicateCost = candidateReplicationCost;



                        replicationTarget = target;



                    }



                }



            }



        }







        boolean criticalExposure =



                currentProfile.combinedRisk >= criticalRiskThreshold



                || currentProfile.timeToImpact <= ttiThreshold;







        boolean mobilityTrigger =



                speed >= mobilityThreshold;







        boolean riskTrigger =



                currentProfile.combinedRisk >= migrationRiskThreshold



                || currentProfile.predictedRisk >= migrationRiskThreshold;







        boolean latencyTrigger =



                currentLatency >= slaLatency * 0.90;







        Decision decision;







        /*



         * 1. Unsafe node:



         * Prefer migration to a feasible safer destination.



         */



        if ((!currentFeasible || criticalExposure)



                && migrationTarget != null) {







            decision = new Decision(



                    "MIGRATE",



                    migrationTarget,



                    keepCost,



                    migrateCost,



                    replicateCost,



                    currentLatency);







            decision.reason =



                    "Current node is unsafe or critically exposed. "



                    + "A feasible destination was selected.";







            decision.estimatedOverhead = moduleSize;



        }







        /*



         * 2. Normal risk, mobility or latency trigger:



         * Migrate when the estimated migration cost is acceptable.



         */



        else if (currentFeasible



                && (riskTrigger || mobilityTrigger || latencyTrigger)



                && migrationTarget != null



                && migrateCost < keepCost + 0.25) {







            decision = new Decision(



                    "MIGRATE",



                    migrationTarget,



                    keepCost,



                    migrateCost,



                    replicateCost,



                    currentLatency);







            decision.reason =



                    "Migration triggered by predicted risk, mobility "



                    + "or latency. Destination has acceptable estimated cost.";







            decision.estimatedOverhead = moduleSize;



        }







        /*



         * 3. Conditional replication:



         *



         * Replication must be supported by hazard or cascade risk.



         * Its estimated cost must be lower than both keeping and



         * migrating the service.



         *



         * Failure probability alone cannot trigger this action.



         */



        else if (currentFeasible



                && !replicaExists



                && replicationRiskTrigger



                && replicationTarget != null



                && replicateCost < keepCost



                && replicateCost < migrateCost) {







            decision = new Decision(



                    "REPLICATE",



                    replicationTarget,



                    keepCost,



                    migrateCost,



                    replicateCost,



                    currentLatency);







            decision.reason =



                    "Predicted hazard or cascading risk justifies "



                    + "replication, and its estimated cost is lower "



                    + "than keeping or migrating the service.";







            decision.estimatedOverhead = moduleSize;



        }







        /*



         * 4. Normal operation:



         */



        else if (currentFeasible) {







            decision = new Decision(



                    "KEEP",



                    current,



                    keepCost,



                    migrateCost,



                    replicateCost,



                    currentLatency);







            decision.reason =



                    "Current node is feasible. No action provides "



                    + "a sufficiently justified cost benefit.";



        }







        /*



         * 5. No feasible action:



         */



        else {







            decision = new Decision(



                    "NO_FEASIBLE_ACTION",



                    null,



                    keepCost,



                    migrateCost,



                    replicateCost,



                    currentLatency);







            decision.reason =



                    "No feasible migration or replication target exists.";



        }







        decision.currentRisk = currentProfile.currentRisk;



        decision.predictedRisk = currentProfile.predictedRisk;



        decision.neighbouringRisk = currentProfile.neighbouringRisk;



        decision.cascadingRisk = currentProfile.cascadingRisk;



        decision.combinedRisk = currentProfile.combinedRisk;
        decision.mobilityRisk = mobilityRisk;
        decision.timeToImpact = currentProfile.timeToImpact;
        return decision;
    }

    private double clamp(double value) {
        return Math.max(0.0, Math.min(1.0, value));



    }



}
