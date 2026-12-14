# Mindfire Java Training

My practice code and notes for the Mindfire Java training: Core Java first, then Spring Boot.

## Layout

```
mindfire-java-training/
├── core-java/          # one folder per topic, added as each day is learned
│   ├── 01-oops/
│   ├── 02-generics/
│   └── 04-collections/
│       └── map/
├── projects/
│   └── smart-banking/  # console banking app: ./build.sh run
└── spring-boot/
    ├── crudapp/                 # hotel room booking CRUD (JDBC + H2)
    └── claude-lessons/          # one standalone app + NOTES.md per lesson
        └── spring-security/     # CSRF, XSS, CORS, SQLi, auth... (see its README)
```

## Progress

| Day | Topic | Status |
|-----|-------|--------|
| 01 | [OOP: encapsulation, inheritance, polymorphism, abstraction](core-java/01-oops/) | 🟨 |
| 02 | [Generics: type safety, generic classes & methods, wildcards](core-java/02-generics/) | 🟨 |
| 04 | [Collections: HashMap, LinkedHashMap, TreeMap](core-java/04-collections/) | 🟨 |

### Spring Security ([track](spring-boot/claude-lessons/spring-security/))

| # | Topic | Status |
|---|-------|--------|
| 01 | [Common Attacks: CSRF, XSS, CORS, SQL Injection](spring-boot/claude-lessons/spring-security/01-common-attacks/NOTES.md) | 🟨 |

⬜ not started · 🟨 in progress · ✅ done

## Running the Core Java programs

Requires JDK 21. Compile a topic folder, then run any class that has `main`:

```bash
cd core-java/01-oops
javac -d out *.java
java -cp out Encapsulation
```
