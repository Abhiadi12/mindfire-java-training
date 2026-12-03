interface payment {
    void pay();
}
// contract to be implemented by the classes which will implement this interface

class OnlinePayment implements payment {
    @Override
    public void pay() {
        System.out.println("Online payment done");
    }
}

class CashPayment implements payment {
    @Override
    public void pay() {
        System.out.println("Cash payment done");
    }
}

class PaymentProcessor {
    public void processPayment(payment paymentMethod) {
        paymentMethod.pay();
    }
}

interface chargeable {
    void charge(int time);
}

interface fualable {
    void refuel(int amount);
}

abstract class Car {
    private String model;
    private String color;
    private String company;

    public Car(String model, String color, String company) {
        this.model = model;
        this.color = color;
        this.company = company;
    }

    public void accelerate() {
        System.out.println("Car is accelerating");
    }

    public void brake() {
        System.out.println("Car is braking");
    }

    // getters
    public String getModel() {
        return model;
    }

    public String getColor() {
        return color;
    }

    public String getCompany() {
        return company;
    }

    public abstract void start(); // abstract method, must be implemented by subclasses

    public abstract void stop(); // abstract method, must be implemented by subclasses
}

class ElectricCar extends Car implements chargeable {
    private int batteryCapacity;

    public ElectricCar(String model, String color, String company, int batteryCapacity) {
        super(model, color, company);
        this.batteryCapacity = batteryCapacity;
    }

    @Override
    public void start() {
        System.out.println("Electric car is starting silently");
    }

    @Override
    public void stop() {
        System.out.println("Electric car is stopping");
    }

    @Override
    public void charge(int time) {
        System.out.println("Charging electric car for " + time + " hours");
    }

    // getter
    public int getBatteryCapacity() {
        return batteryCapacity;
    }
}

class SuvCar extends Car implements fualable {
    private int fuelCapacity;

    public SuvCar(String model, String color, String company, int fuelCapacity) {
        super(model, color, company);
        this.fuelCapacity = fuelCapacity;
    }

    @Override
    public void start() {
        System.out.println("SUV car is starting with a roar");
    }

    @Override
    public void stop() {
        System.out.println("SUV car is stopping");
    }

    @Override
    public void refuel(int amount) {
        System.out.println("Refueling SUV car with " + amount + " liters of fuel");
    }

    // getter
    public int getFuelCapacity() {
        return fuelCapacity;
    }
}

public class AbstractClassvsInterfaceExample {
    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentProcessor();
        processor.processPayment(new OnlinePayment());
        processor.processPayment(new CashPayment());

    }
}
