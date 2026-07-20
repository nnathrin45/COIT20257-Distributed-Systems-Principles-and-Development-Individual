# Intergenerational Family Support System (IGFSS)

**Course:** COIT20257 Distributed Systems: Principles and Development  
**Institution:** CQUniversity Australia  
**Author:** Natthapong Rinsakul (Student ID: 12290114)  
**Unit Coordinator:** Meiru Che  
**Tutor:** Hrishikesh Kulkarni  

---

## 📌 Project Overview

The **Intergenerational Family Support System (IGFSS)** is a distributed Java application designed to foster community engagement by connecting young families with experienced older couples. Developed as part of a CQUniversity initiative supported by the Brisbane City Council, the system aims to create a supportive social architecture where families can interact, share resources, and associate with mentor couples.

The application utilizes a **multithreaded Client-Server architecture** built with Java Sockets (TCP), Object Serialization, and Custom File I/O for persistent binary data storage.

---

## 🏗 System Architecture & Key Components

The system follows a classic **Client-Server Architecture (Thread-per-Connection model)**:

* **Client Application (`IGFSS_Client`)**: Provides an interactive, menu-driven command-line interface (CLI) for user registration and data retrieval. Standardizes and validates input (phone format, email address format, age constraints, etc.) before serialization.
* **Server Application (`IGFSS_Server`)**: Listens on TCP port `6000`. Spawns a dedicated `ClientHandler` thread upon receiving client connections to support concurrent user access.
* **File Management (`FileHandler`)**: Safely processes, appends, reads, and queries serialized object records stored in local binary files (`olderCouples.dat` and `youngFamilies.dat`).

### Architecture Diagram
```
  +-----------------------------------+             +----------------------------------+
  |    Client 1 (Menu Application)    |---(TCP)---->|           Server Port 6000       |
  |  - Register / View FIDNs / Search |             |  - Spawns ClientHandler Threads  |
  +-----------------------------------+             +----------------------------------+
                                                                     |
  +-----------------------------------+             +----------------------------------+
  |    Client N (Concurrent Client)   |---(TCP)---->|      ClientHandler (Thread N)    |
  +-----------------------------------+             +----------------------------------+
                                                                     |
                                                            [ Processes Request ]
                                                                     |
                                                                     v
                                                            +------------------+
                                                            |   FileHandler    |
                                                            +------------------+
                                                                |          |
                                                                v          v
                                                         olderCouples.dat  youngFamilies.dat
```

---

## 📐 Class Structure & Design Patterns

The project follows Object-Oriented Principles (Inheritance, Encapsulation, Polymorphism):

* **`Member`** *(Abstract / Base Class)*: Encapsulates common family attributes such as FIDN, spouse names, phone numbers, emails, and physical address.
* **`OlderCouple`** *(Extends `Member`)*: Represents senior couples; adds `yearsMarried` (validated to be $\ge 20$ years).
* **`YoungFamily`** *(Extends `Member`)*: Represents young families; contains an array/list of `Child` objects (up to 4 children).
* **`Child`**: Stores individual child details such as `gender` and `age`.
* **`RequestType`**: Enum/Constants defining network commands (e.g., `REGISTER_OLDER`, `REGISTER_YOUNG`, `VIEW_LIST`, `VIEW_DETAILS`).

---

## ✨ Features & Functionality

1. **Older Couple Registration (`Option 1`)**:
   * Collects spouse names, contact details, address, and marriage duration ($\ge 20$ years).
   * Generates a unique **FIDN** (e.g., `OC001`).
   * Appends object binary data into `olderCouples.dat`.

2. **Young Family Registration (`Option 2`)**:
   * Collects spouse details, address, number of children (0–4), and individual child profiles (gender/age).
   * Generates a unique **FIDN** (e.g., `YF001`).
   * Appends object binary data into `youngFamilies.dat`.

3. **View FIDN List (`Option 3`)**:
   * Queries the server to aggregate all stored Family Identification Numbers (`OCxxx`, `YFxxx`) across both binary datastores.

4. **View Specific Member Details (`Option 4`)**:
   * Performs case-insensitive search by FIDN to retrieve full contact information and child profiles.

5. **Client-Side Input Validation**:
   * Strict phone length check (10 digits).
   * Email format check (`user@domain.com`).
   * Range bounds for marriage years ($\ge 20$), child count ($0-4$), and choice selections.

---

## 🚀 Getting Started & Installation

### Prerequisites
* **Java Development Kit (JDK)**: Version 8 or higher (JDK 11+ recommended).
* **IDE**: NetBeans IDE, IntelliJ IDEA, or Eclipse.

### Project Structure
The solution is organized into two separate project directories:
```
IGFSS/
├── IGFSS_Server/
│   ├── src/
│   │   ├── Server.java
│   │   ├── ClientHandler.java
│   │   ├── FileHandler.java
│   │   └── shared/ (Member, OlderCouple, YoungFamily, Child, RequestType)
│   ├── olderCouples.dat
│   └── youngFamilies.dat
└── IGFSS_Client/
    └── src/
        ├── Client.java
        ├── MenuClient.java
        └── shared/ (Member, OlderCouple, YoungFamily, Child, RequestType)
```

---

## ⚙️ Running the Application

> ⚠️ **Important:** The Server must be started before launching any Client instances.

1. **Compile and Launch Server**:
   * Open `IGFSS_Server` in NetBeans / IDE.
   * Clean, build, and run `Server.java`.
   * Verify terminal message:  
     `Server is running on port 6000.`

2. **Compile and Launch Client(s)**:
   * Open `IGFSS_Client` in NetBeans / IDE.
   * Clean, build, and run `MenuClient.java` or `Client.java`.
   * Select numbers `1-5` from the interactive CLI menu to perform actions.
   * Multiple clients can be launched simultaneously to test multithreaded concurrent requests.

---

## 🧪 Test Cases Overview

| Test ID | Feature / Test Scenario | Input / Action | Expected Result | Status |
| :--- | :--- | :--- | :--- | :---: |
| **TC01** | Register Older Couple | Valid details (25 yrs married) | Generated `OC001`, Saved to `olderCouples.dat` | **PASSED** |
| **TC02** | Register Young Family | Valid details (2 children) | Generated `YF001`, Saved to `youngFamilies.dat` | **PASSED** |
| **TC03** | View FIDN List | Menu Option 3 | Output list containing `OC001`, `YF001` | **PASSED** |
| **TC04** | Search Older Couple | FIDN `OC001` | Full details displayed correctly | **PASSED** |
| **TC05** | Search Young Family | FIDN `YF001` | Full details + children profile displayed | **PASSED** |
| **TC06** | Invalid Phone Input | Phone `040` | Validation error: Requires 10 digits | **PASSED** |
| **TC07** | Invalid Email Input | Email `johngmail.com` | Validation error: Requires `@` format | **PASSED** |
| **TC08** | Invalid Child Count | Children = `5` | Validation error: Must be between 0 and 4 | **PASSED** |
| **TC10** | Invalid Marriage Duration | Years = `19` | Validation error: Must be $\ge 20$ years | **PASSED** |
| **TC11** | Case-Insensitive FIDN Search | Input `oc001` | Auto-converted, details fetched | **PASSED** |
| **TC12** | Search Non-Existing Member | Input `oc999` | Displays "Member not found" | **PASSED** |

---

## 📝 License & Acknowledgments

* **Course Unit:** COIT20257 - Distributed Systems: Principles and Development (HT1 2026)
* **University:** CQUniversity Australia
