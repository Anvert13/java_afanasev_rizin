/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package my.contacteditor;

import java.io.Serializable;  // Добавляем импорт для сериализации

/**
 *
 * @author Student
 */
public class Recintegral implements Serializable {  // Добавляем implements Serializable
    
    private static final long serialVersionUID = 1L;  // Добавляем для версионирования
    
    private static final double MIN_VALUE = 0.000001;
    private static final double MAX_VALUE = 1000000.0;
    
    private double UpperLimit;
    private double LowerLimit;
    private double Range;
    private double Result;
    
    // Добавляем конструктор по умолчанию для сериализации
    public Recintegral() {
        this.LowerLimit = 0.1;
        this.UpperLimit = 1.0;
        this.Range = 0.1;
        this.Result = 0.0;
    }
    
    public Recintegral(double UpperLimit, double LowerLimit, double Range) throws invalidrangeexception {
        if (LowerLimit >= UpperLimit) {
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
        if (LowerLimit >= UpperLimit) {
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
    
    private void validateRange(double value) throws invalidrangeexception {
        if (value < MIN_VALUE || value > MAX_VALUE) {
            throw new invalidrangeexception("Значение должно быть в диапазоне от " + MIN_VALUE + " до " + MAX_VALUE + "\n", value);
        }
    }
    
    public double getLowerLimit() {
        return LowerLimit;
    }
    
    public double getUpperLimit() {
        return UpperLimit;
    }
    
    public double getRange() {
        return Range;
    }
    
    public double getResult() {
        return Result;
    }
    
    public void setResult(double Result) {
        this.Result = Result;
    }
    
    // Добавляем сеттеры для полей (нужны для десериализации)
    public void setLowerLimit(double LowerLimit) {
        this.LowerLimit = LowerLimit;
    }
    
    public void setUpperLimit(double UpperLimit) {
        this.UpperLimit = UpperLimit;
    }
    
    public void setRange(double Range) {
        this.Range = Range;
    }
    
    public double CalcIntegral(double LowerLimit, double UpperLimit, double Range) {
        double start, h, sumS = 0;
        start = LowerLimit;
        
        do {
            h = Math.min(Range, (UpperLimit - start));
            sumS += h * (Math.sin(start) + Math.sin(start + h)) / 2;
            start += h;
        } while ((start) < UpperLimit);
        
        return sumS;
    }
    
    // Переопределяем toString для удобного отображения
    @Override
    public String toString() {
        return String.format("Нижний: %.4f, Верхний: %.4f, Шаг: %.4f, Результат: %.6f", 
                           LowerLimit, UpperLimit, Range, Result);
    }
}