package com.teEcclesia.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.navigation3.runtime.NavKey
import com.teEcclesia.appEntryPoint.MainEntryInteractionListener
import com.teEcclesia.designsystem.components.bottomNavigation.BottomNavigationBar
import com.teEcclesia.designsystem.theme.theme.Theme
import com.teEcclesia.exams.api.AdminExamLevelsRoute
import com.teEcclesia.exams.api.MyExamsRoute
import com.teEcclesia.identity.api.AdminControlRoute
import com.teEcclesia.identity.api.AttendanceServicesRoute
import com.teEcclesia.identity.api.MyAttendanceRoute
import com.teEcclesia.identity.api.ProfileRoute
import com.teEcclesia.identity.api.RegistrationRequestsRoute
import com.teEcclesia.identity.domain.model.NavigationPermissions
import com.teEcclesia.materials.api.MyMaterialsRoute
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import teecclesia.designsystem.generated.resources.Res
import teecclesia.designsystem.generated.resources.admin
import teecclesia.designsystem.generated.resources.attendance
import teecclesia.designsystem.generated.resources.ic_calendar
import teecclesia.designsystem.generated.resources.ic_document
import teecclesia.designsystem.generated.resources.ic_folder
import teecclesia.designsystem.generated.resources.ic_profile
import teecclesia.designsystem.generated.resources.ic_school
import teecclesia.designsystem.generated.resources.ic_user_settings
import teecclesia.designsystem.generated.resources.my_attendance
import teecclesia.designsystem.generated.resources.profile
import teecclesia.designsystem.generated.resources.requests
import teecclesia.designsystem.generated.resources.study_tab_title

@Composable
fun BoxScope.AppBottomNavigationBar(
    showBottomNavigation: Boolean,
    activeRoute: NavKey?,
    permissions: NavigationPermissions,
    interactionListener: MainEntryInteractionListener
) {
    val animationSpec = tween<Float>(easing = EaseOut)
    val animationSpecs = tween<IntOffset>(easing = EaseOut)

    var lastSelectedIndex by rememberSaveable { mutableIntStateOf(0) }

    val targetIndex = getSelectedNavigationIndex(activeRoute, permissions)

    val selectedIndex = if (targetIndex != -1) targetIndex else lastSelectedIndex

    LaunchedEffect(targetIndex) {
        if (targetIndex != -1) {
            lastSelectedIndex = targetIndex
        }
    }

    AnimatedVisibility(
        showBottomNavigation,
        enter = fadeIn(animationSpec) + slideInVertically(animationSpecs) { it },
        exit = fadeOut(animationSpec) + slideOutVertically(animationSpecs) { it },
        modifier = Modifier.align(Alignment.BottomCenter)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            key(permissions) {
                BottomNavigationBar(
                    selectedItemIndex = selectedIndex,
                ) {
//                    bottomNavigationItem(
//                        selectedIcon = painterResource(Res.drawable.ic_home_selected),
//                        notSelectedIcon = painterResource(Res.drawable.ic_home),
//                        title = stringResource(Res.string.home),
//                        entry = {
//                            interactionListener.resetToRoute(HomeRoute)
//                        }
//                    )

                    if (permissions.isAdmin) {
                        bottomNavigationItem(
                            selectedIcon = painterResource(Res.drawable.ic_user_settings),
                            notSelectedIcon = painterResource(Res.drawable.ic_user_settings),
                            title = stringResource(Res.string.admin),
                            entry = {
                                interactionListener.resetToRoute(AdminControlRoute)
                            }
                        )
                    }

                    if (permissions.hasAttendanceAccess && !permissions.isAdmin) {
                        bottomNavigationItem(
                            selectedIcon = painterResource(Res.drawable.ic_document),
                            notSelectedIcon = painterResource(Res.drawable.ic_document),
                            title = stringResource(Res.string.attendance),
                            entry = {
                                interactionListener.resetToRoute(AttendanceServicesRoute)
                            }
                        )
                    }

                    if (permissions.hasRequestsAccess) {
                        bottomNavigationItem(
                            selectedIcon = painterResource(Res.drawable.ic_folder),
                            notSelectedIcon = painterResource(Res.drawable.ic_folder),
                            title = stringResource(Res.string.requests),
                            entry = {
                                interactionListener.resetToRoute(RegistrationRequestsRoute)
                            }
                        )
                    }

                    if (permissions.hasDeaconsStudyAccess) {
                        val canManageStudy = permissions.canManageExams || permissions.canManageMaterials
                        val targetRoute = if (canManageStudy) AdminExamLevelsRoute else MyExamsRoute
                        bottomNavigationItem(
                            selectedIcon = painterResource(Res.drawable.ic_school),
                            notSelectedIcon = painterResource(Res.drawable.ic_school),
                            title = stringResource(Res.string.study_tab_title),
                            entry = {
                                interactionListener.resetToRoute(targetRoute)
                            }
                        )
                    }

                    if (!permissions.isAdmin) {
                        bottomNavigationItem(
                            selectedIcon = painterResource(Res.drawable.ic_calendar),
                            notSelectedIcon = painterResource(Res.drawable.ic_calendar),
                            title = stringResource(Res.string.my_attendance),
                            entry = {
                                interactionListener.resetToRoute(MyAttendanceRoute)
                            }
                        )
                    }

                    bottomNavigationItem(
                        selectedIcon = painterResource(Res.drawable.ic_profile),
                        notSelectedIcon = painterResource(Res.drawable.ic_profile),
                        title = stringResource(Res.string.profile),
                        entry = {
                            interactionListener.resetToRoute(ProfileRoute)
                        }
                    )
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Theme.colorScheme.background)
                    .navigationBarsPadding()
            )
        }
    }
}

fun isBottomNavRootRoute(
    route: NavKey?,
    permissions: NavigationPermissions
): Boolean {
    return getSelectedNavigationIndex(route, permissions) != -1
}

private fun getBottomNavRoutes(permissions: NavigationPermissions): List<NavKey> {
    val items = mutableListOf<NavKey>()
//    items.add(HomeRoute)
    if (permissions.isAdmin) items.add(AdminControlRoute)
    if (permissions.hasAttendanceAccess && !permissions.isAdmin) items.add(AttendanceServicesRoute)
    if (permissions.hasRequestsAccess) items.add(RegistrationRequestsRoute)
    if (permissions.hasDeaconsStudyAccess) {
        val canManageStudy = permissions.canManageExams || permissions.canManageMaterials
        if (canManageStudy) items.add(AdminExamLevelsRoute) else items.add(MyExamsRoute)
    }
    if (!permissions.isAdmin) items.add(MyAttendanceRoute)
    items.add(ProfileRoute)
    return items
}

private fun getSelectedNavigationIndex(
    route: NavKey?,
    permissions: NavigationPermissions
): Int {
    val items = getBottomNavRoutes(permissions)
    val canManageStudy = permissions.canManageExams || permissions.canManageMaterials
    val hasStudentStudy = permissions.hasStudentExamsAccess || permissions.hasReadableMaterialsAccess
    val effectiveRoute = if (
        canManageStudy &&
        hasStudentStudy &&
        (route is MyExamsRoute || route is MyMaterialsRoute)
    ) {
        AdminExamLevelsRoute
    } else if (route is MyMaterialsRoute) {
        MyExamsRoute
    } else {
        route
    }
    return items.indexOfFirst { it::class == effectiveRoute?.let { r -> r::class } }
}
