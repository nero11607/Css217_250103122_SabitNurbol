import java.util.Base64;

public class Task03 {
    interface DataSource {
        void writeData(String payload);
        String readData();
    }

    static class FileDataSource implements DataSource {
        private final String filename;
        private String stored = "";

        public FileDataSource(String filename) {
            this.filename = filename;
        }

        @Override
        public void writeData(String payload) {
            this.stored = payload;
            System.out.println("FileDataSource[" + filename + "] wrote: " + payload);
        }

        @Override
        public String readData() {
            return stored;
        }
    }

    static class EncryptionDecorator implements DataSource {
        private final DataSource wrapped;

        public EncryptionDecorator(DataSource wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void writeData(String payload) {
            String encoded = Base64.getEncoder().encodeToString(payload.getBytes());
            wrapped.writeData(encoded);
        }

        @Override
        public String readData() {
            String raw = wrapped.readData();
            return new String(Base64.getDecoder().decode(raw));
        }
    }

    static class CompressionDecorator implements DataSource {
        private final DataSource wrapped;

        public CompressionDecorator(DataSource wrapped) {
            this.wrapped = wrapped;
        }

        @Override
        public void writeData(String payload) {
            wrapped.writeData("ZIP(" + payload + ")");
        }

        @Override
        public String readData() {
            String raw = wrapped.readData();
            if (raw.startsWith("ZIP(") && raw.endsWith(")")) {
                return raw.substring(4, raw.length() - 1);
            }
            return raw;
        }
    }

    public static void main(String[] args) {
        DataSource pipeline = new CompressionDecorator(new EncryptionDecorator(new FileDataSource("records.dat")));
        String original = "salary_report_2026";
        pipeline.writeData(original);
        String restored = pipeline.readData();
        System.out.println("Restored: " + restored + " | Match=" + original.equals(restored));
    }
}
