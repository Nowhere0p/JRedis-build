package server;
import java.io.BufferedOutputStream;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;


public class JRedis {
  //  OutputStream optStream=null;
    public  void  startServer(){
    // You can use print statements as follows for debugging, they'll be visible when running tests.
    System.out.println("Logs from your program will appear here!");
    //  Uncomment the code below to pass the first stage
       ServerSocket serverSocket = null;
       Socket clientSocket = null;
       int port = 6379;
       try {
         serverSocket = new ServerSocket(port);
         serverSocket.setReuseAddress(true);
         clientSocket = serverSocket.accept();
         var inpStream  = clientSocket.getInputStream();
        var  optStream =clientSocket.getOutputStream();
         var writer = new BufferedOutputStream(optStream);
         var reader = new BufferedReader(new InputStreamReader(inpStream));
         while(true){
          char[] buf = new char[1024];
          reader.read(buf);
         writer.write("+PONG\r\n".getBytes());
         writer.flush();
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
       }
    }
    // private  OutputStream getServerOutputStream(){
    //     return this.optStream;
    // }
    // public BufferedWriter getWriter(){
    //     return  new BufferedWriter(new OutputStreamWriter(getServerOutputStream()));
    // }
    // public void writeToServer(char[] inp){
    //     var out = getWriter();
    //     try{
    //     out.write(inp);
    //     out.flush();
    //     }catch(IOException  | RuntimeException e){
    //         System.err.println("Error responding to redis server :(: "+e.getMessage());
    //     }
    // }
}
