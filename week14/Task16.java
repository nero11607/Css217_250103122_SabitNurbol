import java.util.HashMap;
import java.util.Map;

public class Task16 {
    enum Role {
        Viewer, Editor, Admin
    }

    interface DocumentRepository {
        String readDoc(String docId);
        void deleteDoc(String docId);
    }

    static class ConfidentialVault implements DocumentRepository {
        private final Map<String, String> docs = new HashMap<>(Map.of(
                "DOC-1", "Q4 Strategic Roadmap",
                "DOC-2", "Payroll Audit 2026"
        ));

        @Override
        public String readDoc(String docId) {
            return docs.getOrDefault(docId, "NOT_FOUND");
        }

        @Override
        public void deleteDoc(String docId) {
            docs.remove(docId);
            System.out.println("ConfidentialVault: deleted " + docId);
        }
    }

    static class RoleAccessProxy implements DocumentRepository {
        private final ConfidentialVault vault;
        private final Role userRole;

        public RoleAccessProxy(ConfidentialVault vault, Role userRole) {
            this.vault = vault;
            this.userRole = userRole;
        }

        @Override
        public String readDoc(String docId) {
            return vault.readDoc(docId);
        }

        @Override
        public void deleteDoc(String docId) {
            if (userRole != Role.Admin) {
                throw new SecurityException("Access violation: role " + userRole + " cannot delete " + docId);
            }
            vault.deleteDoc(docId);
        }
    }

    public static void main(String[] args) {
        ConfidentialVault vault = new ConfidentialVault();
        DocumentRepository viewer = new RoleAccessProxy(vault, Role.Viewer);
        System.out.println("Viewer read: " + viewer.readDoc("DOC-1"));
        try {
            viewer.deleteDoc("DOC-1");
        } catch (SecurityException ex) {
            System.out.println("Blocked: " + ex.getMessage());
        }
        DocumentRepository admin = new RoleAccessProxy(vault, Role.Admin);
        admin.deleteDoc("DOC-1");
    }
}
