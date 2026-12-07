# Event-Driven System Design

## System Name: Parking Garage Management System

---

## Part 1: Event Sources
List all components that can generate events:
1. **Entry Ticket Dispenser / Entry Sensor** - Detects a vehicle arriving at the entrance gate and generates ticket-request or entry-button press events.
2. **Exit Gate Scanner / Exit Sensor** - Detects a vehicle arriving at the exit gate and scans the parking ticket ID or license plate.
3. **Payment Kiosk / Card Terminal** - Generates payment-initiated, payment-approved, or payment-declined events when a driver pays their parking fee.
4. **Parking Bay Occupancy Sensors** - Ultrasonic/inductive sensors in each parking space that generate space-occupied and space-vacated events.
5. **System Clock / Emergency Override Panel** - Generates periodic duration/rate calculation ticks and manual gate override or emergency alarm events.

---

## Part 2: Events
List all possible events in the system:

| Event Name | Source | Description |
| :--- | :--- | :--- |
| `VehicleEntryRequested` | Entry Ticket Dispenser | Triggered when a driver presses the "Take Ticket" button at the entrance gate. |
| `SpaceStatusChanged` | Parking Bay Sensor | Triggered when a vehicle parks in or leaves an individual parking space. |
| `PaymentSubmitted` | Payment Kiosk | Triggered when a driver inserts a ticket and completes payment at the pay station. |
| `VehicleExitRequested` | Exit Gate Scanner | Triggered when a driver scans their ticket at the exit gate terminal. |
| `EmergencyOverrideTriggered` | Operator Control Panel | Triggered when staff press the emergency button to open all gates immediately. |

---

## Part 3: Event Handlers
For each event, describe what should happen:

| Event | Handler Action |
| :--- | :--- |
| `VehicleEntryRequested` | Checks if available spaces > 0; if available, issues a timestamped ticket, decrements the available space counter, opens the entry barrier gate, and updates the entry display sign. |
| `SpaceStatusChanged` | Updates the specific bay's status (Occupied/Vacant) on the central monitoring dashboard and refreshes zone availability lights. |
| `PaymentSubmitted` | Calculates total fee based on entry timestamp, processes payment on a background thread, marks the ticket as `PAID`, and logs the receipt. |
| `VehicleExitRequested` | Verifies whether the scanned ticket is marked `PAID` (or within the free grace period); if valid, raises the exit gate, increments available spaces, and logs the exit; otherwise displays "Payment Required". |
| `EmergencyOverrideTriggered` | Immediately raises both entry and exit barrier gates, sets system status to `EMERGENCY OPEN`, and alerts garage staff. |

---

## Part 4: Event Flow Diagram
Draw a diagram showing how events flow through the system:


[Driver / Vehicle Action] (e.g., Presses "Take Ticket" or "Pay & Exit")
        │
        ▼
[Event Source] (Entry Kiosk Button / Payment Terminal / Exit Scanner)
        │
        ▼
[Event Object] (ActionEvent / Custom ParkingEvent created)
        │
        ▼
[Event Queue] (Java AWT/Swing EventQueue)
        │
        ▼
[Event Loop (EDT)] (Dispatches event to registered ActionListener)
        │
        ▼
[Event Handler] (Validates capacity/payment, updates state, logs transaction)
        │
        ▼
[GUI Update] (Updates Available Spaces counter, Gate Status, and Event Log via SwingUtilities.invokeLater)

---

## Part 5: Potential Issues
What could go wrong with this system?
1. **Blocking the Event Dispatch Thread (EDT) during Payment Processing** - *Prevention:* Run external payment gateway verification on a background worker thread (`new Thread(...)` or `SwingWorker`) and marshal UI updates back to the EDT via `SwingUtilities.invokeLater()`, preventing the kiosks and gates from freezing.
2. **Race Condition at Full Capacity (Two Cars Entering Simultaneously)** - *Prevention:* Synchronize access to the available space counter on the EDT so that when `availableSpaces == 1`, only one entry request succeeds and the second sees `GARAGE FULL`.
3. **Unresponsive Gate / Forgotten Listener or Sensor Failure** - *Prevention:* Ensure every interactive control and sensor listener is properly registered during initialization, include a manual operator override button, and log all state transitions with timestamps for auditing.
