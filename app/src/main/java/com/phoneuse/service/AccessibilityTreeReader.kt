package com.phoneuse.service

import android.graphics.Rect
import android.graphics.Region
import android.graphics.RegionIterator
import android.os.Build
import android.os.SystemClock
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityNodeInfo.AccessibilityAction
import android.view.accessibility.AccessibilityWindowInfo
import com.phoneuse.screen.Bounds
import com.phoneuse.screen.Occlusion
import com.phoneuse.screen.ScreenSnapshot
import com.phoneuse.screen.UiNode

/** Reads the accessibility windows into the pure [UiNode] model and re-resolves nodes for actions. */
class AccessibilityTreeReader(private val service: PhoneUseAccessibilityService) {

    /**
     * Reads every window but the keyboard and our own. Stops early at [deadline] (uptime ms) or after
     * [maxNodes] nodes; the snapshot then says [ScreenSnapshot.truncated]. Each node notes whether a window
     * above covers it (see [Occlusion]).
     */
    fun snapshot(
        displayWidth: Int,
        displayHeight: Int,
        density: Float = ScreenSnapshot.DEFAULT_DENSITY,
        deadline: Long = Long.MAX_VALUE,
        maxNodes: Int = MAX_NODES,
    ): ScreenSnapshot = snapshot(displayWidth, displayHeight, density, ReadBudget(deadline, maxNodes))

    /** As above, with a [budget] that another thread may extend or stop while the read runs. */
    fun snapshot(displayWidth: Int, displayHeight: Int, density: Float, budget: ReadBudget,
                 previewAreas: List<Bounds> = emptyList()): ScreenSnapshot {
        val windows = try {
            service.windows
        } catch (_: RuntimeException) {
            return ScreenSnapshot(null, displayWidth, displayHeight, emptyList(), density = density, truncated = true)
        }
        try {
            // What each window covers, for the windows below it.
            val covers = windows.mapNotNull { w ->
                runCatching {
                    w.layer to (if (coversBelow(w)) regionRects(w) else emptyList())
                }.getOrElse {
                    budget.markTruncated()
                    null
                }
            }
            val appRoots = ArrayList<UiNode>()
            val otherRoots = ArrayList<UiNode>()
            val systemIds = HashSet<Int>()
            var activePackage: String? = null
            var firstAppPackage: String? = null
            var ownApp = false
            var activeIsSystem = false
            var keyboard = false
            for (w in windows) {
                val type = try {
                    w.type
                } catch (_: RuntimeException) {
                    budget.markTruncated()
                    continue
                }
                // The keyboard only matters as a flag; its keys would shift every element index.
                if (type == AccessibilityWindowInfo.TYPE_INPUT_METHOD) {
                    keyboard = true
                    continue
                }
                if (type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY) continue
                val root = runCatching { w.root }.getOrNull() ?: continue
                try {
                    val pkg = root.packageName?.toString()
                    val isApp = type == AccessibilityWindowInfo.TYPE_APPLICATION
                    if (isOwnPackage(pkg)) {
                        if (isApp) ownApp = true
                        continue
                    }
                    val layer = w.layer
                    val id = w.id
                    if (w.isActive && activePackage == null) {
                        activePackage = pkg
                        activeIsSystem = !isApp
                    }
                    if (isApp && firstAppPackage == null) firstAppPackage = pkg
                    val above = covers.filter { it.first > layer }.flatMap { it.second }
                    val node = convert(root, id, emptyList(), above, displayWidth, displayHeight, budget, previewAreas)
                    // App windows first (keeping their order), then system windows such as the status bar.
                    if (isApp) {
                        appRoots.add(node)
                    } else {
                        otherRoots.add(node)
                        systemIds.add(id)
                    }
                } catch (_: RuntimeException) {
                    budget.markTruncated()
                } finally {
                    recycleLegacy(root)
                }
            }
            val packageName = activePackage ?: firstAppPackage
            return ScreenSnapshot(
                packageName = packageName,
                displayWidth = displayWidth,
                displayHeight = displayHeight,
                roots = appRoots + otherRoots,
                keyboardVisible = keyboard,
                density = density,
                systemWindowIds = systemIds,
                ownAppInFront = packageName == null && ownApp,
                ownAppVisible = ownApp,
                activeIsSystem = activeIsSystem,
                truncated = budget.truncated,
            )
        } finally {
            for (w in windows) recycleLegacyWindow(w)
        }
    }

