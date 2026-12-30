package com.starboyzind.hazripro.ui.screens

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.os.LocaleListCompat
import com.starboyzind.hazripro.AppConfig
import com.starboyzind.hazripro.R
import com.starboyzind.hazripro.ui.components.LayeredContainer
import com.starboyzind.hazripro.ui.theme.LocalHazriColors
import com.starboyzind.hazripro.ui.theme.StatusColors
import kotlinx.coroutines.launch

private data class WelcomeSlide(
    val iconRes: Int,
    val titleRes: Int,
    val descRes: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun WelcomeScreen(onFinish: () -> Unit) {
    val colors = LocalHazriColors.current
    val scope = rememberCoroutineScope()
    val currentLocale = AppCompatDelegate.getApplicationLocales().toLanguageTags()
    val isHindi = currentLocale.startsWith("hi")

    val slides = listOf(
        WelcomeSlide(
            iconRes = R.drawable.ic_welcome_attendance,
            titleRes = R.string.welcome_title_1,
            descRes = R.string.welcome_desc_1
        ),
        WelcomeSlide(
            iconRes = R.drawable.ic_welcome_salary,
            titleRes = R.string.welcome_title_2,
            descRes = R.string.welcome_desc_2
        ),
        WelcomeSlide(
            iconRes = R.drawable.ic_welcome_security,
            titleRes = R.string.welcome_title_3,
            descRes = R.string.welcome_desc_3
        ),
        WelcomeSlide(
            iconRes = R.drawable.ic_welcome_update,
            titleRes = R.string.welcome_title_4,
            descRes = R.string.welcome_desc_4
        )
    )

    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.outerBackground)
            .padding(18.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Header with Language Switcher & Skip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = !isHindi,
                    onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en")) },
                    label = { Text("EN") }
                )
                FilterChip(
                    selected = isHindi,
                    onClick = { AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("hi")) },
                    label = { Text("हिं") }
                )
            }
            TextButton(onClick = onFinish) {
                Text(stringResource(R.string.skip))
            }
        }

        // Welcome Carousel inside LayeredContainer
        LayeredContainer(
            backgroundColor = colors.dashboardContainer,
            cornerRadius = 24.dp,
            contentPadding = 16.dp,
            modifier = Modifier.weight(1f)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) { page ->
                val slide = slides[page]
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    LayeredContainer(
                        backgroundColor = colors.nestedCard,
                        cornerRadius = 24.dp,
                        contentPadding = 20.dp
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = slide.iconRes),
                                contentDescription = null,
                                modifier = Modifier.size(140.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = stringResource(slide.titleRes),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = stringResource(slide.descRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Page Dots
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(slides.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 4.dp)
                            .size(width = if (selected) 20.dp else 8.dp, height = 8.dp)
                            .clip(CircleShape)
                            .background(if (selected) StatusColors.FullDay else colors.borderSubtle)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Navigation Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (pagerState.currentPage > 0) {
                OutlinedButton(
                    onClick = {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.back_btn))
                }
            }
            Button(
                onClick = {
                    if (pagerState.currentPage < slides.lastIndex) {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    } else {
                        onFinish()
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (pagerState.currentPage < slides.lastIndex) {
                        stringResource(R.string.next_btn)
                    } else {
                        stringResource(R.string.get_started)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "${AppConfig.APP_NAME} • ${AppConfig.DEVELOPER_NAME}",
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
