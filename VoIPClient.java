import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.TargetDataLine;

public class VoIPClient {

    // MUST match the server's settings exactly for the audio to sound correct
    private static final float SAMPLE_RATE = 16000.0f;
    private static final int SAMPLE_SIZE_IN_BITS = 16;
    private static final int CHANNELS = 1; // Mono
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = true;

    // Buffer size should match server or be smaller. 
    // 1024 bytes is standard for low-latency UDP.
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Usage: java VoIPClient <server_ip> <server_port>");
            System.exit(1);
        }

        String serverIp = args[0];
        int serverPort = Integer.parseInt(args[1]);

        System.out.println("--- Basic VoIP UDP Client ---");
        System.out.println("Sending audio to " + serverIp + ":" + serverPort);

        TargetDataLine microphone = null;
        DatagramSocket clientSocket = null;

        try {
            // 1. Setup Network
            clientSocket = new DatagramSocket();
            InetAddress address = InetAddress.getByName(serverIp);

            // 2. Setup Audio Input (Microphone)
            AudioFormat format = new AudioFormat(
                SAMPLE_RATE, 
                SAMPLE_SIZE_IN_BITS, 
                CHANNELS, 
                SIGNED, 
                BIG_ENDIAN
            );

            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            if (!AudioSystem.isLineSupported(info)) {
                System.out.println("Microphone not supported with current settings.");
                System.exit(0);
            }

            microphone = (TargetDataLine) AudioSystem.getLine(info);
            microphone.open(format);
            microphone.start();

            System.out.println("Microphone open. Capturing and sending... (Press Ctrl+C to stop)");

            byte[] buffer = new byte[BUFFER_SIZE];

            // 3. Main Loop: Capture -> Send
            while (true) {
                // Read data from microphone into buffer
                // This blocks until buffer is full or line closes
                int bytesRead = microphone.read(buffer, 0, buffer.length);

                // Send data packet
                DatagramPacket packet = new DatagramPacket(buffer, bytesRead, address, serverPort);
                clientSocket.send(packet);
            }

        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (microphone != null) {
                microphone.close();
            }
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
        }
    }
}
