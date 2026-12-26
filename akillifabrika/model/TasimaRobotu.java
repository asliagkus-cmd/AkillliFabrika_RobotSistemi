package akillifabrika.model;

public class TasimaRobotu extends Robot {
	private double tasimaKapasitesi;
	
	public TasimaRobotu(String isim,int batarya ,double tasimaKapasitesi){
		super(isim,"TAŞIMA" ,"MÜSAİT", batarya);
		this.tasimaKapasitesi=0;
		setTasimaKapasitesi(tasimaKapasitesi);
	}
	
	public double getTasimaKapasitesi() {
		return tasimaKapasitesi;
	}
	public void setTasimaKapasitesi(double tasimaKapasitesi) {
		if(tasimaKapasitesi<0) {
			System.out.println("Hatalı değer girdiniz! Lütfen sıfır ya da daha büyük bir sayı giriniz. ");
			return;
		}
		this.tasimaKapasitesi=tasimaKapasitesi;
	}
	@Override
	public boolean gorevYapabilirMi(Gorev gorev) {
		String durum = getDurum();
		int batarya=getBatarya();
		String yetenek =getYetenekler();
		if(durum.equals("MÜSAİT") && batarya>20  && yetenek.equals(gorev.getGerekenYetenek())){
			
			return true;
		}
		return false;
	}
	@Override
	public String toString() {
		return super.toString() + " " + "KAPASİTE=" + tasimaKapasitesi + " "+"Kilogram";
	}
}
