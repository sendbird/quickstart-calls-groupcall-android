package com.sendbird.calls.quickstart.groupcall.compose.ui.room

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.InformationItem
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SubScreenHeader

/** The room ID and who created the room. */
@Composable
fun RoomInfoScreen(
    onBack: () -> Unit,
    viewModel: RoomViewModel = viewModel(),
) {
    val room by viewModel.roomState.collectAsStateWithLifecycle()
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SubScreenHeader(
            title = stringResource(R.string.room_info_title),
            icon = R.drawable.icon_arrow_left,
            iconContentDescription = stringResource(R.string.back),
            onIconClick = onBack,
        )
        InformationItem(stringResource(R.string.room_info_room_id_title), room?.roomId.orEmpty())
        InformationItem(stringResource(R.string.room_info_created_by_title), room?.createdBy.orEmpty())
    }
}
