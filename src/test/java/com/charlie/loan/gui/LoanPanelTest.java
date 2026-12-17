package com.charlie.loan.gui;

import com.charlie.loan.view.LoanPanel;
import com.charlie.loan.model.ApplicationStatus;
import com.charlie.loan.model.RepaymentMethod;
import java.awt.*;
import javax.swing.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LoanPanelTest {
    private static Component find(Container c,String name) {
        for(Component x:c.getComponents()) {
            if(name.equals(x.getName())) return x;
            if(x instanceof Container child) {
                Component y=find(child,name); if(y!=null)return y;
            }
        }
        return null;
    }
    private static void text(LoanPanel p,String field,String value) {
        ((JTextField)find(p,field)).setText(value);
    }
    private static void click(LoanPanel p,String name) { ((JButton)find(p,name)).doClick(0); }
    private static String result(LoanPanel p) { return ((JTextArea)find(p,"result")).getText(); }
    @Test void guiActionsOnEventThread() throws Exception {
        SwingUtilities.invokeAndWait(()-> {
            LoanPanel p=new LoanPanel();
            click(p,"submit"); assertTrue(result(p).contains("APPROVED"));
            assertEquals(1,((JTable)find(p,"records")).getRowCount());
            assertFalse(((JTable)find(p,"records")).getModel().isCellEditable(0,0));
            text(p,"income","bad"); click(p,"submit"); assertTrue(result(p).contains("操作失敗"));
            text(p,"name","Bob");text(p,"age","23");text(p,"income","30000");text(p,"debt","12000");
            text(p,"years","1");text(p,"defaults","1");text(p,"amount","300000");text(p,"term","24");
            click(p,"submit");assertTrue(result(p).contains("MANUAL_REVIEW"));
            text(p,"id","2");click(p,"approve");assertTrue(result(p).contains("APPROVED"));
            click(p,"submit");text(p,"id","3");click(p,"reject");assertTrue(result(p).contains("REJECTED"));
            click(p,"submit");text(p,"id","4");click(p,"cancel");assertTrue(result(p).contains("CANCELLED"));
            text(p,"keyword","Bob");((JComboBox<?>)find(p,"status")).setSelectedItem(ApplicationStatus.CANCELLED);
            click(p,"filter");assertEquals(1,((JTable)find(p,"records")).getRowCount());
            click(p,"schedule"); assertTrue(result(p).contains("總利息"));
            ((JComboBox<?>)find(p,"method")).setSelectedItem(RepaymentMethod.EQUAL_PRINCIPAL);
            click(p,"schedule"); assertTrue(result(p).contains("總還款"));
            click(p,"early");assertTrue(result(p).contains("剩餘本金"));
            click(p,"late");assertTrue(result(p).contains("逾期費"));
        });
    }
}
