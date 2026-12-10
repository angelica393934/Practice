package utils

import config.Modules
import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.dsl.DependencyHandler

fun DependencyHandler.appModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.MEMBERSHIP)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
    implementModule(target, Modules.ACCOUNT_SUMMARY)
    implementModule(target, Modules.AUTHORIZATION)
    implementModule(target, Modules.CUSTOMER_ONBOARDING)
    implementModule(target, Modules.DASHBOARD)
    implementModule(target, Modules.QRIS)
    implementModule(target, Modules.TRANSACTION)
    implementModule(target, Modules.TRANSFER)
}

fun DependencyHandler.coreUiModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
}

fun DependencyHandler.coreNetworkModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
}

fun DependencyHandler.sharedModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.NAVIGATION)
}

fun DependencyHandler.membershipModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
    implementModule(target, Modules.AUTHORIZATION)
}

fun DependencyHandler.accountSummaryModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
}

fun DependencyHandler.authorizationModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
}

fun DependencyHandler.customerOnBoardingModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
}

fun DependencyHandler.dashboardModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
    implementModule(target, Modules.MEMBERSHIP)
    implementModule(target, Modules.AUTHORIZATION)
    implementModule(target, Modules.ACCOUNT_SUMMARY)
}

fun DependencyHandler.qrisModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
}

fun DependencyHandler.transactionModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
}

fun DependencyHandler.transferModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
    implementModule(target, Modules.NAVIGATION)
    implementModule(target, Modules.CORE_UI)
    implementModule(target, Modules.CORE_NETWORK)
    implementModule(target, Modules.SHARED)
}

fun DependencyHandler.navigationModuleDeps(target: Project) {
    implementModule(target, Modules.CORE)
}

private fun DependencyHandler.implementModule(target: Project, moduleName: String) {
    val sourceProject = target.rootProject.findProject(":$moduleName")
    println("Project: ${target.name} using SOURCE project: :$moduleName")
    if (sourceProject != null) {
        implementation(sourceProject)
    } else {
        throw GradleException("Module $moduleName not found in project ${target.name}")
    }
}

private fun DependencyHandler.apiInternalModule(target: Project, moduleName: String) {
    val sourceProject = target.rootProject.findProject(":$moduleName")
    if (sourceProject != null) {
        println("Project: ${target.name} using SOURCE project: :$moduleName")
        api(sourceProject)
    } else {
        throw GradleException("Module $moduleName not found in project ${target.name}")
    }
}
