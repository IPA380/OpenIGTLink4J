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

	private int port;
	private ExecutorService threadPool;
	
	private ArrayList<IP> matchingIPs = null;
	private SocketConnectionTestRunnable[] socketTesters;
	private final String[] minimumCapability;
	private boolean allCapabilitiesConfirmed = false;

	public OIGTLServerAutoDiscoverer(int port, String... minimumCapability) {
		super("ClientAutoDiscoverer");
		this.port = port;
		this.minimumCapability = minimumCapability;
	}

	@Override
	protected void update() {
		if (matchingIPs == null) {
			matchingIPs = new ArrayList<IP>();
		    String localAdress = null;
			localAdress = getIPAddress(true);
		    String ipRange = localAdress.substring(0, localAdress.lastIndexOf("."));
		    
		    threadPool = Executors.newFixedThreadPool(255);
		    socketTesters = new SocketConnectionTestRunnable[255];
			
		    try {
				for (int i = 0; i < 255; i++) {
					String ip = ipRange + "." + i;			
					socketTesters[i] = new SocketConnectionTestRunnable(ip, port, this);
					threadPool.execute(socketTesters[i]);
				}
		    } catch (RejectedExecutionException e) {}
		}
		else {
			OpenIGTLinkDiscoveryClient[] clients = new OpenIGTLinkDiscoveryClient[matchingIPs.size()];
			for (int i = 0; i < clients.length; i++) {
				clients[i] = new OpenIGTLinkDiscoveryClient(matchingIPs.get(i).ip, port,
						minimumCapability);
				try {
					clients[i].start();
					while (!clients[i].isConnected()) {
						try {
							TimeUnit.MILLISECONDS.sleep(50);
						} catch (InterruptedException e) {}
					}
					clients[i].sendIfConnected(new GetCapabilityMessage(""));
				} catch (UnknownHostException e1) {
					e1.printStackTrace();
				} catch (IOException e1) {
					e1.printStackTrace();
				}
			}
			for (int i = 0; i < clients.length; i++) {
				while (clients[i].capabilityConfirmed() == null) {
					try {
						TimeUnit.MILLISECONDS.sleep(50);
					} catch (InterruptedException e) {}
				}
				Boolean capabilityConfirmed = clients[i].capabilityConfirmed();
				matchingIPs.get(i).capabilityConfirmed = capabilityConfirmed;
			}
			for (int i = matchingIPs.size()-1; i >= 0; i--) {
				if (!matchingIPs.get(i).capabilityConfirmed) {
					matchingIPs.remove(i);
				}
			}
			allCapabilitiesConfirmed  = true;
			alive = false;
		}
	}

	public void signalPotentialMatch(String matchingIP) {
		this.matchingIPs.add(new IP(matchingIP, false));
		
		try {
			TimeUnit.MILLISECONDS.sleep(1000);
		} catch (InterruptedException e) {}
		if (threadPool != null) {
			threadPool.shutdownNow();
		}
	}

	public String[] getMatchingIPs() {
		if (matchingIPs == null) {
			return new String[0];
		}
		try {
			if (threadPool != null) {
				threadPool.awaitTermination(2, TimeUnit.SECONDS);				
			}
		} catch (InterruptedException e) {}
		String[] retVal = new String[matchingIPs.size()];
		for (int i = 0; i < retVal.length; i++) {
			retVal[i] = matchingIPs.get(i).ip;
		} 
		return retVal;
	}
	
	/**
     * Get IP address from first non-localhost interface
     * @param useIPv4   true=return ipv4, false=return ipv6
     * @return  address or empty string
     */
    public static String getIPAddress(boolean useIPv4) {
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
                                return sAddr;
                        } else {
                            if (!isIPv4) {
                                int delim = sAddr.indexOf('%'); // drop ip6 zone suffix
                                return delim<0 ? sAddr.toUpperCase() : sAddr.substring(0, delim).toUpperCase();
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) { } // for now eat exceptions
        return "";
    }

	public boolean areAllCapabilitiesConfirmed() {
		return allCapabilitiesConfirmed;
	}
}
