# 🧾 Employee Expense Management System (EEMS)

## 📌 Overview

The **Employee Expense Management System (EEMS)** is a full-stack web application designed to automate the process of employee expense submission, approval workflows, and payment tracking.

It replaces manual, email-based expense handling with a **structured, role-based, and auditable system** involving Employees, Managers, Accounts team, and Admin.

The system supports **multi-level approvals**, **draft vouchers**, **rejection & resubmission**, and **MIS reporting**.

---

## 🎯 Problem Statement

In many organizations:

- ❌ Employees submit expenses via emails or spreadsheets
- ❌ Managers lose track of approvals
- ❌ Accounts team struggles with reconciliation
- ❌ No clear audit trail exists

**EEMS solves this by providing:**

- ✅ A centralized expense system
- ✅ Clear approval workflows
- ✅ Role-based dashboards
- ✅ End-to-end visibility from submission to payment

---

## 🏗️ System Architecture

```
┌─────────────────────────────────┐
│   Frontend (React + Vite)       │
│   - User Interface              │
│   - Role-based Views            │
└────────────┬────────────────────┘
             │
             │ REST APIs (Axios)
             │
┌────────────▼────────────────────┐
│   Backend (Spring Boot)         │
│   - Business Logic              │
│   - Authentication              │
│   - Workflow Engine             │
└────────────┬────────────────────┘
             │
             │ JPA / Hibernate
             │
┌────────────▼────────────────────┐
│   MySQL Database                │
│   - Vouchers                    │
│   - Employees                   │
│   - Workflows                   │
└─────────────────────────────────┘
```

---

## 🧑‍💻 User Roles & Responsibilities

### 👨‍💼 Employee
- Create expense vouchers
- Add multiple expense line items
- Save vouchers as draft
- Submit vouchers for approval
- View approval/rejection status
- Edit and resubmit rejected vouchers

### 👩‍💼 Manager
- View pending vouchers from reporting employees
- Approve or reject vouchers
- Add rejection comments
- Track approval history

### 💰 Accounts
- View manager-approved vouchers
- Mark vouchers as paid
- Track payment status

### 🛠️ Admin
- Manage employee hierarchy
- Define approval limits
- Access MIS & exception reports
- Export reports to Excel

---

## ✨ Key Features

### ✅ Voucher Management
- Voucher header + multiple expense lines
- Category-based expenses (Travel, Food, Accommodation, etc.)
- Amount validation
- Draft save functionality

### ✅ Approval Workflow
- Role-based access control
- Manager approval with comments
- Rejection and resubmission flow
- Workflow state tracking

### ✅ Case Management
- Each voucher treated as a process instance
- Status history maintained
- Manager inbox view

### ✅ Accounts Processing
- View approved vouchers
- Mark vouchers as paid
- Payment status tracking

### ✅ Reporting (Planned & Partial)
- Voucher status reports
- Rejected vouchers report
- Pending approval reports
- Excel export (planned)
- Pictorial reports in Excel (planned)

---

## 🧩 Technology Stack

### Frontend
| Technology | Purpose |
|------------|---------|
| React 18 | UI Framework |
| Vite | Build Tool |
| React Router | Navigation |
| Axios | HTTP Client |
| Tailwind CSS | Styling |
| Lucide Icons | Icons |

### Backend
| Technology | Purpose |
|------------|---------|
| Java 17 | Programming Language |
| Spring Boot 3.x | Framework |
| Spring Security | Authentication (JWT - planned) |
| Spring Data JPA | Data Access |
| Hibernate | ORM |
| Maven | Build Tool |

### Database
| Technology | Purpose |
|------------|---------|
| MySQL 8.x | Relational Database |
| Database Name | `employeeexpensedb_1` |

---

## 🗂️ Project Structure

