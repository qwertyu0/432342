# Бургер Мини — версия для iPhone (SwiftUI)

Те же экраны и логика, что в Android-версии: главная с ячейками (фото, название, цена) и экран
«Трекинг заказа» с редактируемым номером и подробностями. Всё сохраняется между запусками.

Требования: Mac с Xcode 15+, iPhone с iOS 16+.

## Запуск

```bash
brew install xcodegen
cd ios
xcodegen            # создаст BurgerMini.xcodeproj
open BurgerMini.xcodeproj
```

В Xcode: цель BurgerMini → Signing & Capabilities → выберите свой Team (подойдёт бесплатный Apple ID),
подключите iPhone и нажмите Run. С бесплатным Apple ID приложение работает 7 дней, потом его надо
установить заново.

Тесты: Product → Test (⌘U).

Без XcodeGen: создайте в Xcode новый проект iOS App (SwiftUI, имя BurgerMini) и перетащите в него
файлы из папки `BurgerMini/`.

> Код написан без возможности собрать его: в среде разработки не было Xcode. Если Xcode покажет
> ошибку компиляции, пришлите её текст.
