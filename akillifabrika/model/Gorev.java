package akillifabrika.model;


public class Gorev implements Comparable<Gorev> {
	private int id;
	private static int sayac=1;
	private String tanim;
	private String gerekenYetenek;
	private String durum;
	private int oncelik;
	private Robot atananRobot;
	
	public Gorev(String tanim,String gerekenYetenek,int oncelik){
		this.id=sayac;
		sayac++;
		this.tanim=tanim;
		this.gerekenYetenek=gerekenYetenek;
		this.oncelik=1;
		setOncelik(oncelik);
		this.durum="BEKLEMEDE";
	}
	public int getID() {
		return id;
	}
	public String getTanim() {
		return tanim;
	}
	public String getGerekenYetenek() {
		return gerekenYetenek;
	}
	public String getDurum() {
		return durum;
	}
	public int getOncelik() {
		return oncelik;
	}
	public Robot getAtananRobot() {
		return atananRobot;
	}
	public void setTanim(String tanim) {
		this.tanim=tanim;
	}
	public void setGerekenYetenek(String gerekenYetenek) {
		this.gerekenYetenek=gerekenYetenek;
	}
	public void setOncelik(int oncelik) {
		if(oncelik<1 || oncelik>5) {
			System.out.println("Yanlış tuşlama yaptınız! Lütfen 1-5 arasında bir değer giriniz.");
			return;
		}
		else{
			this.oncelik=oncelik;
		}
	}
	public void setDurum(String durum) {
		this.durum=durum;
	}
	public void setAtananRobot(Robot atananRobot) {
		this.atananRobot=atananRobot;
	}

	@Override
	public String toString() {
		String robotAdi = (atananRobot == null) ? "yok" : atananRobot.getIsim();
		return "Görev" + id + " " + tanim + " [" + gerekenYetenek + "] " + durum + " öncelik=" + oncelik + " robot=" + robotAdi;

	}
	@Override
	
	public int compareTo(Gorev digerGorev) {
		if(this.oncelik>digerGorev.oncelik) {
			return -1;
		}
		else if(this.oncelik<digerGorev.oncelik) {
			return 1;
		}
		else {
			return 0;
		}
		
	}
}