```
employee-expense-management-system/
│
├── backend/
│   ├── src/main/java/com/eems/
│   │   ├── controller/          # REST API endpoints
│   │   │   ├── EmployeeController.java
│   │   │   ├── VoucherController.java
│   │   │   ├── ManagerController.java
│   │   │   └── AccountsController.java
│   │   │
│   │   ├── service/             # Business logic
│   │   │   ├── EmployeeService.java
│   │   │   ├── VoucherService.java
│   │   │   ├── WorkflowService.java
│   │   │   └── PaymentService.java
│   │   │
│   │   ├── repository/          # Data access layer
│   │   │   ├── EmployeeRepository.java
│   │   │   ├── VoucherRepository.java
│   │   │   ├── ExpenseLineRepository.java
│   │   │   └── WorkflowRepository.java
│   │   │
│   │   ├── entity/              # Database entities
│   │   │   ├── Employee.java
│   │   │   ├── ExpenseVoucher.java
│   │   │   ├── ExpenseLine.java
│   │   │   ├── ApprovalWorkflow.java
│   │   │   └── VoucherStatusHistory.java
│   │   │
│   │   ├── dto/                 # Data transfer objects
│   │   │   ├── VoucherDTO.java
│   │   │   ├── ExpenseLineDTO.java
│   │   │   └── ApprovalDTO.java
│   │   │
│   │   ├── exception/           # Custom exceptions
│   │   │   ├── GlobalExceptionHandler.java
│   │   │   └── ResourceNotFoundException.java
│   │   │
│   │   └── config/              # Configuration files
│   │       ├── SecurityConfig.java
│   │       └── CorsConfig.java
│   │
│   ├── src/main/resources/
│   │   ├── application.properties
│   │   └── schema.sql
│   │
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   ├── modules/
│   │   │   ├── employee/
│   │   │   │   ├── CreateVoucher.jsx
│   │   │   │   ├── MyVouchers.jsx
│   │   │   │   └── VoucherDetails.jsx
│   │   │   │
│   │   │   ├── manager/
│   │   │   │   ├── PendingApprovals.jsx
│   │   │   │   ├── ApprovalHistory.jsx
│   │   │   │   └── VoucherReview.jsx
│   │   │   │
│   │   │   └── accounts/
│   │   │       ├── ApprovedVouchers.jsx
│   │   │       ├── PaymentProcessing.jsx
│   │   │       └── PaymentHistory.jsx
│   │   │
│   │   ├── shared/
│   │   │   ├── components/
│   │   │   │   ├── Navbar.jsx
│   │   │   │   ├── Sidebar.jsx
│   │   │   │   └── StatusBadge.jsx
│   │   │   │
│   │   │   └── services/
│   │   │       ├── api.js
│   │   │       └── authService.js
│   │   │
│   │   ├── routes/
│   │   │   └── AppRoutes.jsx
│   │   │
│   │   ├── App.jsx
│   │   ├── main.jsx
│   │   └── index.css
│   │
│   ├── package.json
│   └── vite.config.js
│
└── README.md
```

---

## 🗄️ Database Design

### Core Tables

**employees**
```sql
- employee_id (PK)
- name
- email
- role (EMPLOYEE, MANAGER, ACCOUNTS, ADMIN)
- manager_id (FK)
- department
- created_at
```

**expense_vouchers**
```sql
- voucher_id (PK)
- employee_id (FK)
- voucher_date
- total_amount
- status (DRAFT, PENDING, APPROVED, REJECTED, PAID)
- created_at
- updated_at
```

**expense_lines**
```sql
- line_id (PK)
- voucher_id (FK)
- expense_category
- description
- amount
- expense_date
```

**approval_workflow**
```sql
- workflow_id (PK)
- voucher_id (FK)
- approver_id (FK)
- action (APPROVE, REJECT)
- comments
- action_date
```

**voucher_status_history**
```sql
- history_id (PK)
- voucher_id (FK)
- status
- changed_by (FK)
- changed_at
- comments
```

**payments**
```sql
- payment_id (PK)
- voucher_id (FK)
- payment_date
- payment_method
- processed_by (FK)
```

---

## 🔄 Expense Workflow

