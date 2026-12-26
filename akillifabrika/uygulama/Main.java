package akillifabrika.uygulama;
import java.util.Scanner;
import java.util.List;
import akillifabrika.model.Robot;
import akillifabrika.depo.DosyaDeposu;
import akillifabrika.istisna.UygunRobotBulunamadiException;
import akillifabrika.model.Gorev;
import akillifabrika.model.KaliteKontrolRobotu;
import akillifabrika.model.MontajRobotu;
import akillifabrika.model.TasimaRobotu;
import akillifabrika.servis.FabrikaServisi;
public class Main {
	
	public static void main(String[] args) {
		Scanner giris=new Scanner(System.in);
		FabrikaServisi servis =new FabrikaServisi();
		
		System.out.println("AKILLI FABRİKA ROBOT GÖREV VE BAKIM YÖNETİM SİSTEMİ");
		System.out.println("Hoşgeldiniz...");
		System.out.println("İstediğiniz menü numarısını giriniz.Çıkmak için 0'ı tuşlayınız.");
		int secim;
		DosyaDeposu depo = new DosyaDeposu();
		depo.verileriYukle(servis);
		do {
			try {
				
		System.out.println("1.Yeni Robot Ekle");
		System.out.println("2.Robot Sil");
		System.out.println("3.Tüm Robotları Listele");
		System.out.println("4.Yeni Görev Ekle");
		System.out.println("5.Görevi Sil");
		System.out.println("6.Bekleyen Tüm Görevleri Listele");
		System.out.println("7.Arıza Bildir");
		System.out.println("8.Bakım Tamamla");
		System.out.println("9.Bakım ve Arıza Kayıtlarını Listele");
		System.out.println("10.Yüksek Öncelikli Görev Raporu");
		System.out.println("11.Müsait Robotları Yeteneğe Göre Filtrele");

		System.out.println("0.Çıkış");
		
		secim=giris.nextInt();
		giris.nextLine();
	
		switch(secim) {
		case 1:
			System.out.println("Yeni Robot Ekle Menüsü");
			System.out.println("Robot Türü (1:MONTAJ , 2:TAŞIMA , 3:KALİTEKONTROL)");
			System.out.println("Lütfen eklenecek robotun yeteneğine karşılık gelen sayıyı tuşlayınız.");
			int secim2 =giris.nextInt();
			giris.nextLine();
			System.out.print("Robot İsimi: ");
			String isim =giris.nextLine();
			System.out.print("Batarya(0-100): ");
			int batarya = giris.nextInt();
			if (batarya < 0 || batarya > 100) {
				System.out.println("Hatalı batarya değeri! 0-100 arası giriniz. Robot eklenmedi.");
				giris.nextLine();
				break;
			}

			if (secim2 == 1) {
				System.out.print("Montaj hızı: ");
				double montajHizi = giris.nextDouble();
				if (montajHizi < 0) {
					System.out.println("Hatalı hız değeri! 0 veya büyük giriniz. Robot eklenmedi.");
					giris.nextLine();
					break;
				}
				servis.robotEkle(new MontajRobotu(isim, batarya, montajHizi));
			} else if (secim2 == 2) {
				System.out.print("Taşıma Kapasitesi: ");
				double tasimaKapasitesi = giris.nextDouble();
				if (tasimaKapasitesi < 0) {
					System.out.println("Hatalı kapasite değeri! 0 veya büyük giriniz. Robot eklenmedi.");
					giris.nextLine();
					break;
				}
				servis.robotEkle(new TasimaRobotu(isim, batarya, tasimaKapasitesi));
			} else if (secim2 == 3) {
				System.out.print("Hassasiyeti: ");
				int hassasiyet = giris.nextInt();
				if (hassasiyet < 1 || hassasiyet > 10) {
					System.out.println("Hatalı hassasiyet değeri! 1-10 arası giriniz. Robot eklenmedi.");
					giris.nextLine();
					break;
				}
				servis.robotEkle(new KaliteKontrolRobotu(isim, batarya, hassasiyet));
			} else {
				System.out.println("Yanlış tuşlama yaptınız.Lütfen 1-3 arası bir değer giriniz.");
			}
			giris.nextLine();
			break;

			
			
			
		case 2:
			System.out.println("Robot Silme Menüsü");
			System.out.print("Silmek istediğiniz robotun id numarasını giriniz.");
			int silinecekRobotunId = giris.nextInt();
			giris.nextLine();
			servis.robotSil(silinecekRobotunId);
			break;
			
		case 3:
			System.out.println("Tüm Robotların Listesi");
			servis.tumRobotlariListele();
			break;
			
		case 4:
			System.out.println("Yeni Görev Ekle Menüsü");
			System.out.println("Görevinizin ana temasını seçiniz. (1:MONTAJ , 2:TAŞIMA , 3:KALİTEKONTROL");
			int secim3=giris.nextInt();
			giris.nextLine();
			String yetenek;
			if(secim3==1) {
				yetenek="MONTAJ";
			}
			else if(secim3==2) {
				yetenek="TAŞIMA";
			}
			else if(secim3==3) {
				yetenek="KALİTEKONTROL";
			}
			else {
				System.out.println("Yanlış tuşlama yaptınız.Lütfen 1-3 arası bir değer giriniz.");
				break;
			}
			System.out.print("Görevin Tanımı: ");
			String tanim=giris.nextLine();
			
			System.out.print("Öncelik sırası(1-5): ");
			int oncelik=giris.nextInt();
			giris.nextLine();
			if (oncelik < 1 || oncelik > 5) {
				System.out.println("Hatalı öncelik değeri! 1-5 arası giriniz. Görev eklenmedi.");
				break;
			}
			
			Gorev yeniGorev=new Gorev(tanim, yetenek, oncelik);
			servis.gorevEkle(yeniGorev);
			
			try {
				servis.gorevAtama(yeniGorev);
			}
			catch(UygunRobotBulunamadiException e){
				System.out.println(e.getMessage());
			}
			break;
		case 5:
			System.out.println("Görev Silme Menüsü");
			System.out.print("Silmek istediğiniz görevin tanımını giriniz.");
			String silinecekGorevinTanimi= giris.nextLine();
			servis.gorevSil(silinecekGorevinTanimi);
			break;
		
		case 6:
			System.out.println("Bekleyen Tüm Görevlerin Listesi");
			servis.bekleyenGorevleriListele();
			break;
			
		case 7:
			System.out.println("Arıza Bildirme Menüsü");
			System.out.print("Arızalanan robotun id'sini giriniz: ");
			int arizaliId=giris.nextInt();
			giris.nextLine();
			System.out.print("Arıza nedenini kısaca bahsediniz: ");
			String aciklama=giris.nextLine();
			servis.arizaBildir(arizaliId, aciklama);
			break;
			
		case 8:
			System.out.println("Bakım Tamamlama Menüsü");
			System.out.println("Bakımı tamamlanacak robotun id numarasını giriniz.");
			int bakimiTamamlanacakId=giris.nextInt();
			giris.nextLine();
			System.out.print("Yapılan bakım işlemini kısaca yazınız: ");
			String bakimAciklama = giris.nextLine();
			servis.bakimTamamla(bakimiTamamlanacakId, bakimAciklama);
			break;
			
		case 9:
			System.out.println("Bakım ve Arıza Listesi");
			servis.bakimKayitlariniListele();
			break;
			
		case 10:
		    servis.yuksekOncelikliGorevleriRaporla();
		    break;
		case 11:
			System.out.println("Yetenek seçiniz (1:MONTAJ , 2:TAŞIMA , 3:KALİTEKONTROL): ");
			int yetenekSecim = giris.nextInt();
			giris.nextLine();
			String arananYetenek = "";
			if (yetenekSecim == 1) {
				arananYetenek = "MONTAJ";
			} else if (yetenekSecim == 2) {
				arananYetenek = "TAŞIMA";
			} else if (yetenekSecim == 3) {
				arananYetenek = "KALİTEKONTROL";
			} else {
				System.out.println("Yanlış tuşlama yaptınız. Lütfen 1-3 arası bir değer giriniz.");
				break;
			}
			List<Robot> musaitler = servis.musaitRobotlariFiltrele(arananYetenek);
			if (musaitler.isEmpty()) {
				System.out.println("Bu yetenekte müsait robot bulunamadı.");
			} else {
				for (Robot r : musaitler) {
					System.out.println(r);
				}
			}
			break;
		case 0:
			depo.verileriKaydet(servis);
			System.out.println("Çıkış yapılıyor...");
			break;
		default:
			System.out.println("Geçersiz tuşlama yaptınız tekrar deneyiniz.");
			break;
		}
		if (secim != 0) {
			System.out.println("Ana menüye geri dönmek için Enter'a basınız.");
			giris.nextLine();
		}
	}
		 
		catch (java.util.InputMismatchException e) {
	        System.out.println("Hatalı giriş! Lütfen sadece sayı giriniz.");
	        giris.nextLine();
	        secim = -1;
	    }
		
	}		while(secim!=0);
}
}