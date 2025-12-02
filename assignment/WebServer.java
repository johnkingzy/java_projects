import java.io.BufferedInputStream;

import java.io.BufferedOutputStream;

import java.io.File;

import java.io.FileInputStream;

import java.io.IOException;

import java.io.InputStream;

import java.io.OutputStream;

import java.io.PrintWriter;

import java.net.ServerSocket;

import java.net.Socket;

import java.util.Scanner;

/**
 *
 * The main() program in this class is designed to read requests from
 *
 * a Web browser and display the requests on standard output. The
 *
 * program sets up a listener on port 50505. It can be contacted
 *
 * by a Web browser running on the same machine using a URL of the
 *
 * form http://localhost:505050/path/to/resource.html This method
 *
 * does not return any data to the web browser. It simply reads the
 *
 * request, writes it to standard output, and then closes the connection.
 *
 * The program continues to run, and the server continues to listen
 *
 * for new connections, until the program is terminated (by clicking the
 *
 * red "stop" square in Eclipse or by Control-C on the command line).
 *
 */

public class WebServer {

  /**
   *
   * The server listens on this port. Note that the port number must
   *
   * be greater than 1024 and lest than 65535.
   *
   */

  private final static int LISTENING_PORT = 50505;

  /**
   *
   * Main program opens a server socket and listens for connection
   *
   * requests. It calls the handleConnection() method to respond
   *
   * to connection requests. The program runs in an infinite loop,
   *
   * unless an error occurs.
   *
   * @param args ignored
   *
   */

  public static void main(String[] args) {

    ServerSocket serverSocket;

    try {

      serverSocket = new ServerSocket(LISTENING_PORT);

    }

    catch (Exception e) {

      System.out.println("Failed to create listening socket.");

      return;

    }

    System.out.println("Listening on port " + LISTENING_PORT);

    try {

      while (true) {

        Socket connection = serverSocket.accept();

        System.out.println("\nConnection from "

            + connection.getRemoteSocketAddress());

        ConnectionThread thread = new

        ConnectionThread(connection);

        thread.start();

      }

    }

    catch (Exception e) {

      System.out.println("Server socket shut down unexpectedly!");

      System.out.println("Error: " + e);

      System.out.println("Exiting.");

    }

  }

  private static class ConnectionThread extends Thread {

    Socket connection;

    ConnectionThread(Socket connection) {

      this.connection = connection;

    }

    public void run() {

      handleConnection(connection);

    }

  }

  /**
   *
   * Handle commuincation with one client connection. This method reads
   *
   * lines of text from the client and prints them to standard output.
   *
   * It continues to read until the client closes the connection or
   *
   * until an error occurs or until a blank line is read. In a connection
   *
   * from a Web browser, the first blank line marks the end of the request.
   *
   * This method can run indefinitely, waiting for the client to send a
   *
   * blank line.
   *
   * NOTE: This method does not throw any exceptions. Exceptions are
   *
   * caught and handled in the method, so that they will not shut down
   *
   * the server.
   *
   * @param connection the connected socket that will be used to
   *
   *                   communicate with the client.
   *
   */

  private static void handleConnection(Socket connection) {

    String rootDirectory = "C:/www";

    String pathToFile = "";

    try {

      Scanner in = new Scanner(connection.getInputStream());

      OutputStream socketOut = connection.getOutputStream();

      if (!in.hasNextLine()) {

        sendErrorResponse(400, socketOut);

      }

      String line = in.nextLine();

      System.out.println(line);

      String[] tokens = line.split(" ");

      int tokenCount = tokens.length;

      if (tokenCount != 3)

      {

        System.out.println("Invalid Token Count");

        sendErrorResponse(400, socketOut);

      }

      else {

        if (!"GET".equalsIgnoreCase(tokens[0])) {

          sendErrorResponse(501, socketOut);

        }

        else if (!tokens[1].contains("/")) {

          System.out.println("File path does not exist");

          sendErrorResponse(400, socketOut);

        }

        else if (!("HTTP/1.1".equalsIgnoreCase(tokens[2]) ||

            "HTTP/1.0".equalsIgnoreCase(tokens[2]))) {

          sendErrorResponse(400, socketOut);

        }

        else {

          pathToFile = tokens[1];

        }

      }

      if (!"".equalsIgnoreCase(pathToFile))

      {

        String fileName = rootDirectory + pathToFile;

        File file = new File(fileName);

        if (!file.exists()) {

          sendErrorResponse(404, socketOut);

        }

        else if (file.isDirectory()) {

          fileName = rootDirectory + pathToFile + "/index.html";

          file = new File(fileName);

          if (!file.exists()) {

            sendErrorResponse(404, socketOut);

          }

        }

        if (file.exists() && !file.canRead()) {

          sendErrorResponse(403, socketOut);

        }

        else if (file.exists() && file.canRead())

        {

          PrintWriter out = new PrintWriter(socketOut);

          out.print("HTTP/1.1 200 OK" + "\r\n");

          out.print("Connection: Close" + "\r\n");

          out.print("Content-Type: " + getMimeType(fileName)

              + "\r\n");

          out.print("Content-Length: " + file.length()

              + "\r\n");

          out.print("\r\n");

          out.flush();

          sendFile(file, socketOut);

        }

      }

    }

    catch (Exception e) {

      System.out.println("Error while communicating with client: " +

          e);

    }

    finally { // make SURE connection is closed before returning!

      try {

        connection.close();

      }

      catch (Exception e) {

      }

      System.out.println("Connection closed.");

    }

  }

