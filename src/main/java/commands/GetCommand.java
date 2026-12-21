package commands;

import memory.Memory;

public class GetCommand implements Command {
    Memory memory;
    public GetCommand(Memory memory){
        this.memory = memory;
    }

    public  String execute(String key){
        return  memory.getString(key);
    }
}
