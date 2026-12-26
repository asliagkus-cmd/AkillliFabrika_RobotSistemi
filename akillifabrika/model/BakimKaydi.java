package akillifabrika.model;

public class BakimKaydi {

	private static int sayac=1;
	private int id;
	private Robot robot;
	private String tur;
	private String aciklama;

public BakimKaydi(Robot robot,String tur,String aciklama) {
	this.id=sayac;
	sayac++;
	this.robot=robot;
	this.tur=tur;
	this.aciklama=aciklama;
}
	public int getID() {
		return id;
		
	}
	public Robot getRobot() {
		return robot;
	}
	public String getTur() {
		return tur;
	}
	
	public String getAciklama() {
		return aciklama;
	}
	
	public void setRobot(Robot robot) {
		this.robot=robot;
	}
	public void setTur(String tur) {
		this.tur=tur;
	}
	public void setAciklama(String aciklama) {
		this.aciklama=aciklama;
	}
	
	@Override
	public String toString() {
		return "Kayıt" + id + " [" + tur + "] Robot=" + robot.getIsim() + " - " + aciklama;
	}
 }