package org.polyfrost.compose.render

import com.ibm.icu.lang.UCharacter
import com.ibm.icu.lang.UProperty

/**
 * Java 21's `Character.isEmoji*` helpers, backported through ICU (shipped with
 * Minecraft) so core also compiles and runs on Java 17 (the 1.20.4 node).
 */
internal object EmojiSupport {
    internal fun isEmoji(codePoint: Int): Boolean = UCharacter.hasBinaryProperty(codePoint, UProperty.EMOJI)

    internal fun isEmojiPresentation(codePoint: Int): Boolean = UCharacter.hasBinaryProperty(codePoint, UProperty.EMOJI_PRESENTATION)

    internal fun isExtendedPictographic(codePoint: Int): Boolean = UCharacter.hasBinaryProperty(codePoint, UProperty.EXTENDED_PICTOGRAPHIC)
}
