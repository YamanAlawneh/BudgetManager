import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.nio.file.*;
import java.time.*;
import java.util.ArrayList;

public final class App {
    final Db db;
    final ArrayList<Module> modules = new ArrayList<>();
    final JTextArea output = new JTextArea(10,60);
    final JTextField month = new JTextField(YearMonth.now().toString(),8);
    final JLabel status = new JLabel("Register a user or sign in.");
    final JTabbedPane tabs = new JTabbedPane();

    App(Db db) throws Exception {
        this.db = db;
        // Individual branches contain only their assigned module.
        for (String name : new String[]{"Accounts","Categories","Transactions","Reports"}) {
            try {
                Module m = (Module)Class.forName(name).getDeclaredConstructor(Db.class).newInstance(db);
                modules.add(m);
                tabs.addTab(m.title(),panel(m));
            } catch (ClassNotFoundException absent) { /* module not merged yet */ }
        }
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED,Font.PLAIN,14));
        output.setMargin(new Insets(12,15,12,15));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        if (modules.isEmpty()) {
            status.setText("Shared project setup");
            output.setText("No feature modules installed. Add the assigned module files and restart.");
        } else if (modules.stream().noneMatch(m -> m.getClass().getSimpleName().equals("Accounts"))) {
            status.setText("Sign-in requires the Accounts module.");
        }
        month.addActionListener(e -> execute(null,0,new String[0]));
    }

    JPanel panel(Module module) {
        var container = new JPanel(new BorderLayout(18,0));
        container.setBorder(new EmptyBorder(15,15,15,15));
        String[][] forms = module.forms();
        var list = new JList<String>(java.util.Arrays.stream(forms).map(r -> r[0]).toArray(String[]::new));
        list.setFixedCellHeight(36);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        var form = new JPanel(new GridLayout(0,2,10,10));
        list.addListSelectionListener(event -> {
            int index = list.getSelectedIndex();
            if (index<0 || event.getValueIsAdjusting()) return;
            form.removeAll();
            var fields = new ArrayList<JTextField>();
            String[] labels = forms[index];
            for (int i=1;i<labels.length;i++) {
                form.add(new JLabel(labels[i]));
                JTextField field = labels[i].contains("password") ? new JPasswordField(16) : new JTextField(16);
                fields.add(field);
                form.add(field);
            }
            JButton submit = new JButton(labels[0].substring(4));
            submit.addActionListener(e -> {
                var values = fields.stream().map(f -> f instanceof JPasswordField p
                        ? new String(p.getPassword()) : f.getText()).toArray(String[]::new);
                for (var f: fields) if (f instanceof JPasswordField) f.setText("");
                if (labels[0].startsWith("14")) {
                    boolean confirmed = JOptionPane.showConfirmDialog(container,
                            "Delete transaction " + values[0] + "?", "Confirm deletion",
                            JOptionPane.YES_NO_OPTION)==JOptionPane.YES_OPTION;
                    values = new String[]{values[0],Boolean.toString(confirmed)};
                }
                execute(module,index,values);
            });
            form.add(new JLabel("")); form.add(submit);
            form.revalidate(); form.repaint();
        });
        list.setSelectedIndex(0);
        container.add(new JScrollPane(list),BorderLayout.WEST);
        var right = new JPanel(new BorderLayout());
        right.add(form,BorderLayout.NORTH);
        container.add(right);
        return container;
    }

    void execute(Module module,int index,String[] values) {
        output.setText("");
        try {
            boolean guestAction = module!=null && module.forms()[index][0].matches("0[12].*");
            if (!guestAction) Db.require(db.user!=0,"Please sign in first");
            db.month = YearMonth.parse(month.getText().strip());
            Db.require(db.month.getYear()>0 && db.month.getYear()<=9999,"Invalid year");
            String result = module==null ? "" : module.run(index,values);
            StringBuilder view = new StringBuilder(result);
            if (db.user!=0 && (module==null || !module.forms()[index][0].matches("(16|17|20).*"))) {
                for (var m: modules) view.append("\n").append(m.summary());
            }
            output.setText(view.toString().strip());
            output.setCaretPosition(0);
            status.setText(db.user==0 ? "Sign in to continue" : "Account #"+db.user+"   |   "+db.month);
        } catch (Exception ex) {
            status.setText(db.user==0 ? "Sign in to continue" : "Account #"+db.user);
            output.setText(ex instanceof DateTimeException ? "Use YYYY-MM" : ex.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(Path.of("data"));
        Db db = new Db("jdbc:h2:./data/budget");
        SwingUtilities.invokeLater(() -> {
            try {
                App app = new App(db);
                JFrame frame = new JFrame("Budget Manager");
                frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                var bar = new JPanel(new FlowLayout(FlowLayout.LEFT,16,12));
                bar.setBackground(new Color(18,59,76));
                var heading = new JLabel("BUDGET MANAGER     /     Month (YYYY-MM)");
                heading.setForeground(Color.WHITE);
                app.status.setForeground(Color.WHITE);
                bar.add(heading); bar.add(app.month); bar.add(app.status);
                frame.add(bar,BorderLayout.NORTH);
                frame.add(app.tabs);
                frame.add(new JScrollPane(app.output),BorderLayout.SOUTH);
                frame.setSize(890,620);
                frame.setLocationRelativeTo(null);
                frame.setVisible(true);
            } catch (Exception e) { JOptionPane.showMessageDialog(null,e.getMessage()); }
        });
    }
}

