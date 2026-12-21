package commands;

import java.util.List;

import memory.Memory;

public class LRangeCommand implements Command {

    Memory memory;

    public LRangeCommand(Memory memory) {
        this.memory = memory;
    }

    public String[] execute(String key, int start, int end) {
        List<String> list = memory.getList(key);
        if (list == null) {
            return new String[0];
        }
        int size = list.size();

        if (start < 0) {
            start = size + start;
        }
        if (end < 0) {
            end = size + end;
        }

        if (start < 0) {
            start = 0;
        }
        if (end >= size) {
            end = size - 1;
        }

        if (start > end || start >= size || end < 0) {
            return new String[0];
        }
        return list.subList(start, end + 1).toArray(new String[0]);
    }

}
