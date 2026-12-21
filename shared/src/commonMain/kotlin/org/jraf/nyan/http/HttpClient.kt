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

package org.jraf.nyan.http

import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import org.jraf.nyan.app.Process
import org.jraf.nyan.graphql.client.SetAllIdleMutation
import org.jraf.nyan.graphql.client.SetBusyMutation
import org.jraf.nyan.graphql.client.SetIdleMutation
import org.jraf.nyan.graphql.client.type.scalar.ProcessId

class HttpClient(url: String) {
  private val apolloClient = ApolloClient.Builder().serverUrl(url).build()

  suspend fun setBusy(process: Process): Boolean {
    return apolloClient.mutation(
      SetBusyMutation(
        processId = ProcessId(process.processId.value),
        Optional.presentIfNotNull(process.description),
      ),
    )
      .execute()
      .data != null
  }

  suspend fun setIdle(processId: String): Boolean {
    return apolloClient.mutation(SetIdleMutation(processId = ProcessId(processId)))
      .execute()
      .data != null
  }

  suspend fun setAllIdle(): Boolean {
    return apolloClient.mutation(SetAllIdleMutation())
      .execute()
      .data != null
  }
}