  static void sendErrorResponse(int errorCode, OutputStream socketOut) {

    System.out.println("Error Code: " + errorCode);

    String errorDescription = "";

    String errorDetail = "";

    switch (errorCode) {

      case 404:

      {

        errorDescription = "Not Found";

        errorDetail = "The resource that you requested does not exist on this server";

        break;

      }

      case 403:

      {

        errorDescription = "Forbidden";

        errorDetail = "You do not have permission to view this resource";

        break;

      }

      case 501:

      {

        errorDescription = "Not Implemented";

        errorDetail = "The request HTTP method is not implemented";

        break;

      }

      case 500:

      {

        errorDescription = "Internal Server Error";

        errorDetail = "An error ocuured while processing your request";

        break;

      }

      default:

      {

        errorDescription = "Bad Request";

        errorDetail = "Bad HTTP Request";

        break;

      }

    }

    PrintWriter out = new PrintWriter(socketOut);

    out.print("HTTP/1.1 " + errorCode + " " + errorDescription + "\r\n");

    out.print("Connection: Close" + "\r\n");

    out.print("Content-Type: text/html" + "\r\n");

    out.print("\r\n");

    out.print("<html><head><title>Error</title></head><body>" + "\r\n");

    out.print("<h2>Error: " + errorCode + " " +

        errorDescription + "</h2>" + "\r\n");

    out.print("<p> " + errorDetail + "</p>" + "\r\n");

    out.print("</body></html>" + "\r\n");

    out.flush();

  }

  private static String getMimeType(String fileName) {

    int pos = fileName.lastIndexOf('.');

    if (pos < 0) // no file extension in name

      return "x-application/x-unknown";

    String ext = fileName.substring(pos + 1).toLowerCase();

    if (ext.equals("txt"))
      return "text/plain";

    else if (ext.equals("html"))
      return "text/html";

    else if (ext.equals("htm"))
      return "text/html";

    else if (ext.equals("css"))
      return "text/css";

    else if (ext.equals("js"))
      return "text/javascript";

    else if (ext.equals("java"))
      return "text/x-java";

    else if (ext.equals("jpeg"))
      return "image/jpeg";

    else if (ext.equals("jpg"))
      return "image/jpeg";

    else if (ext.equals("png"))
      return "image/png";

    else if (ext.equals("gif"))
      return "image/gif";

    else if (ext.equals("ico"))
      return "image/x-icon";

    else if (ext.equals("class"))
      return "application/java-vm";

    else if (ext.equals("jar"))
      return "application/java-archive";

    else if (ext.equals("zip"))
      return "application/zip";

    else if (ext.equals("xml"))
      return "application/xml";

    else if (ext.equals("xhtml"))
      return "application/xhtml+xml";

    else
      return "x-application/x-unknown";

    // Note: x-application/x-unknown is something made up;

    // it will probably make the browser offer to save the file.

  }

  private static void sendFile(File file, OutputStream socketOut) throws

  IOException {

    InputStream in = new BufferedInputStream(new FileInputStream(file));

    OutputStream out = new BufferedOutputStream(socketOut);

    while (true) {

      int x = in.read(); // read one byte from file

      if (x < 0)

        break; // end of file reached

      out.write(x); // write the byte to the socket

    }

    out.flush();

  }

}
