
import org.example.infrastructure.socket.ClientSocketHandler;
import org.example.infrastructure.socket.SocketPosGateway;

import java.util.Random;

public class StressTestClient {

    public static void main(String[] args) {
        String mode = args.length > 0 ? args[0].toLowerCase() : "mixed";

        System.out.println("🚀 SYOS Stress Test Client started - Mode: " + mode.toUpperCase());
        System.out.println("Sending 300 rapid requests...");

        ClientSocketHandler handler = new ClientSocketHandler();
        SocketPosGateway gateway = new SocketPosGateway(handler);

        if (!gateway.connect()) {
            System.err.println("❌ Failed to connect to server");
            return;
        }

        Random random = new Random();
        long startTime = System.currentTimeMillis();
        int success = 0;

        for (int i = 1; i <= 300; i++) {
            String response = "";
            try {
                switch (mode) {
                    case "discount":
                        response = gateway.sendCommand("GET_GLOBAL_DISCOUNT");
                        break;
                    case "stock":
                        response = gateway.restockShelf("RAMEN001", String.valueOf(5 + random.nextInt(15)));
                        break;
                    default: // mixed
                        if (i % 3 == 0) {
                            response = gateway.sendCommand("GET_GLOBAL_DISCOUNT");
                        } else if (i % 5 == 0) {
                            response = gateway.receiveStock("MILK001", "2026-05-01", "2027-12-31", String.valueOf(10));
                        } else {
                            response = gateway.restockShelf("PIZZA001", String.valueOf(3 + random.nextInt(12)));
                        }
                        break;
                }

                if (response != null && !response.startsWith("ERROR") && !response.startsWith("TIMEOUT")) {
                    success++;
                }

                System.out.printf("[%3d] %s → %s%n", i, mode.toUpperCase(), response);

                //simulate for real world result.
                Thread.sleep(3 + random.nextInt(12));

            } catch (Exception e) {
                System.err.println("Error on request " + i + ": " + e.getMessage());
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        System.out.println("\n✅ STRESS TEST FINISHED!");
        System.out.println("Total requests: 300");
        System.out.println("Successful: " + success);
        System.out.println("Duration: " + duration + " ms");
        System.out.println("Average: " + (300.0 * 1000 / duration) + " requests/second");

        gateway.disconnect();
    }
}