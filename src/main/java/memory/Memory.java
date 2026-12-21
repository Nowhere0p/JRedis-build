package memory;
import java.time.Instant;
import java.util.List;
import  java.util.concurrent.ConcurrentHashMap;

import exceptions.WrongTypeException;
import memory.StoreValue.ValueType;
public class Memory {

    private final ConcurrentHashMap<String, StoreValue> store =
            new ConcurrentHashMap<>();

    private Memory() {
        // Private constructor prevents external instantiation
    }

    private static class Holder {
        private static final Memory INSTANCE = new Memory();
    }

    public static Memory getInstance() {
        return Holder.INSTANCE;
    }

    
    public String getString(String key) {
        StoreValue v = store.get(key);
        if (v == null) return null;
        if (isExpired(v)) { store.remove(key); return null; }
        if (v.type != ValueType.STRING) throw new WrongTypeException("WRONGTYPE");
        return v.stringData;
    }

    public void set(String key, StoreValue value) {
        store.put(key, value);
    }

    public List<String> getList(String key) {
        StoreValue v = store.get(key);
        if (v == null) return null;          
        if (isExpired(v)) { store.remove(key); return null; }
        if (v.type != ValueType.LIST) throw new WrongTypeException("WRONGTYPE");
        return v.listData;
    }

    public void setList(String key, List<String> list, Instant expiredAt) {
        store.put(key, new StoreValue(list, expiredAt));
    }

    private boolean isExpired(StoreValue v) {
        return v.expiredAt != null && Instant.now().isAfter(v.expiredAt);
    }
}

