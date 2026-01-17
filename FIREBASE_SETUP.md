# Firebase Setup Guide

## Langkah-langkah Setup Firebase untuk Aplikasi POS

### 1. Membuat Project Firebase

1. Kunjungi [Firebase Console](https://console.firebase.google.com/)
2. Klik "Add project" atau "Tambah project"
3. Masukkan nama project: **AplikasiPOS**
4. Ikuti wizard setup hingga selesai

### 2. Menambahkan Android App

1. Di Firebase Console, klik icon Android (⚙️ Add app)
2. Masukkan package name: `com.example.aplikasipos`
3. (Opsional) Masukkan App nickname: "Aplikasi POS"
4. Download file `google-services.json`
5. Letakkan file di folder `app/` di project Android Anda

### 3. Enable Firebase Authentication

1. Di sidebar, klik **Authentication**
2. Klik tab **Sign-in method**
3. Enable **Email/Password**
4. Save

#### Membuat User Pertama

```bash
# Gunakan Firebase Console atau buat via kode
Email: demo@pos.com
Password: demo123
```

Atau tambahkan user melalui Console:
1. Authentication → Users
2. Add user
3. Masukkan email dan password

### 4. Setup Cloud Firestore

1. Di sidebar, klik **Firestore Database**
2. Klik **Create database**
3. Pilih mode **Start in test mode** (untuk development)
4. Pilih location (asia-southeast2 untuk Indonesia)
5. Create

#### Firestore Security Rules (Production)

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper functions
    function isAuthenticated() {
      return request.auth != null;
    }
    
    function isOwner(userId) {
      return request.auth.uid == userId;
    }
    
    // Users collection
    match /users/{userId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated() && isOwner(userId);
    }
    
    // Products collection
    match /products/{productId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated();
      allow update, delete: if isAuthenticated();
    }
    
    // Categories collection
    match /categories/{categoryId} {
      allow read: if isAuthenticated();
      allow create, update, delete: if isAuthenticated();
    }
    
    // Transactions collection
    match /transactions/{transactionId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated();
      allow update, delete: if isAuthenticated();
    }
    
    // Daily sales collection
    match /daily_sales/{date} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }
  }
}
```

### 5. Indexes (Jika Diperlukan)

Firestore mungkin memerlukan composite indexes untuk query tertentu. Jika ada error saat runtime, Firebase akan memberikan link untuk membuat index otomatis.

Contoh indexes yang mungkin diperlukan:

```
Collection: transactions
Fields: 
  - createdAt (Descending)
  - status (Ascending)
  
Collection: products
Fields:
  - category (Ascending)
  - isActive (Ascending)
  - name (Ascending)
```

### 6. Setup Gambar Produk (Tanpa Firebase Storage)

Untuk gambar produk, ada beberapa opsi tanpa menggunakan Firebase Storage:

#### Opsi 1: Simpan URL Gambar Eksternal (Recommended)
- Upload gambar ke layanan gratis seperti:
  - **ImgBB** (https://imgbb.com) - Gratis unlimited
  - **Imgur** (https://imgur.com) - Gratis
  - **Cloudinary** - Free tier 25GB
- Simpan URL hasil upload di field `imageUrl` di Firestore

#### Opsi 2: Simpan di Local Storage
- Gambar disimpan di internal storage device
- Field `imageUrl` berisi path lokal
- Cocok untuk single-device POS
- Gratis 100% dan cepat

#### Opsi 3: Base64 untuk Gambar Kecil
- Encode gambar ke base64 string
- Simpan langsung di Firestore (max 1MB per dokumen)
- Hanya untuk icon/thumbnail kecil

**Contoh struktur Product dengan imageUrl:**
```javascript
{
  name: "Nasi Goreng",
  imageUrl: "https://i.ibb.co/xxxxx/nasgor.jpg", // URL eksternal
  // atau
  imageUrl: "file:///storage/emulated/0/POS/nasgor.jpg", // Local storage
  // field lainnya...
}
```

### 7. Membuat Data Sample (Opsional)

#### Sample Categories

```javascript
// Categories collection
{
  name: "Makanan",
  description: "Produk makanan",
  icon: "food",
  createdAt: serverTimestamp()
}

{
  name: "Minuman",
  description: "Produk minuman",
  icon: "drink",
  createdAt: serverTimestamp()
}

{
  name: "Elektronik",
  description: "Produk elektronik",
  icon: "devices",
  createdAt: serverTimestamp()
}
```

#### Sample Products

```javascript
// Products collection
{
  name: "Nasi Goreng",
  description: "Nasi goreng special",
  category: "Makanan",
  price: 25000,
  cost: 15000,
  stock: 50,
  minStock: 10,
  barcode: "1234567890123",
  sku: "FOOD-001",
  imageUrl: "https://example.com/nasgor.jpg", // URL eksternal atau kosongkan
  isActive: true,
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp()
}

{
  name: "Teh Manis",
  description: "Teh manis dingin",
  category: "Minuman",
  price: 5000,
  cost: 2000,
  stock: 100,
  minStock: 20,
  barcode: "1234567890124",
  sku: "DRINK-001",
  imageUrl: "", // Bisa dikosongkan jika tidak ada gambar
  isActive: true,
  createdAt: serverTimestamp(),
  updatedAt: serverTimestamp()
}
```

### 8. Testing Connection

Jalankan aplikasi dan pastikan:
- [x] Login berhasil
- [x] Data products muncul
- [x] Bisa create transaction
- [x] Dashboard menampilkan data

### 9. Monitoring & Analytics (Opsional)

1. Enable **Google Analytics** untuk tracking
2. Enable **Crashlytics** untuk error reporting
3. Setup **Performance Monitoring**

### 10. Environment Configuration

Untuk production, pertimbangkan:
- Gunakan environment variables untuk sensitive data
- Setup different Firebase projects (Dev, Staging, Prod)
- Enable App Check untuk security
- Setup Firebase Functions untuk business logic

## Troubleshooting

### Error: Default FirebaseApp is not initialized

**Solusi:** Pastikan file `google-services.json` ada di folder `app/` dan sudah sync gradle.

### Error: Permission denied

**Solusi:** Periksa Firestore Security Rules dan pastikan user sudah authenticated.

### Error: Index not found

**Solusi:** Klik link yang diberikan Firebase untuk create index otomatis.

## Best Practices

1. **Security Rules**: Selalu gunakan production rules, jangan test mode
2. **Indexes**: Create indexes untuk query yang sering digunakan
3. **Batch Operations**: Gunakan batch writes untuk multiple updates
4. **Offline Support**: Firestore sudah support offline by default
5. **Data Validation**: Validasi di client dan server side
6. **Cost Management**: Monitor usage di Firebase Console

## Resources

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firestore Best Practices](https://firebase.google.com/docs/firestore/best-practices)
- [Firebase Security Rules](https://firebase.google.com/docs/rules)

---

**Last Updated:** January 2025

