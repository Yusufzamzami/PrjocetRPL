package libraryapp.ui;

import libraryapp.model.*;
import libraryapp.storage.Storage;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.*;
import java.util.stream.Collectors;

public class MainFrame extends JFrame {
    private List<Member> members;
    private List<Book> books;
    private List<Transaction> transactions;

    private DefaultTableModel memberModel;
    private DefaultTableModel bookModel;
    private DefaultTableModel txModel;

    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Colors
    private final Color bgTop = new Color(6,10,28);
    private final Color bgMain = new Color(10,14,30);
    private final Color neon = new Color(0, 186, 255);
    private final Color cyanSoft = new Color(38,128,170);

    public MainFrame() {
        loadData();
        initUI();
        setTitle("Sistem Perpustakaan — Futuristic Neon Blue");
        setSize(1100,700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void loadData() {
        members = (List<Member>) Storage.loadMembers();
        books = (List<Book>) Storage.loadBooks();
        transactions = (List<Transaction>) Storage.loadTransactions();
    }

    private void saveAll() {
        Storage.saveMembers(members);
        Storage.saveBooks(books);
        Storage.saveTransactions(transactions);
    }

    private void initUI() {
        setLayout(new BorderLayout());
        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(bgTop);
        topBar.setPreferredSize(new Dimension(100,60));
        topBar.setBorder(new EmptyBorder(8,12,8,12));
        JLabel title = new JLabel("  I-Care Library");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setIconTextGap(12);
        topBar.add(title, BorderLayout.WEST);
        // Right status
        JLabel status = new JLabel("Ready");
        status.setForeground(cyanSoft);
        topBar.add(status, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);

        // Sidebar
        JPanel side = new JPanel();
        side.setBackground(bgMain);
        side.setPreferredSize(new Dimension(220, getHeight()));
        side.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx=0; gbc.fill=GridBagConstraints.HORIZONTAL; gbc.weightx=1; gbc.insets=new Insets(8,12,8,12);

        JLabel logo = new JLabel("  LIBRARY");
        logo.setForeground(neon);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridy=0; side.add(logo, gbc);

        RoundedButton btnMaster = new RoundedButton("Master"); btnMaster.setGlow(neon);
        RoundedButton btnTrans = new RoundedButton("Transaksi"); btnTrans.setGlow(neon);
        RoundedButton btnReport = new RoundedButton("Laporan"); btnReport.setGlow(neon);

        btnMaster.addActionListener(e -> showCard("master")); gbc.gridy=1; side.add(btnMaster, gbc);
        btnTrans.addActionListener(e -> showCard("trans")); gbc.gridy=2; side.add(btnTrans, gbc);
        btnReport.addActionListener(e -> showCard("report")); gbc.gridy=3; side.add(btnReport, gbc);

        gbc.weighty=1; gbc.gridy=4;
        side.add(new JLabel(), gbc);

        add(side, BorderLayout.WEST);

        // Content cards
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(bgMain);

        contentPanel.add(createMasterPanel(), "master");
        contentPanel.add(createTransactionPanel(), "trans");
        contentPanel.add(createReportPanel(), "report");

        add(contentPanel, BorderLayout.CENTER);

        // default
        showCard("master");
    }

    private void showCard(String name) {
        cardLayout.show(contentPanel, name);
    }

    private JPanel createMasterPanel() {
        JPanel p = new JPanel(new GridLayout(1,2,12,12));
        p.setBorder(new EmptyBorder(18,18,18,18));
        p.setBackground(bgMain);

        // Member side
        JPanel memberPanel = new JPanel(new BorderLayout());
        memberPanel.setBackground(new Color(12,16,38));
        memberPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0,0,0,50)),
            new EmptyBorder(12,12,12,12)
        ));
        memberModel = new DefaultTableModel(new Object[]{"ID","Nama","Telepon"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable tableMember = new JTable(memberModel);
        tableMember.setBackground(new Color(12,16,38));
        tableMember.setForeground(Color.WHITE);
        tableMember.setShowGrid(false);
        refreshMemberTable();
        memberPanel.add(new JScrollPane(tableMember), BorderLayout.CENTER);

        JPanel mbBtn = new JPanel();
        mbBtn.setBackground(memberPanel.getBackground());
        RoundedButton add = new RoundedButton("Tambah Member"); add.setGlow(neon);
        RoundedButton del = new RoundedButton("Hapus Member"); del.setGlow(neon);
        add.addActionListener(e->{
            String name = JOptionPane.showInputDialog(this, "Nama:");
            if (name==null || name.trim().isEmpty()) return;
            String phone = JOptionPane.showInputDialog(this, "Telepon:");
            if (phone==null) phone = "";
            members.add(new Member(name, phone));
            saveAll(); refreshMemberTable();
        });
        del.addActionListener(e->{
            int r = tableMember.getSelectedRow();
            if (r==-1) return;
            String id = (String) memberModel.getValueAt(r,0);
            members.removeIf(m -> m.getId().equals(id));
            saveAll(); refreshMemberTable();
        });
        mbBtn.add(add); mbBtn.add(del);
        memberPanel.add(mbBtn, BorderLayout.SOUTH);

        // Book side
        JPanel bookPanel = new JPanel(new BorderLayout());
        bookPanel.setBackground(new Color(12,16,38));
        bookPanel.setBorder(memberPanel.getBorder());
        bookModel = new DefaultTableModel(new Object[]{"ID","Judul","Pengarang","Tersedia"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable tableBook = new JTable(bookModel);
        tableBook.setBackground(new Color(12,16,38));
        tableBook.setForeground(Color.WHITE);
        refreshBookTable();
        bookPanel.add(new JScrollPane(tableBook), BorderLayout.CENTER);

        JPanel bkBtn = new JPanel();
        bkBtn.setBackground(bookPanel.getBackground());
        RoundedButton addb = new RoundedButton("Tambah Buku"); addb.setGlow(neon);
        RoundedButton delb = new RoundedButton("Hapus Buku"); delb.setGlow(neon);
        addb.addActionListener(e->{
            Objects.requireNonNull(e);
            String title = JOptionPane.showInputDialog(this, "Judul:");
            if (title==null || title.trim().isEmpty()) return;
            String author = JOptionPane.showInputDialog(this, "Pengarang:");
            if (author==null) author = "";
            books.add(new Book(title, author));
            saveAll(); refreshBookTable()
        });
        delb.addActionListener(e->{
            int r = tableBook.getSelectedRow();
            if (r==-1) return;
            String id = (String) bookModel.getValueAt(r,0);
            books.removeIf(b -> b.getId().equals(id));
            saveAll(); refreshBookTable();
        });
        bkBtn.add(addb); bkBtn.add(delb);
        bookPanel.add(bkBtn, BorderLayout.SOUTH);

        p.add(memberPanel);
        p.add(bookPanel);
        return p;
    }

    private JPanel createTransactionPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(new EmptyBorder(18,18,18,18));
        p.setBackground(bgMain);

        txModel = new DefaultTableModel(new Object[]{"ID","Member","Book","Pinjam","Kembali","Rusak","Denda"},0) {
            public boolean isCellEditable(int r,int c){return false;}
        };
        JTable table = new JTable(txModel);
        table.setBackground(new Color(12,16,38));
        table.setForeground(Color.WHITE);
        refreshTxTable();

        JPanel btns = new JPanel();
        btns.setBackground(p.getBackground());
        RoundedButton borrow = new RoundedButton("Peminjaman"); borrow.setGlow(neon);
        RoundedButton ret = new RoundedButton("Pengembalian"); ret.setGlow(neon);
        RoundedButton del = new RoundedButton("Hapus Transaksi"); del.setGlow(neon);

        borrow.addActionListener(e -> {
            if (members.isEmpty() || books.stream().noneMatch(Book::isAvailable)) {
                JOptionPane.showMessageDialog(this, "Pastikan ada member dan buku tersedia.");
                return;
            }
            Member m = (Member) JOptionPane.showInputDialog(this, "Pilih member:", "Member", JOptionPane.PLAIN_MESSAGE, null, members.toArray(), members.get(0));
            Book b = (Book) JOptionPane.showInputDialog(this, "Pilih buku:", "Buku", JOptionPane.PLAIN_MESSAGE, null, books.stream().filter(Book::isAvailable).toArray(), null);
            if (m==null || b==null) return;
            Transaction tx = new Transaction(m.getId(), b.getId(), LocalDate.now());
            transactions.add(tx);
            b.setAvailable(false);
            saveAll();
            refreshBookTable();
            refreshTxTable();
        });

        ret.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r==-1) { JOptionPane.showMessageDialog(this, "Pilih transaksi yang belum dikembalikan."); return; }
            String txId = (String) txModel.getValueAt(r,0);
            Transaction tx = transactions.stream().filter(t->t.getId().equals(txId)).findFirst().orElse(null);
            if (tx==null) return;
            if (tx.getReturnDate()!=null) { JOptionPane.showMessageDialog(this, "Transaksi sudah dikembalikan."); return; }
            int opt = JOptionPane.showConfirmDialog(this, "Apakah buku rusak?", "Rusak", JOptionPane.YES_NO_OPTION);
            boolean damaged = (opt==JOptionPane.YES_OPTION);
            LocalDate retDate = LocalDate.now();
            tx.setReturnDate(retDate);
            tx.setDamaged(damaged);
            long days = ChronoUnit.DAYS.between(tx.getBorrowDate(), retDate) + 1;
            int fine = 0;
            if (days > 1) {
                fine += (int)((days - 1) * 500);
            }
            if (damaged) fine += 20000;
            tx.setFine(fine);
            Book b = books.stream().filter(x->x.getId().equals(tx.getBookId())).findFirst().orElse(null);
            if (b!=null) b.setAvailable(true);
            saveAll();
            refreshBookTable();
            refreshTxTable();
            JOptionPane.showMessageDialog(this, "Denda: Rp " + fine);
        });

        del.addActionListener(e -> {
            int r = table.getSelectedRow();
            if (r==-1) return;
            String id = (String) txModel.getValueAt(r,0);
            transactions.removeIf(t->t.getId().equals(id));
            saveAll();
            refreshTxTable();
            refreshBookTable();
        });

        btns.add(borrow); btns.add(ret); btns.add(del);

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(btns, BorderLayout.SOUTH);
        return p;
    }

    private JPanel createReportPanel() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bgMain);
        p.setBorder(new EmptyBorder(18,18,18,18));
        JTextArea area = new JTextArea();
        area.setEditable(false);
        area.setBackground(new Color(6,10,28));
        area.setForeground(Color.WHITE);
        RoundedButton gen = new RoundedButton("Generate Laporan"); gen.setGlow(neon);
        gen.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("LAPORAN TRANSAKSI\n");
            sb.append("====================\n");
            for (Transaction t : transactions) {
                Member m = members.stream().filter(x->x.getId().equals(t.getMemberId())).findFirst().orElse(null);
                Book b = books.stream().filter(x->x.getId().equals(t.getBookId())).findFirst().orElse(null);
                sb.append("ID: ").append(t.getId()).append("\n");
                sb.append("Member: ").append(m==null?"-":m.getName()).append("\n");
                sb.append("Buku: ").append(b==null?"-":b.getTitle()).append("\n");
                sb.append("Pinjam: ").append(t.getBorrowDate()).append("\n");
                sb.append("Kembali: ").append(t.getReturnDate()==null?"-":t.getReturnDate()).append("\n");
                sb.append("Rusak: ").append(t.isDamaged()?"Ya":"Tidak").append("\n");
                sb.append("Denda: Rp ").append(t.getFine()).append("\n");
                sb.append("--------------------\n");
            }
            area.setText(sb.toString());
        });

        p.add(new JScrollPane(area), BorderLayout.CENTER);
        JPanel south = new JPanel();
        south.setBackground(p.getBackground());
        south.add(gen);
        p.add(south, BorderLayout.SOUTH);
        return p;
    }

    private void refreshMemberTable() {
        memberModel.setRowCount(0);
        for (Member m : members) {
            memberModel.addRow(new Object[]{m.getId(), m.getName(), m.getPhone()});
        }
    }
    private void refreshBookTable() {
        bookModel.setRowCount(0);
        for (Book b : books) {
            bookModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.isAvailable()?"Ya":"Tidak"});
        }
    }
    private void refreshTxTable() {
        txModel.setRowCount(0);
        for (Transaction t : transactions) {
            Member m = members.stream().filter(x->x.getId().equals(t.getMemberId())).findFirst().orElse(null);
            Book b = books.stream().filter(x->x.getId().equals(t.getBookId())).findFirst().orElse(null);
            txModel.addRow(new Object[]{
                t.getId(),
                m==null?"-":m.getName(),
                b==null?"-":b.getTitle(),
                t.getBorrowDate(),
                t.getReturnDate()==null?"-":t.getReturnDate(),
                t.isDamaged()?"Ya":"Tidak",
                "Rp " + t.getFine()
            });
        }
    }
}
