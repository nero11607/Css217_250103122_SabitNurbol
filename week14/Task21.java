import java.util.HashMap;
import java.util.Map;

public class Task21 {
    interface ConfigDataset {
        String getValue(String key);
        void setValue(String key, String val);
    }

    static class HeavyConfigStore implements ConfigDataset {
        private final Map<String, String> data;

        public HeavyConfigStore(Map<String, String> initialData) {
            this.data = new HashMap<>(initialData);
        }

        public HeavyConfigStore copy() {
            System.out.println("HeavyConfigStore: cloning dataset on first write mutation");
            return new HeavyConfigStore(this.data);
        }

        @Override
        public String getValue(String key) {
            return data.get(key);
        }

        @Override
        public void setValue(String key, String val) {
            data.put(key, val);
        }
    }

    static class CopyOnWriteProxy implements ConfigDataset {
        private HeavyConfigStore store;
        private boolean ownsCopy;

        public CopyOnWriteProxy(HeavyConfigStore sharedStore) {
            this.store = sharedStore;
            this.ownsCopy = false;
        }

        @Override
        public String getValue(String key) {
            return store.getValue(key);
        }

        @Override
        public void setValue(String key, String val) {
            if (!ownsCopy) {
                store = store.copy();
                ownsCopy = true;
            }
            store.setValue(key, val);
        }
    }

    public static void main(String[] args) {
        HeavyConfigStore shared = new HeavyConfigStore(Map.of("env", "prod", "timeout", "30"));
        ConfigDataset readerProxy = new CopyOnWriteProxy(shared);
        ConfigDataset writerProxy = new CopyOnWriteProxy(shared);

        System.out.println("Reader env=" + readerProxy.getValue("env"));
        System.out.println("Writer env=" + writerProxy.getValue("env"));

        writerProxy.setValue("env", "staging");
        System.out.println("After mutation -> Reader env=" + readerProxy.getValue("env")
                + ", Writer env=" + writerProxy.getValue("env"));
    }
}
