/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package igfss_client;

import java.util.ArrayList;
import java.util.Scanner;
import shared.Child;
import shared.OlderCouple;
import shared.RequestType;
import shared.YoungFamily;
/**
 * MenuClient class for the IGFSS prototype.
 * This class provides a menu-based client interface that allows users
 * to register an older couple, register a young family, view the FIDN list,
 * and view member details by communicating with the server.
 * 
 * @author Natthapong Rinsakul
 */
public class MenuClient {
    
    // Server host name
    private static final String HOST = "localhost";
    
    // Server port number
    private static final int PORT = 6000;
    
    // Scanner used to read user input from the console
    private Scanner scanner;
    
    /**
     * Default constructor.
     * Creates a Scanner object for reading console input.
     */
    public MenuClient() {
        scanner = new Scanner(System.in);
    }
    
    /**
     * Main method to start the menu-based client program.
     * 
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        MenuClient app = new MenuClient();
        app.start();
    }
    
    /**
     * Starts the client program and keeps showing the menu
     * until the user chooses to exit.
     */
    public void start() {
        int choice;

        do {
            displayMenu();
            choice = readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    registerOlderCouple();
                    break;
                case 2:
                    registerYoungFamily();
                    break;
                case 3:
                    viewFidnList();
                    break;
                case 4:
                    viewMemberDetails();
                    break;
                case 5:
                    System.out.println("Exiting program...");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }

            System.out.println();
        } while (choice != 5);

