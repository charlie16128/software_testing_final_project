package com.charlie.loan.view;

import com.charlie.loan.model.*;
import com.charlie.loan.service.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.function.Supplier;

/** Swing view; can be constructed and tested headlessly. */
public final class LoanPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color INK = new Color(30, 42, 64);
    private static final Color MUTED = new Color(79, 91, 114);
    private static final Color CANVAS = new Color(242, 245, 251);
    private static final Color BORDER = new Color(208, 217, 235);
    private static final Color ACCENT = new Color(47, 81, 157);
    private static final Font UI_FONT = new Font("Microsoft JhengHei UI", Font.PLAIN, 14);
    private final ApplicationRegistry registry = new ApplicationRegistry();
    private final JTextArea result = new JTextArea(9, 34);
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
        super(new BorderLayout(16, 12));
        setBackground(CANVAS);
        setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new GridLayout(0, 1, 0, 3));
        header.setOpaque(false);
        header.add(label("貸款評分與審核系統", 27, true));
        summary.setFont(UI_FONT.deriveFont(13f));
        summary.setForeground(MUTED);
        header.add(summary);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setName("workspaceTabs");
        tabs.setBackground(CANVAS);
        tabs.setForeground(INK);
        tabs.setFont(UI_FONT.deriveFont(Font.BOLD));
        tabs.setUI(new BasicTabbedPaneUI() {
            @Override protected void installDefaults() {
                super.installDefaults();
                tabInsets = new Insets(10, 18, 10, 18);
                contentBorderInsets = new Insets(8, 0, 0, 0);
                selectedTabPadInsets = new Insets(0, 0, 0, 0);
            }

            @Override protected void paintTabBackground(Graphics g, int placement, int index,
                    int x, int y, int width, int height, boolean selected) {
                g.setColor(selected ? Color.WHITE : CANVAS);
                g.fillRect(x, y, width, height);
                g.setColor(selected ? ACCENT : BORDER);
                g.fillRect(x, y + height - 2, width, 2);
            }

            @Override protected void paintTabBorder(Graphics g, int placement, int index,
                    int x, int y, int width, int height, boolean selected) {}

            @Override protected void paintContentBorder(Graphics g, int placement, int selectedIndex) {}
        });
        tabs.addTab("貸款申請", applicationTab());
        tabs.addTab("案件管理", registryTab());
        tabs.addTab("還款明細", scheduleTab());
        tabs.addTab("提前還款與逾期", settlementTab());
        add(tabs, BorderLayout.CENTER);

        result.setEditable(false);
        result.setLineWrap(true);
        result.setWrapStyleWord(true);
        result.setName("result");
        result.setFont(UI_FONT);
        result.setForeground(INK);
        result.setMargin(new Insets(10, 12, 10, 12));
        result.setBackground(new Color(248, 250, 255));
        result.setText("完成送出、查詢或試算後，這裡會顯示操作結果。");
        JScrollPane output = new JScrollPane(result);
        output.setBorder(BorderFactory.createLineBorder(BORDER));
        output.setPreferredSize(new Dimension(338, 310));
        JPanel aside = card("操作結果", output);
        add(aside, BorderLayout.EAST);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        refresh();
    }

    private static JLabel label(String text, float size, boolean bold) {
        JLabel label = new JLabel(text);
        label.setFont(UI_FONT.deriveFont(bold ? Font.BOLD : Font.PLAIN, size));
        label.setForeground(bold ? INK : MUTED);
        return label;
    }

    private static JTextField field(String name, String initial) {
        JTextField field = new JTextField(initial, 12);
        field.setName(name);
        field.setFont(UI_FONT);
        field.setForeground(INK);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(7, 9, 7, 9)));
        return field;
    }

    private static JPanel form() {
        JPanel form = new JPanel(new GridLayout(0, 2, 12, 10));
        form.setOpaque(false);
        return form;
    }

    private static void row(JPanel panel, String text, JComponent value) {
        JPanel cell = new JPanel(new BorderLayout(0, 4));
        cell.setOpaque(false);
        JLabel label = label(text.isEmpty() ? " " : text, 13, false);
        label.setLabelFor(value);
        value.setFont(UI_FONT);
        cell.add(label, BorderLayout.NORTH);
        cell.add(value, BorderLayout.CENTER);
        panel.add(cell);
    }

    private static JPanel card(String title, JComponent body) {
        JPanel card = new JPanel(new BorderLayout(0, 13));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                BorderFactory.createEmptyBorder(16, 17, 16, 17)));
        card.add(label(title, 18, true), BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    private static JPanel wrap(String title, JPanel form) {
        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Color.WHITE);
        body.add(form, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return card(title, scroll);
    }
    private static BigDecimal decimal(JTextField f) { return new BigDecimal(f.getText().strip()); }
    private static int integer(JTextField f) { return Integer.parseInt(f.getText().strip()); }
    private JButton button(String name,String text,Supplier<String> task) {
        JButton b = new JButton(text);
        b.setName(name);
        boolean primary = switch (name) {
            case "submit", "approve", "schedule", "early", "late" -> true;
            default -> false;
        };
        b.setBackground(primary ? ACCENT : Color.WHITE);
        b.setForeground(primary ? Color.WHITE : INK);
        b.setOpaque(true);
        b.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(primary ? ACCENT : BORDER),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.addActionListener(e -> {
            try {
                result.setForeground(INK);
                result.setText(task.get());
                result.setCaretPosition(0);
                refresh();
            }
            catch (IllegalArgumentException | IllegalStateException | com.charlie.loan.exception.InvalidApplicationException ex) {
                result.setForeground(new Color(152, 47, 44));
                result.setText("操作失敗：" + (ex instanceof NumberFormatException
                        ? "請檢查金額、期數和其他數字欄位的格式。" : ex.getMessage()));
                result.setCaretPosition(0);
            }
        });
        return b;
    }
    private JPanel applicationTab() {
        JPanel p=form();
        JTextField name=field("name","範例申請人"), age=field("age","35"), income=field("income","80000"),
                debt=field("debt","10000"), years=field("years","6"), defaults=field("defaults","0"),
                amount=field("amount","500000"), term=field("term","36"), collateral=field("collateral","1000000");
        JComboBox<LoanProduct> product=new JComboBox<>(LoanProduct.values()); product.setName("product");
        row(p,"姓名",name); row(p,"年齡",age); row(p,"月收入（元）",income); row(p,"每月負債（元）",debt);
        row(p,"年資",years); row(p,"違約次數",defaults); row(p,"申請金額（元）",amount); row(p,"期數",term);
        row(p,"貸款產品",product); row(p,"擔保品價值（元，信貸免填）",collateral);
        row(p,"",button("submit","送出審核",() -> {
            Applicant a=new Applicant(name.getText(),integer(age),decimal(income),decimal(debt),integer(years),integer(defaults));
            var e=registry.submit(new LoanApplication(a,decimal(amount),integer(term)),
                    (LoanProduct)product.getSelectedItem(),product.getSelectedItem() == LoanProduct.PERSONAL ? BigDecimal.ZERO : decimal(collateral));
            return describe(e);
        }));
        return wrap("申請資料", p);
    }
    private JPanel registryTab() {
        JPanel p = new JPanel(new BorderLayout(0, 12)), controls = form();
        p.setOpaque(false);
        status.addItem("全部"); for (ApplicationStatus value:ApplicationStatus.values()) status.addItem(value);
        status.setName("status"); row(controls,"姓名查詢",keyword); row(controls,"狀態篩選",status);
        JTextField id=field("id","1"), reason=field("reason","人工覆核確認");
        row(controls,"案件編號",id); row(controls,"原因",reason);
        row(controls,"",button("filter","更新清單",() -> "查詢完成"));
        row(controls,"",button("approve","人工核准",() -> describe(registry.review(integer(id),true,reason.getText()))));
        row(controls,"",button("reject","人工拒絕",() -> describe(registry.review(integer(id),false,reason.getText()))));
        row(controls,"",button("cancel","取消案件",() -> describe(registry.cancel(integer(id)))));
        table.setName("records");
        table.setAutoCreateRowSorter(true);
        table.setFont(UI_FONT);
        table.setRowHeight(31);
        table.setShowVerticalLines(false);
        table.setGridColor(BORDER);
        table.setSelectionBackground(new Color(222, 233, 251));
        table.setSelectionForeground(INK);
        table.getTableHeader().setFont(UI_FONT.deriveFont(Font.BOLD));
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            int selected = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && selected >= 0) {
                int modelRow = table.convertRowIndexToModel(selected);
                id.setText(records.getValueAt(modelRow, 0).toString());
            }
        });
        JScrollPane listing = tableScroll(table);
        p.add(controls, BorderLayout.NORTH);
        p.add(listing, BorderLayout.CENTER);
        return card("案件清單", p);
    }

    private static JScrollPane tableScroll(JTable table) {
        JScrollPane listing = new JScrollPane(table);
        listing.setColumnHeaderView(table.getTableHeader());
        listing.setBorder(BorderFactory.createLineBorder(BORDER));
        listing.getViewport().setBackground(Color.WHITE);
        return listing;
    }
    private JPanel scheduleTab() {
        JPanel form = form();
        JTextField principal = field("principal", "100000"), rate = field("rate", "0.035"),
                months = field("months", "12");
        JComboBox<RepaymentMethod> method = new JComboBox<>(RepaymentMethod.values());
        method.setName("method");
        DefaultTableModel schedule = new DefaultTableModel(
                new Object[]{"期數", "本金", "利息", "月付", "剩餘本金"}, 0);
        JTable scheduleTable = new JTable(schedule);
        scheduleTable.setEnabled(false);
        scheduleTable.setFont(UI_FONT);
        scheduleTable.setRowHeight(28);
        scheduleTable.setShowVerticalLines(false);
        scheduleTable.setGridColor(BORDER);
        scheduleTable.getTableHeader().setFont(UI_FONT.deriveFont(Font.BOLD));
        scheduleTable.getTableHeader().setReorderingAllowed(false);

        row(form, "本金（元）", principal);
        row(form, "年利率（0.035 代表 3.5%）", rate);
        row(form, "期數", months);
        row(form, "還款方式", method);
        row(form, "", button("schedule", "產生還款明細", () -> {
            var result = new PaymentScheduleService().schedule(decimal(principal), decimal(rate),
                    integer(months), (RepaymentMethod) method.getSelectedItem());
            schedule.setRowCount(0);
            for (var instalment : result.rows()) {
                schedule.addRow(new Object[]{instalment.month(), money(instalment.principal()),
                        money(instalment.interest()), money(instalment.payment()), money(instalment.balance())});
            }
            return "還款明細已產生\n\n總利息：" + money(result.totalInterest())
                    + "\n總還款：" + money(result.totalPaid());
        }));
        JPanel body = new JPanel(new BorderLayout(0, 12));
        body.setOpaque(false);
        body.add(form, BorderLayout.NORTH);
        body.add(tableScroll(scheduleTable), BorderLayout.CENTER);
        return card("還款試算條件", body);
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
        return wrap("提前還款與逾期費用", p);
    }
    private static String describe(ApplicationRegistry.Entry e) {
        LoanDecision d=e.decision();
        return "案件 #" + e.id() + "  " + statusText(d.status()) + "（" + d.status() + "）"
                + "\n\n信用評分  " + d.creditScore()
                + "\n負債收入比  " + percent(d.debtToIncomeRatio())
                + "\n核准／建議金額  " + money(d.approvedAmount())
                + "\n年利率  " + percent(d.annualInterestRate())
                + "\n每月還款  " + money(d.monthlyPayment())
                + "\n總利息  " + money(d.totalInterest())
                + "\n\n審核說明\n" + String.join("；", d.reasons());
    }
    private static String statusText(ApplicationStatus status) {
        return switch (status) {
            case SUBMITTED -> "已送出";
            case APPROVED -> "核准";
            case REJECTED -> "拒絕";
            case MANUAL_REVIEW -> "待人工審核";
            case CANCELLED -> "已取消";
        };
    }

    private static String percent(BigDecimal value) {
        NumberFormat format = NumberFormat.getPercentInstance(Locale.TAIWAN);
        format.setMinimumFractionDigits(2);
        format.setMaximumFractionDigits(2);
        return format.format(value);
    }

    private static String money(BigDecimal value) {
        NumberFormat format = NumberFormat.getNumberInstance(Locale.TAIWAN);
        format.setMinimumFractionDigits(2);
        return "NT$ " + format.format(value);
    }

    private void refresh() {
        records.setRowCount(0);
        Object selected=status.getSelectedItem();
        for(var e:registry.search(keyword.getText(),selected instanceof ApplicationStatus s ? s : null)) {
            records.addRow(new Object[]{e.id(),e.application().applicant().name(),e.product(),e.decision().creditScore(),
                    statusText(e.decision().status()),e.decision().approvedAmount()});
        }
        var s=registry.statistics();
        summary.setText("案件 " + s.total() + "　·　核准 " + s.approved() + "　·　待審 " + s.pending()
                + "　·　拒絕 " + s.rejected() + "　·　已取消 " + s.cancelled() + "　·　核准總額 " + money(s.approvedAmount()));
    }
}
