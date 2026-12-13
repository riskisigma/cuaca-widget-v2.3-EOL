# Changelog (Android)

## v2.3.0
- Nama aplikasi dan widget jadi "Weather"; ada kartu "Tentang" di Pengaturan dengan foto dan nama pembuat (riskigma)
- Awan ikut scroll: scroll turun awan terangkat ke atas, scroll naik awan turun lagi dari atas (awan depan menempel konten, awan belakang lebih lambat, matahari/bulan/bintang bergeser tipis, hujan tetap)
- Pengaturan: tombol "Gunakan lokasiku" tidak lagi menempel ke kartu pencarian
- Pengaturan: setelah bubble melebar, isi tidak lagi dianimasikan per baris

## v2.2.0
Animasi
- Pindah kota (geser atau ketuk titik): isi lama keluar, isi baru masuk dari samping dengan pegas, kartu menyusul satu per satu, angka suhu menghitung ke nilai baru
- Pill bawah ala ColorOS 17: titik aktif melar dengan efek memantul, pill ikut "berdenyut" saat pindah dan melebar halus saat kota ditambah
- Pengaturan terbuka dari bubble tombol (melebar jadi layar penuh) dan menutup kembali mengecil ke tombol; halaman utama ikut mundur sedikit; isi pengaturan muncul berurutan
- Beralih Garis/Daftar punya transisi, jam per jam muncul berurutan, tombol dan saklar punya efek pegas

Tampilan
- Pengaturan dirombak: judul besar, tombol tutup bulat, kelompok kartu dengan ikon berwarna, latar mengikuti warna langit
- Depth: awan depan diturunkan lagi supaya lebih menutupi angka suhu

Fitur
- Bahasa: Indonesia, English, Melayu, Español, 中文, 日本語 (mengikuti bahasa HP, bisa diganti di Pengaturan; widget ikut)
- Pertama kali dibuka, kota langsung diambil dari lokasi sendiri (nama tempat otomatis), bukan Jakarta; ada layar sambutan kalau izin ditolak
- Lokasi diperbarui otomatis saat app dibuka lagi dan kamu sudah pindah tempat
- Widget baru 2x2, dan widget 4x2 diberi latar bergambar sesuai cuaca (matahari, awan, hujan, petir, salju, kabut, bulan dan bintang) menggantikan emoji

## v2.1.0
Tampilan
- Angka suhu jauh lebih besar dan tebal (bold), posisinya diturunkan ke sekitar 28% layar seperti ColorOS; derajat kecil di pojok atas angka
- Header baru: nama kota besar + "Diperbarui X menit lalu" (ketuk untuk menyegarkan), tombol titik tiga bulat
- Kondisi + tertinggi/terendah satu baris di bawah angka ("Hujan sedang 25° / 31°")
- Awan depan diturunkan sedikit supaya masih menutupi angka (efek depth tetap), awan tidak lagi menimpa teks kondisi
- Font mengikuti font sistem HP (di ColorOS otomatis OPPO Sans)
- Kartu kaca lebih gelap tipis supaya teks terbaca di atas awan putih
- Bar bawah: titik kota + tombol tambah kota (seperti ColorOS)

Fitur baru
- Geser kiri/kanan untuk pindah kota
- Prakiraan per jam 24 jam (bisa digeser)
- Prakiraan 7 hari dengan tampilan Garis (grafik suhu) atau Daftar
- Ringkasan hujan ("Hujan diperkirakan reda sekitar 19:00")
- Saran hari ini (payung, tabir surya, minum air, jaket, masker, petir)
- Kartu baru: kualitas udara (AQI, PM2.5, PM10), jarak pandang, titik embun, tutupan awan, curah hujan, lintasan matahari, fase bulan
- Pengaturan: satuan angin (km/j, m/s, mph), pilih kartu yang tampil, mode performa
- Data terakhir disimpan, jadi app langsung tampil walau sinyal lambat

Performa
- Kanvas efek tidak lagi menggambar 120 fps di HP 120Hz (dibatasi 60/45/30 fps)
- Resolusi kanvas diturunkan, blur kaca mati secara bawaan
- Mode Otomatis menurunkan kualitas sendiri kalau frame lambat; ada mode Tinggi dan Hemat
- Efek berhenti saat pengaturan dibuka atau app di latar belakang
- Animasi masuk tidak berulang tiap data disegarkan

## v2.0.0
- Rilis pertama untuk Android: aplikasi WebView memakai tampilan yang sama dengan versi Windows
- Layar penuh dengan area aman untuk status bar, poni, dan bar navigasi
- Tombol "Gunakan lokasi saya" (izin lokasi diminta saat dipakai)
- Tombol Back menutup pengaturan dulu sebelum keluar
- Animasi buka diputar ulang dan data disegarkan setiap aplikasi dibuka kembali
- Widget layar utama 4x2 (emoji cuaca, suhu, kondisi, kota, tertinggi/terendah)
- Workflow GitHub Actions untuk membuat APK otomatis
