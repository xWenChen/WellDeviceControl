package com.wellcherish.welldevicecontrol.common.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import android.content.res.Configuration
import androidx.compose.material3.IconButton
import androidx.compose.ui.tooling.preview.Preview
import com.wellcherish.welldevicecontrol.common.ui.theme.AppTheme

/**
 * 使用主题主色容器绘制居中标题栏，标题和返回箭头使用配套的前景色。
 * @param title 页面标题，空值表示仅显示导航入口。
 * @param onNavigateBack 用户点击返回按钮时执行的页面导航操作。
 * @return 无返回值（Unit）。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TitleBar(
    title: String?,
    onNavigateBack: () -> Unit
) {
    CenterAlignedTopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        title = {
            Text(
                text = title.orEmpty(),
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.common_ui_navigate_back)
                )
            }
        }
    )
}

/**
 * 使用固定主题配色预览顶部栏在浅色和深色界面的表现。
 * 无参数。
 * @return 无返回值（Unit）。
 */
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun TitleBarPreview() {
    AppTheme {
        TitleBar("相机控制") {
            // 预览只展示导航入口。
        }
    }
}