        scanner.close();
    }
    
    /**
     * Displays the main menu and registration rules.
     */
    private void displayMenu() {
        System.out.println("=============================================");
        System.out.println(" Intergenerational Family Support System");
        System.out.println("=============================================");
        System.out.println("Registration Rules:");
        System.out.println("- Phone number must contain exactly 10 digits");
        System.out.println("- Email must be in a valid format");
        System.out.println("- Older couple must have years married >= 20");
        System.out.println("- Young family can have 0 to 4 children");
        System.out.println("=============================================");
        System.out.println("1. Register Older Couple");
        System.out.println("2. Register Young Family");
        System.out.println("3. View FIDN List");
        System.out.println("4. View Member Details");
        System.out.println("5. Exit");
        System.out.println("=============================================");
    }
    
    /**
     * Collects user input for an older couple registration,
     * creates an OlderCouple object, and sends it to the server.
     */
    private void registerOlderCouple() {
        Client client = new Client();

        try {
            System.out.println("\n--- Register Older Couple ---");

            String spouse1Name = readLine("Enter spouse 1 name: ");
            String spouse2Name = readLine("Enter spouse 2 name: ");
            String phone1 = readValidPhone("Enter phone 1 (10 digits): ");
            String phone2 = readValidPhone("Enter phone 2 (10 digits): ");
            String email1 = readValidEmail("Enter email 1: ");
            String email2 = readValidEmail("Enter email 2: ");
            String address = readLine("Enter address: ");
            
            int yearsMarried = readInt("Enter years married: ");
            while (yearsMarried < 20) {
                System.out.println("Invalid input. Years married must be 20 or more");
                yearsMarried = readInt("Enter years married (>= 20): ");
            }

            OlderCouple olderCouple = new OlderCouple(
                    null,
                    spouse1Name,
                    spouse2Name,
                    phone1,
                    phone2,
                    email1,
                    email2,
                    address,
                    yearsMarried
            );

            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.REGISTER_OLDER);
            client.sendData(olderCouple);

            Object response = client.receiveResponse();
            System.out.println("\nServer Response: " + response);

        } catch (Exception e) {
            System.out.println("Error registering older couple: " + e.getMessage());
        } finally {
            client.closeConnection();
        }
    }
    
    /**
     * Collects user input for a young family registration,
     * including child details, creates a YoungFamily object,
     * and sends it to the server.
     */
    private void registerYoungFamily() {
        Client client = new Client();

        try {
            System.out.println("\n--- Register Young Family ---");

            String spouse1Name = readLine("Enter spouse 1 name: ");
            String spouse2Name = readLine("Enter spouse 2 name: ");
            String phone1 = readValidPhone("Enter phone 1 (10 digits): ");
            String phone2 = readValidPhone("Enter phone 2 (10 digits): ");
            String email1 = readValidEmail("Enter email 1: ");
            String email2 = readValidEmail("Enter email 2: ");
            String address = readLine("Enter address: ");

            YoungFamily youngFamily = new YoungFamily(
                    null,
                    spouse1Name,
                    spouse2Name,
                    phone1,
                    phone2,
                    email1,
                    email2,
                    address
            );

            int numberOfChildren = readInt("Enter number of children (0-4): ");
            while (numberOfChildren < 0 || numberOfChildren > 4) {
                System.out.println("Invalid number. Please enter a number between 0 and 4.");
                numberOfChildren = readInt("Enter number of children (0-4): ");
            }
            
            // Collect details for each child
            for (int i = 1; i <= numberOfChildren; i++) {
                System.out.println("\nChild " + i + " details:");
                String gender = readGender();
                int age = readInt("Enter age: ");
                while (age < 0) {
                    System.out.println("Invalid age. Please enter 0 or more.");
                    age = readInt("Enter age: ");
                }

                Child child = new Child(gender, age);
                youngFamily.addChild(child);
            }

            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.REGISTER_YOUNG);
            client.sendData(youngFamily);

            Object response = client.receiveResponse();
            System.out.println("\nServer Response: " + response);

        } catch (Exception e) {
            System.out.println("Error registering young family: " + e.getMessage());
        } finally {
            client.closeConnection();
        }
    }
    
    /**
     * Sends a request to the server to retrieve all registered FIDNs
     * and displays them in the console.
     */
    private void viewFidnList() {
        Client client = new Client();

        try {
            System.out.println("\n--- View FIDN List ---");

            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.GET_FIDN_LIST);

            Object response = client.receiveResponse();

            if (response instanceof ArrayList) {
                ArrayList<?> fidnList = (ArrayList<?>) response;

                if (fidnList.isEmpty()) {
                    System.out.println("No members found.");
                } else {
                    System.out.println("FIDN List:");
                    for (Object fidn : fidnList) {
                        System.out.println("- " + fidn);
                    }
                }
            } else {
                System.out.println("Unexpected response from server.");
            }

        } catch (Exception e) {
            System.out.println("Error viewing FIDN list: " + e.getMessage());
        } finally {
            client.closeConnection();
        }
    }
    
    /**
     * Prompts the user for an FIDN, sends a search request to the server,
     * and displays the matching member details if found.
     */
    private void viewMemberDetails() {
        Client client = new Client();

        try {
            System.out.println("\n--- View Member Details ---");
            String fidn = readLine("Enter FIDN: ").trim().toUpperCase();

            client.connectToServer(HOST, PORT);
            client.sendCommand(RequestType.GET_MEMBER_DETAILS);
            client.sendData(fidn);

            Object response = client.receiveResponse();

            if (response == null) {
                System.out.println("Member not found.");
            } else {
                System.out.println("Member Details:");
                System.out.println("--------------");
                System.out.println(response);
            }

        } catch (Exception e) {
            System.out.println("Error viewing member details: " + e.getMessage());
        } finally {
            client.closeConnection();
        }
    }
    
    /**
     * Reads a line of text input from the user.
     * 
     * @param message the message shown to the user
     * @return the entered text
     */
    private String readLine(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }
    
     /**
     * Reads an integer from the user.
     * Repeats until a valid number is entered.
     * 
     * @param message the message shown to the user
     * @return the entered integer
     */
    private int readInt(String message) {
        while (true) {
            try {
                System.out.print(message);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
    
    /**
     * Reads and validates a phone number.
     * The phone number must contain exactly 10 digits.
     * 
     * @param message the message shown to the user
     * @return a valid phone number
     */
    private String readValidPhone(String message) {
        while (true) {
            String phone = readLine(message);
            
            if (isValidPhone(phone)) {
                return phone;
            }
            
            System.out.println("Invalid phone number. Please enter exactly 10 digits.");
        }
    }
    
    /**
     * Checks whether the phone number contains exactly 10 digits.
     * 
     * @param phone the phone number to validate
     * @return true if valid, otherwise false
     */
    private boolean isValidPhone(String phone) {
        return phone.matches("\\d{10}");
    }
    
    /**
     * Reads and validates an email address.
     * 
     * @param message the message shown to the user
     * @return a valid email address
     */
    private String readValidEmail(String message) {
        while (true) {
            String email = readLine(message);
            
            if (isValidEmail(email)) {
                return email;
            }
            
            System.out.println("Invalid email format. Example: name@gmail.com");
        }
    }
    
    /**
     * Checks whether the email format is valid.
     * 
     * @param email the email address to validate
     * @return true if valid, otherwise false
     */
    private boolean isValidEmail(String email) {
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        
        return atIndex > 0
                && dotIndex > atIndex + 1
                && dotIndex < email.length() - 1
                && !email.contains(" ");
        
    }
    
    /**
     * Displays gender options and returns the selected value.
     * 
     * @return "Male" or "Female"
     */
    private String readGender() {
        while (true) {
            System.out.println("Select gender:");
            System.out.println("1. Male");
            System.out.println("2. Female");
            String choice = readLine("Enter your choice: ");
            
            switch (choice) {
                case "1":
                    return "Male";
                case "2":
                    return "Female";
                default:
                    System.out.println("Invalid choice. Please enter 1 or 2.");
            }
        }
    }
}
