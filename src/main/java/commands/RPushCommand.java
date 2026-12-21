package commands;

import java.util.ArrayList;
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
            current = new ArrayList<>();
        }
        for (String v : vals) {
            current.add(v);
        }
        memory.setList(key, current, null); 
        return current.size();
    }
}
