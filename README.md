# Software Management System

## 1. Project Structure
The project is organized into specialized packages to ensure modularity:
* **`entities`**: Core data models, including `User` and `Ticket` hierarchies (utilizing abstract classes for `Developer`, `Manager`, `Bug`, `FeatureRequest`, etc.) and the `Milestone` class.
* **`engine`**: The backbone of the application. Includes the **Database** (persistent data and time-based logic) and the **WorkflowManager** (application state).
* **`commands`**: Implements the logic for every possible input via a robust Command pattern.
* **`search`**: Contains filtering logic separated into specific search strategies.

## 2. Design Patterns Implemented

| Pattern | Implementation |
| :--- | :--- |
| **Singleton** | Applied to `Database` and `WorkflowManager` to ensure a unique global instance via `getInstance()`. |
| **Command** | Facilitated through the `Command` interface to decouple input from execution logic. |
| **Factory** | Implemented in `CommandFactory` to instantiate commands based on input strings. |
| **Builder** | Utilized within the `tickets` package to construct objects with numerous optional fields. |
| **Strategy** | Implemented in the `search` package to select filtering methods at runtime. |

## 3. Implementation Details
The execution flow starts within the `entities` package. The **Database** class serves as the central repository and handles automatic priority updates (`updateTicketPriorities`) and developer reassignment. All user inputs are funneled through the `CommandFactory`, which triggers the corresponding logic in the `commandlist` package.