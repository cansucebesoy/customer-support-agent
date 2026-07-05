# Müşteri Destek Sınıflandırıcı (Gemini + Resend API)

Bu proje, müşteri mesajlarını **Gemini AI** ile analiz ederek otomatik olarak sınıflandıran ve **Resend API** aracılığıyla müşteriye onay e-postası gönderen basit bir Java konsol uygulamasıdır.

## Önemli Notlar

* API anahtarları güvenlik nedeniyle public repoda paylaşılmamıştır. Projeyi denemek için benimle iletişime geçebilirsiniz.

  **E-posta:** [cansucebesoy3@gmail.com](mailto:cansucebesoy3@gmail.com)

* **Resend API'nin test ortamı kısıtlamaları** nedeniyle, uygulamayı denerken müşteri e-postası olarak yalnızca **[cansucebesoy3@gmail.com](mailto:cansucebesoy3@gmail.com)** adresini kullanmalısınız. Test modunda diğer e-posta adreslerine gönderim yapılamaz.

* Paylaşılan API anahtarları yalnızca test amaçlıdır ve belirli bir süre sonra devre dışı bırakılacaktır.

## Örnek Kullanım

```text
=== Customer Support Triager w/ Email ===

Enter customer email (or 'exit'): cansucebesoy3@gmail.com
Enter message: Siparişimdeki vazo tamamen paramparça geldi, paramı geri istiyorum.

[AI] Category detected: COMPLAINT
[SYSTEM] Sending confirmation email...
[SYSTEM] Email sent successfully!
```