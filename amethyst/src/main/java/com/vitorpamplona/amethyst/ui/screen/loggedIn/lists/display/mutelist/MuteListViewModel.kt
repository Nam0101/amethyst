/*
 * Copyright (c) 2025 Vitor Pamplona
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy of
 * this software and associated documentation files (the "Software"), to deal in
 * the Software without restriction, including without limitation the rights to use,
 * copy, modify, merge, publish, distribute, sublicense, and/or sell copies of the
 * Software, and to permit persons to whom the Software is furnished to do so,
 * subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS
 * FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR
 * COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN
 * AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
 * WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.
 */
package com.vitorpamplona.amethyst.ui.screen.loggedIn.lists.display.mutelist

import androidx.compose.runtime.Stable
import androidx.lifecycle.ViewModel
import com.vitorpamplona.amethyst.model.Account
import com.vitorpamplona.amethyst.model.AddressableNote
import com.vitorpamplona.amethyst.model.User
import com.vitorpamplona.amethyst.ui.note.creators.userSuggestions.UserSuggestionState
import com.vitorpamplona.amethyst.ui.screen.loggedIn.AccountViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Stable
class MuteListViewModel : ViewModel() {
    lateinit var account: Account
    lateinit var userSuggestions: UserSuggestionState

    val selectedList
        get() = account.muteList.uiListFlow

    fun init(accountVM: AccountViewModel) {
        if (!this::account.isInitialized || this.account != accountVM.account) {
            this.account = accountVM.account
            this.userSuggestions = UserSuggestionState(accountVM.account, accountVM.nip05ClientBuilder())
        }
    }

    fun selectedNote(): AddressableNote = account.muteList.muteListNote

    suspend fun removeUserFromSet(
        user: User,
        isPrivate: Boolean,
    ) {
        account.muteList.removeUserFromMuteList(user, account)
    }

    suspend fun addUserToSet(
        user: User,
        isPrivate: Boolean,
    ) {
        account.muteList.addUserToMuteList(user, isPrivate, account)
    }

    fun hasUserFlow(
        user: User,
        isPrivate: Boolean,
    ): Flow<Boolean> =
        selectedList.map {
            if (it == null) {
                false
            } else if (isPrivate) {
                user in it.privateMembers
            } else {
                user in it.publicMembers
            }
        }
}
