package memory;
import  java.util.concurrent.ConcurrentHashMap;

import exceptions.ValueNotFoundException;
public class Memory {

    private final ConcurrentHashMap<String, String> store =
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

    public void set(String key, String value) {
        store.put(key, value);
    }

    public String get(String key) {
        if(!store.containsKey(key)){
            throw new ValueNotFoundException("No value found for the key : " +key);
        }
        return store.get(key);
        
    }
}