    /** Windows that take the touches over the windows below them (not our overlay, which passes them through). */
    private fun coversBelow(w: AccessibilityWindowInfo): Boolean = when (w.type) {
        AccessibilityWindowInfo.TYPE_APPLICATION,
        AccessibilityWindowInfo.TYPE_INPUT_METHOD,
        AccessibilityWindowInfo.TYPE_SYSTEM,
        AccessibilityWindowInfo.TYPE_SPLIT_SCREEN_DIVIDER,
        -> true
        else -> false
    }

    private fun regionRects(w: AccessibilityWindowInfo): List<Bounds> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val region = Region()
            w.getRegionInScreen(region)
            val out = ArrayList<Bounds>()
            val it = RegionIterator(region)
            val r = Rect()
            while (it.next(r)) out.add(Bounds(r.left, r.top, r.right, r.bottom))
            return out
        }
        val r = Rect()
        w.getBoundsInScreen(r)
        return listOf(Bounds(r.left, r.top, r.right, r.bottom))
    }

    @Suppress("DEPRECATION") // isChecked is deprecated only on API 36; minSdk is 30
    private fun convert(
        n: AccessibilityNodeInfo,
        windowId: Int,
        path: List<Int>,
        above: List<Bounds>,
        width: Int,
        height: Int,
        budget: ReadBudget,
        previewAreas: List<Bounds>,
    ): UiNode {
        val r = Rect()
        n.getBoundsInScreen(r)
        val bounds = Bounds(r.left, r.top, r.right, r.bottom)
        val visibleToUser = n.isVisibleToUser
        val offScreen = !bounds.isEmpty &&
            (bounds.right <= 0 || bounds.bottom <= 0 || bounds.left >= width || bounds.top >= height)
        val children = ArrayList<UiNode>()
        // A hidden view off the screen (a pre-laid-out page, an off-screen pager tab) shows nothing below it.
        if (!(offScreen && !visibleToUser) && !budget.spent()) {
            val childCount = runCatching { n.childCount }.getOrDefault(0)
            for (i in 0 until childCount) {
                if (budget.truncated) break
                val c = try {
                    n.getChild(i)
                } catch (_: RuntimeException) {
                    null
                } ?: continue
                try {
                    // Off-region subtrees (including embedded WebViews) may be slow. Only an
                    // advisory preview may prune them. Always descend through unknown bounds.
                    if (previewAreas.isNotEmpty()) {
                        val area = boundsOf(c)
                        if (!area.isEmpty && previewAreas.none(area::intersects)) continue
                    }
                    children.add(convert(c, windowId, path + i, above, width, height, budget, previewAreas))
                } catch (_: RuntimeException) {
                    budget.markTruncated()
                } finally {
                    recycleLegacy(c)
                }
            }
        }
        var uncovered: Bounds? = null
        var covered = false
        if (above.isNotEmpty() && !bounds.isEmpty) {
            val shown = bounds.clippedTo(width, height)
            val part = Occlusion.visiblePart(shown, above)
            if (part == null) covered = true else if (part != shown) uncovered = part
        }
        // Lists offer forward / down only while there is more to see, so these say whether the list goes on.
        val acts = if (n.isScrollable) n.actionList else emptyList()
        val down = AccessibilityAction.ACTION_SCROLL_DOWN in acts
        val up = AccessibilityAction.ACTION_SCROLL_UP in acts
        val right = AccessibilityAction.ACTION_SCROLL_RIGHT in acts
        val left = AccessibilityAction.ACTION_SCROLL_LEFT in acts
        return UiNode(
            windowId = windowId,
            path = path,
            className = n.className?.toString(),
            text = n.text?.toString(),
            contentDescription = n.contentDescription?.toString(),
            hint = n.hintText?.toString(),
            showingHint = n.isShowingHintText,
            heading = n.isHeading,
            viewId = n.viewIdResourceName,
            bounds = bounds,
            clickable = n.isClickable,
            longClickable = n.isLongClickable,
            editable = n.isEditable,
            scrollable = n.isScrollable,
            checkable = n.isCheckable,
            checked = n.isChecked,
            enabled = n.isEnabled,
            focused = n.isFocused,
            selected = n.isSelected,
            password = n.isPassword,
            moreAfter = down || right || AccessibilityAction.ACTION_SCROLL_FORWARD in acts,
            moreBefore = up || left || AccessibilityAction.ACTION_SCROLL_BACKWARD in acts,
            horizontal = (left || right) && !(up || down),
            visibleToUser = visibleToUser,
            hasRange = n.rangeInfo != null,
            uncovered = uncovered,
            covered = covered,
            children = children,
        )
    }

    /**
     * Finds the live node for [node]: by window id + child path (the same element, even if it moved), else the
     * deepest node of the same class and about the same size at its position (see [NodeMatch]); null if none.
     */
    fun resolve(node: UiNode): AccessibilityNodeInfo? {
        val windows = try {
            service.windows
        } catch (_: RuntimeException) {
            return null
        }
        val root = try {
            val window = windows.firstOrNull { it.id == node.windowId } ?: return null
            window.root ?: return null
        } catch (_: RuntimeException) {
            return null
        } finally {
            for (w in windows) recycleLegacyWindow(w)
        }
        var returned: AccessibilityNodeInfo? = null
        try {
            if (Build.VERSION.SDK_INT < 33) {
                val refreshed = runCatching { root.refresh() }.getOrDefault(false)
                if (!refreshed) return null
            }
            var cur: AccessibilityNodeInfo? = root
            for (i in node.path) {
                val prev = cur
                cur = try {
                    prev?.getChild(i)
                } catch (_: RuntimeException) {
                    null
                }
                if (prev !== root) recycleLegacy(prev)
                if (cur == null) break
            }
            if (cur != null && runCatching { matchesAtPath(cur, node) }.getOrDefault(false)) {
                returned = cur
                return cur
            }
            if (cur !== root) recycleLegacy(cur)
            val found = findByPosition(root, node, 0, MAX_SEARCH_DEPTH)?.first
            returned = found
            return found
        } finally {
            // On API < 33, recycle root whenever we return null or a different node instance (prevents native pool leaks).
            if (returned !== root) recycleLegacy(root)
        }
    }

    private fun boundsOf(n: AccessibilityNodeInfo): Bounds {
        val r = Rect()
        n.getBoundsInScreen(r)
        return Bounds(r.left, r.top, r.right, r.bottom)
    }

    private fun matchesAtPath(live: AccessibilityNodeInfo, node: UiNode): Boolean =
        NodeMatch.atPath(
            node,
            live.className?.toString(),
            live.viewIdResourceName,
            live.text?.toString(),
            live.contentDescription?.toString(),
            boundsOf(live),
        )

    /** The deepest match under [n] and its depth; only subtrees containing the element's centre are searched. */
    private fun findByPosition(n: AccessibilityNodeInfo, node: UiNode, depth: Int, maxDepth: Int): Pair<AccessibilityNodeInfo, Int>? {
        val b = try {
            boundsOf(n)
        } catch (_: RuntimeException) {
            return null
        }
        if (!b.isEmpty && !b.containsPoint(node.bounds.centerX, node.bounds.centerY)) return null
        var best: Pair<AccessibilityNodeInfo, Int>? =
            if (runCatching { NodeMatch.byPosition(node, n.className?.toString(), b) }.getOrDefault(false)) n to depth else null
        if (depth >= maxDepth) return best
        val childCount = runCatching { n.childCount }.getOrDefault(0)
        for (i in 0 until childCount) {
            val c = try {
                n.getChild(i)
            } catch (_: RuntimeException) {
                null
            } ?: continue
            val found = try {
                findByPosition(c, node, depth + 1, maxDepth)
            } catch (_: RuntimeException) {
                null
            }
            if (found == null) {
                recycleLegacy(c)
                continue
            }
            if (found.first !== c) recycleLegacy(c)
            if (best == null || found.second > best.second) {
                val prev = best?.first
                if (prev != null && prev !== n) recycleLegacy(prev)
                best = found
            } else if (found.first !== n && found.first !== best.first) {
                recycleLegacy(found.first)
            }
        }
        return best
    }

    @Suppress("DEPRECATION") // recycle() is a no-op on API 33+, still reclaims native node pools on Android 12.
    private fun recycleLegacy(node: AccessibilityNodeInfo?) {
        if (Build.VERSION.SDK_INT < 33 && node != null) {
            runCatching { node.recycle() }
        }
    }

    @Suppress("DEPRECATION") // recycle() is a no-op on API 33+, still reclaims window pools on Android 12.
    private fun recycleLegacyWindow(window: AccessibilityWindowInfo?) {
        if (Build.VERSION.SDK_INT < 33 && window != null) {
            runCatching { window.recycle() }
        }
    }

    companion object {
        const val OWN_PACKAGE = "com.phoneuse"

        /** True for both release ("com.phoneuse") and the active build's applicationId (e.g. debug ".skydive"). */
        fun isOwnPackage(pkg: String?): Boolean =
            pkg != null && (pkg == OWN_PACKAGE || pkg == com.phoneuse.BuildConfig.APPLICATION_ID)

        /** A read stops after this many nodes (the model is shown at most a few hundred elements). */
        const val MAX_NODES = 3000
        private const val MAX_SEARCH_DEPTH = 60
    }
}
