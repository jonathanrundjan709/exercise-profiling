# Profiling dan Optimasi Performa

## Screenshot JMeter
### Test Plan 1
![Test Plan 1](picture/test_plan_1.png)
### Test Plan 2
![Test Plan 2](picture/test_plan_2.png)
### Test Plan 3
![Test Plan 3](picture/test_plan_3.png)

## Screenshot Result

### Highest GPA Result

![Highest GPA Result](picture/highest_gpa_result.png)

### All Student Name Result

![All Student Name Result](picture/all_student_name_result.png)

### Test Result Log

![Test Result Log](picture/test_result.log.png)
## Ringkasan Optimasi

Saya melakukan optimasi pada tiga endpoint yang menjadi fokus di modul ini:

1. `/all-student`
   - Sebelum optimasi: method `getAllStudentsWithCourses()` mengambil seluruh data student terlebih dahulu, lalu melakukan query ulang ke `student_courses` untuk setiap student. Pola ini menimbulkan masalah N+1 query.
   - Setelah optimasi: method ini menggunakan `studentCourseRepository.findAllWithStudentAndCourse()` dengan `join fetch`, sehingga data dapat diambil sekaligus dalam satu query.

2. `/highest-gpa`
   - Sebelum optimasi: method `findStudentWithHighestGpa()` mengambil seluruh data student lalu mencari GPA tertinggi di sisi Java.
   - Setelah optimasi: method ini menggunakan `studentRepository.findTopByOrderByGpaDesc()`, sehingga proses sorting dilakukan langsung oleh database dan hanya mengembalikan satu baris data.

3. `/all-student-name`
   - Sebelum optimasi: method `joinStudentNames()` mengambil entity `Student` secara penuh lalu menggabungkan string berulang kali menggunakan `+=`.
   - Setelah optimasi: method ini menggunakan `studentRepository.findAllNames()` untuk mengambil kolom `name` saja, lalu menggabungkannya dengan `String.join(", ", studentNames)`.

## Kesimpulan dari Profiling dan Optimasi

Masalah terbesar ada pada endpoint `/all-student`, yaitu pola N+1 query. Dengan data hasil seed saat ini yang berjumlah 5.000 student dan 10.000 row `student_courses`, implementasi lama dapat memicu sekitar satu query untuk mengambil student, lalu satu query tambahan untuk setiap student. Setelah dioptimasi, proses tersebut direduksi menjadi satu query fetch-join. Inilah alasan utama kenapa versi optimasi seharusnya bisa melewati target peningkatan performa minimal 20%.

Pada endpoint `/highest-gpa`, performa meningkat karena aplikasi tidak lagi memuat seluruh data student ke memori hanya untuk mencari satu hasil. Pada endpoint `/all-student-name`, performa meningkat karena aplikasi hanya mengambil field yang dibutuhkan dan tidak lagi melakukan penggabungan string dengan cara yang tidak efisien.

Hasil pengukuran ulang menunjukkan bahwa ketiga endpoint berhasil melewati target peningkatan minimal 20%:

| Endpoint | Sebelum Optimasi | Sesudah Optimasi | Peningkatan |
| --- | ---: | ---: | ---: |
| `/all-student` | 5235 ms | 53 ms | 98.99% |
| `/all-student-name` | 53 ms | 18 ms | 66.04% |
| `/highest-gpa` | 26 ms | 7 ms | 73.08% |

Selain itu, pada request manual setelah refactor, endpoint `/all-student` juga sempat tercatat sekitar `0.100` detik pada warm-up setelah optimasi, jauh lebih cepat dibanding warm-up sebelum optimasi yang berada di sekitar `2.795` detik.

## Kesimpulan JMeter

Setelah refactoring pada method service, hasil JMeter menunjukkan peningkatan performa pada semua endpoint yang diuji. Endpoint `/all-student` mengalami peningkatan paling besar karena masalah N+1 query dihilangkan dan data diambil dalam satu query. Endpoint `/all-student-name` juga membaik karena hanya mengambil kolom `name` dan tidak lagi melakukan string concatenation berulang. Endpoint `/highest-gpa` membaik setelah pencarian dipindahkan ke query database dan kolom `gpa` diberi index.

