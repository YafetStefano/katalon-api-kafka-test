package kafka

import org.apache.kafka.clients.consumer.KafkaConsumer
import org.apache.kafka.clients.consumer.ConsumerRecords
import org.apache.kafka.common.TopicPartition
import java.time.Duration
import java.util.Properties
import java.util.Arrays
import com.kms.katalon.core.annotation.Keyword

class KafkaConsumerKeyword {

    @Keyword
    static String consumeMessage(String topic = "test-topic", int timeoutSeconds = 30) {
        Properties props = new Properties()
        props.put("bootstrap.servers", "localhost:9092,localhost:9094,localhost:9095")

        String groupId = "katalon-group-" + System.currentTimeMillis()
        props.put("group.id", groupId)
        props.put("auto.offset.reset", "earliest")
        props.put("enable.auto.commit", "false")
        props.put("key.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")
        props.put("value.deserializer", "org.apache.kafka.common.serialization.StringDeserializer")

        KafkaConsumer<String, String> consumer = new KafkaConsumer<>(props)
        consumer.subscribe(Arrays.asList(topic))

        println("Nunggu pesan dari topic '$topic' (timeout: ${timeoutSeconds}s)...")
        println("Group ID: $groupId")

        try {
            // Poll dulu biar consumer dapat assignment partisi
            println("Nunggu assignment partisi...")
            long assignDeadline = System.currentTimeMillis() + 10000L
            while (consumer.assignment().isEmpty() && System.currentTimeMillis() < assignDeadline) {
                consumer.poll(Duration.ofMillis(500))
            }

            if (consumer.assignment().isEmpty()) {
                println("Warning: ga ada partisi ke-assign setelah 10s, lanjut aja...")
            } else {
                println("Partisi assigned: " + consumer.assignment())
                List<TopicPartition> partitions = new ArrayList<>(consumer.assignment())
                consumer.seekToBeginning(partitions)
                println("Reset ke offset awal.")
            }

            long deadline = System.currentTimeMillis() + (timeoutSeconds * 1000L)
            int attempt = 0

            while (System.currentTimeMillis() < deadline) {
                attempt++
                ConsumerRecords<String, String> records = consumer.poll(Duration.ofSeconds(3))
                println("Poll ke-$attempt — dapat ${records.count()} pesan")

                for (record in records) {
                    println("Pesan masuk! Partisi: ${record.partition()}, offset: ${record.offset()}")
                    println(record.value())
                    return record.value()
                }
            }

            println("Timeout. Ga ada pesan yang masuk.")
        } catch (Exception e) {
            println("Error pas baca pesan: " + e.getMessage())
            e.printStackTrace()
        } finally {
            consumer.close()
        }

        return null
    }
}
