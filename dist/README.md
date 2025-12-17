DTO Mapper Generator v1.0
==========================

Требования для запуска:
- Java 21 или выше

Как запустить приложение:

1. Вариант для Windows:
    - Дважды кликните на файл run.bat
    - Или откройте командную строку и выполните:
      java -jar mapper-1.0-SNAPSHOT.jar

2. Вариант для Linux/Mac:
    - Откройте терминал в папке с файлами
    - Выполните команду:
      chmod +x run.sh
      ./run.sh
    - Или выполните:
      java -jar mapper-1.0-SNAPSHOT.jar

Если приложение не запускается:
- Убедитесь, что у вас установлена Java 21 или выше
- Проверьте установку Java командой: java -version
- Для некоторых систем может потребоваться явное указание модулей JavaFX:
  java --module-path путь_до_javafx_sdk/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics -jar mapper-1.0-SNAPSHOT.jar

Системные требования:
- Оперативная память: минимум 512 МБ
- Процессор: 1 ГГц или выше
- Операционная система: Windows 10/11, Linux, macOS

Автор: Ваше Имя
Версия: 1.0