// Day 01 - Inheritance
// WHAT : One class (child) acquires the fields & methods of another class (parent).
//        Represents an IS-A relationship.  Manager IS-A Employee.
// HOW  : class Child extends Parent        (class -> class)
//        class C implements I1, I2         (class -> interfaces)
//        interface I3 extends I1, I2       (interface -> interfaces)
//
// Types
//  1) Single       : A -> B
//  2) Multilevel   : A -> B -> C
//  3) Hierarchical : A -> B, A -> C, A -> D
//  4) Multiple     : A, B -> C          (NOT allowed with classes, allowed with interfaces)
//  5) Hybrid       : mix of the above, e.g. hierarchical + multiple = Diamond problem

// =====================================================================
// 1) SINGLE inheritance : Employee -> Manager
// =====================================================================
class Employee {
    protected String name;
    protected double baseSalary;

    Employee(String name, double baseSalary) {
        this.name = name;
        this.baseSalary = baseSalary;
    }

    double monthlySalary() {
        return baseSalary;
    }

    void markAttendance() {
        System.out.println(name + " punched in");
    }
}

class Manager extends Employee {
    private final int teamSize;

    Manager(String name, double baseSalary, int teamSize) {
        super(name, baseSalary); // parent constructor runs first
        this.teamSize = teamSize;
    }

    // new behaviour only a manager has
    void approveLeave(String employee) {
        System.out.println(name + " approved leave for " + employee);
    }

    @Override
    double monthlySalary() {
        return super.monthlySalary() + teamSize * 2000; // reuse parent logic + extra
    }
}

// =====================================================================
// 2) MULTILEVEL inheritance : User -> Customer -> PrimeCustomer
// =====================================================================
class User {
    protected String email;

    User(String email) {
        this.email = email;
    }

    void login() {
        System.out.println(email + " logged in");
    }
}

class Customer extends User {
    Customer(String email) {
        super(email);
    }

    void placeOrder(String item) {
        System.out.println(email + " ordered " + item);
    }
}

class PrimeCustomer extends Customer {
    PrimeCustomer(String email) {
        super(email);
    }

    void watchPrimeVideo() {
        System.out.println(email + " is streaming on Prime Video");
    }

    @Override
    void placeOrder(String item) {
        super.placeOrder(item);
        System.out.println("  -> free 1-day delivery applied");
    }
}

// =====================================================================
// 3) HIERARCHICAL inheritance : Notification -> Email / SMS / Push
// =====================================================================
class Notification {
    protected String recipient;
    protected String message;

    Notification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
    }

    void send() {
        System.out.println("Sending generic notification");
    }
}

class EmailNotification extends Notification {
    EmailNotification(String to, String msg) {
        super(to, msg);
    }

    @Override
    void send() {
        System.out.println("EMAIL to " + recipient + " : " + message);
    }
}

class SmsNotification extends Notification {
    SmsNotification(String to, String msg) {
        super(to, msg);
    }

    @Override
    void send() {
        System.out.println("SMS   to " + recipient + " : " + message);
    }
}

class PushNotification extends Notification {
    PushNotification(String to, String msg) {
        super(to, msg);
    }

    @Override
    void send() {
        System.out.println("PUSH  to " + recipient + " : " + message);
    }
}

// =====================================================================
// 4) MULTIPLE inheritance + 5) HYBRID (Diamond problem)
// =====================================================================
//
// Device <- hierarchical part
// / \
// Camera MusicPlayer
// \ /
// SmartPhone <- multiple part
//
// WHY NOT WITH CLASSES?
// If Camera and MusicPlayer were CLASSES and both overrode Device.start(),
// then for new SmartPhone().start() the compiler can't decide which start()
// to call -> ambiguity. Also Device's state would be inherited twice.
// So Java says: class SmartPhone extends Camera, MusicPlayer { } // compile
// error
//
// HOW JAVA SOLVES IT -> use interfaces
// - Before Java 8 interfaces had no body, so no ambiguity at all.
// - From Java 8 interfaces can have default methods; if two give the same
// default method, the class MUST override it and may pick one using
// InterfaceName.super.method().
// - Interfaces have no instance state, so "state inherited twice" can't happen.

/*
 * Advantages of Inheritance
 * - Code reuse : markAttendance() written once in Employee.
 * - Method overriding : child customizes behaviour (runtime polymorphism).
 * - Extensibility : add ContractEmployee without touching Employee.
 * - Logical hierarchy : models real IS-A relationships.
 *
 * Things to remember
 * - Every class implicitly extends java.lang.Object.
 * - Constructors are NOT inherited; super(...) must be the first statement.
 * - private members are not accessible in child (they exist, but hidden).
 * - final class cannot be extended (e.g. String); final method cannot be
 * overridden.
 * - Prefer composition (HAS-A) over inheritance when there is no true IS-A.
 */
