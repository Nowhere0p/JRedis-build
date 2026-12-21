package server;

import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import commands.Command;
import commands.GetCommand;
import commands.LPushCommand;
import commands.LRangeCommand;
import commands.RPushCommand;
import commands.SetCommand;
import exceptions.ValueNotFoundException;
import exceptions.WrongTypeException;
import memory.Memory;
import memory.StoreValue;
import response.Response;

public class JRedis {

    private final int THREADPOOL = 10;
    private Memory serverMemory;
    HashMap<String, Command> commandRegistory;

    public void startServer() {

        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        int port = 6379;
        ExecutorService executorService = Executors.newFixedThreadPool(THREADPOOL);
        serverMemory = Memory.getInstance();
        commandRegistory = new HashMap<>();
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

    private void handleClients(Socket clientSocket) throws IOException {
        var inpStream = clientSocket.getInputStream();
        var optStream = clientSocket.getOutputStream();
        var writer = new BufferedOutputStream(optStream);
        try {
            while (true) {
                String[] args = readCommand(inpStream);
                if (args == null) {
                    break; // client closed the connection
                }
                executeCommand(args, writer);
                writer.flush();
            }
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
        }
    }

    private String[] readCommand(InputStream in) throws IOException {
        String header = readLine(in);
        if (header == null) {
            return null;
        }
        if (!header.startsWith("*")) {
            String trimmed = header.trim();
            return trimmed.isEmpty() ? new String[0] : trimmed.split(" ");
        }
        int count = Integer.parseInt(header.substring(1).trim());
        String[] args = new String[count];
        for (int i = 0; i < count; i++) {
            String lengthLine = readLine(in);
            if (lengthLine == null || !lengthLine.startsWith("$")) {
                throw new IOException("malformed RESP2 command");
            }
            int length = Integer.parseInt(lengthLine.substring(1).trim());
            byte[] payload = new byte[length];
            readFully(in, payload);
            readFully(in, new byte[2]); // trailing CRLF
            args[i] = new String(payload, StandardCharsets.UTF_8);
        }
        return args;
    }

    /**
     * Reads a CRLF-terminated line (without the CRLF). Returns null on EOF.
     */
    private String readLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) != -1) {
            if (c == '\n') {
                int end = sb.length();
                if (end > 0 && sb.charAt(end - 1) == '\r') {
                    sb.setLength(end - 1);
                }
                return sb.toString();
            }
            sb.append((char) c);
        }
        return sb.length() == 0 ? null : sb.toString();
    }

    private void readFully(InputStream in, byte[] buffer) throws IOException {
        int offset = 0;
        while (offset < buffer.length) {
            int read = in.read(buffer, offset, buffer.length - offset);
            if (read == -1) {
                throw new IOException("unexpected end of stream");
            }
            offset += read;
        }
    }

    private void executeCommand(String[] args, BufferedOutputStream writer) throws IOException {
        int n = args.length;
        if (n == 0) {
            return;
        }
        switch (args[0]) {
            case "PING" ->
                writer.write("+PONG\r\n".getBytes());
            case "ECHO" -> {
                if (n < 2) {
                    writer.write("-ERR wrong number of arguments for 'echo' command\r\n".getBytes());
                    return;
                }
                String message = String.join(" ", Arrays.copyOfRange(args, 1, n));
                writer.write(Response.createBulkStringResponse(message).getBytes());
            }
            case "SET" -> {
                if (n < 3) {
                    writer.write("-ERR wrong number of arguments for 'set' command\r\n".getBytes());
                    return;
                }
                Instant expiredAt = null;
                if (n > 3) {
                    switch (args[3]) {
                        case "EX" ->
                            expiredAt = Instant.now().plusSeconds(Long.parseLong(args[4]));
                        case "PX" ->
                            expiredAt = Instant.now().plusMillis(Long.parseLong(args[4]));
                    }

                }
                SetCommand setCmd = (SetCommand) commandRegistory.get("set");
                setCmd.execute(args[1], new StoreValue(args[2], expiredAt));
                writer.write(Response.createSimpleStringResponse("OK").getBytes());
            }
            case "GET" -> {
                if (n < 2) {
                    writer.write("-ERR wrong number of arguments for 'get' command\r\n".getBytes());
                    return;
                }
                GetCommand getCmd = (GetCommand) commandRegistory.get("get");
                try {
                    String res = getCmd.execute(args[1]);
                    writer.write(Response.createBulkStringResponse(res).getBytes());
                } catch (ValueNotFoundException e) {
                    System.err.println("error: key-value not found");
                    writer.write(Response.createBulkStringResponse(null).getBytes());
                } catch (WrongTypeException e) {
                    writer.write("-WRONGTYPE Operation against a key holding the wrong kind of value\r\n".getBytes());
                }
            }
            case "RPUSH" -> {
                if (n < 3) {
                    writer.write("-ERR wrong number of arguments for 'rpush' command\r\n".getBytes());
                    return;
                }
                RPushCommand cmd = (RPushCommand) commandRegistory.get("rpush");
                try {
                    int len = cmd.execute(args[1], Arrays.copyOfRange(args, 2, n));
                    writer.write(Response.createIntegerResponse(len).getBytes());
                } catch (WrongTypeException e) {
                    writer.write("-WRONGTYPE Operation against a key holding the wrong kind of value\r\n".getBytes());
                }
            }
            case "LPUSH" -> {
                if (n < 3) {
                    writer.write("-ERR wrong number of arguments for 'lpush' command\r\n".getBytes());
                    return;
                }
                LPushCommand cmd = (LPushCommand) commandRegistory.get("lpush");
                try {
                    int len = cmd.execute(args[1], Arrays.copyOfRange(args, 2, n));
                    writer.write(Response.createIntegerResponse(len).getBytes());
                } catch (WrongTypeException e) {
                    writer.write("-WRONGTYPE Operation against a key holding the wrong kind of value\r\n".getBytes());
                }
            }
            case "LRANGE" -> {
                if (n < 4) {
                    writer.write("-ERR wrong number of arguments for 'lrange' command\r\n".getBytes());
                    return;
                }
                LRangeCommand cmd = (LRangeCommand) commandRegistory.get("lrange");
                try {
                    int start = Integer.parseInt(args[2]);
                    int end = Integer.parseInt(args[3]);
                    String[] res = cmd.execute(args[1], start, end);
                    writer.write(Response.createArrayOfBulkStringsResponse(res).getBytes());
                } catch (NumberFormatException e) {
                    writer.write("-ERR value is not an integer or out of range\r\n".getBytes());
                } catch (WrongTypeException e) {
                    writer.write("-WRONGTYPE Operation against a key holding the wrong kind of value\r\n".getBytes());
                }
            }
            default ->
                writer.write("-ERR unknown command\r\n".getBytes());
        }
    }

    private void setupCommandRegistory() {
        commandRegistory.put("set", new SetCommand(serverMemory));
        commandRegistory.put("get", new GetCommand(serverMemory));
        commandRegistory.put("rpush", new RPushCommand(serverMemory));
        commandRegistory.put("lpush", new LPushCommand(serverMemory));
        commandRegistory.put("lrange", new LRangeCommand(serverMemory));
    }

}
