// Day 01 - Diamond Problem (Multiple + Hybrid inheritance)
// WHAT : A class gets the SAME method from two parents that share a common grandparent.
//        Which version should it use? -> ambiguity.
//
//                 Device            <- hierarchical part
//                /      \
//           Camera    MusicPlayer
//                \      /
//               SmartPhone          <- multiple part
//
// WHY NOT WITH CLASSES?
//   class SmartPhone extends Camera, MusicPlayer { }   // compile error: Java allows ONE parent class
//   1) Behaviour ambiguity : both parents override start() -> which one runs?
//   2) State duplication   : Device's fields would be inherited twice (C++ needs "virtual" bases for this)
//
// HOW JAVA SOLVES IT -> interfaces
//   - Interfaces have NO instance state (fields are public static final constants),
//     so "state inherited twice" can never happen.
//   - Behaviour clashes from default methods (Java 8+) are resolved by 3 rules:
//       Rule 1 : CLASS wins     -> a method from a superclass beats any interface default.
//       Rule 2 : MORE SPECIFIC interface wins -> if B extends A, B's default beats A's.
//       Rule 3 : still ambiguous -> the class MUST override and may pick one with
//                InterfaceName.super.method().
//
// Real world: a smartphone IS-A camera and IS-A music player. When you press the
// power button, the phone decides what "start" means - neither app gets to decide alone.

// =====================================================================
// The diamond
// =====================================================================
interface Device {
    int MAX_VOLUME = 100;            // only constants allowed: implicitly public static final

    default void start() {
        System.out.println("Device   : booting hardware");
    }

    String model();                  // abstract: every device must say what it is
}

interface Camera extends Device {
    @Override
    default void start() {
        System.out.println("Camera   : lens ready, opening camera app");
    }

    default void click() {
        System.out.println("Camera   : photo captured");
    }
}

interface MusicPlayer extends Device {
    @Override
    default void start() {
        System.out.println("Music    : loading playlist");
    }

    default void play(String song) {
        System.out.println("Music    : playing '" + song + "' at volume " + MAX_VOLUME);
    }
}

// =====================================================================
// Rule 3 : ambiguous -> SmartPhone MUST override start()
// =====================================================================
// Without the override below, javac says:
//   error: types Camera and MusicPlayer are incompatible;
//     class SmartPhone inherits unrelated defaults for start() from types Camera and MusicPlayer
class SmartPhone implements Camera, MusicPlayer {
    private final String model;

    SmartPhone(String model) {
        this.model = model;
    }

    @Override
    public void start() {
        System.out.println("Phone    : " + model + " powering on");
        Camera.super.start();        // explicitly pick Camera's version
        MusicPlayer.super.start();   // ...and MusicPlayer's too
        // Device.super.start();     // compile error: "not an enclosing class: Device"
        //                           // you can only call a DIRECT parent interface with X.super
    }

    @Override
    public String model() {
        return model;
    }
}

// =====================================================================
// Rule 2 : more specific interface wins -> no override needed
// =====================================================================
// ActionCam implements both Device and Camera. Camera extends Device, so Camera is
// MORE SPECIFIC and its start() wins automatically. No ambiguity, no compile error.
class ActionCam implements Device, Camera {
    @Override
    public String model() {
        return "GoPro Hero";
    }
}

// =====================================================================
// Rule 1 : class wins -> superclass method beats interface default
// =====================================================================
class BasicPhone {
    public void start() {
        System.out.println("Basic    : keypad phone booting (class method wins)");
    }
}

// FeaturePhone gets start() from BasicPhone (a class) AND from MusicPlayer (a default).
// The class method wins, so MusicPlayer's default is ignored.
class FeaturePhone extends BasicPhone implements MusicPlayer {
    @Override
    public String model() {
        return "Nokia 105";
    }
}

public class DiamondProblem {
    public static void main(String[] args) {
        System.out.println("--- Rule 3: override and choose (SmartPhone) ---");
        SmartPhone phone = new SmartPhone("Pixel 9");
        phone.start();
        phone.click();
        phone.play("Kesariya");

        System.out.println("\n--- One object, many types (polymorphism) ---");
        Camera asCamera = phone;
        MusicPlayer asPlayer = phone;
        Device asDevice = phone;
        asCamera.click();
        asPlayer.play("Tum Hi Ho");
        System.out.println("Device   : model = " + asDevice.model());

        System.out.println("\n--- Rule 2: more specific interface wins (ActionCam) ---");
        new ActionCam().start();

        System.out.println("\n--- Rule 1: class wins (FeaturePhone) ---");
        new FeaturePhone().start();
    }
}

/*
Interview points
 - Java has multiple inheritance of TYPE (implements many interfaces) and of BEHAVIOUR
   (default methods), but NOT of STATE (only one parent class has fields).
 - Two unrelated interfaces with the same abstract method (no body) are NOT a problem:
   the class writes one implementation that satisfies both.
 - Same default method in two interfaces -> compile error until the class overrides it.
 - X.super.method() works only for a DIRECT superinterface X.
 - Abstract class vs interface: need shared state or constructors -> abstract class;
   need a capability many unrelated classes can have -> interface.
*/
