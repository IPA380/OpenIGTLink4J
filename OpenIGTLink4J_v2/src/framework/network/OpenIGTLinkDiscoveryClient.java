package network;

import java.util.ArrayList;

import msg.OpenIGTMessage;
import msg.capability.CapabilityMessage;
import protocol.MessageParser;

public class OpenIGTLinkDiscoveryClient extends OpenIGTLinkClient {

	private String[] minimumCapability;
	private boolean[] capabilityFounds;
	private String[] capabilities;

	public OpenIGTLinkDiscoveryClient(String ipAdress, int port, 
			String... minimumCapability) {
		super(ipAdress, port, new MessageParser(false));
		this.minimumCapability = minimumCapability;
	}
	
	@Override
	public void messageReceived(OpenIGTMessage message) {
		log.debug("Message received: " + message.toString());
		
		/* check message data type and do something with the message */
		if (message instanceof CapabilityMessage) {
			/* store the last last received transform */
			CapabilityMessage capaMsg = (CapabilityMessage)message;
			ArrayList<String> capas = capaMsg.GetCapabilityList();
			if (capas != null) {
				capabilities = capaMsg.getCapabilities();
				capabilityFounds = new boolean[minimumCapability.length];
				for (int i = 0; i < minimumCapability.length; i++) {
					for (String capa : capas) {
						if (minimumCapability[i].equals(capa)) {
							capabilityFounds[i] = true;
						}
					}
				}
			}
		}
	}
	
	public Boolean capabilityConfirmed() {
		if (capabilityFounds == null) {
			return null;
		}
		boolean retVal = false;
		for (int i = 0; i < capabilityFounds.length; i++) {
			retVal = retVal | capabilityFounds[i];
		}
		return retVal;
	}
	
	public boolean[] capabilitiesConfirmed() {
		return capabilityFounds;
	}
	
	public String[] getCapabilities() {
		return capabilities;
	}
	
	@Override
	public String[] getCapability() {
		return new String[] {
			CapabilityMessage.DATA_TYPE,
		};
	}

}
