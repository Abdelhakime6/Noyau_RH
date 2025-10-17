# 🧩 Noyau RH

**Noyau RH** is a full-featured ERP system for Human Resource Management.  
It centralizes HR operations and automates key processes such as employee management, payroll, attendance tracking, and internal communication.

---

## 🚀 Features

- 👥 **Role & Permission Management** — Admin, HR, and Employee roles with custom permissions  
- 🧾 **Employee Management** — CRUD operations, mass import, and detailed profiles  
- 🏢 **Departments & Positions** — Define organizational structure and hierarchy  
- 🕒 **Attendance & Absence Tracking** — Automated presence control and reporting  
- 💰 **Payroll Management** — Salary calculation, PDF generation, and archiving  
- 🌴 **Leave Management** — Request, approve, and track employee leave  
- 💬 **Internal Messaging** — Real-time chat between users with access control  
- 🤖 **AI Chatbot** — Quick help for employees (leave balance, procedures, navigation)  
- ⚙️ **Settings & Security** — Audit logs, dark/light mode, and profile customization  

---

## 🧰 Tech Stack

| Layer | Technology |
|-------|-------------|
| Backend | Spring Boot |
| Frontend | Angular |
| Database | PostgreSQL |

---

## ⚙️ Installation & Setup


cd backend
# Load dependencies
mvn clean install
# Run the server
mvn spring-boot:run


cd frontend
# Install dependencies
npm install
# Start the frontend
ng serve


| Role  | Email               | Password   |
| ----- | ------------------- | ---------- |
| Admin | `admin@company.com` | `Admin123` |
| HR    | `hr@company.com`    | `hr12345`  |

