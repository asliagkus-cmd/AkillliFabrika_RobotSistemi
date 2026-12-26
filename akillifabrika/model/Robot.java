package akillifabrika.model;

public abstract class Robot implements Bakimlanabilir{
	private static int sayac=1; 
	private int id;
	private String isim;
	private String yetenekler;
	private String durum;
	private int batarya;
	public Robot(String isim,String yetenekler,String durum,int batarya){
		this.id=sayac;
		sayac++;
		this.isim=isim;
		this.yetenekler=yetenekler;
		this.durum="MÜSAİT";
		setDurum(durum);
		this.batarya=0;
		setBatarya(batarya);
	}
	
	public int getID() {
		return id;
	}
	public String getIsim() {
		return isim;
	}
	public String getYetenekler(){
		return yetenekler;
	}
	public String getDurum() {
		return durum;
	}
	public int getBatarya() {
		return batarya;
	}
	public void setIsim(String isim) {
		this.isim=isim;
	}
	public void setYetenekler(String yetenekler) {
		this.yetenekler=yetenekler;
	}
	public void setDurum(String durum) {
		if ("MÜSAİT".equals(durum) || "MEŞGUL".equals(durum) || "BAKIMDA".equals(durum) || "ARIZALI".equals(durum)) {
			this.durum = durum;
		} else {
			System.out.println("Hatalı değer girdiniz! Lütfen MÜSAİT/MEŞGUL/ARIZALI/BAKIMDA seçeneklerinden birini yazınız.");
		}
	}

	public void setBatarya(int batarya) {
		if (batarya < 0 || batarya > 100) {
			System.out.println("Yanlış tuşlama yaptınız! Lütfen 0-100 arası bir değer giriniz.");
			return;
		}
		this.batarya = batarya;
	}

	public abstract boolean gorevYapabilirMi(Gorev gorev);
	@Override
	public String toString(){
		return "Robot#" + id + " " + isim + " [" + yetenekler + "] " + durum + " %" + batarya;

	}
	@Override 
	public void bakimaAl() {
		setDurum("BAKIMDA");
		
		
	}
	@Override 
	public void bakimdanCik() {
		setDurum("MÜSAİT");
		setBatarya(100);
	}
}
