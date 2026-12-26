package akillifabrika.model;

public class KaliteKontrolRobotu extends Robot {
	private int hassasiyet;
	
	public KaliteKontrolRobotu(String isim,int batarya,int hassasiyet) {
		super(isim,"KALİTEKONTROL","MÜSAİT", batarya);
		this.hassasiyet=1;
		setHassasiyet(hassasiyet);
	}
	
	public int getHassasiyet() {
		return hassasiyet;
	}
	public void setHassasiyet(int hassasiyet) {
		if(hassasiyet<1 || hassasiyet>10) {
			System.out.println("Hatalı değer girdiniz. Lütfen 1-10 arası değer giriniz");
			return;
			
		}
		this.hassasiyet=hassasiyet;
	}
	@Override
	public boolean gorevYapabilirMi(Gorev gorev) {
		String durum =getDurum();
		int batarya=getBatarya();
		String yetenek=getYetenekler();
		if(durum.equals("MÜSAİT") && batarya>40 && yetenek.equals(gorev.getGerekenYetenek())) {
			return true;
		}
		return false;
	}
	@Override
	public String toString() {
		return super.toString() + " " + "HASSASİYET=" + hassasiyet + " "+"derece";
	}
	

}
