import java.time.Instant;

public class Task18 {
    interface DatabaseChannel {
        void execute(String statement);
        void release();
    }

    static class PhysicalDbConnection implements DatabaseChannel {
        private boolean open = true;

        @Override
        public void execute(String statement) {
            if (!open) {
                throw new IllegalStateException("Physical connection is closed");
            }
            System.out.println("PhysicalDbConnection executing: " + statement);
        }

        @Override
        public void release() {
            if (open) {
                open = false;
                System.out.println("PhysicalDbConnection: physically closed");
            }
        }
    }

    static class SmartConnectionProxy implements DatabaseChannel {
        private final PhysicalDbConnection physical;
        private int activeReferences = 0;

        public SmartConnectionProxy(PhysicalDbConnection physical) {
            this.physical = physical;
        }

        public SmartConnectionProxy acquire() {
            activeReferences++;
            System.out.println("SmartConnectionProxy: acquired (refs=" + activeReferences + ")");
            return this;
        }

        @Override
        public void execute(String statement) {
            System.out.println("[" + Instant.now() + "] Audit SQL: " + statement);
            physical.execute(statement);
        }

        @Override
        public void release() {
            if (activeReferences > 0) {
                activeReferences--;
                System.out.println("SmartConnectionProxy: released (refs=" + activeReferences + ")");
                if (activeReferences == 0) {
                    physical.release();
                }
            }
        }
    }

    public static void main(String[] args) {
        SmartConnectionProxy proxy = new SmartConnectionProxy(new PhysicalDbConnection());
        proxy.acquire();
        proxy.acquire();
        proxy.execute("SELECT * FROM accounts");
        proxy.release();
        proxy.execute("UPDATE accounts SET active = 1");
        proxy.release();
    }
}
