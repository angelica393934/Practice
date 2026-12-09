package com.bsb.newmobile.navigation

import com.bsb.newmobile.navigation.destination.AppNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NavigationExtTest {

    @Test
    fun `goTo adds key to backstack`() {
        val stack: MutableList<AppNavKey> = mutableListOf(FirstTestDestination)
        stack.goTo(SecondTestDestination)
        assertEquals(listOf(FirstTestDestination, SecondTestDestination), stack)
    }

    @Test
    fun `back removes last element when size is greater than 1`() {
        val stack: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination)
        var exitCalled = false
        stack.back { exitCalled = true }

        assertEquals(listOf(FirstTestDestination), stack)
        assertEquals(false, exitCalled)
    }

    @Test
    fun `back invokes onExit callback when size is 1`() {
        val stack: MutableList<AppNavKey> = mutableListOf(FirstTestDestination)
        var exitCalled = false
        stack.back { exitCalled = true }

        assertEquals(listOf(FirstTestDestination), stack)
        assertTrue(exitCalled)
    }

    @Test
    fun `replaceLast swaps top of backstack with key`() {
        val stack: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination)
        stack.replaceLast(ThirdTestDestination)
        assertEquals(listOf(FirstTestDestination, ThirdTestDestination), stack)
    }

    @Test
    fun `clearAndGoTo replaces backstack with target key`() {
        val stack: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination, ThirdTestDestination)
        stack.clearAndGoTo(FourthTestDestination)
        assertEquals(listOf(FourthTestDestination), stack)
    }

    @Test
    fun `backToRoot reduces backstack to root element`() {
        val stack: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination, ThirdTestDestination)
        stack.backToRoot()
        assertEquals(listOf(FirstTestDestination), stack)

        val singleStack: MutableList<AppNavKey> = mutableListOf(FirstTestDestination)
        singleStack.backToRoot()
        assertEquals(listOf(FirstTestDestination), singleStack)
    }

    @Test
    fun `backTo removes elements after last occurrence of target destination`() {
        val stack: MutableList<AppNavKey> = mutableListOf(
            FirstTestDestination,
            ThirdTestDestination,
            FirstTestDestination,
            SecondTestDestination
        )
        stack.backTo(FirstTestDestination)
        assertEquals(
            listOf(FirstTestDestination, ThirdTestDestination, FirstTestDestination),
            stack
        )
    }

    @Test
    fun `backUntil pops backstack until type T is top destination`() {
        val stack: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination, ThirdTestDestination)
        stack.backUntil<FirstTestDestination>()
        assertEquals(listOf(FirstTestDestination), stack)

        val stack2: MutableList<AppNavKey> =
            mutableListOf(FirstTestDestination, SecondTestDestination, ThirdTestDestination)
        stack2.backUntil<FourthTestDestination>()
        assertEquals(
            listOf(FirstTestDestination, SecondTestDestination, ThirdTestDestination),
            stack2
        )
    }
}
