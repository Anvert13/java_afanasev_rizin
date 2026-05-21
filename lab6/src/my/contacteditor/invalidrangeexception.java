/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package my.contacteditor;
public class invalidrangeexception extends Exception{
    
    double errVal;
    
    public double getErrVal() {
        return errVal;
    }
    public  invalidrangeexception(String message, double num) {
            
      super(message);
      errVal = num;
    }
}
    
/**
 *
 * @author student
 */
   