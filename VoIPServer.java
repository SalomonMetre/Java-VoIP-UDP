import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.SourceDataLine;

public class VoIPServer {

    // Standard VoIP Audio Format settings
    // 16000Hz (16kHz) is common for Wideband VoIP. 
    // If your client sends 44100Hz or 8000Hz, change this value.
    private static final float SAMPLE_RATE = 16000.0f;
    private static final int SAMPLE_SIZE_IN_BITS = 16;
    private static final int CHANNELS = 1; // Mono
    private static final boolean SIGNED = true;
    private static final boolean BIG_ENDIAN = true;
    
    // Buffer size for incoming packets. 
    // 1024 bytes is a reasonable chunk for UDP audio transmission.
    private static final int BUFFER_SIZE = 1024;

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java VoIPServer <port>");
            System.exit(1);
        }

        int port = Integer.parseInt(args[0]);
        System.out.println("--- Basic VoIP UDP Server ---");
        System.out.println("Listening on port: " + port);

        DatagramSocket serverSocket = null;
        SourceDataLine speakers = null;

        try {
            // 1. Setup Network (UDP)
            serverSocket = new DatagramSocket(port);
            byte[] receiveData = new byte[BUFFER_SIZE];

            // 2. Setup Audio Output (Speakers)
            AudioFormat format = new AudioFormat(
                SAMPLE_RATE, 
                SAMPLE_SIZE_IN_BITS, 
                CHANNELS, 
                SIGNED, 
                BIG_ENDIAN
            );
            
            DataLine.Info dataLineInfo = new DataLine.Info(SourceDataLine.class, format);
            speakers = (SourceDataLine) AudioSystem.getLine(dataLineInfo);
            speakers.open(format);
            speakers.start();

            System.out.println("Audio system initialized. Waiting for incoming stream...");

            // 3. Main Loop: Receive -> Play
            while (true) {
                DatagramPacket receivePacket = new DatagramPacket(receiveData, receiveData.length);
                
                // Block until a packet is received
                serverSocket.receive(receivePacket);

                // For debugging: Print packet info (optional, can be noisy)
                // System.out.println("Received " + receivePacket.getLength() + " bytes from " + receivePacket.getAddress());

                // Write the received byte data directly to the audio hardware
                speakers.write(receivePacket.getData(), 0, receivePacket.getLength());
            }

        } catch (SocketException e) {
            System.err.println("Socket Error: " + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (speakers != null) {
                speakers.drain();
                speakers.close();
            }
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        }
    }
}
