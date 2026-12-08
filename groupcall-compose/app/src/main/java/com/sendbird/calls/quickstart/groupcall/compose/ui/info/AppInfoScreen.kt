package com.sendbird.calls.quickstart.groupcall.compose.ui.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sendbird.calls.quickstart.groupcall.compose.R
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.InformationItem
import com.sendbird.calls.quickstart.groupcall.compose.ui.common.SubScreenHeader

/** Shows the name and the ID of the Sendbird application. */
@Composable
fun AppInfoScreen(appId: String, onBack: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SubScreenHeader(
            title = stringResource(R.string.settings_application_information),
            icon = R.drawable.icon_arrow_left,
            iconContentDescription = stringResource(R.string.back),
            onIconClick = onBack,
        )
        InformationItem(stringResource(R.string.app_info_name), stringResource(R.string.app_info_app_name))
        InformationItem(stringResource(R.string.app_info_id), appId)
    }
}

@Preview
@Composable
private fun AppInfoPreview() {
    AppInfoScreen(appId = "YOUR_APPLICATION_ID", onBack = {})
}
