	package telecom.model;

	public interface Locatable {
	    Position getPosition();

		    default double distanceTo(Locatable other) {
	        return getPosition().distanceTo(other.getPosition());
	    }
	}


