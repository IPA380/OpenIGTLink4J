package network;

public class IP {
	
	public final String ip;
	boolean capabilityConfirmed;
	
	public IP(String matchingIP, boolean b) {
		this.ip = matchingIP;
		capabilityConfirmed = b;
	}
}
