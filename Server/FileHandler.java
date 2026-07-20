/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package igfss_server;

import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import shared.Member;
import shared.OlderCouple;
import shared.YoungFamily;

/**
 * FileHandler class for the IGFSS prototype.
 * This class is responsible for saving and reading member data
 * from binary files. It also provides methods to generate FIDNs,
 * retrieve all registered FIDNs, and search for member details.
 * 
 * @author Natthapong Rinsakul
 */
public class FileHandler {
    
    // Binary file used to store OlderCouple objects
    private static final String OLDER_FILE = "olderCouples.dat";
    
    // Binary file used to store YoungFamily objects
    private static final String YOUNG_FILE = "youngFamilies.dat";
    
    /**
     * Saves an OlderCouple object into the binary file.
     * A new FIDN is generated and assigned before saving.
     * 
     * @param olderCouple the OlderCouple object to save
     * @return the generated FIDN
     */
    public String saveOlderCouple(OlderCouple olderCouple) {
        String fidn = generateOlderCoupleFidn();
        olderCouple.setFidn(fidn);
        
        ArrayList<OlderCouple> olderCouples = readOlderCouples();
        olderCouples.add(olderCouple);
        writeOlderCouplesToFile(olderCouples);
        
        return fidn;
    }
    
    /**
     * Saves a YoungFamily object into the binary file.
     * A new FIDN is generated and assigned before saving.
     * 
     * @param youngFamily the YoungFamily object to save
     * @return the generated FIDN
     */
    public String saveYoungFamily(YoungFamily youngFamily) {
        String fidn = generateYoungFamilyFidn();
        youngFamily.setFidn(fidn);
        
        ArrayList<YoungFamily> youngFamilies = readYoungFamilies();
        youngFamilies.add(youngFamily);
        writeYoungFamiliesToFile(youngFamilies);
        
        return fidn;
    }
    
    /**
     * Reads all OlderCouple objects from the binary file.
     * If the file does not exist or is empty, an empty list is returned.
     * 
     * @return a list of OlderCouple objects
     */
    public ArrayList<OlderCouple> readOlderCouples() {
        File file = new File(OLDER_FILE);
        
        // Return an empty list if the file does not exist or has no data
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = input.readObject();
            return (ArrayList<OlderCouple>) obj;
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading older couples file: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Reads all YoungFamily objects from the binary file.
     * If the file does not exist or is empty, an empty list is returned.
     * 
     * @return a list of YoungFamily objects
     */
    public ArrayList<YoungFamily> readYoungFamilies() {
        File file = new File(YOUNG_FILE);
        
        // Return an empty list if the file does not exist or has no data
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = input.readObject();
            return (ArrayList<YoungFamily>) obj;
        } catch (EOFException e) {
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error reading young families file: " + e.getMessage());
            return new ArrayList<>();
        }
    }
    
    /**
     * Returns a list of all FIDNs stored in both binary files.
     * This method combines the FIDNs of OlderCouple and YoungFamily records.
     * 
     * @return a list of all registered FIDNs
     */
    public ArrayList<String> getAllFidns() {
        ArrayList<String> fidnList = new ArrayList<>();

        ArrayList<OlderCouple> olderCouples = readOlderCouples();
        ArrayList<YoungFamily> youngFamilies = readYoungFamilies();
        
        // Add FIDNs from OlderCouple records
        for (OlderCouple olderCouple : olderCouples) {
            if (olderCouple.getFidn() != null) {
                fidnList.add(olderCouple.getFidn());
            }
        }
        // Add FIDNs from YoungFamily records
        for (YoungFamily youngFamily : youngFamilies) {
            if (youngFamily.getFidn() != null) {
                fidnList.add(youngFamily.getFidn());
            }
        }

        return fidnList;
    }
    
    /**
     * Searches for a member by FIDN in both OlderCouple and YoungFamily records.
     * If a match is found, the matching member object is returned.
     * If no match is found, null is returned.
     * 
     * @param fidn the FIDN to search for
     * @return the matching Member object, or null if not found
     */
    public Member findMemberByFidn(String fidn) {
        ArrayList<OlderCouple> olderCouples = readOlderCouples();
        ArrayList<YoungFamily> youngFamilies = readYoungFamilies();
        
        // Search in OlderCouple records
        for (OlderCouple olderCouple : olderCouples) {
            if (olderCouple.getFidn() != null && 
                    olderCouple.getFidn().trim().equalsIgnoreCase(fidn.trim())) {
                return olderCouple;
            }
        }
        
        // Search in YoungFamily records
        for (YoungFamily youngFamily : youngFamilies) {
            if (youngFamily.getFidn() != null &&
                    youngFamily.getFidn().trim().equalsIgnoreCase(fidn.trim())) {
                return youngFamily;
            }
        }
        
        return null;
    }
    
    /**
     * Writes the full list of OlderCouple records to the binary file.
     * This method overwrites the existing file with the updated list.
     * 
     * @param olderCouples the list of OlderCouple objects to save
     */
    private void writeOlderCouplesToFile(ArrayList<OlderCouple> olderCouples) {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(OLDER_FILE))) {
            output.writeObject(olderCouples);
        } catch (IOException e) {
            System.out.println("Error writing older couples file: " + e.getMessage());
        }
    }
    
    /**
     * Writes the full list of YoungFamily records to the binary file.
     * This method overwrites the existing file with the updated list.
     * 
     * @param youngFamilies the list of YoungFamily objects to save
     */
    private void writeYoungFamiliesToFile(ArrayList<YoungFamily> youngFamilies) {
        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(YOUNG_FILE))) {
            output.writeObject(youngFamilies);
        } catch (IOException e) {
            System.out.println("Error writing young families file: " + e.getMessage());
        }
    }
    
    /**
     * Generates the next FIDN for an OlderCouple record.
     * The format is OC followed by a 3-digit number, such as OC001.
     * 
     * @return the generated OlderCouple FIDN
     */
    public String generateOlderCoupleFidn() {
        ArrayList<OlderCouple> olderCouples = readOlderCouples();
        int nextNumber = olderCouples.size() + 1;
        return String.format("OC%03d", nextNumber);
    }
    
    /**
     * Generates the next FIDN for a YoungFamily record.
     * The format is YF followed by a 3-digit number, such as YF001.
     * 
     * @return the generated YoungFamily FIDN
     */
    public String generateYoungFamilyFidn() {
        ArrayList<YoungFamily> youngFamilies = readYoungFamilies();
        int nextNumber = youngFamilies.size() + 1;
        return String.format("YF%03d", nextNumber);
    }
}
