/*=========================================================================
  Program:   OpenIGTLink4J Library
  Language:  java
  
  Copyright (c) Fraunhofer IPA. All rights reserved.
  
  This software is distributed WITHOUT ANY WARRANTY; without even
  the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
  PURPOSE.  See the above copyright notices for more information.
=========================================================================*/ 
 
package network;

import java.io.IOException;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Iterator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.LoggerFactory;

import msg.OpenIGTMessage;
import protocol.MessageHandler;
import protocol.MessageParser;

/**
 *** This class represents a client that implements an
 * {@link OpenITGNode}
 * 
 * @author Andreas Rothfuss
 * 
 */
public class Client extends OpenITGNode {

	/** The {@link ClientThread} */
	protected ClientThread clientThread;
	/** The {@link ExecutorService} to execute the {@link ClientThread} */
    protected ExecutorService threadPool;

    /**
     * Constructor to create a new {@link Client} and start it
     * 
     * @param ip
     * 		the ip the client will connect to
     * @param port
     * 		the port the client will connect to
     * @param messageHandler
     * 		the message handler that will be called to handle new messages
     * @param automaticConnectionRetry
     * 		flag indicating whether the client will attempt an automatic
     * 		reconnect after a disconnect
     **/
	public Client(String ip, int port, MessageHandler messageHandler, boolean automaticConnectionRetry, 
			MessageParser messageParser) throws UnknownHostException, IOException {
		super(messageHandler);
		this.start(ip, port, automaticConnectionRetry, messageParser);
	}

    /**
     * Constructor to create a new {@link Client} with auto discovery and start it
     * 
     * @param port
     * 		the port the client will connect to
     * @param messageHandler
     * 		the message handler that will be called to handle new messages
     * @param automaticConnectionRetry
     * 		flag indicating whether the client will attempt an automatic
     * 		reconnect after a disconnect
     **/
	public Client(int port, MessageHandler messageHandler, boolean automaticConnectionRetry, 
			MessageParser messageParser) throws UnknownHostException, IOException {
		super(messageHandler);
		
		String[] matchingIPs = autodiscover(port);

		this.start(matchingIPs[0], port, automaticConnectionRetry, messageParser);
	}

    /**
     * Constructor to create a new {@link Client} with auto discovery and start it
     * 
     * @param port
     * 		the port the client will connect to
     * @param messageHandler
     * 		the message handler that will be called to handle new messages
     * @param automaticConnectionRetry
     * 		flag indicating whether the client will attempt an automatic
     * 		reconnect after a disconnect
     **/
	public static String[] autodiscover(int port, String... minimumCapability) throws UnknownHostException, IOException {
		long start = System.currentTimeMillis();
		OIGTLServerAutoDiscoverer autodiscover = new OIGTLServerAutoDiscoverer(port, minimumCapability);
		ExecutorService threadPool = Executors.newFixedThreadPool(1);
		threadPool.execute(autodiscover);
		while (!autodiscover.areAllCapabilitiesConfirmed()) {
			try {
				TimeUnit.MILLISECONDS.sleep(10);
			} catch (InterruptedException e) {}			
		}
		String[] matchingIPs = autodiscover.getMatchingIPs();
		
		for (int i = 0; i < matchingIPs.length; i++) {
			LoggerFactory.getLogger("Client").info(
					"Found IP: {} in {} ms.", matchingIPs[i], System.currentTimeMillis() - start);			
		}

		return matchingIPs;
	}


	/**
	 * to start the client
	 * 
	 * @param automaticConnectionRetry
     * 		flag indicating weather the client will attempt an automatic
     * 		reconnect after a disconnect
	 * @throws UnknownHostException
	 * 		if the IP address of the host could not be determined
	 * @throws IOException
	 * 		if an I/O error occurs when creating the socket
	 **/
	protected void start(String ip, int port, boolean automaticConnectionRetry, 
			MessageParser messageParser) throws UnknownHostException, IOException {
		if (clientThread == null) {
			clientThread = new ClientThread(this, ip, port, automaticConnectionRetry, messageParser);
		}
		if (!clientThread.isConnected()){
//			clientThread.update();
			threadPool = Executors.newFixedThreadPool(1);
			threadPool.execute(clientThread);
		}
		else{
			log.warn("ClientThread is already running");
		}
	}
	
	/**
	 * to stop the client
	 **/
	public void stop() {
		clientThread.stop();
		if (threadPool != null)
			threadPool.shutdown();
	}

	/**
	 * to send a message
	 * 
	 * @param message
	 * 		the message to be sent
	 * @throws IOException
	 * 		if the client is not connected
	 */
	public void send(OpenIGTMessage message) throws IOException {
		clientThread.send(message);
	}

	@Override
	public boolean isConnected() {
		return clientThread != null && clientThread.isConnected();
	}
	
	public String getConnectedAdress() {
		return clientThread.getConnectedAdress();
	}

	@Override
	public boolean isRunning() {
		return clientThread.isAlive();
	}

}
