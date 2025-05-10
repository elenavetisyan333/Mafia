package src.network;

import java.net.*;
import java.util.Enumeration;

/**
 * Utility class to retrieve the private IPv4 address of the local machine.
 */
public class IPAdress {

    /**
     * Returns the private IPv4 address of the local host.
     * It ignores loopback, virtual, and inactive interfaces.
     *
     * @return A string representing the private IP address (e.g., "192.168.1.2"),
     *         or "127.0.0.1" if no suitable address is found.
     */
    public static String getPrivateIP() {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();

                // Skip loopback, virtual, and inactive interfaces
                if (iface.isLoopback() || !iface.isUp() || iface.isVirtual()) continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr instanceof Inet4Address && !addr.isLoopbackAddress()) {
                        return addr.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            e.printStackTrace();
        }

        // Default to localhost if nothing found
        return "127.0.0.1";
    }
}