## Refleksi

### 1. Apa perbedaan antara performance testing dengan JMeter dan profiling dengan IntelliJ Profiler?

JMeter digunakan untuk mengukur performa aplikasi dari sisi eksternal atau sisi client, misalnya response time, throughput, dan perilaku aplikasi saat menerima request berulang. Sementara itu, IntelliJ Profiler digunakan untuk melihat apa yang terjadi di dalam proses aplikasi, misalnya method mana yang paling banyak menggunakan CPU atau terlalu sering dipanggil. Singkatnya, JMeter menunjukkan gejala performa, sedangkan IntelliJ Profiler membantu menemukan penyebab internalnya.

### 2. Bagaimana proses profiling membantu mengidentifikasi titik lemah pada aplikasi?

Profiling membantu dengan menampilkan method mana yang paling berat dan berapa banyak waktu yang dihabiskan pada masing-masing method. Dengan begitu, kita bisa lebih mudah menemukan loop yang tidak efisien, akses database yang berulang, pembuatan object yang tidak perlu, atau proses string yang mahal. Pada modul ini, profiling membantu menunjukkan bahwa bottleneck utama berasal dari method service yang melakukan query data terkait secara berulang.

### 3. Apakah IntelliJ Profiler efektif dalam membantu analisis bottleneck?

Ya, menurut saya IntelliJ Profiler cukup efektif karena memberikan gambaran langsung mengenai method yang paling banyak memakai CPU, thread yang aktif, dan hotspot eksekusi. Tool ini sangat membantu setelah JMeter atau pengujian manual menunjukkan bahwa suatu endpoint lambat, karena profiler bisa mempersempit pencarian sampai ke method yang benar-benar perlu di-refactor.

### 4. Apa tantangan utama saat melakukan performance testing dan profiling, dan bagaimana cara mengatasinya?

Tantangan utamanya adalah hasil pengukuran bisa berbeda antar-run karena adanya JVM warmup, JIT compilation, cache, dan proses lain di background. Tantangan lain adalah membedakan bottleneck yang benar-benar nyata dengan overhead startup atau noise sementara. Saya mengatasinya dengan tidak memakai hasil dari run pertama, melakukan warmup aplikasi, membandingkan beberapa run, dan lebih fokus pada CPU time di profiler daripada hanya bergantung pada satu pengukuran response time.

### 5. Apa manfaat utama yang didapat dari IntelliJ Profiler?

Manfaat utamanya adalah visibilitas dan ketepatan analisis. IntelliJ Profiler membantu mengetahui waktu paling banyak habis di bagian mana, method mana yang harus diprioritaskan untuk dioptimasi, dan apakah hotspot berubah setelah refactor dilakukan. Ini membuat proses optimasi jauh lebih terarah dibanding hanya menebak dari pembacaan kode.

### 6. Bagaimana jika hasil IntelliJ Profiler tidak sepenuhnya konsisten dengan hasil JMeter?

Saya menganggap kedua tools tersebut saling melengkapi. Jika JMeter menunjukkan response yang lambat tetapi profiler menunjukkan hotspot yang berbeda, maka saya akan mengulangi pengujian dengan aplikasi yang sudah warm up, membandingkan beberapa run, dan memastikan bahwa skenario workload di JMeter benar-benar sama dengan skenario yang sedang diprofile. Saya juga akan melihat perilaku query database dan aktivitas thread sebelum mengambil kesimpulan akhir.

### 7. Strategi optimasi apa yang digunakan, dan bagaimana memastikan fungsionalitas tetap benar?

Saya fokus menghilangkan pekerjaan yang tidak perlu tanpa mengubah perilaku endpoint. Pada modul ini, strategi yang digunakan adalah mengurangi N+1 query dengan `join fetch`, memindahkan proses sorting atau filtering ke database, dan mengganti penggabungan string berulang dengan cara yang lebih efisien. Untuk menjaga agar fungsionalitas tetap benar, saya mempertahankan bentuk data hasil yang sama, membatasi perubahan hanya pada bagian yang relevan, dan menjalankan test setelah refactor dilakukan.
