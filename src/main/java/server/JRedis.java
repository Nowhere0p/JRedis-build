package server;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.HashMap;
import java.util.Scanner;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import commands.Command;
import commands.GetCommand;
import commands.SetCommand;
import exceptions.InternalServerErrorException;
import exceptions.ValueNotFoundException;
import memory.Memory;
import response.Response;

public class JRedis {
    private final int THREADPOOL = 10;
    private  Memory  serverMemory;
    HashMap<String,Command> commandRegistory;
    public void startServer() {
        
        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        int port = 6379;
        ExecutorService executorService = Executors.newFixedThreadPool(THREADPOOL);
        serverMemory = Memory.getInstance();
        commandRegistory =new HashMap<>();
        setupCommandRegistory();
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
            while (true) {
                clientSocket = serverSocket.accept();
                var finalSocket = clientSocket;

                Runnable task = () -> {
                    try {
                        handleClients(finalSocket);
                    } catch (IOException ex) {
                        System.err.println("error handling client");
                    }
                };
                executorService.submit(task);
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) {
                    clientSocket.close();
                }
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
            executorService.shutdown();
        }
    }


    private  void handleClients(Socket clientSocket) throws IOException {
        var inpStream = clientSocket.getInputStream();
        var optStream = clientSocket.getOutputStream();
        var writer = new BufferedOutputStream(optStream);
        var reader = new Scanner(inpStream);
        while (reader.hasNextLine()) {
            String[] args = reader.nextLine().split(" ");
            int n = args.length;
            switch (args[0]) {
                case "PING" ->
                    writer.write("+PONG\r\n".getBytes());
                case "ECHO" -> {
                    reader.nextLine();
                    String message = reader.nextLine();
                    writer.write((Response.createBullkStringResposne(message).getBytes()));
                }
                case "SET" -> {
                    if(n<3){
                      throw  new InternalServerErrorException("need more input");  
                    }
                    SetCommand setCmd = (SetCommand)commandRegistory.get("set");
                    setCmd.execute(args[1], args[2]);
                    writer.write(Response.createBullkStringResposne("OK").getBytes());
                }
                case "GET" -> {
                    if(n<2){
                        throw  new InternalServerErrorException("need more input");  

                    }
                    GetCommand getCmd = (GetCommand)commandRegistory.get("get");
                    try{
                        String res = getCmd.execute(args[1]);
                        writer.write(Response.createBullkStringResposne(res).getBytes());

                    }catch(ValueNotFoundException e){
                        writer.write(Response.createBullkStringResposne(null).getBytes());
                    }

                }
                
            default ->
                    throw new InternalServerErrorException("Failed To Understand Message :(");
            }
            writer.flush();
        }
    }

    private void setupCommandRegistory(){
        commandRegistory.put("set",new SetCommand(serverMemory));
        commandRegistory.put("get",new GetCommand(serverMemory));
    }

}
