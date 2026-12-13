# Transaction Report

Mini project Spring Boot microservices dengan PostgreSQL untuk menampilkan data mutasi transaksi dan export laporan ke format PDF atau Excel.

## Struktur Service

- `transacation-service` (port `8081`): API pencarian mutasi transaksi dengan filter, pagination, sorting, *running balance*, dan ringkasan per kategori.
- `report-service` (port `8082`): Mengambil data dari `transacation-service` lewat `RestClient`, menghitung total transaksi dengan Java Stream, lalu export ke PDF atau Excel.
- `postgres` (port `5432`): Database PostgreSQL yang otomatis terisi saat startup melalui `schema.sql` dan `data.sql`.

## Cara Menjalankan

Pastikan Docker Desktop sudah aktif, lalu jalankan di folder root:

```bash
docker compose up --build -d
```

Untuk menghentikan container:

```bash
docker compose down
```

## Contoh Request API

### 1. List Transaksi
`POST http://localhost:8081/api/v1/transactions`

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

### 2. Export PDF / Excel
`POST http://localhost:8082/api/v1/reports/export`

Ubah `"format"` menjadi `"PDF"` atau `"EXCEL"`:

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
