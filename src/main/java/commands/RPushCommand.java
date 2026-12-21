package commands;

import java.util.LinkedList;
import java.util.List;

import memory.Memory;

public class RPushCommand implements Command {

    Memory memory;

    public RPushCommand(Memory memory) {
        this.memory = memory;
    }

    public int execute(String key, String[] vals) {
        List<String> current = memory.getList(key);
        if (current == null) {
            current = new LinkedList<>();
        }
        for (String v : vals) {
            current.addLast(v);
        }
        memory.setList(key, current, null); 
        return current.size();
    }
}
