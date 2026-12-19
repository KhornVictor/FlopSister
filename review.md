\# Task 5 — Use Case Diagram Review



\## 1. Review objective



Review the flawed `library-draft.puml` diagram described in the lab instructions, identify UML modeling mistakes, and propose concrete corrections based on the six-point checklist for a good use case diagram.



\## 2. Identified mistakes and corrections



| # | Mistake in library-draft | Rule broken (slide checklist) | Concrete PlantUML fix |

|---|---|---|---|

| 1 | Database is modeled as an actor. | Rule 3 — Actors represent external roles or systems. | Remove `actor Database` and its associations. The database is internal to the system. |

| 2 | Kiosk is modeled as an actor. | Rule 3 — Actors represent external roles, not interaction channels. | Remove `actor Kiosk`. Associate `Member` directly with UC-01 and UC-02. |

| 3 | Login includes every other use case. | Rule 4 — Include arrows point from the base use case to the included use case. | Replace Login with Authenticate (UC-11). Use `UC01 ..> UC11 : <<include>>` for borrowing and equivalent relationships for other authenticated use cases. |

| 4 | Scan card, Click borrow and Print receipt are separate use cases. | Rule 2 — Every use case represents a meaningful goal. | Remove these use case declarations and represent their relevant behavior as steps in the Borrow book specification. |

| 5 | Pay fine, Calculate fine, Update loan table and Send email are chained using include relationships. | Rule 4 — Include relationships must not represent execution order or functional decomposition. | Remove the chained relationships. Keep fine calculation, database updates and notifications as scenario steps. |

| 6 | Return book includes Pay fine. | Rule 4 — Include represents mandatory behavior, while extend represents conditional behavior. | Replace the relationship with `UC04 ..> UC02 : <<extend>>` and identify the extension point as `fine outstanding`. |

| 7 | The generalization triangle points toward Student from Staff. | Rule 4 — Generalization arrows point toward the parent actor. | Introduce Member as the parent actor and use `Student --\\|> Member` and `Staff --\\|> Member`. |

| 8 | Bob, the head librarian, is modeled as an individual actor. | Rule 3 — Actors represent roles, not named individuals. | Remove `actor Bob` and use the existing `Librarian` actor. |

| 9 | The system boundary is missing and replaced by a dashed box named Version 3. | Rule 1 — The system boundary must be drawn and correctly named. | Enclose all use cases inside `rectangle "Campus Library System" { ... }`. |

| 10 | Email Server is placed on the left beside Student. | Rule 3 — Primary actors belong on the left and supporting actors on the right. | Rename the actor to Mail relay and position it on the right using `UC03 -right- MailRelay`, `UC10 -right- MailRelay` and `UC02 -right- MailRelay`. |

| 11 | Search is not connected to any actor. | Rule 5 — The diagram must clearly communicate actor goals. | Rename it Search catalogue (UC-05) and add `Visitor -- UC05` and `Member -- UC05`. |

| 12 | Use cases have no stable identifiers. | Rule 6 — Use cases must have stable IDs for traceability. | Declare use cases with visible IDs, for example `usecase "UC-01 Borrow book" as UC01`. |

| 13 | The diagram contains 14 ellipses and 21 arrows, including unnecessary implementation details. | Rules 2 and 5 — Use cases must represent goals and the diagram must remain readable. | Remove implementation-level use cases such as Update loan table and Backup database. Retain 8–12 meaningful use cases and only necessary relationships. |

| 14 | Library is modeled as a use case. | Rule 2 — Use case names must express a goal using verb + object. | Remove `usecase "Library"`. Represent the library application using the named system boundary instead. |



\## 3. Proposed improvements



The corrected diagram will:



\- Use the exact system boundary name Campus Library System.

\- Keep all actors outside the system boundary.

\- Position primary actors on the left and supporting actors on the right.

\- Represent meaningful user goals rather than interface actions or implementation details.

\- Use stable identifiers from UC-01 to UC-12.

\- Extract mandatory authentication into UC-11 Authenticate.

\- Model optional fine payment using an extend relationship.

\- Generalize Student and Staff under Member.

\- Allow Visitor to search the catalogue without authentication.

\- Represent the scheduled reminder trigger using the time stereotype.

\- Associate the Mail relay with reservation-ready notifications, due-date reminders and fine-issued notifications.



\## 4. Conclusion



The flawed diagram contains 14 distinct modeling mistakes involving system boundaries, actor classification, use case goals, relationship semantics, readability and traceability.



The proposed corrections will be applied when producing `diagrams/library-final.puml` from the existing `library-v2.puml`.



The final diagram will be checked using PlantUML syntax validation and the six-point checklist before submission.

