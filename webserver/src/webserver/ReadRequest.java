/**
 *
 */
package webserver;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Arrays;
import java.util.Scanner;
import java.util.StringTokenizer;

/**
 * @author andeladeveloper
 *
 */
public class ReadRequest {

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
	 * The server listens on this port. Note that the port number must be greater
	 * than 1024 and lest than 65535.
	 */
	private final static int LISTENING_PORT = 50506;

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		ServerSocket serverSocket;
		try {
			serverSocket = new ServerSocket(LISTENING_PORT);
		} catch (Exception e) {
			System.out.println("Failed to create listening socket.");
			return;
		}
		System.out.println("Listening on port " + LISTENING_PORT);
		try {
			while (true) {
				Socket connection = serverSocket.accept();
				System.out.println("\nConnection from " + connection.getRemoteSocketAddress());
				ConnectionThread thread = new ConnectionThread(connection);
				thread.start();
			}
		} catch (Exception e) {
			System.out.println("Server socket shut down unexpectedly!");
			System.out.println("Error: " + e);
			System.out.println("Exiting.");
		}
	}

	/**
	 * Handle commuincation with one client connection. This method reads lines of
	 * text from the client and prints them to standard output. It continues to read
	 * until the client closes the connection or until an error occurs or until a
	 * blank line is read. In a connection from a Web browser, the first blank line
	 * marks the end of the request. This method can run indefinitely, waiting for
	 * the client to send a blank line.
	 *
	 * @param connection the connected socket that will be used to communicate with
	 *                   the client.
	 */
	private static void handleConnection(Socket connection) {
		try {
			OutputStream socketOut = connection.getOutputStream();
			Scanner in = new Scanner(connection.getInputStream());
			PrintWriter out = new PrintWriter(socketOut, true);

			// we parse the request with a string tokenizer
			StringTokenizer parse = new StringTokenizer(new String(in.nextLine()));

			String method = parse.nextToken().toUpperCase();
			String[] allowedMethods = { "GET" };

			if (!Arrays.asList(allowedMethods).contains(method)) {
				sendErrorResponse(501, socketOut);
				return;
			}

			String pathToFile = parse.nextToken().toLowerCase();

			String httpVersion = parse.nextToken().toUpperCase();
			String[] supportedVersion = { "HTTP/1.1", "HTTP/1.0" };

			if (!Arrays.asList(supportedVersion).contains(httpVersion)) {
				sendErrorResponse(400, socketOut);
				return;
			}

			String rootDirectory = "webserver/src";

			File file = new File(rootDirectory + pathToFile);

			if (file.isDirectory()) {

				// check if index.html exists
				file = new File(rootDirectory + pathToFile + "/index.html");

			}
			if (!file.exists()) {
				sendErrorResponse(404, socketOut);
				return;
			}

			if (!file.canRead()) {
				sendErrorResponse(403, socketOut);
				return;
			}

			if (file.length() > 0) {
				out.println("HTTP/1.1 200 OK\r\n");
				out.println("Connection: close\r\n");
				out.println("Content-Type: " + getMimeType(file.getName()) + "\r\n");
				out.println("Content-Length: " + file.length() + "\r\n");
				out.println("\r\n");
				out.flush();

				sendFile(file, socketOut);

			}

			// process response
		} catch (Exception e) {
			System.out.println("Error while communicating with client: " + e);
		} finally { // make SURE connection is closed before returning!
			try {
				connection.close();
			} catch (Exception e) {
			}
			System.out.println("Connection closed.");
		}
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

	private static void sendFile(File file, OutputStream socketOut) throws IOException {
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

	private static void sendErrorResponse(Integer errorCode, OutputStream socketOut) {
		PrintWriter out = new PrintWriter(socketOut, true);
		out.write("HTTP/1.1 hhd\r\n");
		out.write("Connection: close\r\n");
		out.write("Content-Type: text/html\r\n");
		out.write("\r\n");
		out.write("<html>\r\n");

		out.write("<head>\r\n");
		out.write("<title>Error</title>\r\n");
		out.write("</head>\r\n");

		out.write("<body>\r\n");
		out.write("<h2>Error: " + getErrorCodeAndMessage(errorCode) + "</h2>\r\n");
		out.write("<p>The resource that you requested does not exist on this server.</p>\r\n");
		out.write("</body>\r\n");

		out.write("</html>\r\n");

		out.flush();
	}

	private static String getErrorCodeAndMessage(Integer errorCode) {
		switch (errorCode) {
			case 404:
				return errorCode.toString() + " Not Found";
			case 403:
				return errorCode.toString() + " Forbidden";
			case 400:
				return errorCode.toString() + " Bad Request";
			case 500:
				return errorCode.toString() + " Internal Server Error";
			case 501:
				return errorCode.toString() + " Not Implemented";
			default:
				return errorCode.toString();
		}
	}

}