/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package igfss_server;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.io.IOException;
import java.io.EOFException;
import shared.Member;
import shared.OlderCouple;
import shared.RequestType;
import shared.YoungFamily;
/**
 * ClientHandler class for the IGFSS prototype.
 * This class handles communication between the server and one connected client.
 * Each client connection is processed in a separate thread.
 * It reads the client request, processes it, sends the response back,
 * and closes resources when communication ends.
 * 
 * @author Natthapong Rinsakul
 */
public class ClientHandler implements Runnable {
    
    // Socket representing the connected client
    private Socket clientSocket;
    
    // Input stream used to receive commands and data objects from the client
    private ObjectInputStream input;
    
    // Output stream used to send responses back to the client
    private ObjectOutputStream output;
    
    // FileHandler object used to save and retrieve member data from binary files
    private FileHandler fileHandler;
    
    /**
     * Constructor to create a handler for one connected client.
     * A FileHandler object is also created for file operations.
     * 
     * @param clientSocket the socket of the connected client
     */
    public ClientHandler(Socket clientSocket) {
        this.clientSocket = clientSocket;
        this.fileHandler = new FileHandler();
    }
    
    /**
     * Runs the client handler thread.
     * This method creates the input and output streams, continuously listens
     * for client requests, processes them, and sends responses back to the client.
     */
    @Override 
    public void run() {
       try {
           // Create output and input streams for object communication
           output = new ObjectOutputStream(clientSocket.getOutputStream());
           input = new ObjectInputStream(clientSocket.getInputStream());
           
           // Keep reading requests from the connected client
           while (true) {
               Object commandObject = input.readObject();
               
               // Only process the request if the received object is a command string
               if (commandObject instanceof String) {
                   String command = (String) commandObject;
                   
                   // Process the request and prepare a response object
                   Object response = processRequest(command);
                   
                   // Send the response back to the client
                   output.writeObject(response);
                   output.flush();
               }
           }
           
       } catch (EOFException e) {
           // This happens when the client closes the connection normally
           System.out.println("Client disconnected normally.");
       } catch (IOException | ClassNotFoundException e) {
           // This handles unexpected communication or object-reading errors
           System.out.println("Client disconnected or error: " + e.getMessage());
           e.printStackTrace();
       } finally {
           // Always close streams and socket after communication ends
           closeResources();
       }
    }
    
    /**
     * Processes a client request based on the received command.
     * Depending on the command, this method may register a member,
     * return a list of FIDNs, or retrieve member details.
     * 
     * @param command the request command received from the client
     * @return the response object to be sent back to the client
     * @throws IOException if an input or output error occurs
     * @throws ClassNotFoundException if an object type cannot be recognised
     */
    public Object processRequest(String command) throws IOException, ClassNotFoundException {
        switch (command) {
            
            // Register an Older Couple object and return the generated FIDN
            case RequestType.REGISTER_OLDER:
                OlderCouple olderCouple = (OlderCouple) input.readObject();
                String olderFidn = fileHandler.saveOlderCouple(olderCouple);
                return "Older Couple registered successfully. FIDN: " + olderFidn;
            
            // Register a Young Family object and return the generated FIDN
            case RequestType.REGISTER_YOUNG:
                YoungFamily youngFamily = (YoungFamily) input.readObject();
                String youngFidn = fileHandler.saveYoungFamily(youngFamily);
                return "Young Family registered successfully. FIDN: " + youngFidn;
            
            // Return the list of all registered FIDNs
            case RequestType.GET_FIDN_LIST:
                return fileHandler.getAllFidns();
            
            // Return the member details that match the requested FIDN
            case RequestType.GET_MEMBER_DETAILS:
                String fidn = (String) input.readObject();
                return fileHandler.findMemberByFidn(fidn);
            
            // Return an error message if the command is invalid
            default:
                return "Invalid request.";
        }
    }
    
    /**
     * Closes the input stream, output stream, and client socket.
     * This method helps release system resources after the client disconnects.
     */
    private void closeResources() {
        try {
            if (input != null) {
                input.close();
            }
            if (output != null) {
                output.close();
            }
            if (clientSocket != null) {
                clientSocket.close();
            }
        } catch (IOException e) {
            System.out.println("Error closing handler resources: " + e.getMessage());
        }      
    }
}
