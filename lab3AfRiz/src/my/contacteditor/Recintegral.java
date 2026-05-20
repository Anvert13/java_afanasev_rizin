/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */

/**
 *
 * @author Student
 */
package my.contacteditor;
public class Recintegral {
    
    private static final double MIN_VALUE=0.000001;
    private static final double MAX_VALUE=1000000.0;
    
    private double UpperLimit;
    private double LowerLimit;
    private double Range;
    private double Result;
    
    
    public Recintegral(double UpperLimit, double LowerLimit, double Range) throws invalidrangeexception {
       if(LowerLimit>=UpperLimit){
           throw new invalidrangeexception("Нижний предел должен быть меньше верхнего предела! Нижний предел:" + LowerLimit +
                   ", Верхний предел:" + UpperLimit + "\n", LowerLimit);
       }
        validateRange(LowerLimit);
        validateRange(UpperLimit);
        validateRange(Range);
        this.LowerLimit = LowerLimit;
        this.UpperLimit = UpperLimit;
        this.Range = Range;
        this.Result = 0.0;
    }
    public Recintegral(double UpperLimit, double LowerLimit, double Range, double Result) throws invalidrangeexception {
       if(LowerLimit>=UpperLimit){
           throw new invalidrangeexception("Нижний предел должен быть меньше верхнего предела! Нижний предел:" + LowerLimit +
                   ", Верхний предел:" + UpperLimit + "\n", LowerLimit);
       }
        validateRange(LowerLimit);
        validateRange(UpperLimit);
        validateRange(Range);
        validateRange(Result);
            
        this.LowerLimit = LowerLimit;
        this.UpperLimit = UpperLimit;
        this.Range = Range;
        this.Result = Result;
    }
    
    private void validateRange(double value) throws invalidrangeexception{
        if (value < MIN_VALUE || value > MAX_VALUE) {
                throw new invalidrangeexception("Значение должно быть в диапазоне от " + MIN_VALUE + "до" + MAX_VALUE + "\n", value);
        }
    }
    
    
    public double getLowerLimit() {
        return LowerLimit;
    }
    
    public double getUpperLimit() {return UpperLimit;}
    
    public double getRange() {return Range;}
    
    public double getResult() {return Result;}
    
    public void setResult(double Result){this.Result = Result;} 
    
    public double CalcIntegral(double LowerLimit, double UpperLimit, double Range){
        
        double start, h, sumS = 0;
        
        start = LowerLimit;
        
        do{
            h = Math.min(Range, (UpperLimit-start));
            sumS += h * (Math.sin(start) + Math.sin(start + h))/2;
            start += h;
        }while((start) < UpperLimit);
        
        return sumS;
    }
    
    
}
