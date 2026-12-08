package com.zhuhuibin.hypermusiccover.duo

import org.junit.Assert.*
import org.junit.Test

class MediaCardConfigTest {
    @Test fun playerHeightDefaultsRemainNativeForOldSettings() {
        val values = MediaCardConfig.parse("""{"notification.cover":2}""")
        assertEquals(100, values.getValue("notification.height"))
        assertEquals(100, values.getValue("notification.heightLandscape"))
        assertEquals(100, MediaCardConfig.parse("""{"island.height":85}""").getValue("island.height"))
    }
    @Test fun playerHeightProfilesAreIndependentBoundedAndBackedUp() {
        val values = MediaCardConfig.parse("""{"notification.height":85,"notification.heightLandscape":95}""")
        assertEquals(75, values.getValue("notification.height"))
        assertEquals(100, values.getValue("notification.heightLandscape"))
        assertEquals(values, MediaCardConfig.parse(MediaCardConfig.encode(values)))
        assertTrue(MediaCardConfig.followsNativeMaterial(values))
        val bounded = MediaCardConfig.parse("""{"notification.height":1,"notification.heightLandscape":999}""")
        assertEquals(75, bounded.getValue("notification.height"))
        assertEquals(100, bounded.getValue("notification.heightLandscape"))
    }
    @Test fun oldContinuousHeightsNormalizeToTheNearestOfTwoChoices() {
        for (value in -10..150) {
            val expected = if (value < 88) 75 else 100
            assertEquals(expected, MediaCardConfig.limit("height", value))
            assertEquals(expected, MediaCardConfig.limit("heightLandscape", value))
        }
        val saved = MediaCardConfig.parse("""{"notification.height":87,"notification.heightLandscape":88}""")
        assertEquals(75, saved.getValue("notification.height"))
        assertEquals(100, saved.getValue("notification.heightLandscape"))
        assertEquals(saved, MediaCardConfig.parse(MediaCardConfig.encode(saved)))
    }

