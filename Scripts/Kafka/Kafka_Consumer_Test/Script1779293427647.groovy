import kafka.KafkaConsumerKeyword
import com.kms.katalon.core.util.KeywordUtil
import state.TestState
import groovy.json.JsonSlurper

// Tujuan: Katalon sebagai consumer — pesan dikirim sistem eksternal (Kafka CLI)

println("=== Kafka Consumer Test ===")
println("Producer: sistem eksternal (Kafka CLI) | Consumer: Katalon")

String topic = "test-topic"
TestState.kafkaTopic = topic

// 1. Sistem eksternal kirim pesan via Kafka CLI di Docker
println("\n[1] Sistem eksternal kirim pesan ke topic '$topic'...")

String timestamp = System.currentTimeMillis().toString()
String externalMessage = '{"status":"success","source":"external-system","event":"order_created","timestamp":' + timestamp + '}'

String[] cmd = [
    "docker", "exec", "-i", "kafka-1",
    "kafka-console-producer",
    "--bootstrap-server", "kafka-1:29092",
    "--topic", topic
]

Process proc = Runtime.getRuntime().exec(cmd)
OutputStream stdin = proc.getOutputStream()
stdin.write((externalMessage + "\n").getBytes("UTF-8"))
stdin.flush()
stdin.close()
proc.waitFor()
int exitCode = proc.exitValue()
String stderr = proc.getErrorStream().text

if (exitCode != 0 && stderr.contains("ERROR")) {
    KeywordUtil.markFailed("Gagal kirim pesan (exit $exitCode): $stderr")
    return
}

println("Pesan terkirim: $externalMessage")
Thread.sleep(1000)

// 2. Katalon baca pesan dari Kafka
println("\n[2] Katalon baca pesan dari topic '$topic'...")
String message = KafkaConsumerKeyword.consumeMessage(topic, 30)

if (message == null) {
    KeywordUtil.markFailed("Gagal baca pesan dari topic '$topic' — timeout.")
    return
}

println("Pesan diterima: $message")
KeywordUtil.logInfo("Pesan: $message")
TestState.kafkaMessage = message

// 3. Validasi isi pesan
println("\n[3] Validasi isi pesan...")
JsonSlurper slurper = new JsonSlurper()
Map json = slurper.parseText(message)

assert json.status == "success"      : "Status harusnya 'success', dapat: ${json.status}"
assert json.source != null           : "Field 'source' harus ada"
assert json.event == "order_created" : "Event harusnya 'order_created', dapat: ${json.event}"
assert json.timestamp != null        : "Field 'timestamp' harus ada"

println("Validasi OK:")
println("  status: ${json.status} | source: ${json.source} | event: ${json.event}")

KeywordUtil.markPassed("✓ Kafka consumer test passed — pesan dari sistem eksternal berhasil dibaca dan valid.")
