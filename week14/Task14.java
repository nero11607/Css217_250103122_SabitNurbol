import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class Task14 {
    static class DomainEntity {
        final String id;
        final String summary;

        public DomainEntity(String id, String summary) {
            this.id = id;
            this.summary = summary;
        }

        @Override
        public String toString() {
            return "DomainEntity{id='" + id + "', summary='" + summary + "'}";
        }
    }

    static class PageResult {
        final List<DomainEntity> items;
        final String nextCursor;

        public PageResult(List<DomainEntity> items, String nextCursor) {
            this.items = items;
            this.nextCursor = nextCursor;
        }
    }

    interface RepositoryQueryInterface {
        PageResult findByFilters(Map<String, String> predicates, String cursor);
    }

    static class NoSqlDocumentDriver {
        public Map<String, Object> findDocuments(String querySyntax, String pageToken) {
            System.out.println("NoSqlDocumentDriver executing: " + querySyntax + " token=" + pageToken);
            List<Map<String, Object>> docs = List.of(
                    Map.of("_id", "doc-1", "tags", List.of("java", "patterns")),
                    Map.of("_id", "doc-2", "tags", List.of("adapter", "nosql"))
            );
            return Map.of("docs", docs, "next_token", "cursor_page_2");
        }
    }

    static class NoSqlQueryAdapter implements RepositoryQueryInterface {
        private final NoSqlDocumentDriver driver = new NoSqlDocumentDriver();

        @Override
        @SuppressWarnings("unchecked")
        public PageResult findByFilters(Map<String, String> predicates, String cursor) {
            StringBuilder query = new StringBuilder("{");
            boolean first = true;
            for (Map.Entry<String, String> entry : predicates.entrySet()) {
                if (!first) {
                    query.append(",");
                }
                query.append("\"").append(entry.getKey()).append("\":\"").append(entry.getValue()).append("\"");
                first = false;
            }
            query.append("}");
            Map<String, Object> raw = driver.findDocuments(query.toString(), cursor == null ? "START" : cursor);
            List<Map<String, Object>> docs = (List<Map<String, Object>>) raw.get("docs");
            List<DomainEntity> entities = new ArrayList<>();
            for (Map<String, Object> doc : docs) {
                String id = (String) doc.get("_id");
                List<String> tags = (List<String>) doc.get("tags");
                entities.add(new DomainEntity(id, String.join(",", tags)));
            }
            return new PageResult(entities, (String) raw.get("next_token"));
        }
    }

    public static void main(String[] args) {
        RepositoryQueryInterface repo = new NoSqlQueryAdapter();
        PageResult page = repo.findByFilters(Map.of("status", "ACTIVE", "region", "EU"), null);
        System.out.println("Entities: " + page.items + " | nextCursor=" + page.nextCursor);
    }
}
