package com.karasu256.accounts.pages.licenses

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.karasu256.accounts.data.GeneratedLicenseCatalog
import com.karasu256.accounts.data.LibraryLicense
import com.karasu256.accounts.pages.settings.AccountScaffold
import com.karasu256.accounts.ui.components.markdown.MarkdownBody
import com.karasu256.accounts.ui.components.settings.IconTile
import com.karasu256.accounts.ui.components.settings.SectionHeader
import com.karasu256.accounts.ui.components.settings.SettingsGroup
import com.karasu256.accounts.ui.components.settings.SettingsItem
import com.karasu256.karasulab.R
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph
import com.ramcosta.composedestinations.generated.destinations.LicenseDetailScreenDestination
import com.ramcosta.composedestinations.navigation.DestinationsNavigator

private const val PAGE_SIZE = 10

@Destination<RootGraph>
@Composable
fun LicensesScreen(navigator: DestinationsNavigator) {
    val entries = remember { GeneratedLicenseCatalog.libraries.iterator() }
    val loaded = remember { mutableListOf<LibraryLicense>() }
    var page by rememberSaveable { mutableIntStateOf(0) }
    val start = 1 + page * PAGE_SIZE
    val end = start + PAGE_SIZE
    val dependencies =
        remember(page) {
            while (loaded.size <= end && entries.hasNext()) loaded.add(entries.next())
            loaded.subList(minOf(start, loaded.size), minOf(end, loaded.size)).toList()
        }
    val hasNextPage = loaded.size > end
    val appLicense = loaded.firstOrNull()
    AccountScaffold(title = stringResource(R.string.licenses_title), navigator = navigator) {
        if (appLicense != null) {
            SectionHeader(stringResource(R.string.licenses_app_license))
            SettingsGroup {
                item {
                    SettingsItem(
                        title = appLicense.name,
                        description = appLicense.licenseName,
                        leading = { IconTile(Icons.Filled.Description) },
                        chevron = true,
                        onClick = {
                            navigator.navigate(
                                LicenseDetailScreenDestination(libraryKey = appLicense.key()),
                            )
                        },
                    )
                }
            }
        }
        SectionHeader(
            text = stringResource(R.string.licenses_open_source),
            action = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { page-- }, enabled = page > 0) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.licenses_previous_page),
                        )
                    }
                    Text(text = (page + 1).toString(), style = MaterialTheme.typography.titleSmall)
                    IconButton(onClick = { page++ }, enabled = hasNextPage) {
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.licenses_next_page),
                        )
                    }
                }
            },
        )
        SettingsGroup {
            dependencies.forEach { library ->
                item {
                    SettingsItem(
                        title = library.name,
                        description =
                            listOf(library.version, library.licenseName)
                                .filter { it.isNotBlank() }
                                .joinToString(" / ")
                                .ifBlank { stringResource(R.string.licenses_unknown) },
                        leading = { IconTile(Icons.Filled.Description) },
                        chevron = true,
                        onClick = {
                            navigator.navigate(
                                LicenseDetailScreenDestination(libraryKey = library.key()),
                            )
                        },
                    )
                }
            }
        }
    }
}

@Destination<RootGraph>
@Composable
fun LicenseDetailScreen(navigator: DestinationsNavigator, libraryKey: String) {
    val library =
        remember(libraryKey) {
            GeneratedLicenseCatalog.libraries.firstOrNull { it.key() == libraryKey }
        }
    AccountScaffold(
        title = library?.name ?: stringResource(R.string.licenses_title),
        navigator = navigator,
    ) {
        if (library != null) {
            SettingsGroup {
                item {
                    SettingsItem(
                        title = library.group,
                        description = library.version,
                    )
                }
                item {
                    SettingsItem(
                        title =
                            library.licenseName.ifBlank {
                                stringResource(R.string.licenses_unknown)
                            },
                        description = library.licenseUrl.takeIf { it.isNotBlank() },
                    )
                }
            }
            MarkdownBody(
                markdown = library.licenseText,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
            )
        }
    }
}

private fun LibraryLicense.key(): String = "$group:$name"
