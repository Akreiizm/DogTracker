# 🐕 Dog Tracker Modu
**Minecraft Java 1.21.4 | Fabric**

50 köpeğini kolayca takip et!

## Parçacık Sistemi
| Parçacık | Anlam |
|----------|-------|
| 🟢 Yeşil (Happy Villager) | Köpek yedi / doymuş |
| 🔴 Kırmızı (Damage) | Köpek aç |
| 🟣 Mor (Witch) | Çiftleşmeye hazır! |

> Not: Köpek tam canlıysa "yedi" sayılır. 5 dakika sonra tekrar aç sayılmaya başlar.
> Çiftleşme cooldown'u (5 dk) geçtikten sonra mor parçacık çıkar.

---

## Nasıl Derlenir?

### Gereksinimler
- **JDK 21** → https://adoptium.net
- **Git** (opsiyonel)

### Adımlar

1. Bu klasörü bilgisayarına indir/aç

2. Terminali bu klasörde aç ve şunu çalıştır:

**Windows:**
```
gradlew.bat build
```

**Mac/Linux:**
```
./gradlew build
```

3. İlk seferde Minecraft dosyalarını indireceği için biraz sürer (normal).

4. Derleme bitince `.jar` dosyası şurada olacak:
```
build/libs/dogtracker-1.0.0.jar
```

5. Bu `.jar` dosyasını Minecraft'ın `mods` klasörüne koy.

---

## Gradle Wrapper İndir
Eğer `gradlew` dosyası yoksa terminalden şunu çalıştır:
```
gradle wrapper --gradle-version 8.10
```
(Bunun için önce https://gradle.org/install adresinden Gradle kurman gerekir)

---

## Ayarlar (İsteğe Göre Değiştir)
`DogTrackerClient.java` dosyasında şu değerleri değiştirebilirsin:

```java
// Kaç tick sonra aç sayılsın (20 tick = 1 saniye)
private static final long HUNGRY_AFTER_TICKS = 6000L; // şu an 5 dakika

// Çiftleşme cooldown süresi
private static final long BREED_COOLDOWN_TICKS = 6000L; // şu an 5 dakika
```
