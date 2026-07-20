/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package shared;

/**
 * RequestType class stores constant values for all request commands
 * used in communication between the client and the server
 * in the IGFSS prototype.
 * 
 * These constants help avoid typing errors and make the code
 * easier to read and maintain.
 * 
 * @author Natthapong Rinsakul
 */
public final class RequestType {
    
    // Command for registering an older couple
    public static final String REGISTER_OLDER = "REGISTER_OLDER";
    
    // Command for registering a young family
    public static final String REGISTER_YOUNG = "REGISTER_YOUNG";
    
    // Command for requesting the list of all FIDNs
    public static final String GET_FIDN_LIST = "GET_FIDN_LIST";
    
    // Command for requesting member details by FIDN
    public static final String GET_MEMBER_DETAILS = "GET_MEMBER_DETAILS";
    
}
