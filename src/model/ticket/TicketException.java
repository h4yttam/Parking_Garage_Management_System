package model.ticket;

/** 
 * Handles exceptions related to parking tickets 
 * 
 * @author HAITAM BOUZID 22312046
 */

public class TicketException extends Exception{
    public TicketException(String message){
        super(message);
    }
}