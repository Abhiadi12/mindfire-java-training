# Mindfire Java Training

My practice code and notes for the Mindfire Java training: Core Java first, then Spring Boot.

## Layout

```
mindfire-java-training/
├── core-java/          # one folder per topic, added as each day is learned
│   └── 01-oops/
└── spring-boot/        # Spring Boot projects (added after Core Java)
```

## Progress

| Day | Topic | Status |
|-----|-------|--------|
| 01 | [OOP: encapsulation, inheritance, polymorphism, abstraction](core-java/01-oops/) | 🟨 |

⬜ not started · 🟨 in progress · ✅ done

## Running the Core Java programs

Requires JDK 21. Compile a topic folder, then run any class that has `main`:

```bash
cd core-java/01-oops
javac -d out *.java
java -cp out Encapsulation
```
