import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.net.SimpleSocketServer;

public class LoggingServer {
	
	private static int DEFAULT_PORT = 8080;
	
	public static void main(String[] args) {
		int port = DEFAULT_PORT;
		try {
			if (args != null && args.length > 0) {
				port = new Integer(args[0]).intValue();
			}
		}catch (Exception e) {
		}
		
		LoggerContext lc = (LoggerContext) LoggerFactory.getILoggerFactory();
		SimpleSocketServer server = new SimpleSocketServer(lc, port);
		server.start();
	}

}
