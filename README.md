<div align="center">

  <h1>🌙 Sleep Health</h1>
  
  <p>
    <b>เพราะการนอนคือเรื่องใหญ่... พักผ่อนให้เพียงพอ แล้วมาดูสถิติความฝันกันเถอะ</b>
  </p>

  <p>
    <a href="https://www.android.com">
      <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android" />
    </a>
    <a href="https://www.java.com">
      <img src="https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java" />
    </a>
    <a href="https://supabase.com">
      <img src="https://img.shields.io/badge/Supabase-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white" alt="Supabase" />
    </a>
    <a href="https://www.mysql.com">
      <img src="https://img.shields.io/badge/MySQL-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL" />
    </a>
  </p>

  <br />
  
  <img src="https://media3.giphy.com/media/v1.Y2lkPTc5MGI3NjExODM0OWZpam50eGdlOGEwMXRyd3k2dW01Z2Nzbmg3ejVxZTZhbnllcCZlcD12MV9pbnRlcm5hbF9naWZfYnlfaWQmY3Q9Zw/KLB8IXYVZevYY/giphy.gif" width="200" alt="Sleepy Cat" />
  
  <br />
  <br />
</div>

---

## ☁️ เกี่ยวกับโปรเจกต์ (About The Project)

**Sleep Health** คือแอปพลิเคชันสำหรับคนรักสุขภาพการนอน (หรือคนที่อดนอนจนเป็นหนี้!). แอปนี้ถูกสร้างขึ้นเพื่อช่วยให้คุณตระหนักถึงความสำคัญของการพักผ่อน โดยคุณสามารถบันทึกเวลาเข้านอนและตื่นนอน เพื่อให้ระบบคำนวณ **"ประสิทธิภาพการนอน (Sleep Efficiency)"** และ **"หนี้การนอน (Sleep Debt)"** ที่คุณสะสมไว้

> *"การนอนหลับที่ดี คือจุดเริ่มต้นของวันที่สดใส... แต่ถ้าวันไหนนอนน้อย ก็มาแข่งกันใน Leaderboard เถอะ!"* 💤

### ✨ ฟีเจอร์หลัก (Key Features)

* 🛌 **Sleep Log:** บันทึกเวลาเข้านอนและตื่นนอน (Manual Entry) ได้อย่างง่ายดาย
* 🧠 **Smart Calculation:** ระบบคำนวณประสิทธิภาพการนอน และบอกจำนวนชั่วโมงที่คุณ "ติดหนี้" ร่างกายไว้
* 🏆 **Daily Leaderboard:** จัดอันดับ "เทพแห่งการนอน" ประจำวัน ใครนอนดีที่สุด ขึ้นแท่นอันดับ 1 ไปเลย!
* 📊 **History:** ดูย้อนหลังได้ว่าสัปดาห์ที่ผ่านมาคุณพักผ่อนเพียงพอหรือไม่

---

## 🔗 Backend Repository (Web Service)

แอปพลิเคชันนี้ทำงานร่วมกับ Web Service เพื่อประมวลผลข้อมูลการนอนที่แม่นยำ (เปรียบเสมือนสมองของแอป) คุณสามารถดู Source Code ฝั่ง Server ได้ที่นี่:

<div align="center">
  <a href="https://github.com/ammmook/Project_Android_SleepHealth_Webservice">
    <img src="https://img.shields.io/badge/Go_to_Web_Service_Repo-FFD1DC?style=for-the-badge&logo=github&logoColor=black" alt="Backend Repo" />
  </a>
  <p><i>(คลิกเพื่อไปยังส่วนประมวลผลและเชื่อมต่อฐานข้อมูล)</i></p>
</div>

---

## 📱 ภาพตัวอย่างแอปพลิเคชัน (Screenshots)

<div align="center">

| 🏠 หน้าหลัก (Dashboard) | 📝 บันทึกการนอน (Sleep Entry) |
| :---: | :---: |
| <img src="URL_รูปภาพ_หน้าหลัก" width="250" /> | <img src="URL_รูปภาพ_หน้าบันทึก" width="250" /> |
| แสดงภาพรวมและหนี้การนอน | เลือกวันและเวลานอน-ตื่น |

| 📊 ผลลัพธ์ (Analysis) | 🏆 อันดับผู้นำ (Leaderboard) |
| :---: | :---: |
| <img src="URL_รูปภาพ_หน้าผลลัพธ์" width="250" /> | <img src="URL_รูปภาพ_Leaderboard" width="250" /> |
| เกรดการนอนและคำแนะนำ | แข่งกันนอนดี ใครปังสุดวันนี้ |

</div>

---

## 🛠️ เทคโนโลยีที่ใช้ (Tech Stack)

โปรเจกต์นี้ขับเคลื่อนด้วยพลังแห่ง Java และ Web Services เพื่อความเสถียรดั่งการหลับลึก

* **Mobile App:**
    * 🤖 **Android Studio** (Java) - Native Development
* **Backend & API:**
    * ☕ **[Java Web Service](https://github.com/ammmook/Project_Android_SleepHealth_Webservice)** - จัดการ Logic การคำนวณต่างๆ *(Click to view code)*
    * 🔗 **RESTful API** - เชื่อมต่อระหว่างแอปและฐานข้อมูล
* **Database:**
    * ⚡ **Supabase** - Real-time database สำหรับบางฟีเจอร์
    * 🐬 **MySQL Workbench** - ฐานข้อมูลหลักในการเก็บ User และ Log การนอน

---

## 👩‍💻 ผู้จัดทำ (Author)

* GitHub: [@ammmook](https://github.com/ammmook)

---

<div align="center">
  <p><i>To achieve the impossible dream, try going to sleep - Joan Klempner</i></p>
</div>
