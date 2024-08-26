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
import java.net.ConnectException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.UnknownHostException;

/**
 *** This class represents an automatically reconnecting client
 * 
 * @author Andreas Rothfuss
 * 
 */
public class SocketConnectionTestRunnable extends MyLoopedRunnable{

	public final String ip;
	public final int port;
	private OIGTLServerAutoDiscoverer caller;
	
	private boolean testSucessfull = false;

	public SocketConnectionTestRunnable(String ip, int port, OIGTLServerAutoDiscoverer 
			caller) {
		super("SocketConnectionTestRunnable");
		this.ip = ip;
		this.port = port;
		this.caller = caller;
	}

	@Override
	protected void update() {				
		Socket socket = null;
		try {
			socket = new Socket();
			socket.connect(new InetSocketAddress(ip, port), 500);
			testSucessfull = true;
			caller.signalPotentialMatch(socket.getInetAddress().toString().substring(1));
			socket.close();
		}
		catch (ConnectException e) {
			logException(ip, e);
		} catch (UnknownHostException e) {
			logException(ip, e);
		} catch (IOException e) {
			logException(ip, e);
		}
		finally {
			alive = false;
		}
	}

	private void logException(String ip, Exception e) {
		log.trace("Could not connect to {}:{}. {}", ip, port, e.getMessage());
	}
	
	public boolean wasTestSucessfull() {
		return testSucessfull;
	}

}
