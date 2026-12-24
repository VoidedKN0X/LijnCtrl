package com.vknxworks.lijnctrl.ui.nav

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filterNotNull

/**
 * Hands on what other apps ask for, one after the other. [look] may take its time (looking up your home) and gives
 * back what to open. The request is only taken away right before it opens: cut off earlier (the app locks), it is
 * still there the next time, and it never opens twice. A newer request during the lookup takes its place.
 */
suspend fun <T : Any> MutableStateFlow<T?>.handEach(ready: suspend () -> Unit, look: suspend (T) -> () -> Unit) {
    filterNotNull().collect { request ->
        ready()
        val open = look(request)
        if (compareAndSet(request, null)) open()
    }
}
