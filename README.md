# Ayla: Kayıp Ada — Android projesi

Bu klasör, oyunu Android'de tam ekran ve internetsiz çalıştıran bir uygulama projesidir.
Oyunun bütün dosyaları (3D modeller, yazı tipleri, kütüphaneler) `app/src/main/assets/game/` içindedir.

APK'yı aşağıdaki üç yoldan biriyle derleyebilirsin. En kolayı birincisi: bilgisayarına hiçbir şey kurmadan çalışır.

## 1. GitHub ile (kurulum gerektirmez)

1. github.com'da ücretsiz bir hesap aç ve yeni bir depo (repository) oluştur.
2. Bu zip'in içindeki bütün dosya ve klasörleri depoya yükle. `.github` klasörünün de yüklendiğinden emin ol.
3. Deponun **Actions** sekmesine gir. "APK derle" işi kendiliğinden başlar (yaklaşık 5 dakika sürer).
4. İş yeşil tik alınca üstüne tıkla, sayfanın altındaki **Artifacts** bölümünden `Ayla-Kayip-Ada-apk` dosyasını indir.
5. İndirdiğin zip'in içinden `app-debug.apk` çıkar.

**Actions sekmesinde iş görünmüyorsa:** Bazı bilgisayarlar adı noktayla başlayan `.github` klasörünü gizler ve yüklemez. O zaman Actions sekmesinde **set up a workflow yourself** bağlantısına tıkla, açılan dosyanın adını `apk.yml` yap, içine aşağıdaki metni yapıştır ve **Commit changes** de:

```yaml
name: APK derle
on:
  push:
  workflow_dispatch:
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: '17'
      - uses: android-actions/setup-android@v3
      - name: APK'yı derle
        run: |
          chmod +x gradlew
          ./gradlew assembleDebug --no-daemon
      - uses: actions/upload-artifact@v4
        with:
          name: Ayla-Kayip-Ada-apk
          path: app/build/outputs/apk/debug/app-debug.apk
```

## 2. Android Studio ile

1. Android Studio'yu kur ve **Open** ile bu klasörü aç.
2. İlk açılışta gereken parçaları kendisi indirir.
3. **Build → Build App Bundle(s) / APK(s) → Build APK(s)** menüsünü seç.
4. APK `app/build/outputs/apk/debug/app-debug.apk` konumunda oluşur.

## 3. Komut satırıyla

Android SDK ve Java 17 kuruluysa:

```
./gradlew assembleDebug
```

## Telefona kurmak

1. `app-debug.apk` dosyasını telefona gönder ve dokun.
2. Telefon "bilinmeyen kaynaklardan yükleme" izni isterse, dosyayı açtığın uygulamaya (Dosyalar, Chrome vb.) izin ver.
3. Android "Play Protect" uyarısı gösterebilir; bu, uygulama mağazadan gelmediği için normaldir. "Yine de yükle" ile devam et.

## Bilmen gerekenler

- Bu bir **test (debug) sürümüdür**: kendi telefonunda ve arkadaşlarında çalışır. Google Play'e yüklemek için imzalı bir "release" paketi gerekir.
- Oyun kaydı telefonda saklanır; uygulamayı silersen kayıt da silinir.
- Geri tuşu önce açık sahneyi, menüyü ya da pencereyi kapatır; hiçbir şey açık değilse uygulamadan çıkar.
- 3D modeller: Kenney Nature Kit (CC0). Yazı tipleri: Lilita One ve Fredoka (SIL Open Font License).
