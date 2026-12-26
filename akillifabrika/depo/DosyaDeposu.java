package akillifabrika.depo;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import akillifabrika.model.*;
import akillifabrika.servis.FabrikaServisi;

public class DosyaDeposu {

    private static final Path KLASOR = Path.of("data");
    private static final Path ROBOT_DOSYA = KLASOR.resolve("robotlar.csv");
    private static final Path GOREV_DOSYA = KLASOR.resolve("gorevler.csv");
    private static final Path BAKIM_DOSYA = KLASOR.resolve("bakimlar.csv");

    public void verileriKaydet(FabrikaServisi servis) {
        try {
            Files.createDirectories(KLASOR);
        } catch (IOException e) {
            System.out.println("Veri klasörü oluşturulurken hata oluştu: " + e.getMessage());
            return;
        }

        try (BufferedWriter bw = Files.newBufferedWriter(ROBOT_DOSYA, StandardCharsets.UTF_8)) {
            for (Robot r : servis.getRobotlar()) {
                String ozellik = "";
                if (r instanceof MontajRobotu) {
                    ozellik = String.valueOf(((MontajRobotu) r).getMontajHizi());
                } else if (r instanceof TasimaRobotu) {
                    ozellik = String.valueOf(((TasimaRobotu) r).getTasimaKapasitesi());
                } else if (r instanceof KaliteKontrolRobotu) {
                    ozellik = String.valueOf(((KaliteKontrolRobotu) r).getHassasiyet());
                }
                bw.write(r.getYetenekler() + ";" + r.getIsim() + ";" + r.getBatarya() + ";" + r.getDurum() + ";" + ozellik);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Robot dosyası kaydedilirken hata oluştu: " + e.getMessage());
        }

        try (BufferedWriter bw = Files.newBufferedWriter(GOREV_DOSYA, StandardCharsets.UTF_8)) {
            for (Gorev g : servis.getGorevler()) {
                String robotAdi = (g.getAtananRobot() == null) ? "" : g.getAtananRobot().getIsim();
                bw.write(g.getTanim() + ";" + g.getGerekenYetenek() + ";" + g.getOncelik() + ";" + g.getDurum() + ";" + robotAdi);
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Görev dosyası kaydedilirken hata oluştu: " + e.getMessage());
        }


        try (BufferedWriter bw = Files.newBufferedWriter(BAKIM_DOSYA, StandardCharsets.UTF_8)) {
            for (BakimKaydi bk : servis.getBakimKayitlari()) {
                bw.write(bk.getRobot().getIsim() + ";" + bk.getTur() + ";" + bk.getAciklama());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Bakım kayıtları kaydedilirken hata oluştu: " + e.getMessage());
        }
    }

    public void verileriYukle(FabrikaServisi servis) {

        if (Files.exists(ROBOT_DOSYA)) {
            try (BufferedReader br = Files.newBufferedReader(ROBOT_DOSYA, StandardCharsets.UTF_8)) {
                String satir;
                while ((satir = br.readLine()) != null) {
                    if (satir.trim().isEmpty()) continue;
                    String[] p = satir.split(";");
                    String yetenek = p[0];
                    String ad = p[1];
                    int batarya = Integer.parseInt(p[2]);
                    String durum = p[3];

                    Robot r = null;
                    if (yetenek.equals("MONTAJ")) {
                        r = new MontajRobotu(ad, batarya, Double.parseDouble(p[4]));
                    } else if (yetenek.equals("TAŞIMA")) {
                        r = new TasimaRobotu(ad, batarya, Double.parseDouble(p[4]));
                    } else if (yetenek.equals("KALİTEKONTROL")) {
                        r = new KaliteKontrolRobotu(ad, batarya, Integer.parseInt(p[4]));
                    }

                    if (r != null) {
                        r.setDurum(durum);
                        servis.robotEkle(r);
                    }
                }
            } catch (Exception e) {
                System.out.println("Robot verileri okunamadı, boş başlatılıyor: " + e.getMessage());
            }
        }

        if (Files.exists(GOREV_DOSYA)) {
            try (BufferedReader br = Files.newBufferedReader(GOREV_DOSYA, StandardCharsets.UTF_8)) {
                String satir;
                while ((satir = br.readLine()) != null) {
                    if (satir.trim().isEmpty()) continue;
                    String[] p = satir.split(";", -1);
                    if (p.length < 3) continue;

                    Gorev g = new Gorev(p[0], p[1], Integer.parseInt(p[2]));
                    String durum = (p.length >= 4 && !p[3].isEmpty()) ? p[3] : "BEKLEMEDE";
                    g.setDurum(durum);

                    if (p.length >= 5 && !p[4].isEmpty()) {
                        for (Robot r : servis.getRobotlar()) {
                            if (r.getIsim().equalsIgnoreCase(p[4])) {
                                g.setAtananRobot(r);
                                break;
                            }
                        }
                    }

                    servis.gorevEkle(g);
                    if (g.getDurum().equals("BEKLEMEDE")) {
                        servis.getBekleyenGorevlerListesi().add(g);
                    }
                }
            } catch (Exception e) {
                System.out.println("Görev verileri okunamadı: " + e.getMessage());
            }
        }


        if (Files.exists(BAKIM_DOSYA)) {
            try (BufferedReader br = Files.newBufferedReader(BAKIM_DOSYA, StandardCharsets.UTF_8)) {
                String satir;
                while ((satir = br.readLine()) != null) {
                    if (satir.trim().isEmpty()) continue;
                    String[] p = satir.split(";");
                    String robotAdi = p[0];
                    String tur = p[1];
                    String aciklama = p[2];

                    Robot ilgiliRobot = null;
                    for (Robot r : servis.getRobotlar()) {
                        if (r.getIsim().equalsIgnoreCase(robotAdi)) {
                            ilgiliRobot = r;
                            break;
                        }
                    }

                    if (ilgiliRobot != null) {
                        servis.getBakimKayitlari().add(new BakimKaydi(ilgiliRobot, tur, aciklama));
                    }
                }
            } catch (Exception e) {
                System.out.println("Bakım kayıtları okunamadı: " + e.getMessage());
            }
        }
    }
}
