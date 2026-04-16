package server;

import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class JRedis {
  private  final int THREADPOOL = 10;
    //  OutputStream optStream=null;
    public void startServer() {
        // You can use print statements as follows for debugging, they'll be visible when running tests.
        System.out.println("Logs from your program will appear here!");
        //  Uncomment the code below to pass the first stage
        ServerSocket serverSocket = null;
        Socket clientSocket = null;
        int port = 6379;
        ExecutorService executorService = Executors.newFixedThreadPool(THREADPOOL);
          
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
           while( true){
              clientSocket = serverSocket.accept();
              var finalSocket = clientSocket;

              Runnable task  = ()-> {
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

    public void handleClients(Socket clientSocket) throws IOException {
      System.out.println("===================================================================");
      var inpStream = clientSocket.getInputStream();
      var optStream = clientSocket.getOutputStream();
      var writer = new BufferedOutputStream(optStream);
      var reader = new BufferedReader(new InputStreamReader(inpStream));
      char[] buf = new char[1024];
int bytesRead;
      while ((bytesRead = reader.read(buf)) != -1) {
        if(bytesRead > 0){
          String inp =new String(buf,0,bytesRead);
          System.err.println("Received: "+ inp );
        }
        writer.write("+PONG\r\n".getBytes());
        writer.flush();
      }
    }

}
