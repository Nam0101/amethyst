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

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CellTower
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vitorpamplona.amethyst.R
import com.vitorpamplona.amethyst.model.User
import com.vitorpamplona.amethyst.ui.components.ClickableBox
import com.vitorpamplona.amethyst.ui.components.M3ActionDialog
import com.vitorpamplona.amethyst.ui.components.M3ActionRow
import com.vitorpamplona.amethyst.ui.components.M3ActionSection
import com.vitorpamplona.amethyst.ui.navigation.navs.INav
import com.vitorpamplona.amethyst.ui.note.ArrowBackIcon
import com.vitorpamplona.amethyst.ui.note.VerticalDotsIcon
import com.vitorpamplona.amethyst.ui.note.externalLinkForNote
import com.vitorpamplona.amethyst.ui.screen.loggedIn.AccountViewModel
import com.vitorpamplona.amethyst.ui.screen.loggedIn.lists.display.PeopleListView
import com.vitorpamplona.amethyst.ui.screen.loggedIn.lists.display.RenderAddUserFieldAndSuggestions
import com.vitorpamplona.amethyst.ui.stringRes
import com.vitorpamplona.amethyst.ui.theme.ButtonBorder
import com.vitorpamplona.amethyst.ui.theme.StdPadding
import com.vitorpamplona.amethyst.ui.theme.TabRowHeight
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MuteListScreen(
    accountViewModel: AccountViewModel,
    nav: INav,
) {
    val viewModel: MuteListViewModel = viewModel()
    viewModel.init(accountViewModel)

    val pagerState = rememberPagerState { 2 }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = stringRes(R.string.follow_list_mute_list),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    navigationIcon = {
                        IconButton(nav::popBack) {
                            ArrowBackIcon()
                        }
                    },
                    actions = {
                        MuteListActionsMenuButton(viewModel, accountViewModel)
                    },
                    colors =
                        TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                )
                MuteListTabs(viewModel, pagerState)
            }
        },
    ) { padding ->
        MuteListViewAndEditColumn(
            viewModel = viewModel,
            pagerState = pagerState,
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = padding.calculateTopPadding(),
                        bottom = padding.calculateBottomPadding(),
                    ).consumeWindowInsets(padding)
                    .imePadding(),
            accountViewModel = accountViewModel,
            nav = nav,
        )
    }
}

@Composable
private fun MuteListTabs(
    viewModel: MuteListViewModel,
    pagerState: PagerState,
) {
    TabRow(
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground,
        selectedTabIndex = pagerState.currentPage,
        modifier = TabRowHeight,
    ) {
        val scope = rememberCoroutineScope()
        Tab(
            selected = pagerState.currentPage == 0,
            onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
            text = {
                val list = viewModel.selectedList.collectAsStateWithLifecycle()
                val labelPublic =
                    list.value?.let {
                        stringRes(R.string.public_members_count, it.publicMembers.size)
                    } ?: stringRes(R.string.public_members)
                Text(labelPublic)
            },
        )
        Tab(
            selected = pagerState.currentPage == 1,
            onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
            text = {
                val list = viewModel.selectedList.collectAsStateWithLifecycle()
                val labelPrivate =
                    list.value?.let {
                        stringRes(R.string.private_members_count, it.privateMembersList.size)
                    } ?: stringRes(R.string.private_members)
                Text(labelPrivate)
            },
        )
    }
}

