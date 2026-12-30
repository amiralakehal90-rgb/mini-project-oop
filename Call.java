package mobileNetworkSimulator;


public class Call {

    private Phone caller;
    private Phone receiver;

    private Antenna callerAntenna;
    private Antenna receiverAntenna;

    private int duration;
    private double cost;
    private String endReason;
    private Position[] path;
    private int plannedDuration;
    private int pathIndex;
    private boolean active;

    // Constructor
    public Call(Phone caller, Phone receiver, Antenna callerAntenna, Antenna receiverAntenna,
            int plannedDuration, Position[] path) {
    this.caller = caller;
    this.receiver = receiver;
    this.callerAntenna = callerAntenna;
    this.receiverAntenna = receiverAntenna;
    this.plannedDuration = plannedDuration;
    this.path = path;
    this.pathIndex = 0;
    this.duration = 0;
    this.cost = 0.0;
    this.active = true;
    this.endReason = "In progress";
}

    // Getters
    public Phone getCaller() {
        return caller;
    }

    public Phone getReceiver() {
        return receiver;
    }

    public Antenna getCallerAntenna() {
        return callerAntenna;
    }

    public Antenna getReceiverAntenna() {
        return receiverAntenna;
    }
    
    public Position[] getPath() {
        return path;
    }
    
    public int getPathIndex() {
        return pathIndex;
    }


    public int getPlannedDuration() {
        return plannedDuration;
    }


    public int getDuration() {
        return duration;
    }

    public double getCost() {
        return cost;
    }

    public String getEndReason() {
        return endReason;
    }

    public boolean isActive() {
        return active;
    }

    // Setter
    public void setAntennas(Antenna callerAntenna,
                            Antenna receiverAntenna) {
        this.callerAntenna = callerAntenna;
        this.receiverAntenna = receiverAntenna;
    }

    public void setPathIndex(int pathIndex) {
        this.pathIndex = pathIndex;
    }
    
    public void setDuration(int duration) {
        this.duration = duration;
    }
    public void setCost(double cost) {
        this.cost = cost;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    public void setEndReason(String endReason) {
        this.endReason = endReason;
    }
    
    // ***---Advance the call by one minute (R10)
    public void advanceOneMinute(Network network) {

        if (!active) {
            return;
        }

        if (this.path != null) {
            if (this.pathIndex >= this.path.length) {
                endCall("End of path");
                return;
               }
            Position nextPos = this.path[this.pathIndex];
            this.pathIndex++;
            this.caller.moveTo(nextPos);
           
         // Check if caller is still covered by current antenna
            if (!this.callerAntenna.covers(nextPos)) {
                Antenna newAnt = (network != null) ? network.findAntenna(nextPos) : null;
                if (newAnt != null && newAnt.canAcceptNewCall()) {
                	//  reserve new antenna first, then release old one
                    newAnt.incrementActiveCalls();
                    this.callerAntenna.decrementActiveCalls();
                    this.callerAntenna = newAnt;
                } else
                	endCall("Cut: out of coverage during handover");
                return;
            }
        }
        if (this.path == null) {
            if (!this.caller.getSimCard().canPay(1)) {
                endCall("Ended: caller cannot pay next minute");
                return;
            }
            
            if (this.caller.getBatteryLevel() <= 0 || this.receiver.getBatteryLevel() <= 0) {
                endCall("Ended: battery empty");
                return;
            }
        }

        // R10: At the beginning of each minute, charge caller's SIM for 1 minute and deduct 1% battery from both
        double beforeAmount = 0.0;
        if (this.caller.getSimCard() instanceof PrepaidSim) {
            beforeAmount = ((PrepaidSim) this.caller.getSimCard()).getCredit();
        } else if (this.caller.getSimCard() instanceof PostpaidSim) {
            beforeAmount = ((PostpaidSim) this.caller.getSimCard()).getInvoice();
        }
        this.caller.getSimCard().charge(1);

        if (this.caller.getSimCard() instanceof PrepaidSim) {
            double afterAmount = ((PrepaidSim) this.caller.getSimCard()).getCredit();
            this.cost += (beforeAmount - afterAmount);
        } else if (this.caller.getSimCard() instanceof PostpaidSim) {
            double afterAmount = ((PostpaidSim) this.caller.getSimCard()).getInvoice();
            this.cost += (afterAmount - beforeAmount);
        }
        this.caller.setBatteryLevel(Math.max(0, this.caller.getBatteryLevel() - 1));
        this.receiver.setBatteryLevel(Math.max(0, this.receiver.getBatteryLevel() - 1));
        this.duration++;
        
     // Check if planned duration is finished or battery hit 0%
        if (this.caller.getBatteryLevel() == 0 || this.receiver.getBatteryLevel() == 0) {
            endCall("Ended: battery reached 0%");
            return;
        }

        if (this.path == null && this.duration >= this.plannedDuration) {
            endCall("Completed normally");
            return;
        }

        if (this.path != null && this.pathIndex >= this.path.length) {
            endCall("Completed path");
        }
        }
    
    // End the call
    public void endCall(String reason) {

    	if (!this.active) {
            return;
        }
    	this.active = false;
        this.endReason = reason;
        
        if (this.callerAntenna != null) {
            this.callerAntenna.decrementActiveCalls();
        }
        if (this.receiverAntenna != null) {
            this.receiverAntenna.decrementActiveCalls();
        }
        if (this.caller != null) {
            this.caller.setInCall(false);
        }
        if (this.receiver != null) {
            this.receiver.setInCall(false);
        }	    
    }

    @Override
    public String toString() {
        String callerId = (this.caller != null) ? this.caller.getId() : "none";
        String receiverId = (this.receiver != null) ? this.receiver.getId() : "none";
        String callerAntId = (this.callerAntenna != null) ? this.callerAntenna.getId() : "none";
        String receiverAntId = (this.receiverAntenna != null) ? this.receiverAntenna.getId() : "none";
        String type = (this.path != null) ? "Moving" : "Stationary";

        return "Call[" + type
                + ", caller=" + callerId
                + ", receiver=" + receiverId
                + ", callerAntenna=" + callerAntId
                + ", receiverAntenna=" + receiverAntId
                + ", duration=" + this.duration + " min"
                + ", cost=" + this.cost + " DA"
                + ", active=" + this.active
                + ", endReason=" + this.endReason + "]";
    }}
