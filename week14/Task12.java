import java.util.HashMap;
import java.util.Map;

public class Task12 {
    interface BlobStorage {
        void upload(String bucket, String key, byte[] bytes);
        byte[] download(String bucket, String key);
    }

    static class LegacyFtpClient {
        private boolean connected = false;
        private final Map<String, byte[]> files = new HashMap<>();

        public void openSession(String host) {
            connected = true;
            System.out.println("LegacyFtpClient: connected to " + host);
        }

        public void putFile(String remotePath, byte[] data) {
            if (!connected) {
                throw new IllegalStateException("FTP session not open");
            }
            files.put(remotePath, data);
            System.out.println("LegacyFtpClient: stored " + data.length + " bytes at " + remotePath);
        }

        public byte[] getFile(String remotePath) {
            if (!connected) {
                throw new IllegalStateException("FTP session not open");
            }
            return files.getOrDefault(remotePath, new byte[0]);
        }

        public void closeSession() {
            connected = false;
        }
    }

    static class FtpBlobStorageAdapter implements BlobStorage {
        private final LegacyFtpClient ftpClient = new LegacyFtpClient();
        private final String host;

        public FtpBlobStorageAdapter(String host) {
            this.host = host;
        }

        @Override
        public void upload(String bucket, String key, byte[] bytes) {
            ftpClient.openSession(host);
            ftpClient.putFile("/" + bucket + "/" + key, bytes);
            ftpClient.closeSession();
        }

        @Override
        public byte[] download(String bucket, String key) {
            ftpClient.openSession(host);
            byte[] data = ftpClient.getFile("/" + bucket + "/" + key);
            ftpClient.closeSession();
            return data;
        }
    }

    public static void main(String[] args) {
        BlobStorage storage = new FtpBlobStorageAdapter("ftp.archive.local");
        storage.upload("invoices", "2026/inv-01.txt", "PAID".getBytes());
        byte[] downloaded = storage.download("invoices", "2026/inv-01.txt");
        System.out.println("Downloaded content: " + new String(downloaded));
    }
}
