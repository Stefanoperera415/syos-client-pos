package org.example.infrastructure.socket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ClientSocketHandler {

    private static final String HOST = "localhost";
    private static final int PORT = 8080;

    private Socket socket;
    private BufferedReader in; //reading from the server
    private PrintWriter out; //sending to server

    private volatile boolean running = true;
    private Thread listenerThread;

    // Queue for command responses (non-broadcast lines) -> safe box where responses are stored from the server.
    private final LinkedBlockingQueue<String> responseQueue = new LinkedBlockingQueue<>();

    // Callback for live broadcasts only
    public interface BroadcastListener {
        void onBroadcast(String message);
    }
    private BroadcastListener broadcastListener;

    public void setBroadcastListener(BroadcastListener listener) {
        this.broadcastListener = listener;
    }

    public boolean connect() {
        try {
            socket = new Socket(HOST, PORT);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            String welcome = in.readLine();
            System.out.println(" Connected to SYOS Server: " + welcome);

            startListenerThread();
            return true;
        } catch (IOException e) {
            System.err.println(" Could not connect: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Single listener thread owns all reads from the socket.
     * - BROADCAST lines go to the broadcastListener callback.
     * - Everything else is a command response → put on responseQueue for sendCommand() to pick up.
     */
    private void startListenerThread() {
        listenerThread = new Thread(() -> {
            try {
                String line;
                while (running && (line = in.readLine()) != null) {
                    line = line.trim();
                    if (line.startsWith("BROADCAST|")) {
                        String message = line.substring(10);
                        System.out.println("LIVE BROADCAST: " + message);
                        if (broadcastListener != null) {
                            broadcastListener.onBroadcast(message);
                        }
                    } else {
                        // else put the responses to responsesQueue
                        responseQueue.put(line);
                    }
                }
            } catch (Exception e) {
                if (running) System.err.println("Listener error: " + e.getMessage());
            }
        });
        listenerThread.setDaemon(true);
        listenerThread.start();
    }

    /**
     * Send a command and wait for the response via the queue.
     * Safe to call from any thread (including SwingWorker background threads).
     */
    public String sendCommand(String command) {
        if (out == null) return "ERROR: Not connected";

        try {
            synchronized (this) {
                out.println(command);
                out.flush();
            }
            // Wait up to 10 seconds for a response
            String response = responseQueue.poll(10, TimeUnit.SECONDS);
            return response != null ? response.trim() : "ERROR: Response timeout";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "ERROR: Interrupted";
        }
    }

    public void disconnect() {
        running = false;
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException ignored) {}
    }
}