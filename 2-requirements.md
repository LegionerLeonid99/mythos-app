**Mobile Development 2025/26 Portfolio**
# Requirements

Student ID: `C24059454`

# System Requirements Specification (SRS)

## 1. Functional Requirements

### **FR1: User Authentication & Activity Tracking**
The system must:
- Provide a secure login mechanism.  
- Load user‑specific orders upon authentication to ensure accurate tracking of employee activity and performance.

---

### **FR2: Order Management & Synchronization**
The application must:
- Display a real‑time list of orders assigned by administrators to employees.  
- Ensure data consistency and synchronization across all user sessions.

---

### **FR3: Automated Notifications**
The system shall:
- Trigger push notifications for critical order updates, including:
  - Order deletions  
  - Status changes or completions  
  - Administrative modifications  

---

### **FR4: Map Integration & Geospatial Navigation**
The application must:
- Integrate Google Maps API.  
- Provide interactive “Map Views.”  
- Allow users to navigate to job sites directly within the interface.

---

### **FR5: Context‑Aware Navigation**
The system’s UI must:
- Use a Bottom Navigation Bar with dynamically generated labels based on current view state.  
- Adapt contextually, for example:
  - The Map View must display an overlay containing task‑specific metadata such as:
    - Customer name  
    - Service address  
    - Job details  

---

## 2. Non‑Functional Requirements

### **NFR1: UI/UX Standards**
The user interface must:
- Fully adhere to Google’s **Material 3 (Material Design)** guidelines.  
- Ensure a modern, consistent, and accessible user experience.

---

### **NFR2: Performance & Latency**
The system must:
- Maintain high responsiveness.  
- Load all views, transitions, and data states within **2 seconds** maximum.

---

### **NFR3: Scalability & Architecture**
The system must:
- Use a **Layered Software Architecture** (e.g., Clean Architecture or MVVM).  
- Maintain strict separation of concerns.  
- Support long‑term scalability and structural integrity.

---

### **NFR4: Maintainability & Documentation**
The system must:
- Contain comprehensive **Docstrings** for all methods and classes.  
- Include technical documentation sufficient for handovers and collaborative development.

---

### **NFR5: Role‑Based Access Control (RBAC)**
The system must:
- Enforce strict RBAC rules.  
- Dynamically adjust or restrict:
  - UI interfaces  
  - Available actions  
  - Data visibility  
- Behaviour must depend on whether the authenticated user is an **Admin** or **Employee**.

---

## End of Document
