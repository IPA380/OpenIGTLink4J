package network;

public class ServerAdress {
	
	public final String ip;
	public final int port;
	public final boolean isLoopback;
	boolean capabilityConfirmed;
	boolean isOIGTLServer;
	
	String[] capablilities;
	
	public ServerAdress(String matchingIP, int port, boolean isLoopback, 
			boolean capabilityConfirmed) {
		this.ip = matchingIP;
		this.port = port;
		this.isLoopback = isLoopback;
		this.capabilityConfirmed = capabilityConfirmed;
	}
	
	public boolean isCapabilityConfirmed() {
		return capabilityConfirmed;
	}

	public boolean isOIGTLServer() {
		return isOIGTLServer;
	}
	
	@Override
	public String toString() {
		return ip + ":" + port + " Loopback:" + isLoopback + 
				" OIGTL:" + isOIGTLServer + " Capability:" + isCapabilityConfirmed();
	}

}
