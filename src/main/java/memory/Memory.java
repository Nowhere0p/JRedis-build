package memory;
import java.time.Instant;
import  java.util.concurrent.ConcurrentHashMap;

import exceptions.ValueNotFoundException;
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

    public void set(String key,StoreValue value) {
        store.put(key, value);
    }

    public String get(String key) {
        if(!store.containsKey(key)){
            throw new ValueNotFoundException("No value found for the key : " +key);
        }
        StoreValue val = store.get(key); 
        if(val.expiredAt!=null && Instant.now().isAfter(val.expiredAt)){
            store.remove(key);
            return null;
        }
        return val.data;
    }
}

