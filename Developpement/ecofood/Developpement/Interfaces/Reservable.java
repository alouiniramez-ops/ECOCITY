package Interfaces;

public interface Reservable {
	
	 boolean peutEtreReservee(int q);

	    void reserver(int q);

	    void libererQuantite(int q);
}
