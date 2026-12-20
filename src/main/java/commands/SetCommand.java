package commands;

import memory.Memory;
import memory.StoreValue;

public class SetCommand implements Command {
    Memory memory;
    public SetCommand(Memory memory){
        this.memory = memory;
    }

    public void execute(String key, StoreValue value ){
        try {
            memory.set(key, value);
        } catch (Exception e) {
            System.out.println("Error while writing to memory : " + e.getLocalizedMessage()); 
        }
    }
}
