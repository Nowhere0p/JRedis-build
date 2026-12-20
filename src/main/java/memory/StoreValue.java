package memory;

import java.time.Instant;

public class StoreValue{

    String data;
    Instant expiredAt;
    public StoreValue(String data,Instant t){
        this.data = data;
        this.expiredAt =t;
    }
    
}
