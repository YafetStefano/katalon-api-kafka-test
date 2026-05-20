package kafka

import org.apache.kafka.clients.producer.KafkaProducer
import org.apache.kafka.clients.producer.ProducerRecord
import org.apache.kafka.clients.admin.AdminClient
import org.apache.kafka.clients.admin.NewTopic
import java.util.Properties
import java.util.Collections
import com.kms.katalon.core.annotation.Keyword

class KafkaProducerKeyword {

    @Keyword
    static void sendMessage(String topic, String key, String value) {
        Properties props = new Properties()
        props.put("bootstrap.servers", "localhost:9092,localhost:9094,localhost:9095")
        props.put("key.serializer", "org.apache.kafka.common.serialization.StringSerializer")
        props.put("value.serializer", "org.apache.kafka.common.serialization.StringSerializer")
        props.put("acks", "all")
        props.put("retries", "3")

        ensureTopic(props, topic, 1, (short) 3)

        println("Kirim pesan ke topic: $topic")
        KafkaProducer<String, String> producer = new KafkaProducer<>(props)
        try {
            ProducerRecord<String, String> record = new ProducerRecord<>(topic, key, value)
            producer.send(record).get()
            println("Pesan terkirim! Topic: $topic | Key: $key | Value: $value")
        } catch (Exception e) {
            println("Gagal kirim pesan: " + e.getMessage())
            e.printStackTrace()
            throw e
        } finally {
            producer.close()
        }
    }

    private static void ensureTopic(Properties props, String topic, int partitions, short replicationFactor) {
        AdminClient admin = AdminClient.create(props)
        try {
            Set<String> existing = admin.listTopics().names().get()
            if (existing.contains(topic)) {
                println("Topic '$topic' udah ada, skip.")
                return
            }
            println("Buat topic '$topic' dengan replication factor $replicationFactor...")
            NewTopic newTopic = new NewTopic(topic, partitions, replicationFactor)
            admin.createTopics(Collections.singletonList(newTopic)).all().get()
            println("Topic '$topic' berhasil dibuat. Nunggu metadata propagation...")
            Thread.sleep(2000)
        } catch (Exception e) {
            println("Warning: gagal buat topic — " + e.getMessage())
        } finally {
            admin.close()
        }
    }
}
