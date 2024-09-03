/*=========================================================================
  Program:   OpenIGTLink4J Library
  Language:  java
  
  This software is distributed WITHOUT ANY WARRANTY; without even
  the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
  PURPOSE.  See the above copyright notices for more information.
=========================================================================*/ 
 
package network;

import java.io.IOException;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.TimeUnit;

import msg.capability.GetCapabilityMessage;

/**
 *** This class represents an automatically reconnecting client
 * 
 * @author Andreas Rothfuss
 * 
 */
public class OIGTLServerAutoDiscoverer extends MyLoopedRunnable{

	private static final int CAPABILITY_CONFIRMATION_TIMEOUT = 2000;
	private int port;
	private ExecutorService threadPool;
	
	private ArrayList<ServerAdress> serverAdresses = null;
	private SocketConnectionTestRunnable[] socketTesters;
	private final String[] minimumCapability;
	private boolean allCapabilitiesConfirmed = false;
	private String[] localAdress;

	public OIGTLServerAutoDiscoverer(int port, String... minimumCapability) {
		super("ClientAutoDiscoverer");
		this.port = port;
		this.minimumCapability = minimumCapability;
	}

	@Override
	protected void update() {
		/** initial round, test for open sockets at port */
		if (serverAdresses == null) {
			serverAdresses = new ArrayList<ServerAdress>();
		    localAdress = null;
			localAdress = getIPAddress(true);
		    String ipRange = localAdress[0].substring(0, localAdress[0].lastIndexOf("."));
		    
		    threadPool = Executors.newFixedThreadPool(255);
		    socketTesters = new SocketConnectionTestRunnable[255];
			
		    try {
				for (int i = 0; i < 255; i++) {
					String ip = ipRange + "." + i;			
					socketTesters[i] = new SocketConnectionTestRunnable(ip, port, this);
					threadPool.execute(socketTesters[i]);
				}
		    } catch (RejectedExecutionException e) {}
		    
			try {
				if (threadPool != null) {
					threadPool.awaitTermination(2, TimeUnit.SECONDS);				
				}
			} catch (InterruptedException e) {}
		}
		/** second round, connect OIGTL clients to verify capability */
		else {
			/** connect the OIGTL clients and send GetCapability message */
			OpenIGTLinkDiscoveryClient[] clients = new OpenIGTLinkDiscoveryClient[serverAdresses.size()];
			for (int i = 0; i < clients.length; i++) {
				clients[i] = new OpenIGTLinkDiscoveryClient(serverAdresses.get(i).ip, port,
						minimumCapability);
				try {
					clients[i].start();
					while (!clients[i].isConnected()) {
						try {
							TimeUnit.MILLISECONDS.sleep(50);
						} catch (InterruptedException e) {}
					}
					clients[i].sendIfConnected(new GetCapabilityMessage(""));
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
			/** wait for capability confirmed flag to be set */
			for (int i = 0; i < clients.length; i++) {
				long startTime = System.currentTimeMillis();
				while (clients[i].capabilityConfirmed() == null && 
						getTimeSince(startTime) < CAPABILITY_CONFIRMATION_TIMEOUT) {
					try {
						TimeUnit.MILLISECONDS.sleep(50);
					} catch (InterruptedException e) {}
				}
				ServerAdress serverAdress = serverAdresses.get(i);
				if (getTimeSince(startTime) < CAPABILITY_CONFIRMATION_TIMEOUT) {
					Boolean capabilityConfirmed = clients[i].capabilityConfirmed();
					serverAdress.isOIGTLServer = true;
					serverAdress.capabilityConfirmed = capabilityConfirmed;
					serverAdress.capablilities = clients[i].getCapabilities();
				}
				else {
					serverAdress.isOIGTLServer = false;
					serverAdress.capabilityConfirmed = false;
				}
			}
			for (int i = serverAdresses.size()-1; i >= 0; i--) {
				if (!serverAdresses.get(i).capabilityConfirmed) {
					serverAdresses.remove(i);
				}
				clients[i].stop();
			}
			allCapabilitiesConfirmed  = true;
			alive = false;
		}
	}

	private long getTimeSince(long startTime) {
		return System.currentTimeMillis() - startTime;
	}

	public void signalPotentialMatch(String matchingIP) {
		boolean isLoopback = false;
		for (int i = 0; i < localAdress.length; i++) {
			isLoopback = isLoopback | matchingIP.equals(localAdress[i]);
		}
		this.serverAdresses.add(new ServerAdress(matchingIP, port, isLoopback, false));
		
		try {
			TimeUnit.MILLISECONDS.sleep(1000);
		} catch (InterruptedException e) {}
		if (threadPool != null) {
			threadPool.shutdownNow();
		}
	}

	public ServerAdress[] getMatchingIPs() {
		if (serverAdresses == null) {
			return new ServerAdress[0];
		}
		try {
			if (threadPool != null) {
				threadPool.awaitTermination(2, TimeUnit.SECONDS);				
			}
		} catch (InterruptedException e) {}
		ServerAdress[] retVal = new ServerAdress[serverAdresses.size()];
		for (int i = 0; i < retVal.length; i++) {
			retVal[i] = serverAdresses.get(i);
		} 
		return retVal;
	}
	
	/**
     * Get IP address from first non-localhost interface
     * @param useIPv4   true=return ipv4, false=return ipv6
     * @return  address or empty string
     */
    public static String[] getIPAddress(boolean useIPv4) {
    	ArrayList<String> retVal = new ArrayList<String>();
        try {
            List<NetworkInterface> interfaces = Collections.list(NetworkInterface.getNetworkInterfaces());
            for (NetworkInterface intf : interfaces) {
                List<InetAddress> addrs = Collections.list(intf.getInetAddresses());
                for (InetAddress addr : addrs) {
                    if (!addr.isLoopbackAddress()) {
                        String sAddr = addr.getHostAddress();
                        //boolean isIPv4 = InetAddressUtils.isIPv4Address(sAddr);
                        boolean isIPv4 = sAddr.indexOf(':')<0;

                        if (useIPv4) {
                            if (isIPv4) 
                                retVal.add(sAddr);
                        } else {
                            if (!isIPv4) {
                                int delim = sAddr.indexOf('%'); // drop ip6 zone suffix
                                String address = delim<0 ? sAddr.toUpperCase() : sAddr.substring(0, delim).toUpperCase();
                                retVal.add(address);
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) { } // for now eat exceptions
        return retVal.toArray(new String[retVal.size()]);
    }

	public boolean areAllCapabilitiesConfirmed() {
		return allCapabilitiesConfirmed;
	}
}
