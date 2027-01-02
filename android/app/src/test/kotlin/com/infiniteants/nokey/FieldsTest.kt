package com.infiniteants.nokey

import com.infiniteants.nokey.bubble.Fields
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FieldsTest {
    @Test fun allowsOrdinaryTextFields() {
        assertTrue(Fields.takesProse(0x1))
        assertTrue(Fields.takesProse(0x1 or 0x10)) // text URI/address variation
        assertTrue(Fields.takesProse(0x1 or 0x20000)) // multiline text
    }

    @Test fun blocksSensitiveAndNonTextFields() {
        assertFalse(Fields.takesProse(0)) // unknown/custom field
        assertFalse(Fields.takesProse(0x81)) // password
        assertFalse(Fields.takesProse(0x91)) // visible password
        assertFalse(Fields.takesProse(0xe1)) // web password
        assertFalse(Fields.takesProse(0x2)) // number/PIN
        assertFalse(Fields.takesProse(0x3)) // phone
        assertFalse(Fields.takesProse(0x4)) // date/time or other non-text class
    }
}
