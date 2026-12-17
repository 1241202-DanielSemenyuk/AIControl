package eapli.aisafe.infrastructure.logging;

import eapli.aisafe.Application;
import eapli.aisafe.usermanagement.application.RemoteAccessLogPublisher;
import eapli.aisafe.usermanagement.domain.logging.RemoteAccessLogEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UdpRemoteAccessLogger implements RemoteAccessLogPublisher {
    private static final Logger LOGGER = LoggerFactory.getLogger(UdpRemoteAccessLogger.class);
    
    private final String serverIp;
    private final int serverPort;

    public UdpRemoteAccessLogger(String serverIp, int serverPort) {
        this.serverIp = serverIp;
        this.serverPort = serverPort;
        System.out.println("Server IP: " + this.serverIp + ":" + this.serverPort);
    }

    @Override
    public void publish(RemoteAccessLogEvent event) {
        try (DatagramSocket socket = new DatagramSocket()) {
            InetAddress address = InetAddress.getByName(this.serverIp);
            byte[] buf = event.toString().getBytes();
            DatagramPacket packet = new DatagramPacket(buf, buf.length, address, this.serverPort);
            socket.send(packet);
        } catch (Exception e) {
            LOGGER.error("Failed to send remote access log via UDP to {}:{}", this.serverIp, this.serverPort, e);
        }
    }
}
