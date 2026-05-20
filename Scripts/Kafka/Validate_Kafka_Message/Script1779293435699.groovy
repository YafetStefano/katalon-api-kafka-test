import static com.kms.katalon.core.testcase.TestCaseFactory.findTestCase
import com.kms.katalon.core.webui.keyword.WebUiBuiltInKeywords as WebUI
import com.kms.katalon.core.model.FailureHandling as FailureHandling
import com.kms.katalon.core.util.KeywordUtil
import state.TestState
import groovy.json.JsonSlurper

// Tujuan: E2E test Kafka — validasi lengkap pesan yang dikonsumsi Katalon

println("=== Kafka E2E Validation Test ===")

// Jalankan consumer test (sekaligus trigger pengiriman dari sistem eksternal)
println("\n[1] Jalankan Kafka Consumer Test...")
WebUI.callTestCase(findTestCase('Kafka/Kafka_Consumer_Test'), [:], FailureHandling.STOP_ON_FAILURE)

String consumedMessage = TestState.kafkaMessage

if (consumedMessage == null || consumedMessage.trim().isEmpty()) {
    KeywordUtil.markFailed("Pesan di TestState kosong setelah consumer test.")
    return
}

// Validasi struktur JSON lebih dalam
println("\n[2] Validasi struktur JSON pesan...")
JsonSlurper slurper = new JsonSlurper()
Map json = slurper.parseText(consumedMessage)

assert json.status    != null       : "Field 'status' harus ada"
assert json.source    != null       : "Field 'source' harus ada"
assert json.event     != null       : "Field 'event' harus ada"
assert json.timestamp != null       : "Field 'timestamp' harus ada"
assert json.status    == "success"  : "Status harus 'success'"

println("Semua field valid:")
json.each { k, v -> println("  $k: $v") }

println("\n=== Selesai ===")
KeywordUtil.markPassed("✓ Kafka E2E test passed — pesan valid semua.")
