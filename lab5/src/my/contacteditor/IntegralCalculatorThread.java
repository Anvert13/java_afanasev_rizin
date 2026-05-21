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
        try {
            // Вычисляем интеграл
            result = recintegral.CalcIntegral(
                recintegral.getLowerLimit(),
                recintegral.getUpperLimit(),
                recintegral.getRange()
            );
            recintegral.setResult(result);
            
            // Обновляем таблицу в потоке обработки событий
            SwingUtilities.invokeLater(() -> {
                if (rowIndex < tableModel.getRowCount()) {
                    tableModel.setValueAt(result, rowIndex, 3);
                    parentUI.updateIntegralInCollection(rowIndex, recintegral);
                }
            });
        } catch (Exception e) {
            SwingUtilities.invokeLater(() -> {
                parentUI.showError("Ошибка вычисления: " + e.getMessage());
            });
        }
    }
}