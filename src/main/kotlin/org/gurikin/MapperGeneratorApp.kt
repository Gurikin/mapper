package org.gurikin

import javafx.stage.Stage
import org.gurikin.ui.MainView
import tornadofx.App
import tornadofx.DIContainer
import tornadofx.FX
import tornadofx.launch
import kotlin.reflect.KClass
import kotlin.reflect.full.createInstance
import kotlin.system.exitProcess

class MapperGeneratorApp : App(MainView::class) {
    init {
        // Настройка DI контейнера, если нужно
        FX.dicontainer = object: DIContainer {
            override fun <T : Any> getInstance(type: KClass<T>): T = type.createInstance()
        }
    }

    override fun start(stage: Stage) {
        // Настройка заголовка окна
        stage.title = "DTO Mapper Generator v1.0"

        // Вызов родительской реализации
        super.start(stage)

        // Опционально: настройка размера окна
        stage.width = 1200.0
        stage.height = 800.0

        // Опционально: сделать окно изменяемым
        stage.isResizable = true
    }
}

// Точка входа для запуска как исполняемого JAR
fun main(args: Array<String>) {
    try {
        // Проверяем, что JavaFX доступен
        Class.forName("javafx.application.Application")
        launch<MapperGeneratorApp>(args)
    } catch (e: ClassNotFoundException) {
        println("ERROR: JavaFX не найден! Убедитесь, что используете Java 21+ с JavaFX.")
        println("Запустите с командой: java --module-path путь_до_javafx_sdk/lib --add-modules javafx.controls,javafx.fxml,javafx.graphics -jar mapper-1.0-SNAPSHOT.jar")
        exitProcess(1)
    } catch (e: Exception) {
        println("Ошибка при запуске приложения: ${e.message}")
        e.printStackTrace()
        exitProcess(1)
    }
}

// Альтернативная точка входа для совместимости
object Launcher {
    @JvmStatic
    fun main(args: Array<String>) {
        main(args)
    }
}