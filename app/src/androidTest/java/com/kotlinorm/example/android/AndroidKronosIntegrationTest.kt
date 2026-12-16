@file:OptIn(com.kotlinorm.annotations.InternalKronosApi::class)

package com.kotlinorm.example.android

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.kotlinorm.Kronos
import com.kotlinorm.beans.logging.KLogMessage
import com.kotlinorm.beans.task.KronosAtomicActionTask
import com.kotlinorm.beans.task.KronosAtomicQueryTask
import com.kotlinorm.enums.KLoggerType
import com.kotlinorm.enums.KOperationType
import com.kotlinorm.orm.ddl.schema
import com.kotlinorm.utils.GeneratedTypeProvider
import java.math.BigDecimal
import java.math.BigInteger
import java.util.ServiceLoader
import kotlin.reflect.typeOf
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidKronosIntegrationTest {
    @Test
    fun rawNumberBindingsPreserveDecimalAndLargeIntegerText() {
        val application = InstrumentationRegistry.getInstrumentation()
            .targetContext
            .applicationContext as KronosExampleApp
        application.awaitSchemaReady()

        val decimal = BigDecimal("19.99")
        val largeInteger = BigInteger("123456789012345678901234567890")
        val decimalTitle = "decimal-${System.nanoTime()}"
        val integerTitle = "integer-${System.nanoTime()}"

        assertEquals(1, application.database.update(rawContentInsert(decimalTitle, decimal)))
        assertEquals(1, application.database.update(rawContentInsert(integerTitle, largeInteger)))

        assertEquals(decimal.toPlainString(), application.database.first(rawContentQuery(decimalTitle)))
        assertEquals(largeInteger.toString(), application.database.first(rawContentQuery(integerTitle)))
    }

    @Test
    fun generatedProviderSupportsAndroidCrudWithoutManualRegistration() {
        val application = InstrumentationRegistry.getInstrumentation()
            .targetContext
            .applicationContext as KronosExampleApp
        application.awaitSchemaReady()
        val providers = ServiceLoader.load(GeneratedTypeProvider::class.java).toList()

        assertEquals(KLoggerType.ANDROID_LOGGER, Kronos.logging.type)
        val logger = Kronos.logging.logger("KronosAndroidTest")
        assertTrue(logger.isInfoEnabled())
        logger.info(arrayOf(KLogMessage("Kronos Android logger instrumentation probe")))
        assertTrue(providers.any { it.id.startsWith("gradle:") })
        assertEquals(
            MarkdownDocument::class,
            Kronos.createKPojo(typeOf<MarkdownDocument>())::class
        )

        val repository = DocumentRepository()
        val created = repository.create("provider-${System.nanoTime()}", "generated factory", false)
        assertNotNull(created.id)
        assertEquals(created.id, repository.find(requireNotNull(created.id))?.id)

        val rollbackTitle = "rollback-${System.nanoTime()}"
        runCatching {
            Kronos.transact {
                repository.create(rollbackTitle, "rollback", false)
                error("force rollback")
            }
        }
        assertNull(repository.all().firstOrNull { it.title == rollbackTitle })

        application.database.schema.dropTable(MarkdownDocument())
        application.database.schema.syncTable(MarkdownDocument())
    }

    @Test
    fun loggingSwitchPreservesAndroidAdapterAndDatabaseOperations() {
        val application = InstrumentationRegistry.getInstrumentation()
            .targetContext.applicationContext as KronosExampleApp
        application.awaitSchemaReady()
        val originalEnabled = Kronos.logging.enabled
        val originalType = Kronos.logging.type
        val originalPath = Kronos.logging.path
        val logger = Kronos.logging.logger("KronosLoggingSwitch")
        try {
            Kronos.logging.enabled = false
            assertFalse(logger.isInfoEnabled())
            logger.info(arrayOf(KLogMessage("suppressed instrumentation probe")))
            val document = DocumentRepository().create("logging-${System.nanoTime()}", "disabled", false)
            Kronos.logging.enabled = true
            assertTrue(logger.isInfoEnabled())
            assertEquals(originalType, Kronos.logging.type)
            assertArrayEquals(originalPath, Kronos.logging.path)
            assertEquals(document.id, DocumentRepository().find(requireNotNull(document.id))?.id)
        } finally {
            Kronos.logging.enabled = originalEnabled
        }
    }

    private fun rawContentInsert(title: String, content: Number): KronosAtomicActionTask =
        KronosAtomicActionTask(
            sql = "INSERT INTO markdown_documents (title, content) VALUES (:title, :content)",
            paramMap = mapOf("title" to title, "content" to content),
            operationType = KOperationType.INSERT
        )

    private fun rawContentQuery(title: String): KronosAtomicQueryTask =
        KronosAtomicQueryTask(
            sql = "SELECT content FROM markdown_documents WHERE title = :title",
            paramMap = mapOf("title" to title),
            targetType = typeOf<String>()
        )
}
