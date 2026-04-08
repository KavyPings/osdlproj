# Hotel Management System

A robust, dual-login desktop application built with Java and JavaFX for managing hotel operations. The application provides two distinct interfaces: one for hotel administrators to manage the property and one for customers to enhance their stay.

---

## 🌟 Key Features

### 🔐 Dual Login System
- **Admin Portal**: Dedicated workspace for hotel staff/management. 
  - *Default Admin Credentials*: Username: `Kavy` | Password: `password`
- **Customer Portal**: Personalized dashboard for guests.
  - New guests can select available rooms and register themselves.
  - Existing guests log in with their credentials (if booked by an Admin, the default password is the guest's mobile number).
- **Dynamic Synchronization**: Data is updated and shared dynamically. Actions performed by an admin reflect immediately on the customer portal and vice versa.

### 🏢 Admin Portal
- **Dashboard**: High-level overview of hotel statistics, active bookings, and total revenue.
- **Bookings**: Form to book rooms for customers. Auto-generates customer credentials.
- **Rooms**: Manage room inventory (Single, Double, Deluxe). Handle check-outs and billing calculations automatically.
- **Housekeeping**: Real-time log of room service requests (cleaning and maintenance) booked by customers, displaying status (pending, in-progress, completed).
- **Menu Management**: Ability to add or modify items available in the room service food and beverage menu.

### 👤 Customer Portal
- **Dashboard**: Displays customized stay information including check-in/out dates, room type, requested services, and total running cost (room rate + food orders).
- **Housekeeping**: Interface for guests to request specific cleaning or maintenance tasks directly to the admin queue.
- **Room Service (Food & Beverages)**: Digital menu card allowing guests to order food instantly. Item costs are automatically appended to the total room bill.

---

## 🛠 Tech Stack

- **Language**: Java 17
- **UI Framework**: JavaFX
- **Build Tool**: Maven
- **Architecture**: MVC (Model-View-Controller)
- **Data Persistence**: Local File System (CSV files)

---

## 📂 Project Structure

```
osdl/
├── data/                       # Local CSV database files
│   ├── bills.csv               # Generated bills upon checkout
│   ├── bookings.csv            # Active and past bookings
│   ├── customers.csv           # Customer login credentials
│   ├── food_orders.csv         # Room service menu orders
│   ├── rooms.csv               # Room inventory and availability
│   └── service_tasks.csv       # Housekeeping requests and statuses
├── src/
│   ├── main/
│   │   ├── java/com/hotel/
│   │   │   ├── controller/     # JavaFX Controller classes
│   │   │   ├── model/          # Entities (Room, Booking, Customer, UserSession, etc.)
│   │   │   ├── utils/          # FileHandler (CSV interaction), Validators
│   │   │   └── Main.java       # Application entry point
│   │   └── resources/com/hotel/
│   │       ├── styles/         # Custom CSS styling (Light SaaS theme)
│   │       └── view/           # FXML UI Layouts
└── pom.xml                     # Maven configuration
```

---

## 🚀 How to Run

### Prerequisites
Make sure you have the following installed on your system:
- **Java Development Kit (JDK) 17** or higher
- **Maven**

### Build and Execute
1. Open your terminal or command prompt and navigate to the root directory of the project (`osdl/`).
2. Clean and compile the project by running:
   ```bash
   mvn clean compile
   ```
3. Launch the application via the JavaFX Maven plugin:
   ```bash
   mvn javafx:run
   ```

*(Alternatively, you can run the `com.hotel.Launcher` class directly from your IDE.)*

---

## 📝 Usage Workflow Example

1. **Admin logs in** and checks the dashboard.
2. A new guest arrives. Admin navigates to the **Bookings** tab and allocates Room `101`. The guest's contact number becomes their password.
3. The guest logs into the **Customer Portal** from a different terminal/window using their name and mobile number.
4. The guest uses the **Room Service** tab to order a "Butter Chicken" and requests cleaning via the **Housekeeping** tab.
5. The Admin sees the new housekeeping request instantly in their **Housekeeping** log and processes it.
6. The cost of the ordered food is automatically added to the guest's **Dashboard**.
7. At the end of the stay, the Admin processes a check-out from the **Rooms** tab, and a final bill is generated and logged.