@Composable
private fun MuteListViewAndEditColumn(
    viewModel: MuteListViewModel,
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    accountViewModel: AccountViewModel,
    nav: INav,
) {
    Column(modifier = modifier) {
        MuteListPager(
            viewModel = viewModel,
            pagerState = pagerState,
            modifier = Modifier.weight(1f),
            onDeleteUser = { user, isPrivate ->
                accountViewModel.launchSigner {
                    viewModel.removeUserFromSet(user, isPrivate)
                }
            },
            accountViewModel = accountViewModel,
            nav = nav,
        )

        RenderAddUserFieldAndSuggestions(
            viewModel.userSuggestions,
            hasUserFlow = { user ->
                viewModel.hasUserFlow(user, pagerState.currentPage == 1)
            },
            addUserToSet = { user ->
                accountViewModel.launchSigner {
                    viewModel.addUserToSet(user, pagerState.currentPage == 1)
                }
            },
            removeUserFromSet = { user ->
                accountViewModel.launchSigner {
                    viewModel.removeUserFromSet(user, pagerState.currentPage == 1)
                }
            },
            accountViewModel = accountViewModel,
        )
    }
}

@Composable
private fun MuteListPager(
    viewModel: MuteListViewModel,
    pagerState: PagerState,
    modifier: Modifier,
    onDeleteUser: (User, Boolean) -> Unit,
    accountViewModel: AccountViewModel,
    nav: INav,
) {
    val selectedSetState = viewModel.selectedList.collectAsStateWithLifecycle()
    selectedSetState.value?.let { selectedSet ->
        HorizontalPager(state = pagerState, modifier) { page ->
            when (page) {
                0 -> {
                    PeopleListView(
                        memberList = selectedSet.publicMembersList,
                        onDeleteUser = { user ->
                            onDeleteUser(user, false)
                        },
                        modifier = Modifier.fillMaxSize(),
                        accountViewModel = accountViewModel,
                        nav = nav,
                    )
                }

                1 -> {
                    PeopleListView(
                        memberList = selectedSet.privateMembersList,
                        onDeleteUser = { user ->
                            onDeleteUser(user, true)
                        },
                        modifier = Modifier.fillMaxSize(),
                        accountViewModel = accountViewModel,
                        nav = nav,
                    )
                }
            }
        }
    }
}

@Composable
private fun MuteListActionsMenuButton(
    viewModel: MuteListViewModel,
    accountViewModel: AccountViewModel,
) {
    val isActionListOpen = remember { androidx.compose.runtime.mutableStateOf(false) }

    ClickableBox(
        modifier =
            StdPadding
                .size(30.dp)
                .border(
                    width = Dp.Hairline,
                    color = ButtonDefaults.filledTonalButtonColors().containerColor,
                    shape = ButtonBorder,
                ).background(
                    color = ButtonDefaults.filledTonalButtonColors().containerColor,
                    shape = ButtonBorder,
                ),
        onClick = { isActionListOpen.value = true },
    ) {
        VerticalDotsIcon()
    }

    if (isActionListOpen.value) {
        val context = LocalContext.current
        M3ActionDialog(
            title = stringRes(R.string.list_actions_dialog_title),
            onDismiss = { isActionListOpen.value = false },
        ) {
            M3ActionSection {
                M3ActionRow(icon = Icons.Outlined.Share, text = stringRes(R.string.quick_action_share)) {
                    val sendIntent =
                        Intent().apply {
                            action = Intent.ACTION_SEND
                            type = "text/plain"
                            putExtra(
                                Intent.EXTRA_TEXT,
                                externalLinkForNote(viewModel.selectedNote()),
                            )
                            putExtra(
                                Intent.EXTRA_TITLE,
                                stringRes(context, R.string.quick_action_share_browser_link),
                            )
                        }

                    val shareIntent =
                        Intent.createChooser(sendIntent, stringRes(context, R.string.quick_action_share))
                    ContextCompat.startActivity(context, shareIntent, null)
                    isActionListOpen.value = false
                }
                M3ActionRow(icon = Icons.Outlined.CellTower, text = stringRes(R.string.follow_set_broadcast)) {
                    accountViewModel.launchSigner {
                        viewModel.selectedNote().let { updatedSetNote ->
                            accountViewModel.broadcast(updatedSetNote)
                        }
                    }
                    isActionListOpen.value = false
                }
            }
        }
    }
}
