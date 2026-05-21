package my.contacteditor;

import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class IntegralCalculatorThread extends Thread {
    private final Recintegral recintegral;
    private final DefaultTableModel tableModel;
    private final int rowIndex;
    private final ContactEditorUI parentUI;
    private double result;
    
    public IntegralCalculatorThread(Recintegral recintegral,
                                   DefaultTableModel tableModel,
                                   int rowIndex,
                                   ContactEditorUI parentUI) {
        this.recintegral = recintegral;
        this.tableModel = tableModel;
        this.rowIndex = rowIndex;
        this.parentUI = parentUI;
    }
    
    @Override
    public void run() {
        System.out.println("Поток " + Thread.currentThread().getId() + " начал вычисление для строки " + rowIndex);
        try {
            result = recintegral.CalcIntegral(
                recintegral.getLowerLimit(),
                recintegral.getUpperLimit(),
                recintegral.getRange()
            );
            recintegral.setResult(result);
            
            System.out.println("Поток " + Thread.currentThread().getId() + " закончил вычисление. Результат: " + result);
            
            SwingUtilities.invokeLater(() -> {
                if (rowIndex < tableModel.getRowCount()) {
                    tableModel.setValueAt(result, rowIndex, 3);
                    parentUI.updateIntegralInCollection(rowIndex, recintegral);
                }
            });
        } catch (Exception e) {
            System.err.println("Ошибка в потоке: " + e.getMessage());
            SwingUtilities.invokeLater(() -> {
                parentUI.showError("Ошибка вычисления: " + e.getMessage());
            });
        }
    }
    
    public double getResult() {
        return result;
    }
}