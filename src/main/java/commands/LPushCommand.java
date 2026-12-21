package commands;

import java.util.LinkedList;
import java.util.List;

import memory.Memory;

public class LPushCommand implements Command {

    Memory memory;

    public LPushCommand(Memory memory) {
        this.memory = memory;
    }

    public int execute(String key, String[] vals) {
        List<String> current = memory.getList(key);
        if (current == null) {
            current = new LinkedList<>();
        }
        for (String v : vals) {
            current.addFirst(v);
        }
        memory.setList(key, current, null); 
        return current.size();
    }
}
