/*=========================================================================
  Program:   OpenIGTLink4J Library
  Language:  java
  
  This software is distributed WITHOUT ANY WARRANTY; without even
  the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
  PURPOSE.  See the above copyright notices for more information.
=========================================================================*/ 
 
package network;

import java.io.IOException;
import java.net.UnknownHostException;

import protocol.MessageParser;

/**
 * Class implementing an abstract client for an OpenIGTLink node
 * 
 * @author Andreas Rothfuss
 *
 */
public abstract class AutoDiscoveryOpenIGTLinkClient extends OpenIGTLinkClient {
	
	/**
	 * Destination constructor
	 * 
	 * @param ipAdress
	 * 		IP-address, the client will try to connect to
	 * @param port
	 * 		port, the client will try to connect to
	 */
	public AutoDiscoveryOpenIGTLinkClient(String ipAdress, int port, 
			MessageParser messageParser) {
		super(ipAdress, port, messageParser);
	}

	/**
	 * to start the client
	 * 
	 * @throws UnknownHostException
	 * 		if the IP address of the host could not be determined
	 * @throws IOException
	 * 		if an I/O error occurs when creating the socket
	 **/
	@Override
	public void start() throws UnknownHostException, IOException {
		client = new Client(ipAdress, port, this, true, messageParser);
	}

	/**
	 * to start the client
	 * 
	 * @param automaticConnectionRetry
     * 		flag indicating whether the client will attempt an automatic
     * 		reconnect after a disconnect
	 * @throws UnknownHostException
	 * 		if the IP address of the host could not be determined
	 * @throws IOException
	 * 		if an I/O error occurs when creating the socket
	 **/
	@Override
	public void start(boolean automaticConnectionRetry) throws UnknownHostException, IOException {
		client = new Client(ipAdress, port, this, automaticConnectionRetry, 
				messageParser);
	}

}