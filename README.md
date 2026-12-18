# 40 Puan

Türkçe bir penaltı oyunu: hedef tam 40 puan.

## Oyun kuralları

- 4 sarı topun her biri 5, 2 kırmızı topun her biri 15, mavi top ise 10 puan değerindedir.
- Her top bir kez kullanılabilir. Şutların gol olma ihtimali %70'tir.
- Gol olan top puan kazandırır; kaçan top aynı miktarda puan düşürür.
- Skor tam 40 olduğunda oyunu kazanırsın. Yedi top sonunda 40 olmadıysa yeniden deneyebilirsin.

## APK

Hazır APK: [app-debug.apk](app-debug.apk) (Android uygulama paketi; doğrudan Android cihaza aktarılabilir).

GitHub deposundaki **Actions → Build Android APK → Run workflow** adımlarıyla APK oluşturulur. `40-puan-apk` adlı workflow artifact'i `app-debug.apk` dosyasını içerir.

## Yerel derleme

Java 17, Gradle 8.9 ve Android SDK Platform 35 gerekir:

```sh
gradle assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`
