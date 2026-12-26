package akillifabrika.uygulama;

import akillifabrika.depo.DosyaDeposu;
import akillifabrika.istisna.UygunRobotBulunamadiException;
import akillifabrika.model.*;
import akillifabrika.servis.FabrikaServisi;
import akillifabrika.model.Robot;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Comparator;
import java.util.List;

public class FabrikaArayuz extends JFrame {

    private final FabrikaServisi servis;
    private final DosyaDeposu depo;

    // Renk paleti (sade krem & bordo)
    private static final Color ARKA_PLAN = new Color(248, 244, 238);
    private static final Color VURGU = new Color(114, 28, 44);
    private static final Color KART_BEYAZ = new Color(255, 253, 250);

    // Tablo modelleri
    private DefaultTableModel robotModel;
    private DefaultTableModel gorevModel;
    private DefaultTableModel bakimModel;
    private JLabel durumCubugu;

    // Robot filtre durumu
    private String aktifRobotFiltre = "TÜMÜ";
    private boolean sadeceBekleyenGorevler = false;
    private boolean sadeceYuksekOncelik = false;

    public FabrikaArayuz() {
        this.servis = new FabrikaServisi();
        this.depo = new DosyaDeposu();
        this.depo.verileriYukle(servis);

        setTitle("Akıllı Fabrika Robot Görev ve Bakım Yönetim Sistemi");
        setSize(980, 640);
        setMinimumSize(new Dimension(860, 540));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);

