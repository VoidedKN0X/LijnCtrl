package com.vknxworks.lijnctrl.alerts

/**
 * Says once that De Lijn refused the saved API key: it isn't sent again by itself, so no disruption alert comes until you
 * enter another one. It goes when the key works after all, or when another one is saved.
 */
class RefusedNotice(
    private val refused: () -> Set<String>,
    private val told: () -> Set<String>,
    private val keep: (Set<String>) -> Unit,
    private val cancel: (String) -> Unit,
) {
    /** After a check of [id]. [show] returns false when notifications aren't allowed: then the next check tries again. */
    @Synchronized
    fun tell(id: String, show: () -> Boolean) {
        if (id !in refused() || id in told()) return
        if (show()) keep(told() + id)
    }

    /** The sign-ins that are refused changed to [now]. */
    @Synchronized
    fun changed(now: Set<String>) {
        val gone = told() - now
        if (gone.isEmpty()) return
        keep(told() - gone)
        gone.forEach(cancel)
    }

    companion object {
        const val KEY = "told"
    }
}
