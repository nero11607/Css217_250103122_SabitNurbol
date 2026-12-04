import java.util.HashMap;
import java.util.Map;

public class Task13 {
    interface ModernInventoryService {
        void updateStockJson(String sku, int quantity);
        int getStock(String sku);
    }

    interface LegacyErpSystem {
        void writeFixedWidthRecord(String fixedRecord);
        String readFixedWidthRecord(String sku);
    }

    static class BidirectionalInventoryAdapter implements ModernInventoryService, LegacyErpSystem {
        private final Map<String, Integer> modernStore = new HashMap<>();
        private final Map<String, String> erpStore = new HashMap<>();
        private boolean syncing = false;

        @Override
        public void updateStockJson(String sku, int quantity) {
            modernStore.put(sku, quantity);
            System.out.println("ModernCRM updated: {\"sku\":\"" + sku + "\",\"qty\":" + quantity + "}");
            if (!syncing) {
                syncing = true;
                try {
                    String record = String.format("%-10s%05d", sku, quantity);
                    writeFixedWidthRecord(record);
                } finally {
                    syncing = false;
                }
            }
        }

        @Override
        public int getStock(String sku) {
            return modernStore.getOrDefault(sku, 0);
        }

        @Override
        public void writeFixedWidthRecord(String fixedRecord) {
            String sku = fixedRecord.substring(0, 10).trim();
            int qty = Integer.parseInt(fixedRecord.substring(10).trim());
            erpStore.put(sku, fixedRecord);
            System.out.println("LegacyERP updated: [" + fixedRecord + "]");
            if (!syncing) {
                syncing = true;
                try {
                    updateStockJson(sku, qty);
                } finally {
                    syncing = false;
                }
            }
        }

        @Override
        public String readFixedWidthRecord(String sku) {
            return erpStore.getOrDefault(sku, String.format("%-10s%05d", sku, 0));
        }
    }

    public static void main(String[] args) {
        BidirectionalInventoryAdapter adapter = new BidirectionalInventoryAdapter();
        adapter.updateStockJson("SKU-100", 42);
        adapter.writeFixedWidthRecord("SKU-200   00015");
        System.out.println("CRM SKU-200=" + adapter.getStock("SKU-200"));
        System.out.println("ERP SKU-100=[" + adapter.readFixedWidthRecord("SKU-100") + "]");
    }
}
