package akillifabrika.model;
public class MontajRobotu extends Robot {
	private double montajHizi;
	
	public MontajRobotu(String isim,int batarya ,double montajHizi) {
		super(isim ,"MONTAJ", "MÜSAİT",batarya);
		this.montajHizi=0.0;
		setMontajHizi(montajHizi);
	}
	
	public double getMontajHizi() {
		return montajHizi;
	}
	public void setMontajHizi(double montajHizi) {
		if(montajHizi<0) {
			System.out.println("Hatalı değer girdiniz. Lütfen sıfır ya da daha büyük bir sayı giriniz.");
			return;
		}
		this.montajHizi=montajHizi;
	}
	@Override
	public boolean gorevYapabilirMi(Gorev gorev) {
		String durum =getDurum();
		int batarya= getBatarya();
		String yetenek=getYetenekler();
		double montajHizi=getMontajHizi();
		if(durum.equals("MÜSAİT") && batarya>30 && yetenek.equals(gorev.getGerekenYetenek()) && montajHizi>5) {
			return true;
		}
		return false;
	}
	@Override
	public String toString() {
		return super.toString() + " " + "HIZ=" + montajHizi + " "+"cm/s";

	}

}
