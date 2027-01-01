package com.infiniteants.nokey.bubble

/** What an `inputType` says about a field. The constants are those of android.text.InputType. */
object Fields {
    private const val CLASS = 0xf
    private const val VARIATION = 0xff0
    private const val TEXT = 1
    private val PASSWORDS = setOf(0x80, 0x90, 0xe0) // password, visible password, web password
    private const val MULTILINE = 0x20000 or 0x40000 // MULTI_LINE, IME_MULTI_LINE

    /**
     * Unknown (zero) and non-text input types are not assumed to be safe prose fields.
     * This deliberately hides the dictation control in custom fields that do not expose
     * a useful inputType; users can still use the app's copy/paste flow manually.
     */
    fun takesProse(type: Int) = type != 0 && type and CLASS == TEXT && type and VARIATION !in PASSWORDS

    fun multiline(type: Int) = type and CLASS == TEXT && type and MULTILINE != 0
}
