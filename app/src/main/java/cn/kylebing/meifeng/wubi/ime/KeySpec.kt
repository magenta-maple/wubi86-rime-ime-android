package cn.kylebing.meifeng.wubi.ime

enum class KeyAction {
    Character, Literal, Space, Return, Delete, Shift, Alt,
    SwitchLetters, SwitchNumbers, SwitchSymbols,
    ToggleLanguage, NextInput, Dismiss, Tab, SelectCandidate, Noop
}

enum class KeyboardPage { Letters, Numbers, Symbols }

enum class KeyFill { Standard, Primary, Disabled }

data class KeySpec(
    val title: String,
    val action: KeyAction,
    val payload: String = "",
    val widthFactor: Float = 1f,
    val special: Boolean = false,
    val showsPopup: Boolean = true,
    val secondary: String? = null,
    val secondaryLeading: Boolean = false,
    val badge: String? = null,
    val bold: Boolean = false,
    val fill: KeyFill = KeyFill.Standard
)
