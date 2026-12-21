 package memory;

    import java.time.Instant;
    import java.util.List;

    public class StoreValue {
        public enum ValueType { STRING, LIST }

        public final ValueType type;
        public final String stringData;   // valid when type == STRING
        public final List<String> listData; // valid when type == LIST
        public final Instant expiredAt;

        public StoreValue(String data, Instant expiredAt) {
            this.type = ValueType.STRING;
            this.stringData = data;
            this.listData = null;
            this.expiredAt = expiredAt;
        }

        public StoreValue(List<String> data, Instant expiredAt) {
            this.type = ValueType.LIST;
            this.stringData = null;
            this.listData = data;
            this.expiredAt = expiredAt;
        }
    }