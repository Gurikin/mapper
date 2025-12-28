#!/bin/bash

echo "Сборка DTO Mapper Generator..."
echo ""

# Сборка проекта
mvn clean package

echo ""
echo "Создание директории для дистрибуции..."
mkdir -p dist/saved

echo "Копирование лицензии..."
cp target/classes/LICENSE dist/

echo "Копирование исполняемого JAR..."
cp target/mapper-1.0-SNAPSHOT.jar dist/
cp target/lib dist/ -r

echo "Создание скрипта для запуска..."
cat > dist/run.sh << 'EOF'
#!/bin/bash
echo "Запуск DTO Mapper Generator..."
java -jar mapper-1.0-SNAPSHOT.jar
EOF

chmod +x dist/run.sh

echo ""
echo "Дистрибутив создан в папке dist!"
echo "Для запуска выполните: ./dist/run.sh"
