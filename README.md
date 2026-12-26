# Akıllı Fabrika Robot Görev ve Bakım Yönetim Sistemi

Java (Nesne Tabanlı Programlama) kullanılarak geliştirilmiş robot görev atama, arıza bildirimi ve bakım yönetim uygulaması.

## Paket Yapısı
- `model`: Robot, görev ve bakım sınıfları
- `servis`: Görev atama ve bakım iş mantığı
- `depo`: Dosya okuma ve kaydetme işlemleri
- `istisna`: Özel hata yönetimi (`UygunRobotBulunamadiException`)
- `uygulama`: Ana program (`Main`) ve arayüz (`FabrikaArayuz`)
