PHONE CONTROL — проект Android-компаньона + веб-пульта
Firebase project: teemmessenger
Realtime Database: europe-west1
Package: app.owner.phonecontrol

ЧТО ВНУТРИ
- app/: нативный Android-компаньон на Kotlin.
- web/index.html: браузерный пульт.
- database.rules.json: правила RTDB с изоляцией по Firebase UID.

ПЕРЕД СБОРКОЙ
1. В Firebase Console проекта teemmessenger включите Authentication -> Sign-in method -> Email/Password.
2. В Realtime Database примените database.rules.json (сначала сохраните текущие правила).
3. В Firebase Console добавьте Android-приложение с package ID app.owner.phonecontrol.
4. Скачайте google-services.json и положите его в app/google-services.json.
5. Откройте папку PhoneControl в Android Studio (JDK 17, Android SDK 35), дождитесь Gradle Sync.
6. Build -> Build APK(s). APK будет в app/build/outputs/apk/debug/.
7. Установите APK на свой телефон, войдите в тот же email/password аккаунт.
8. Включите службу специальных возможностей вручную в настройках Android.
9. Откройте web/index.html через HTTPS-хостинг (например GitHub Pages), войдите в тот же аккаунт.

КОМАНДЫ
volume_up, volume_down — громкость мультимедиа.
swipe_next — свайп вверх. Используйте только на своём устройстве и когда TikTok открыт.
lock_screen — блокировка экрана (после включения Accessibility Service).
power_menu — открывает системное меню питания, но не выключает устройство автоматически.

ОГРАНИЧЕНИЯ
- Обычное приложение не имеет права полностью выключать Android без системных привилегий.
- Для Google Services Gradle plugin нужен корректный google-services.json. Он не включён, потому что Android app ещё должен быть зарегистрирован в Firebase Console.
- Веб-пульт и Android-компаньон должны входить в один и тот же Email/Password аккаунт.
- Не публикуйте Firebase Admin SDK credentials. Не открывайте RTDB для всех пользователей.
- Accessibility Service требует явного ручного включения пользователем.