        // Kapatırken verileri otomatik kaydet
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                depo.verileriKaydet(servis);
                dispose();
                System.exit(0);
            }
        });

        arayuzuOlustur();
        tumTablolariYenile();
    }

    private void arayuzuOlustur() {
        JPanel anaPanel = new JPanel(new BorderLayout(0, 10));
        anaPanel.setBackground(ARKA_PLAN);
        anaPanel.setBorder(new EmptyBorder(12, 14, 10, 14));

        // Üst başlık çubuğu
        JPanel ustBar = new JPanel(new BorderLayout());
        ustBar.setBackground(VURGU);
        ustBar.setBorder(new EmptyBorder(12, 16, 12, 16));

        JLabel baslik = new JLabel("Akıllı Fabrika Yönetim Paneli");
        baslik.setForeground(Color.WHITE);
        baslik.setFont(new Font("SansSerif", Font.BOLD, 18));

        JButton kaydetBtn = new JButton("Verileri Kaydet");
        kaydetBtn.setFocusPainted(false);
        kaydetBtn.setBackground(KART_BEYAZ);
        kaydetBtn.setForeground(VURGU);
        kaydetBtn.addActionListener(e -> {
            depo.verileriKaydet(servis);
            durumGuncelle("Veriler data/ klasörüne kaydedildi.");
        });

        ustBar.add(baslik, BorderLayout.WEST);
        ustBar.add(kaydetBtn, BorderLayout.EAST);

        // Sekmeler
        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.setFont(new Font("SansSerif", Font.PLAIN, 13));
        sekmeler.addTab("Robotlar", robotSekmesiOlustur());
        sekmeler.addTab("Görevler", gorevSekmesiOlustur());
        sekmeler.addTab("Bakım & Arıza", bakimSekmesiOlustur());

        // Alt durum çubuğu
        durumCubugu = new JLabel("Sistem hazır. Veriler yüklendi.");
        durumCubugu.setFont(new Font("SansSerif", Font.PLAIN, 12));
        durumCubugu.setForeground(new Color(80, 70, 70));
        durumCubugu.setBorder(new EmptyBorder(4, 2, 0, 2));

        anaPanel.add(ustBar, BorderLayout.NORTH);
        anaPanel.add(sekmeler, BorderLayout.CENTER);
        anaPanel.add(durumCubugu, BorderLayout.SOUTH);

        setContentPane(anaPanel);
    }

    // ==================== ROBOTLAR SEKMESİ ====================
    private JPanel robotSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ARKA_PLAN);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Tablo
        robotModel = new DefaultTableModel(
                new String[]{"ID", "İsim", "Yetenek", "Durum", "Batarya (%)", "Ek Özellik"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tablo = new JTable(robotModel);
        tablo.setRowHeight(25);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tablo);

        // Üst filtre + silme çubuğu
        JPanel aracCubugu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aracCubugu.setBackground(ARKA_PLAN);

        JComboBox<String> filtreSecim = new JComboBox<>(
                new String[]{"TÜMÜ", "MÜSAİT - MONTAJ", "MÜSAİT - TAŞIMA", "MÜSAİT - KALİTEKONTROL"});
        filtreSecim.addActionListener(e -> {
            aktifRobotFiltre = (String) filtreSecim.getSelectedItem();
            robotTablosunuYenile();
        });

        JButton silBtn = new JButton("Seçili Robotu Sil");
        silBtn.addActionListener(e -> {
            int satir = tablo.getSelectedRow();
            if (satir == -1) {
                uyari("Lütfen silmek için tablodan bir robot seçin.");
                return;
            }
            int id = (int) robotModel.getValueAt(satir, 0);
            servis.robotSil(id);
            tumTablolariYenile();
            durumGuncelle("ID " + id + " numaralı robot silindi.");
        });

        aracCubugu.add(new JLabel("Filtre:"));
        aracCubugu.add(filtreSecim);
        aracCubugu.add(silBtn);

        // Alt: Yeni robot ekleme formu
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(KART_BEYAZ);
        form.setBorder(BorderFactory.createTitledBorder("Yeni Robot Ekle"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> turBox = new JComboBox<>(new String[]{"MONTAJ", "TAŞIMA", "KALİTEKONTROL"});
        JTextField isimField = new JTextField(12);
        JTextField bataryaField = new JTextField(6);
        JLabel ozellikLbl = new JLabel("Montaj Hızı (cm/s):");
        JTextField ozellikField = new JTextField(6);
        JButton ekleBtn = butonOlustur("Robot Ekle");

        turBox.addActionListener(e -> {
            String tur = (String) turBox.getSelectedItem();
            if ("MONTAJ".equals(tur)) {
                ozellikLbl.setText("Montaj Hızı (cm/s):");
            } else if ("TAŞIMA".equals(tur)) {
                ozellikLbl.setText("Taşıma Kapasitesi (kg):");
            } else {
                ozellikLbl.setText("Hassasiyet (1-10):");
            }
        });

        ekleBtn.addActionListener(e -> {
            String isim = isimField.getText().trim();
            if (isim.isEmpty()) {
                uyari("Robot ismi boş bırakılamaz.");
                return;
            }
            try {
                int batarya = Integer.parseInt(bataryaField.getText().trim());
                if (batarya < 0 || batarya > 100) {
                    uyari("Batarya 0 ile 100 arasında olmalıdır.");
                    return;
                }
                String tur = (String) turBox.getSelectedItem();
                if ("MONTAJ".equals(tur)) {
                    double hiz = Double.parseDouble(ozellikField.getText().trim());
                    if (hiz < 0) {
                        uyari("Montaj hızı 0 veya daha büyük olmalıdır.");
                        return;
                    }
                    servis.robotEkle(new MontajRobotu(isim, batarya, hiz));
                } else if ("TAŞIMA".equals(tur)) {
                    double kapasite = Double.parseDouble(ozellikField.getText().trim());
                    if (kapasite < 0) {
                        uyari("Taşıma kapasitesi 0 veya daha büyük olmalıdır.");
                        return;
                    }
                    servis.robotEkle(new TasimaRobotu(isim, batarya, kapasite));
                } else {
                    int hassasiyet = Integer.parseInt(ozellikField.getText().trim());
                    if (hassasiyet < 1 || hassasiyet > 10) {
                        uyari("Hassasiyet 1 ile 10 arasında olmalıdır.");
                        return;
                    }
                    servis.robotEkle(new KaliteKontrolRobotu(isim, batarya, hassasiyet));
                }
                isimField.setText("");
                bataryaField.setText("");
                ozellikField.setText("");
                tumTablolariYenile();
                durumGuncelle(isim + " robotu sisteme eklendi.");
            } catch (NumberFormatException ex) {
                uyari("Lütfen sayısal alanlara geçerli değerler girin.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Tür:"), gbc);
        gbc.gridx = 1; form.add(turBox, gbc);
        gbc.gridx = 2; form.add(new JLabel("İsim:"), gbc);
        gbc.gridx = 3; form.add(isimField, gbc);
        gbc.gridx = 4; form.add(new JLabel("Batarya (0-100):"), gbc);
        gbc.gridx = 5; form.add(bataryaField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(ozellikLbl, gbc);
        gbc.gridx = 1; form.add(ozellikField, gbc);
        gbc.gridx = 5; form.add(ekleBtn, gbc);

        panel.add(aracCubugu, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== GÖREVLER SEKMESİ ====================
    private JPanel gorevSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ARKA_PLAN);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        gorevModel = new DefaultTableModel(
                new String[]{"ID", "Tanım", "Gereken Yetenek", "Durum", "Öncelik", "Atanan Robot"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tablo = new JTable(gorevModel);
        tablo.setRowHeight(25);
        tablo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scroll = new JScrollPane(tablo);

        JPanel aracCubugu = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        aracCubugu.setBackground(ARKA_PLAN);

        JToggleButton bekleyenBtn = new JToggleButton("Sadece Bekleyenler");
        JToggleButton yuksekBtn = new JToggleButton("Yüksek Öncelik (≥3)");
        bekleyenBtn.addActionListener(e -> {
            sadeceBekleyenGorevler = bekleyenBtn.isSelected();
            if (sadeceBekleyenGorevler) {
                sadeceYuksekOncelik = false;
                yuksekBtn.setSelected(false);
            }
            gorevTablosunuYenile();
        });
        yuksekBtn.addActionListener(e -> {
            sadeceYuksekOncelik = yuksekBtn.isSelected();
            if (sadeceYuksekOncelik) {
                sadeceBekleyenGorevler = false;
                bekleyenBtn.setSelected(false);
            }
            gorevTablosunuYenile();
        });

        JButton silBtn = new JButton("Seçili Görevi Sil");
        silBtn.addActionListener(e -> {
            int satir = tablo.getSelectedRow();
            if (satir == -1) {
                uyari("Lütfen silmek için tablodan bir görev seçin.");
                return;
            }
            String tanim = (String) gorevModel.getValueAt(satir, 1);
            servis.gorevSil(tanim);
            tumTablolariYenile();
            durumGuncelle("'" + tanim + "' görevi silindi.");
        });

        aracCubugu.add(bekleyenBtn);
        aracCubugu.add(yuksekBtn);
        aracCubugu.add(silBtn);

        // Yeni görev formu
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        form.setBackground(KART_BEYAZ);
        form.setBorder(BorderFactory.createTitledBorder("Yeni Görev Ekle"));

        JTextField tanimField = new JTextField(16);
        JComboBox<String> yetenekBox = new JComboBox<>(new String[]{"MONTAJ", "TAŞIMA", "KALİTEKONTROL"});
        JSpinner oncelikSpinner = new JSpinner(new SpinnerNumberModel(3, 1, 5, 1));
        JButton ekleBtn = butonOlustur("Görev Ekle ve Ata");

        ekleBtn.addActionListener(e -> {
            String tanim = tanimField.getText().trim();
            if (tanim.isEmpty()) {
                uyari("Görev tanımı boş bırakılamaz.");
                return;
            }
            String yetenek = (String) yetenekBox.getSelectedItem();
            int oncelik = (int) oncelikSpinner.getValue();

            Gorev yeniGorev = new Gorev(tanim, yetenek, oncelik);
            servis.gorevEkle(yeniGorev);
            try {
                servis.gorevAtama(yeniGorev);
                durumGuncelle("'" + tanim + "' görevi atandı.");
            } catch (UygunRobotBulunamadiException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Bekleme Listesi", JOptionPane.INFORMATION_MESSAGE);
                durumGuncelle("'" + tanim + "' bekleme listesine alındı.");
            }
            tanimField.setText("");
            tumTablolariYenile();
        });

        form.add(new JLabel("Tanım:"));
        form.add(tanimField);
        form.add(new JLabel("Yetenek:"));
        form.add(yetenekBox);
        form.add(new JLabel("Öncelik (1-5):"));
        form.add(oncelikSpinner);
        form.add(ekleBtn);

        panel.add(aracCubugu, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== BAKIM & ARIZA SEKMESİ ====================
    private JPanel bakimSekmesiOlustur() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(ARKA_PLAN);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        bakimModel = new DefaultTableModel(
                new String[]{"Kayıt ID", "Tür", "Robot", "Açıklama"}, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
        JTable tablo = new JTable(bakimModel);
        tablo.setRowHeight(25);
        JScrollPane scroll = new JScrollPane(tablo);

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        form.setBackground(KART_BEYAZ);
        form.setBorder(BorderFactory.createTitledBorder("Arıza Bildir / Bakım Tamamla"));

        JTextField robotIdField = new JTextField(5);
        JTextField aciklamaField = new JTextField(24);
        JButton arizaBtn = butonOlustur("Arıza Bildir");
        JButton bakimBtn = butonOlustur("Bakım Tamamla");

        arizaBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(robotIdField.getText().trim());
                String aciklama = aciklamaField.getText().trim();
                if (aciklama.isEmpty()) {
                    uyari("Lütfen arıza açıklamasını yazın.");
                    return;
                }
                if (servis.robotBul(id) == null) {
                    uyari("Bu ID'ye sahip robot bulunamadı.");
                    return;
                }
                servis.arizaBildir(id, aciklama);
                robotIdField.setText("");
                aciklamaField.setText("");
                tumTablolariYenile();
                durumGuncelle("ID " + id + " için arıza kaydı oluşturuldu.");
            } catch (NumberFormatException ex) {
                uyari("Lütfen geçerli bir sayısal Robot ID girin.");
            }
        });

        bakimBtn.addActionListener(e -> {
            try {
                int id = Integer.parseInt(robotIdField.getText().trim());
                String aciklama = aciklamaField.getText().trim();
                if (aciklama.isEmpty()) {
                    uyari("Lütfen yapılan bakım işlemini yazın.");
                    return;
                }
                if (servis.robotBul(id) == null) {
                    uyari("Bu ID'ye sahip robot bulunamadı.");
                    return;
                }
                servis.bakimTamamla(id, aciklama);
                robotIdField.setText("");
                aciklamaField.setText("");
                tumTablolariYenile();
                durumGuncelle("ID " + id + " bakımı tamamlandı ve bekleyen görevler kontrol edildi.");
            } catch (NumberFormatException ex) {
                uyari("Lütfen geçerli bir sayısal Robot ID girin.");
            }
        });

        form.add(new JLabel("Robot ID:"));
        form.add(robotIdField);
        form.add(new JLabel("Açıklama:"));
        form.add(aciklamaField);
        form.add(arizaBtn);
        form.add(bakimBtn);

        panel.add(scroll, BorderLayout.CENTER);
        panel.add(form, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== YARDIMCI METOTLAR ====================
    private void tumTablolariYenile() {
        robotTablosunuYenile();
        gorevTablosunuYenile();
        bakimTablosunuYenile();
    }

    private void robotTablosunuYenile() {
        robotModel.setRowCount(0);
        List<Robot> liste;
        if ("MÜSAİT - MONTAJ".equals(aktifRobotFiltre)) {
            liste = servis.musaitRobotlariFiltrele("MONTAJ");
        } else if ("MÜSAİT - TAŞIMA".equals(aktifRobotFiltre)) {
            liste = servis.musaitRobotlariFiltrele("TAŞIMA");
        } else if ("MÜSAİT - KALİTEKONTROL".equals(aktifRobotFiltre)) {
            liste = servis.musaitRobotlariFiltrele("KALİTEKONTROL");
        } else {
            liste = servis.getRobotlar();
        }

        for (Robot r : liste) {
            String ek = "";
            if (r instanceof MontajRobotu) {
                ek = ((MontajRobotu) r).getMontajHizi() + " cm/s";
            } else if (r instanceof TasimaRobotu) {
                ek = ((TasimaRobotu) r).getTasimaKapasitesi() + " kg";
            } else if (r instanceof KaliteKontrolRobotu) {
                ek = "Hassasiyet " + ((KaliteKontrolRobotu) r).getHassasiyet();
            }
            robotModel.addRow(new Object[]{r.getID(), r.getIsim(), r.getYetenekler(), r.getDurum(), r.getBatarya(), ek});
        }
    }

    private void gorevTablosunuYenile() {
        gorevModel.setRowCount(0);
        List<Gorev> liste;
        if (sadeceYuksekOncelik) {
            liste = servis.getBekleyenGorevlerListesi().stream()
                    .filter(g -> g.getOncelik() >= 3)
                    .sorted(Comparator.comparingInt(Gorev::getOncelik).reversed())
                    .toList();
        } else if (sadeceBekleyenGorevler) {
            liste = servis.getBekleyenGorevlerListesi();
        } else {
            liste = servis.getGorevler();
        }

        for (Gorev g : liste) {
            String robotAdi = (g.getAtananRobot() == null) ? "—" : g.getAtananRobot().getIsim();
            gorevModel.addRow(new Object[]{g.getID(), g.getTanim(), g.getGerekenYetenek(), g.getDurum(), g.getOncelik(), robotAdi});
        }
    }

    private void bakimTablosunuYenile() {
        bakimModel.setRowCount(0);
        for (BakimKaydi bk : servis.getBakimKayitlari()) {
            bakimModel.addRow(new Object[]{bk.getID(), bk.getTur(), bk.getRobot().getIsim(), bk.getAciklama()});
        }
    }

    private JButton butonOlustur(String yazi) {
        JButton btn = new JButton(yazi);
        btn.setBackground(VURGU);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        return btn;
    }

    private void uyari(String mesaj) {
        JOptionPane.showMessageDialog(this, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    private void durumGuncelle(String mesaj) {
        durumCubugu.setText(mesaj);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FabrikaArayuz().setVisible(true));
    }
}
