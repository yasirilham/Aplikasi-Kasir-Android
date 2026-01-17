# Aplikasi POS (Point of Sale)

Aplikasi Point of Sale berbasis Android yang profesional dan responsif, dibangun menggunakan Kotlin dengan Jetpack Compose dan Firebase sebagai backend.

## 🚀 Fitur Utama

### 1. **Autentikasi**
- Login dengan email dan password
- Manajemen pengguna dengan Firebase Authentication
- Role-based access (Admin, Manager, Cashier)

### 2. **Dashboard**
- Statistik penjualan real-time
- Ringkasan pendapatan, transaksi, dan keuntungan harian
- Grafik penjualan
- Quick actions untuk akses cepat

### 3. **Penjualan (POS)**
- Interface POS yang intuitif dan responsif
- Pencarian produk dengan barcode/SKU
- Filter produk berdasarkan kategori
- Keranjang belanja dengan update quantity
- Multiple metode pembayaran (Cash, Card, E-Wallet, Transfer)
- Cetak struk digital
- Informasi pelanggan (opsional)

### 4. **Manajemen Produk**
- CRUD produk lengkap
- Kategori produk
- Tracking stok
- Warning stok rendah
- Harga jual dan harga modal
- SKU dan Barcode
- Upload gambar produk

### 5. **Laporan & Riwayat**
- Laporan penjualan harian, mingguan, bulanan
- Detail transaksi lengkap
- Ekspor laporan
- Filter dan pencarian transaksi
- Statistik profit margin

## 🛠️ Teknologi yang Digunakan

### Frontend
- **Kotlin** - Bahasa pemrograman
- **Jetpack Compose** - Modern UI toolkit
- **Material 3** - Design system
- **Navigation Compose** - Navigasi antar screen
- **ViewModel** - State management
- **Flow & StateFlow** - Reactive programming

### Backend
- **Firebase Authentication** - Manajemen user
- **Cloud Firestore** - Database NoSQL
- **Firebase Storage** - Penyimpanan gambar (opsional)

### Architecture
- **MVVM (Model-View-ViewModel)** - Clean architecture
- **Repository Pattern** - Data layer abstraction
- **Single Source of Truth** - Konsistensi data

## 📋 Requirements

- **Android Studio**: Arctic Fox atau lebih baru
- **Minimum SDK**: API 24 (Android 7.0)
- **Target SDK**: API 36
- **Kotlin Version**: 2.0.21
- **Gradle**: 8.13.2

## 🔧 Setup & Instalasi

### 1. Clone Repository
```bash
git clone https://github.com/yourusername/AplikasiPOS.git
cd AplikasiPOS
```

### 2. Setup Firebase
1. Buat project baru di [Firebase Console](https://console.firebase.google.com/)
2. Tambahkan aplikasi Android dengan package name: `com.example.aplikasipos`
3. Download file `google-services.json`
4. Letakkan file tersebut di folder `app/`

### 3. Enable Firebase Services
Di Firebase Console, aktifkan:
- **Authentication** → Email/Password
- **Cloud Firestore** → Create database
- **Storage** (opsional) → Create bucket

### 4. Firestore Security Rules
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Users collection
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
    
    // Products collection
    match /products/{productId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Transactions collection
    match /transactions/{transactionId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
    }
    
    // Daily sales collection
    match /daily_sales/{date} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
    
    // Categories collection
    match /categories/{categoryId} {
      allow read: if request.auth != null;
      allow write: if request.auth != null;
    }
  }
}
```

### 5. Build & Run
```bash
# Sync gradle
./gradlew clean build

# Install to device/emulator
./gradlew installDebug
```

## 📱 Screenshots

### Login Screen
Interface login yang modern dengan validasi form dan error handling.

### Dashboard
Menampilkan statistik real-time dengan card design yang menarik.

### POS Screen
Layout responsif dengan product grid dan cart sidebar.

### Product Management
CRUD operations dengan form validasi lengkap.

### Reports
Laporan detail dengan filter periode dan visualisasi data.

## 🎨 Design Features

- **Material Design 3** - Modern design language
- **Responsive Layout** - Adaptif untuk berbagai ukuran layar
- **Dark Mode Ready** - Support light & dark theme
- **Smooth Animations** - Transisi yang halus
- **Professional UI** - Clean dan user-friendly

## 📊 Database Structure

### Collections

#### users
```json
{
  "id": "user_id",
  "email": "user@email.com",
  "name": "User Name",
  "role": "CASHIER|ADMIN|MANAGER",
  "phoneNumber": "+628xxx",
  "isActive": true,
  "createdAt": "timestamp"
}
```

#### products
```json
{
  "id": "product_id",
  "name": "Product Name",
  "description": "Product description",
  "category": "Category Name",
  "price": 50000,
  "cost": 35000,
  "stock": 100,
  "minStock": 10,
  "barcode": "1234567890",
  "sku": "PRD-001",
  "imageUrl": "url",
  "isActive": true,
  "createdAt": "timestamp"
}
```

#### transactions
```json
{
  "id": "transaction_id",
  "transactionNumber": "TRX-20240103-0001",
  "items": [
    {
      "productId": "prod_id",
      "productName": "Product",
      "quantity": 2,
      "price": 50000,
      "cost": 35000,
      "subtotal": 100000,
      "discount": 0,
      "total": 100000
    }
  ],
  "subtotal": 100000,
  "tax": 0,
  "discount": 0,
  "total": 100000,
  "paymentMethod": "CASH",
  "amountPaid": 100000,
  "change": 0,
  "cashierId": "user_id",
  "cashierName": "Cashier Name",
  "customerName": "Customer",
  "status": "COMPLETED",
  "createdAt": "timestamp"
}
```

## 🔐 Security

- Firebase Authentication untuk keamanan user
- Security rules untuk protect data
- Input validation di client side
- Role-based access control

## 🚧 Development Roadmap

- [x] Authentication
- [x] Dashboard
- [x] POS System
- [x] Product Management
- [x] Reports & History
- [ ] Barcode Scanner
- [ ] Print Receipt
- [ ] Inventory Management
- [ ] Multi-store Support
- [ ] Customer Management
- [ ] Analytics Dashboard

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Contact

For any questions or support, please contact: [your-email@example.com]

---

**Made with ❤️ using Kotlin & Jetpack Compose**

