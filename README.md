# Simple Java UDP VoIP

A lightweight, open-source Voice over IP (VoIP) application implemented in pure Java. It uses **UDP** for low-latency audio transmission and the standard `javax.sound` library for capturing and playback.

## 📖 Overview

This project demonstrates the fundamentals of real-time audio streaming over a network. It is designed as two separate components:

1.  **VoIPServer:** Listens on a specific port and plays incoming audio to the speakers.
2.  **VoIPClient:** Captures audio from the microphone and streams it to a target IP and Port.

**Note:** Because UDP is connectionless and the code is split into a distinct Sender (Client) and Receiver (Server), **you must run both programs on both machines** to establish a full two-way conversation.

## 🚀 Features

  * **Low Latency:** Uses `DatagramSocket` (UDP) to minimize delay.
  * **Standard Quality:** Configured for 16kHz, 16-bit Mono (Wideband VoIP standard).
  * **Zero Dependencies:** Runs on standard Java (JDK 8+) without external libraries.
  * **Real-time:** Direct buffer stream from Microphone to Network to Speakers.

-----

## 🛠 Prerequisites

  * **Java Development Kit (JDK):** Version 8 or higher.
  * **Hardware:** A microphone and speakers/headphones on each machine.
  * **Network:** Two computers connected to the same Local Area Network (LAN).
      * *You can test on a single machine using `localhost`, but be careful of audio feedback loops\!*

-----

## 📦 Installation & Compilation

1.  Download `VoIPServer.java` and `VoIPClient.java` into the same folder.
2.  Open your terminal/command prompt in that folder.
3.  Compile the source code:

<!-- end list -->

```bash
javac VoIPServer.java VoIPClient.java
```

-----

## 📞 How to Use (2-Way Communication)

To have a conversation between **User A** (IP: `192.168.1.10`) and **User B** (IP: `192.168.1.20`), both users must run a Server (to hear) and a Client (to speak).

### Step 1: Start the Receivers (Servers)

Both users act as "Receivers" first so they are ready to play audio.

  * **User A** runs:
    ```bash
    java VoIPServer 5000
    ```
  * **User B** runs:
    ```bash
    java VoIPServer 5000
    ```
    *(Note: You can use any available port, but 5000 is used here as an example).*

### Step 2: Start the Transmitters (Clients)

Now, connect the microphones to the *other* person's machine.

  * **User A** (Sending to User B) opens a **new** terminal and runs:
    ```bash
    java VoIPClient 192.168.1.20 5000
    ```
  * **User B** (Sending to User A) opens a **new** terminal and runs:
    ```bash
    java VoIPClient 192.168.1.10 5000
    ```

### Visual Diagram

```text
      [ MACHINE A ]                           [ MACHINE B ]
      (192.168.1.10)                          (192.168.1.20)

   Microphone (Client)  ------------------->  Speakers (Server)
      Running on A      (Stream port 5000)      Running on B

    Speakers (Server)   <-------------------  Microphone (Client)
      Running on A      (Stream port 5000)      Running on B
```

-----

## ⚙️ Configuration

You can tweak the audio quality by editing the constants at the top of both `.java` files. **Ensure both Client and Server have identical settings.**

```java
// Standard Wideband VoIP (current)
private static final float SAMPLE_RATE = 16000.0f; 

// CD Quality (High bandwidth usage)
// private static final float SAMPLE_RATE = 44100.0f; 

// Old Telephone Quality (Low bandwidth usage)
// private static final float SAMPLE_RATE = 8000.0f; 
```

-----

## ⚠️ Troubleshooting & Tips

1.  **Firewall Blocking:**

      * If you see the client sending but hear no sound, your OS Firewall (Windows Defender, etc.) is likely blocking incoming UDP packets on the Server. Allow Java to access public/private networks.

2.  **Feedback Loops (Loud Screeching):**

      * Since this simple code does not have Acoustic Echo Cancellation (AEC), if your microphone picks up the sound from your speakers, it might create a sort of feedback loop.
      * **Solution:** Both users are advised to wear **headphones**.

3.  **SocketException:**

      * If you get a "Address already in use" error, ensure you aren't trying to run two Servers on the same port on the same machine.

4.  **Choppy Audio:**

      * This uses UDP, which does not guarantee packet delivery. If the network is congested, audio artifacts are expected. You can try increasing the `BUFFER_SIZE` in the code (e.g., to `2048`), though this will slightly increase latency.

-----

## 📝 License

This project is open-source. Feel free to modify and use it for educational purposes.