```
1. Employee Creates Voucher
   │
   ├─→ Save as DRAFT (can edit later)
   │
   └─→ Submit for Approval
       │
       ▼
2. Manager Reviews
   │
   ├─→ APPROVE ✅ → Goes to Accounts
   │
   └─→ REJECT ❌ → Returns to Employee
       │
       └─→ Employee Edits & Resubmits
           │
           └─→ Back to Manager
               │
               ▼
3. Accounts Processing
   │
   └─→ Mark as PAID 💰
       │
       └─→ Workflow Complete ✓
```

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- MySQL 8.x
- Maven 3.8+
- npm or yarn

### Database Setup

1. Create MySQL database:
```sql
CREATE DATABASE employeeexpensedb_1;
```

2. Update database credentials in `backend/src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/employeeexpensedb_1
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Backend Setup

```bash
# Navigate to backend directory
cd backend

# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

Backend runs on: **http://localhost:8080**

### Frontend Setup

```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Run development server
npm run dev
```

Frontend runs on: **http://localhost:5173**

---

## 🔐 Authentication & Security

### Current Status
- Basic role-based access control
- CORS configuration

### Planned Features
- JWT-based authentication
- Password encryption (BCrypt)
- Secure API endpoints
- Session management

---

## 📊 API Endpoints

### Employee APIs
```
POST   /api/vouchers              - Create new voucher
GET    /api/vouchers/{id}         - Get voucher by ID
PUT    /api/vouchers/{id}         - Update voucher
GET    /api/vouchers/employee/{employeeId} - Get employee vouchers
POST   /api/vouchers/{id}/submit  - Submit voucher for approval
```

### Manager APIs
```
GET    /api/manager/pending       - Get pending approvals
POST   /api/manager/approve/{id}  - Approve voucher
POST   /api/manager/reject/{id}   - Reject voucher
GET    /api/manager/history       - Get approval history
```

### Accounts APIs
```
GET    /api/accounts/approved     - Get approved vouchers
POST   /api/accounts/pay/{id}     - Mark voucher as paid
GET    /api/accounts/payments     - Get payment history
```

---

## 🧪 Testing

### Planned Testing Strategy

**Backend**
- Unit testing with JUnit 5
- Integration testing with Spring Boot Test
- API testing with Postman/REST Assured

**Frontend**
- Component testing with React Testing Library
- E2E testing with Cypress (planned)

---

## 📈 Future Enhancements

- [ ] Email notifications for workflow actions
- [ ] File upload for receipts/invoices
- [ ] Approval limits by designation
- [ ] Dashboard analytics with charts
- [ ] Advanced MIS reports with Excel export
- [ ] Mobile-responsive UI improvements
- [ ] Multi-currency support
- [ ] Expense policy validation
- [ ] Budget tracking per department
- [ ] Auto-approval for low-value expenses

---

## 🐛 Known Issues

- JWT authentication pending implementation
- File upload feature not yet integrated
- Excel export functionality in progress
- Mobile UI needs optimization

---

## 🤝 Contributing

This is a portfolio/learning project. Suggestions and feedback are welcome!

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 👨‍🎓 About the Developer

**Vamshi Bejjanki**  
Final Year B.Tech Student

**Areas of Interest:**
- Backend Development
- System Design
- Data-driven Applications
- Workflow Automation

**What This Project Demonstrates:**
- Real-world workflow automation
- Clean backend architecture with Spring Boot
- RESTful API design
- React-based frontend development
- Database design and optimization
- Full-stack development skills

---

## 📝 License

This project is for **learning and portfolio purposes**.

---

## 📞 Contact

For any queries or feedback:
- **Email:** vamshibejjani09.com
- **LinkedIn:** [https://www.linkedin.com/in/vamshi-bejjanki-091103vam/]
- **GitHub:** [https://github.com/Vamshi-Bejjanki]

---

## 🙏 Acknowledgments

- Spring Boot Documentation
- React Documentation
- MySQL Documentation
- Open source community

---

<div align="center">

**⭐ If you find this project helpful, please consider giving it a star!**

Made with ❤️ by Vamshi Bejjanki

</div>
