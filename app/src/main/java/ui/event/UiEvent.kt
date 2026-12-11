package ui.event

/** Одноразовые события экрана (навигация, сообщения). */
sealed interface UiEvent {
    data class Navigate(val route: String) : UiEvent
}
