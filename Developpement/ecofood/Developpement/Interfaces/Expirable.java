package Interfaces;

import java.time.LocalDateTime;

public interface Expirable {
	
	LocalDateTime getDateLimite();
	
	 default boolean estExpiree() {
	        LocalDateTime dateLimite = getDateLimite();
	        return dateLimite != null && !LocalDateTime.now().isBefore(dateLimite);
	    }


}
