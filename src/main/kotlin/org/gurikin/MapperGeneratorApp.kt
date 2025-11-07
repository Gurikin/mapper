package org.gurikin

import org.gurikin.ui.MainView
import tornadofx.App
import tornadofx.launch

class MapperGeneratorApp : App(MainView::class)

fun main() {
    launch<MapperGeneratorApp>()
}

