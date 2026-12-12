# Transaction Report Microservices

Mini project backend berbasis Spring Boot dengan arsitektur microservices untuk menampilkan daftar mutasi transaksi rekening (lengkap dengan *running balance* dan *category summary*) serta mengekspor laporan transaksi ke format **PDF** dan **Excel (.xlsx)**.

## Arsitektur & Layanan

- **`transaction-service`** (Port `8081`): Mengelola data rekening & transaksi di PostgreSQL serta menyediakan API pencarian transaksi dengan filter dinamis, pagination, sorting, *running balance*, dan ringkasan per kategori.
- **`report-service`** (Port `8082`): Mengambil data transaksi dari `transaction-service` via `RestClient`, mengolah ringkasan menggunakan Java Stream, dan menghasilkan file laporan **PDF** atau **Excel**.
- **`postgres`** (Port `5432`): Database PostgreSQL 16 yang otomatis terinisialisasi melalui `schema.sql` dan `data.sql`.

## Pemenuhan Kriteria Teknis

1. **Spring IoC**
   - `@Configuration` & `@Bean` untuk konfigurasi `RestClient` (`RestClientConfig`).
   - *Strategy Pattern* berbasis interface `ReportExporter` dengan implementasi `@Component` (`PdfExporter` dan `ExcelExporter`) yang di-inject otomatis ke `ReportService`.
2. **Java Stream**
   - Pemetaan daftar bean `ReportExporter` ke dalam `Map<String, ReportExporter>`.
   - Agregasi total `CREDIT`, total `DEBIT`, serta jumlah transaksi `SUCCESS` dan `FAILED` menggunakan `BigDecimal` sebelum proses export.
3. **Intermediate Native SQL Query**
   - Query mutasi di `TransactionRepository` menggunakan CTE (`WITH`), `INNER JOIN`, filter dinamis, sorting, pagination (`LIMIT`/`OFFSET`), dan *Window Function* (`SUM(...) OVER (PARTITION BY ... ORDER BY ...)`) untuk menghitung `runningBalance`.
   - Query ringkasan menggunakan agregasi bersyarat (`SUM(CASE WHEN ...)`) dan `GROUP BY`.
4. **Containerization & Microservices**
   - Multi-stage `Dockerfile` untuk `transaction-service` dan `report-service`.
   - Orkestrasi penuh menggunakan `docker-compose.yml`.

## Cara Menjalankan (Docker)

Pastikan Docker Desktop aktif, lalu jalankan di folder root project:

```bash
docker compose up --build -d
```

Cek status container:

```bash
docker ps
```

Untuk menghentikan seluruh service:

```bash
docker compose down
```

## Contoh Endpoint API

### 1. List Transaksi (`POST http://localhost:8081/api/v1/transactions`)

```json
{
  "page": 1,
  "limit": 10,
  "sortBy": "transactionDate",
  "sortOrder": "desc",
  "filters": {
    "accountNumber": "10010001",
    "referenceNo": "",
    "transactionType": "",
    "category": "",
    "status": "",
    "startDate": "2026-12-01T00:00:00Z",
    "endDate": "2026-12-31T23:59:59Z"
  }
}
```

### 2. Export Laporan PDF / Excel (`POST http://localhost:8082/api/v1/reports/export`)

Ganti `"format"` menjadi `"PDF"` atau `"EXCEL"`:

```json
{
  "format": "PDF",
  "page": 1,
  "limit": 100,
  "sortBy": "transactionDate",
  "sortOrder": "desc",
  "filters": {
    "accountNumber": "10010001",
    "referenceNo": "",
    "transactionType": "",
    "category": "",
    "status": "",
    "startDate": "2026-12-01T00:00:00Z",
    "endDate": "2026-12-31T23:59:59Z"
  }
}
```