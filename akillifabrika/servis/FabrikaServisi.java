package akillifabrika.servis;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;

import akillifabrika.istisna.UygunRobotBulunamadiException;
import akillifabrika.model.BakimKaydi;
import akillifabrika.model.Bakimlanabilir;
import akillifabrika.model.Gorev;
import akillifabrika.model.Robot;

public class FabrikaServisi {
	
		private ArrayList<Robot> robotlar;
		private ArrayList<Gorev> gorevler;
		private ArrayList<Gorev> bekleyenGorevlerListesi;
		private ArrayList<BakimKaydi> bakimKayitlari;
		private HashMap<Integer, Robot> robotHaritasi;
		
		
		public FabrikaServisi() {
		    this.robotlar = new ArrayList<>();
		    this.gorevler = new ArrayList<>();
		    this.bekleyenGorevlerListesi = new ArrayList<>();
		    this.bakimKayitlari = new ArrayList<>();
		    this.robotHaritasi = new HashMap<>();
		}
public ArrayList<Gorev> getGorevler() {
    return gorevler;
}


public void robotEkle(Robot robot) {
	robotlar.add(robot);
	robotHaritasi.put(robot.getID(), robot);
}
public void gorevEkle(Gorev gorev) {
	gorevler.add(gorev);
}
public Robot robotBul(int id) {
	return robotHaritasi.get(id);
}
public void gorevAtama(Gorev gorev) throws UygunRobotBulunamadiException{
	for(Robot r: robotlar) {
		
		if (r.gorevYapabilirMi(gorev)){
			gorev.setAtananRobot(r);
			gorev.setDurum("ATANDI");
            r.setDurum("MEŞGUL");
            bekleyenGorevlerListesi.remove(gorev);
            System.out.println(gorev.getTanim() + " görevi " + r.getIsim() + " robotuna atandı.");
			return;
		}
	}
		if(!bekleyenGorevlerListesi.contains(gorev)) {
			bekleyenGorevlerListesi.add(gorev);
			System.out.println("Bekleme listesine alındı.");
		}
			gorev.setDurum("BEKLEMEDE");
			throw new UygunRobotBulunamadiException(gorev.getGerekenYetenek() + " yeteneğine uygun robot bulunamadı! Görev bekleme listesine alındı.");
}
public void bekleyenGorevleriDagit(){
	Collections.sort(bekleyenGorevlerListesi);
	ArrayList<Gorev> kopyaListe = new ArrayList<> (bekleyenGorevlerListesi);
	for(Gorev g : kopyaListe) {
		try {
            gorevAtama(g);
        } 
		
		catch (UygunRobotBulunamadiException e) {
			
		}
	}
}

public void arizaBildir(int id,String aciklama) {
	Robot robot= robotBul(id);
	if(robot==null) {
		System.out.println("Bu id'ye sahip robot bulunamadı!");
		return;
	}
	robot.setDurum("ARIZALI");
	bakimKayitlari.add(new BakimKaydi(robot, "ARIZA", aciklama));
	System.out.println(robot.getIsim()+"arızalandı!! Sebep:" + aciklama);
	
	for(Gorev g: gorevler) {
		if(g.getDurum().equals("ATANDI") && g.getAtananRobot()== robot) {
			g.setAtananRobot(null);
			try {
			gorevAtama(g);
			}
			catch(UygunRobotBulunamadiException e){
				System.out.println("Yarım kalan görev başka robota devredilemedi:");
			}
		}
	}
}

public void bakimTamamla(int id,String aciklama) {
	Robot robot= robotBul(id);
	if(robot==null) {
		System.out.println("Bu id'ye sahip robot bulunamadı!");
		return;
	}
	if (robot instanceof Bakimlanabilir) {
		((Bakimlanabilir) robot).bakimdanCik();
	}

	bakimKayitlari.add(new BakimKaydi(robot,"BAKIM",aciklama));
	System.out.println(robot.getIsim() + " bakımı tamamlandı ve tekrar müsait duruma geçti.");
	bekleyenGorevleriDagit();
}
public void tumRobotlariListele() {
	if(robotlar.isEmpty()) {
		System.out.println("Kayıtlı robot bulunamadı!");
		return;
	}
	else {
		for(Robot robot:robotlar) {
			System.out.println(robot);
		}
	}
}
public void bekleyenGorevleriListele() {
	if(bekleyenGorevlerListesi.isEmpty()) {
		System.out.println("Bekleyen görev bulunamadı.");
		return;
	}
	for(Gorev bekleyenGorevListesi : bekleyenGorevlerListesi ) {
		System.out.println(bekleyenGorevListesi);
	}
}
public void bakimKayitlariniListele() {
	if(bakimKayitlari.isEmpty()) {
		System.out.println("Henüz bakım veya arıza yok.");
		return;
	}
	for(BakimKaydi bakimKaydi: bakimKayitlari) {
		System.out.println(bakimKaydi);
	}
}
public void robotSil(int id) {
    Robot silinecek = robotBul(id);
    if (silinecek == null) {
        System.out.println("Bu ID'ye sahip robot bulunamadı!");
        return;
    }
    robotlar.remove(silinecek);
    robotHaritasi.remove(id);
    System.out.println(silinecek.getIsim() + " fabrikadan silindi.");
}
public void gorevSil(String tanim) {
    Gorev silinecek = null;
    for (Gorev g : gorevler) {
        if (g.getTanim().equalsIgnoreCase(tanim)) {
            silinecek = g;
            break;
        }
    }
    if (silinecek == null) {
        System.out.println("Bu tanıma sahip bir görev bulunamadı!");
        return;
    }
    gorevler.remove(silinecek);
    bekleyenGorevlerListesi.remove(silinecek);
    System.out.println(silinecek.getTanim() + " görevi sistemden silindi.");
}
public ArrayList<Robot> getRobotlar() {
    return robotlar;
}

public ArrayList<Gorev> getBekleyenGorevlerListesi() {
    return bekleyenGorevlerListesi;
}
public List<Robot> musaitRobotlariFiltrele(String yetenekler) {
    return robotlar.stream()
            .filter(r -> r.getDurum().equals("MÜSAİT") && r.getYetenekler().equalsIgnoreCase(yetenekler))
            .collect(Collectors.toList());
}

public void yuksekOncelikliGorevleriRaporla() {
    System.out.println("--- Yüksek Öncelikli Bekleyen Görevler (Öncelik >= 3) ---");
    bekleyenGorevlerListesi.stream()
            .filter(g -> g.getOncelik() >= 3)
            .sorted(Comparator.comparingInt(Gorev::getOncelik).reversed())
            .map(Gorev::toString)
            .forEach(System.out::println);
}
public ArrayList<BakimKaydi> getBakimKayitlari() {
    return bakimKayitlari;
}
}