    @Test fun nativeMaterialIsIndependentOfContentAndGeometryChoices() {
        val defaults = MediaCardConfig.parse(null)
        assertTrue(MediaCardConfig.followsNativeMaterial(defaults))
        val content = defaults + mapOf("notification.cover" to 2, "notification.scrollText" to 1,
            "notification.hideSource" to 1, "notification.hideDevice" to 1)
        assertTrue(MediaCardConfig.followsNativeMaterial(content))
        for (key in listOf("background", "flow", "theme"))
            assertFalse(MediaCardConfig.followsNativeMaterial(content + ("notification.$key" to 1)))
        assertTrue(MediaCardConfig.followsNativeMaterial(content + ("island.theme" to 2)))
    }
    @Test fun archivedWaveSettingsAreDroppedWhileNativeIslandDefaultsRemain() {
        val input = """{"island.btSync":1,"island.btOffset":-100,"island.waveColor":3,"island.cover":3,"island.background":5,"island.flow":2,"island.theme":2,"notification.outputWave":1,"notification.visualizer":1,"notification.lockOutputWave":1}"""
        val values = MediaCardConfig.parse(input)
        for (key in listOf("island.btSync", "island.btOffset", "island.waveColor", "notification.outputWave",
            "notification.visualizer", "notification.lockOutputWave")) assertFalse(key, values.containsKey(key))
        for (key in listOf("island.cover", "island.background", "island.flow", "island.theme"))
            assertEquals(key, 0, values.getValue(key))
        assertEquals(values, MediaCardConfig.parse(MediaCardConfig.encode(values)))
    }
    @Test fun independentProfilesRoundTripWithoutChangingNativeDefaults() {
        val defaults = MediaCardConfig.parse(null)
        assertEquals(0, defaults.getValue("notification.background"))
        assertEquals(0, defaults.getValue("island.flow"))
        val changed = defaults + ("notification.cover" to 2) + ("notification.background" to 5)
        assertEquals(changed, MediaCardConfig.parse(MediaCardConfig.encode(changed)))
        assertEquals(0, changed.getValue("island.cover"))
        assertEquals(5, changed.getValue("notification.background"))
    }
    @Test fun islandUsesNativeGlassWhilePlayerThemesRemainConfigurable() {
        for (theme in 0..2) {
            val parsed = MediaCardConfig.parse("""{"island.theme":$theme,"notification.theme":$theme}""")
            assertEquals(0, parsed.getValue("island.theme"))
            assertEquals(theme, parsed.getValue("notification.theme"))
        }
    }
    @Test fun malformedAndOutOfRangeSettingsAreBounded() {
        assertEquals(MediaCardConfig.parse(null), MediaCardConfig.parse("not json"))
        val values = MediaCardConfig.parse("""{"notification.blur":100,"island.cover":-9,"island.background":7,"notification.hideSource":2,"unknown":99}""")
        assertEquals(20, values.getValue("notification.blur"))
        assertEquals(0, values.getValue("island.cover"))
        assertEquals(0, values.getValue("island.background"))
        assertEquals(1, values.getValue("notification.hideSource"))
        assertFalse(values.containsKey("unknown"))
    }
    @Test fun hiddenAndScreenOffCardsNeverAnimate() {
        assertTrue(MediaCardConfig.animate(true, true, true, true))
        assertFalse(MediaCardConfig.animate(true, true, false, true))
        assertFalse(MediaCardConfig.animate(true, true, true, false))
        assertFalse(MediaCardConfig.animate(false, true, true, true))
        assertTrue(MediaCardConfig.animate(false, false, true, true))
        assertFalse(MediaCardConfig.animate(false, false, true, false))
    }
    @Test fun nativeAndDisabledFlowDoNotCreateAnOverlay() {
        assertFalse(MediaCardConfig.customBackground(0, 0))
        assertFalse(MediaCardConfig.customBackground(0, 4))
        for (flow in 1..3) assertTrue(MediaCardConfig.customBackground(0, flow))
        for (style in 1..5) assertTrue(MediaCardConfig.customBackground(style, 0))
    }
    @Test fun detachingAStaticOverlayClearsTheViewDrawableWithoutRecyclingAttachedBitmaps() {
        class FakeBitmap(var recycled: Boolean = false)
        val first = FakeBitmap()
        val second = FakeBitmap()
        val slot = MediaStaticArtworkSlot<FakeBitmap>()
        var boundDrawable: Any? = "drawable-1"
        assertNull(slot.attach(first))
        assertSame(first, slot.current)
        assertSame(first, slot.attach(second))
        assertFalse(first.recycled)
        boundDrawable = "transition-1-to-2"
        slot.detach { boundDrawable = null }
        assertNull(boundDrawable)
        assertNull(slot.current)
        assertFalse(first.recycled)
        assertFalse(second.recycled)
    }
    @Test fun detachingOverlayFromEarlierSiblingControllerDetachNeverMutatesChildArrayMidTraversal() {
        class FakeView(val name: String, var attached: Boolean = true, var hidden: Boolean = false, var onDetach: (() -> Unit)? = null)
        val posted = mutableListOf<() -> Unit>()
        val bg = FakeView("mediaBg")
        val overlay = FakeView("customOverlay")
        val album = FakeView("albumImageView")
        val title = FakeView("titleText")
        val children = arrayOf<FakeView?>(bg, overlay, album, title)
        var childCount = 4
        fun removeView(target: FakeView) {
            val at = (0 until childCount).firstOrNull { children[it] === target } ?: return
            for (i in at until childCount - 1) children[i] = children[i + 1]
            children[childCount - 1] = null
            childCount--
        }
        // HyperOS MiuiMediaViewControllerImpl.detach() fires when child[0] detaches, while
        // overlay (child[1]) and parent still report isAttachedToWindow == true.
        bg.onDetach = {
            assertTrue(overlay.attached)
            MediaOverlayDetacher.detach(
                hideOverlay = { overlay.hidden = true },
                removeNow = { removeView(overlay) },
                postRemove = { posted += it },
            )
        }
        val cachedCount = childCount
        for (i in 0 until cachedCount) {
            val child = children[i]!!
            child.attached = false
            child.onDetach?.invoke()
        }
        assertTrue(overlay.hidden)
        assertEquals(4, childCount)
        assertEquals(1, posted.size)
        posted.single().invoke()
        assertEquals(3, childCount)
        assertFalse((0 until childCount).any { children[it] === overlay })
    }
}
