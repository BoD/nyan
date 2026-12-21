/*
 * This source is part of the
 *      _____  ___   ____
 *  __ / / _ \/ _ | / __/___  _______ _
 * / // / , _/ __ |/ _/_/ _ \/ __/ _ `/
 * \___/_/|_/_/ |_/_/ (_)___/_/  \_, /
 *                              /___/
 * repository.
 *
 * Copyright (C) 2026-present Benoit 'BoD' Lubek (BoD@JRAF.org)
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.jraf.nyan.app

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jraf.klibnanolog.logd
import org.jraf.klibnanolog.logw
import org.jraf.nyan.http.HttpServer
import org.jraf.nyan.settings.Settings
import org.jraf.nyan.tray.Tray
import org.jraf.nyan.util.exitProcess
import kotlin.time.Duration.Companion.milliseconds

class App {
  private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())

  private val settings = Settings()
  private val httpServer = HttpServer(settings)
  private lateinit var tray: Tray

  private var busyAnimationJob: Job? = null

  private suspend fun startBusyAnimation(busyProcesses: Set<Process>) {
    withContext(Dispatchers.Main) {
      tray.setMenuItems(busyProcesses.map { it.description ?: it.processId.value })
    }

    if (busyAnimationJob != null) return
    busyAnimationJob = coroutineScope.launch {
      while (true) {
        for (image in settings.busyImages) {
          withContext(Dispatchers.Main) {
            tray.setImage(image.toString())
          }
          delay(128.milliseconds)
        }
      }
    }
  }

  private suspend fun stopBusyAnimation() {
    busyAnimationJob?.cancel()
    busyAnimationJob = null

    withContext(Dispatchers.Main) {
      tray.setImage(settings.idleImage.toString())
      tray.setMenuItems(emptyList())
    }
  }

  fun start(av: Array<String>) {
    logd("Hello, World!")

    val application = PlatformApplication()
    tray = Tray()

    coroutineScope.launch {
      launch(Dispatchers.IO) {
        httpServer.start {
          logw(it, "Could not start server, exiting")
          exitProcess(-1)
        }
      }

      httpServer.busyProcesses.collect { busyProcesses ->
        logd("busyProcesses=$busyProcesses")
        if (busyProcesses.isNotEmpty()) {
          startBusyAnimation(busyProcesses)
        } else {
          stopBusyAnimation()
        }
      }
    }

    try {
      // Blocking
      application.run()
    } finally {
      coroutineScope.cancel()
      exitProcess(-1)
    }
  }
}
