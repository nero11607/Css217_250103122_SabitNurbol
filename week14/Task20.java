public class Task20 {
    static class AvailabilityResponse {
        final String itemId;
        final int unitsAvailable;

        public AvailabilityResponse(String itemId, int unitsAvailable) {
            this.itemId = itemId;
            this.unitsAvailable = unitsAvailable;
        }

        @Override
        public String toString() {
            return "AvailabilityResponse{itemId='" + itemId + "', unitsAvailable=" + unitsAvailable + "}";
        }
    }

    interface InventoryLookup {
        AvailabilityResponse checkAvailability(String itemId);
    }

    static class SimulatedSocketTransport {
        private int attempt = 0;

        public String sendAndReceive(String payload) {
            attempt++;
            System.out.println("SocketTransport: sending payload=" + payload + " (attempt " + attempt + ")");
            if (attempt == 1) {
                throw new RuntimeException("SocketTimeoutException");
            }
            String itemId = payload.substring(payload.indexOf('=') + 1);
            return "ITEM=" + itemId + ";QTY=17";
        }
    }

    static class RemoteInventoryProxy implements InventoryLookup {
        private final SimulatedSocketTransport transport = new SimulatedSocketTransport();
        private final int maxRetries;

        public RemoteInventoryProxy(int maxRetries) {
            this.maxRetries = maxRetries;
        }

        @Override
        public AvailabilityResponse checkAvailability(String itemId) {
            String requestPayload = "RPC:checkAvailability?itemId=" + itemId;
            RuntimeException lastError = null;
            for (int i = 1; i <= maxRetries; i++) {
                try {
                    String rawResponse = transport.sendAndReceive(requestPayload);
                    return unmarshal(rawResponse);
                } catch (RuntimeException ex) {
                    lastError = ex;
                    System.out.println("RemoteInventoryProxy: retry " + i + " after " + ex.getMessage());
                }
            }
            throw lastError;
        }

        private AvailabilityResponse unmarshal(String rawResponse) {
            String[] parts = rawResponse.split(";");
            String id = parts[0].split("=")[1];
            int qty = Integer.parseInt(parts[1].split("=")[1]);
            return new AvailabilityResponse(id, qty);
        }
    }

    public static void main(String[] args) {
        InventoryLookup lookup = new RemoteInventoryProxy(3);
        AvailabilityResponse response = lookup.checkAvailability("ITEM-77");
        System.out.println("Unmarshaled: " + response);
    }
}
