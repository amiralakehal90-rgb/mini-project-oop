# mini-project-oop
…
package MobileNetwork;
import java.util.Objects;

public abstract class SimCard {
	private final String phoneNumber ;
    private boolean activated;
    
    public SimCard(String phoneNumber, boolean activated) {
        if (phoneNumber == null || phoneNumber.equals("")) {
            this.phoneNumber = "UNKNOWN";
        } else {
            this.phoneNumber = phoneNumber;
        }
        this.activated = activated;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean getActivated() {
        return activated;
    }

    public void setActivated(boolean activated) {
        this.activated = activated;
    }

    public void activate() {
        this.activated = true; //turns the SimCard on
    }

    public void deactivate() {
        this.activated = false;
    }
    
    public abstract boolean canPay(int minutes);

    public abstract double charge(int minutes);
    
    @Override // equals compare the content
    public boolean equals(Object obj) {
        if (this == obj) { // same object in memory, so obviously equal
            return true;
        }
        if (obj == null || !(obj instanceof SimCard)) {
            return false;
        }
        SimCard other = (SimCard) obj; //cast obj to SimCard so Java lets you access other.phoneNumber
        return this.phoneNumber.equals(other.phoneNumber); }
        //actually compare the two phone numbers
        
        
        @Override
        public String toString() {
            return "SimCard [phoneNumber=" + phoneNumber + ", activated=" + activated + "]";
        }
    //so you get a readable text summary of a SimCard instead of a memory address when you print it
    
    
    
    
    } 


    package MobileNetwork;

public class PrepaidSim extends SimCard {
	public static final double TARIFF_PER_MINUTE = 5.0;
    private double credit;
    
    public PrepaidSim(String phoneNumber, boolean activated, double credit) {
        super(phoneNumber, activated);
        setCredit(credit) ;
    }
    
    
    public double getCredit() {
        return credit;
    }

    public void setCredit(double credit) {
        if (credit < 0) {
            this.credit = 0.0;
        } else {
            this.credit = credit;
        }
    }
	
    public void recharge(double amount) {
        if (amount > 0) {
            credit += amount;
        }
    }
    
    @Override
    public boolean canPay(int minutes) {
        if (!getActivated() || minutes <= 0) {
            return false;
        }
        return credit >= minutes * TARIFF_PER_MINUTE; //calculate the call cost 
    }
    
    @Override
    public double charge(int minutes) {
        if (!canPay(minutes)) {
            return 0.0;
        }
        double cost = minutes * TARIFF_PER_MINUTE;
        credit -= cost;
        return cost;
    }

    @Override
    public String toString() {
        return "PrepaidSim [phoneNumber=" + getPhoneNumber()
                + ", activated=" + getActivated()
                + ", credit=" + credit + " DA]";
    }
    
    
    
    

}




package MobileNetwork;

public class PostpaidSim extends SimCard {
	public static final int FREE_MINUTES = 60;
    public static final double TARIFF_PER_MINUTE = 3.0;
    
    private int usedMinutes;
    private double invoice;
    
    public PostpaidSim(String phoneNumber, boolean activated) {
        super(phoneNumber, activated);
        this.usedMinutes = 0;
        this.invoice = 0.0;
    }
    
    public int getUsedMinutes() {
        return usedMinutes;
    }

    public double getInvoice() {
        return invoice;
    }
    
    @Override
    public boolean canPay(int minutes) {
        return getActivated() && minutes > 0;
    }
    
    @Override
    public double charge(int minutes) {
        if (!canPay(minutes)) {
            return 0.0;
        }

        int freeLeft = FREE_MINUTES - usedMinutes;
        if (freeLeft < 0) {
            freeLeft = 0;
        }

        int billableMinutes = minutes - freeLeft; //It calculates how many minutes of the call are not covered by your remaining free minutes
        if (billableMinutes < 0) {
            billableMinutes = 0;
        }

        double cost = billableMinutes * TARIFF_PER_MINUTE;

        usedMinutes = usedMinutes + minutes;
        invoice = invoice + cost;
        return cost;
    }

    @Override
    public String toString() {
        return "PostpaidSim [phoneNumber=" + getPhoneNumber()
                + ", activated=" + getActivated()
                + ", usedMinutes=" + usedMinutes
                + ", invoice=" + invoice + " DA]";
    }


}
