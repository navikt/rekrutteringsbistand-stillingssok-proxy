package no.nav.rekrutteringsbistand.stillingssokproxy

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow

class RuntimeClasspathTest {

    @Test
    fun `skal kunne bygge OpenSearch-klienten med kun runtime-avhengigheter`() {
        assertDoesNotThrow { OpenSearch.client }
    }
}
