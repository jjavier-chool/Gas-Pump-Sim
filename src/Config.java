// Config.java
import java.util.*;

public class Config {
    private static Map<Integer, Integer> connectorToPort = new HashMap<>();

    static {
        connectorToPort.put(1, 5001); // Screen
        connectorToPort.put(2, 5002); // Card Reader
        connectorToPort.put(3, 5003); // Pump
    }

    public static int getPort(int connector) {
        return connectorToPort.get(connector);
    }
}