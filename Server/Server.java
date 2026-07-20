/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package igfss_server;


import java.net.ServerSocket;
import java.net.Socket;
import java.io.IOException;

/**
 * Server class for the IGFSS prototype.
 * This class listens for client connections on a specified port.
 * When a client connects, the server creates a ClientHandler
 * and starts a new thread to process that client's request.
 * 
 * @author Natthapong Rinsakul
 */
public class Server {
    
    //Port number used by the server to listen for client connections
    private int port;
    
    /**
     * Constructor to create a server with a given port number.
     * 
     * @param port the port number for the server
     */
    public Server(int port) {
        this.port = port;
    }
    
    /**
     * Starts the server and keeps it running.
     * The server waits for incoming client connections.
     * For each connected client, a new ClientHandler thread is created
     * so that multiple clients can be handled independently.
     */
    public void startServer() {
        try {
            // Create a server socket on the specified port
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server is running on port " + port);
            
            // Continuously listen for client connections
            while (true) {
                // Accept an incoming client connection
                Socket clientSocket = serverSocket.accept();
                System.out.println("Client connected: " + clientSocket.getInetAddress());
                
                // Create a handler for the connected client
                ClientHandler handler = new ClientHandler(clientSocket);
                
                // Run the client handler in a separate thread
                Thread thread = new Thread(handler);
                thread.start();
            }
        } catch (IOException e) {
            // Display an error message if the server fails to start or accept connections
            System.out.println("Server error: " + e.getMessage());
        }
        
    }
    
    /**
     * Main method to start the server program.
     * The server runs on port 6000.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        Server server = new Server(6000);
        server.startServer();
        
    }
    
}
