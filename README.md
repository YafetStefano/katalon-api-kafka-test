# Test API — Katalon Studio

Proyek pengujian otomatis menggunakan Katalon Studio yang mencakup dua skenario utama:

1. **REST API** — Katalon mengirim data (POST) dan membaca data (GET) dari API publik
2. **Kafka** — Katalon membaca pesan (consumer) dari Kafka yang dikirim oleh sistem eksternal

---

## Sebelum Menjalankan

Pastikan sudah terinstall:
- [Katalon Studio](https://katalon.com/download)
- [Docker Desktop](https://www.docker.com/products/docker-desktop)

Lalu jalankan Kafka cluster dengan perintah berikut di terminal:

```bash
docker compose up -d
```

Tunggu hingga ketiga container (`kafka-1`, `kafka-2`, `kafka-3`) berstatus **Up**.

---

## Cara Membuka Proyek

1. Buka **Katalon Studio**
2. Pilih **File → Open Project**
3. Arahkan ke folder proyek ini
4. Tunggu hingga proyek selesai dimuat

---

## Menjalankan Test

Semua test case ada di panel **Test Explorer** → folder **Test Cases**.

### Test 1 — REST API

Buka dan jalankan: `Test Cases/API/Validate_Post`

Yang dilakukan:
- POST → membuat data baru ke API
- GET → membaca dan memvalidasi data yang dibuat
- DELETE → menghapus data (cleanup)

### Test 2 — Kafka Consumer

Buka dan jalankan: `Test Cases/Kafka/Validate_Kafka_Message`

Yang dilakukan:
- Sistem eksternal (Kafka CLI) mengirim pesan ke topic `test-topic`
- Katalon membaca dan memvalidasi pesan tersebut

---

## Cara Menjalankan Test Case

1. Klik kanan pada nama test case
2. Pilih **Run**
3. Lihat hasil di tab **Log Viewer** di bagian bawah

Test berhasil jika muncul tanda **✓ PASSED** di Log Viewer.
