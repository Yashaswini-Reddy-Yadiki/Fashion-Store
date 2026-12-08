# FashionStore Technical Documentation

Architectural, database, and interaction documentation for **FashionStore** (Java 17 / Jakarta EE Servlet 6.0 / JSP 3.1.1 / JDBC / MySQL).

```mermaid
flowchart LR
    Index["docs/README.md"] --> Arch["1. architecture.md (MVC, Class, Sequence & ER Diagrams)"]
    Index --> DB["2. database.md (Schema, Columns, Constraints & Java Mapping)"]
    Index --> Ctrl["3. controller-dao-interaction.md (Servlets, DAOs & Data Flows)"]
```

## Document Index

| Document | Scope | Key Contents |
| :--- | :--- | :--- |
| [architecture.md](architecture.md) | System-wide architecture | MVC design pattern, package layout, class diagrams, ER overview, security filter flow, and sequence diagrams for all end-to-end flows |
| [database.md](database.md) | Relational persistence layer | All 9 MySQL tables, column-by-column specs, PK/FK/Unique/Check constraints, table-to-Java mappings, and JDBC transaction patterns |
| [controller-dao-interaction.md](controller-dao-interaction.md) | Backend execution & wiring | Filter + 17 Servlets, exact DAO method call matrices, data flow across Controller → DAO → Model → DB, and unwired DAO audit |
