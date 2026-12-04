public class Task11 {
    interface JsonAnalyticsConsumer {
        void consumeJson(String jsonPayload);
    }

    static class XmlStockTicker {
        public String fetchXmlTick() {
            return "<tick><symbol>AAPL</symbol><price>224.50</price></tick>";
        }
    }

    static class XmlFeedAdapter implements JsonAnalyticsConsumer {
        private final XmlStockTicker ticker;

        public XmlFeedAdapter(XmlStockTicker ticker) {
            this.ticker = ticker;
        }

        public String pullAdaptedJson() {
            String xml = ticker.fetchXmlTick();
            String symbol = extractTag(xml, "symbol", "UNKNOWN");
            String price = extractTag(xml, "price", "0.00");
            String volume = extractTag(xml, "volume", "0");
            return "{\"symbol\":\"" + symbol + "\",\"price\":" + price + ",\"volume\":" + volume + "}";
        }

        private String extractTag(String xml, String tag, String fallback) {
            String open = "<" + tag + ">";
            String close = "</" + tag + ">";
            int start = xml.indexOf(open);
            int end = xml.indexOf(close);
            if (start < 0 || end < 0) {
                return fallback;
            }
            return xml.substring(start + open.length(), end);
        }

        @Override
        public void consumeJson(String jsonPayload) {
            System.out.println("JsonAnalyticsConsumer received: " + jsonPayload);
        }
    }

    public static void main(String[] args) {
        XmlFeedAdapter adapter = new XmlFeedAdapter(new XmlStockTicker());
        String json = adapter.pullAdaptedJson();
        adapter.consumeJson(json);
    }
}
