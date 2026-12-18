package com.charlie.loan.view;

import com.charlie.loan.model.*;
import com.charlie.loan.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.function.Supplier;

/** Swing view; can be constructed and tested headlessly. */
public final class LoanPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(32,49,70);
    private final ApplicationRegistry registry = new ApplicationRegistry();
    private final JTextArea result = new JTextArea(8,48);
    private final JLabel summary = new JLabel();
    private final DefaultTableModel records = new DefaultTableModel(
            new Object[]{"編號","申請人","產品","分數","狀態","金額"},0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(records);
    private final JTextField keyword = field("keyword","");
    private final JComboBox<Object> status = new JComboBox<>();
    public LoanPanel() {
        super(new BorderLayout(12,12));
        setBorder(BorderFactory.createEmptyBorder(18,18,18,18));
        JLabel title = new JLabel("貸款評分與審核系統");
        title.setFont(title.getFont().deriveFont(Font.BOLD,24f)); title.setForeground(INK);
        add(title,BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("貸款申請", applicationTab());
        tabs.addTab("案件管理", registryTab());
        tabs.addTab("還款明細", scheduleTab());
        tabs.addTab("提前／逾期試算", settlementTab());
        add(tabs,BorderLayout.CENTER);
        result.setEditable(false); result.setLineWrap(true); result.setWrapStyleWord(true);
        result.setName("result");
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(summary,BorderLayout.NORTH); bottom.add(new JScrollPane(result),BorderLayout.CENTER);
        add(bottom,BorderLayout.SOUTH);
        refresh();
    }
    private static JTextField field(String name,String initial) {
        JTextField f=new JTextField(initial,12); f.setName(name); return f;
    }
    private static JPanel form() { return new JPanel(new GridLayout(0,2,8,8)); }
    private static void row(JPanel panel,String label,Component value) {
        panel.add(new JLabel(label)); panel.add(value);
    }
    private static JPanel wrap(JPanel form) {
        JPanel p=new JPanel(new BorderLayout()); p.setBorder(BorderFactory.createEmptyBorder(12,12,12,12));
        p.add(form,BorderLayout.NORTH); return p;
    }
    private static BigDecimal decimal(JTextField f) { return new BigDecimal(f.getText().strip()); }
    private static int integer(JTextField f) { return Integer.parseInt(f.getText().strip()); }
    private JButton button(String name,String text,Supplier<String> task) {
        JButton b=new JButton(text); b.setName(name);
        b.addActionListener(e -> {
            try { result.setText(task.get()); refresh(); }
            catch (IllegalArgumentException | IllegalStateException | com.charlie.loan.exception.InvalidApplicationException ex) {
                result.setText("操作失敗："+ex.getMessage());
            }
        });
        return b;
    }
    private JPanel applicationTab() {
        JPanel p=form();
        JTextField name=field("name","王小明"), age=field("age","35"), income=field("income","80000"),
                debt=field("debt","10000"), years=field("years","6"), defaults=field("defaults","0"),
                amount=field("amount","500000"), term=field("term","36"), collateral=field("collateral","1000000");
        JComboBox<LoanProduct> product=new JComboBox<>(LoanProduct.values()); product.setName("product");
        row(p,"姓名",name); row(p,"年齡",age); row(p,"月收入",income); row(p,"每月負債",debt);
        row(p,"年資",years); row(p,"違約次數",defaults); row(p,"申請金額",amount); row(p,"期數",term);
        row(p,"貸款產品",product); row(p,"擔保品價值（信貸不使用）",collateral);
        row(p,"",button("submit","送出審核",() -> {
            Applicant a=new Applicant(name.getText(),integer(age),decimal(income),decimal(debt),integer(years),integer(defaults));
            var e=registry.submit(new LoanApplication(a,decimal(amount),integer(term)),
                    (LoanProduct)product.getSelectedItem(),decimal(collateral));
            return describe(e);
        }));
        return wrap(p);
    }
    private JPanel registryTab() {
        JPanel p=new JPanel(new BorderLayout(8,8)), controls=form();
        status.addItem("全部"); for (ApplicationStatus value:ApplicationStatus.values()) status.addItem(value);
        status.setName("status"); row(controls,"姓名查詢",keyword); row(controls,"狀態篩選",status);
        JTextField id=field("id","1"), reason=field("reason","人工覆核確認");
        row(controls,"案件編號",id); row(controls,"原因",reason);
        row(controls,"",button("filter","更新清單",() -> "查詢完成"));
        row(controls,"",button("approve","人工核准",() -> describe(registry.review(integer(id),true,reason.getText()))));
        row(controls,"",button("reject","人工拒絕",() -> describe(registry.review(integer(id),false,reason.getText()))));
        row(controls,"",button("cancel","取消案件",() -> describe(registry.cancel(integer(id)))));
        table.setName("records"); table.setAutoCreateRowSorter(true);
        p.add(controls,BorderLayout.NORTH); p.add(new JScrollPane(table),BorderLayout.CENTER);
        return p;
    }
    private JPanel scheduleTab() {
        JPanel p=form();
        JTextField principal=field("principal","100000"), rate=field("rate","0.035"), months=field("months","12");
        JComboBox<RepaymentMethod> method=new JComboBox<>(RepaymentMethod.values()); method.setName("method");
        row(p,"本金",principal); row(p,"年利率（小數）",rate); row(p,"期數",months); row(p,"還款方式",method);
        row(p,"",button("schedule","產生還款明細",() -> {
            var s=new PaymentScheduleService().schedule(decimal(principal),decimal(rate),integer(months),
                    (RepaymentMethod)method.getSelectedItem());
            StringBuilder out=new StringBuilder("期數 | 本金 | 利息 | 月付 | 餘額\n");
            for(var x:s.rows()) out.append(x.month()).append(" | ").append(x.principal()).append(" | ")
                    .append(x.interest()).append(" | ").append(x.payment()).append(" | ").append(x.balance()).append("\n");
            return out.append("總利息：").append(s.totalInterest()).append(" 總還款：").append(s.totalPaid()).toString();
        }));
        return wrap(p);
    }
    private JPanel settlementTab() {
        JPanel p=form(); SettlementService service=new SettlementService();
        JTextField remaining=field("remaining","100000"), payment=field("payment","20000"), elapsed=field("elapsed","10"),
                due=field("due","10000"), days=field("days","10");
        row(p,"剩餘本金",remaining); row(p,"提前還款金額",payment); row(p,"已還期數",elapsed);
        row(p,"",button("early","提前還款試算",() -> {
            var x=service.earlyPayment(decimal(remaining),decimal(payment),integer(elapsed));
            return "手續費："+x.fee()+"；剩餘本金："+x.remaining()+"；合計："+x.total();
        }));
        row(p,"本期應繳",due); row(p,"逾期天數",days);
        row(p,"",button("late","逾期費用試算",() -> {
            var x=service.latePayment(decimal(due),integer(days));
            return x.status()+"；逾期費："+x.fee()+"；合計："+x.total();
        }));
        return wrap(p);
    }
    private static String describe(ApplicationRegistry.Entry e) {
        LoanDecision d=e.decision();
        return "案件 #"+e.id()+"｜"+d.status()+"｜信用評分 "+d.creditScore()+"｜風險 "+d.riskLevel()
                +"\nDTI："+d.debtToIncomeRatio()+"｜核准／建議金額："+d.approvedAmount()+"｜年利率："+d.annualInterestRate()
                +"\n每月還款："+d.monthlyPayment()+"｜總利息："+d.totalInterest()+"\n"+String.join("；",d.reasons());
    }
    private void refresh() {
        records.setRowCount(0);
        Object selected=status.getSelectedItem();
        for(var e:registry.search(keyword.getText(),selected instanceof ApplicationStatus s ? s : null)) {
            records.addRow(new Object[]{e.id(),e.application().applicant().name(),e.product(),e.decision().creditScore(),
                    e.decision().status(),e.decision().approvedAmount()});
        }
        var s=registry.statistics();
        summary.setText("總案件 "+s.total()+"｜核准 "+s.approved()+"｜拒絕 "+s.rejected()+"｜人工審核 "+s.pending()
                +"｜取消 "+s.cancelled()+"｜總核准金額 "+s.approvedAmount());
    }
}
