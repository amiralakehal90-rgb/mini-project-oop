package mobileNetworkSimulator;

public class Phone implements Locatable {

	private String Id;
    private double batteryLevel;
    private Position position;
    private SimCard simCard;
    private Call currentCall;
    private boolean inCall;

    // 2. Constructor
    public Phone(String Id,double batteryLevel, Position position, SimCard simCard) {

    	this.batteryLevel = Math.max(0, Math.min(100, batteryLevel));

    	if (position == null) {
    		System.out.println("Warning: Position is unknown (null)");
    	    this.position = null;
            } else {
            this.position = position;
        }
      
    	this.Id=Id;
        this.simCard = simCard;
        this.currentCall = null;
    }

    // 3. Getters
    public String getId() {
    	return Id;
    }
    
    public double getBatteryLevel() {
        return batteryLevel;
    }

    @Override
    public Position getPosition() {
        return position;
    }
   
    public SimCard getSimCard() {
        return simCard;
    }

    public Call getCurrentCall() {
        return currentCall;
    }

    
    public boolean setBatteryLevel(double level) { 
        if (level < 0 || level > 100) {
        	System.out.println("Warning: battery level is not correct");
            return false; 
            }
        this.batteryLevel = level;
        return true;}
    
   
    public boolean setPosition(Position position) {
        if (position == null) {
            return false; 
            }
        this.position = position;
        return true;
    }

    public void setSimCard(SimCard simCard) {
        this.simCard = simCard;
    }

 // Check whether phone is busy
    public boolean isBusy() {
        return currentCall != null;
    }
    
    public void moveTo(Position newPosition) {
    	if (newPosition == null) {
    		System.out.println("Warning: New position cannot be null");
            return; }

        this.position = newPosition;
    }
    
    public boolean isInCall() {
        return this.inCall;
    }

    public void setInCall(boolean inCall) {
        this.inCall = inCall;
    }
    
    // Charge the battery
    public void charge() {
        batteryLevel = 100;
    }
    // Consume battery
    public void consumeBattery(int amount) {
        if (amount < 0) {
        	System.out.println("Warning: Battery consumption amount cannot be negative");
            return;
        }

        batteryLevel = Math.max(0, batteryLevel - amount);
    }

    //  phone can make a call
    public boolean canCall(Network network) {

        return network.isCovered(this.position)
                && batteryLevel >= 5
                && simCard != null
                && simCard.getActivated()
                && simCard.canPay(1)
                && currentCall == null;
    }

    // phone can receive a call
    public boolean canReceive(Network network) {
    	
            return network.isCovered(this.position)
                    && batteryLevel >= 5
                    && simCard != null
                    && simCard.getActivated()
                    && currentCall == null;
    }

    //Start a stationary call
    public Call startMovingCall(Phone receiver, Network network, int durationMinutes) {
    	if (receiver == null || network == null || durationMinutes <= 0) {
            return null;
        }
    	if (!this.canCall(network) || !receiver.canReceive(network)) {
            return null;
        }
    	
    	Antenna callerAnt = network.findAntenna(this.position);
        Antenna receiverAnt = network.findAntenna(receiver.getPosition());
        if (callerAnt == null || receiverAnt == null) {
            return null;
        }
        callerAnt.incrementActiveCalls();
        receiverAnt.incrementActiveCalls();
        
        this.inCall = true;
        receiver.setInCall(true);
        return new Call(this, receiver, callerAnt, receiverAnt, durationMinutes, null);
        
    }
    
    // startMovingCall
    public Call startMovingCall(Phone receiver, Network network, Position[] path) {
    	if (receiver == null || network == null || path == null || path.length == 0) {
            return null;
        }
    	if (!this.canCall(network) || !receiver.canReceive(network)) {
            return null;
        }
    	Antenna callerAnt = network.findAntenna(this.position);
        Antenna receiverAnt = network.findAntenna(receiver.getPosition());
    
        if (callerAnt == null || receiverAnt == null) {
            return null;
        }
        if (!callerAnt.canAcceptNewCall() ||
                (callerAnt != receiverAnt && !receiverAnt.canAcceptNewCall())) {
                return null;
            }
        callerAnt.incrementActiveCalls();
        receiverAnt.incrementActiveCalls();

        this.inCall = true;
        receiver.setInCall(true);
        
        return new Call(this, receiver, callerAnt, receiverAnt, path.length, path);
    	}
    
    // End current call
    public void endCurrentCall() {
        currentCall = null;
    }
    
    public String getNumber() {
        if (simCard == null) {
            return "no SIM";
        }
        return simCard.getPhoneNumber();
    }

    @Override
    public String toString() {
        return "Phone{" +
                "batteryLevel=" + batteryLevel +
                ", position=" + position +
                ", simCard=" + simCard +
                ", busy=" + isBusy() +
                '}';
    }
}


