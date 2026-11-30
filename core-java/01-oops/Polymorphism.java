// Day 01 - Polymorphism
// WHAT : "Many forms" - same method name, different behaviour.
// HOW  : 1) Compile-time (static) polymorphism -> Method OVERLOADING
//           same name, different parameter list, in the SAME class.
//           Compiler decides which method to call.
//        2) Run-time (dynamic) polymorphism    -> Method OVERRIDING
//           child re-defines a parent method with the SAME signature.
//           JVM decides at runtime based on the actual OBJECT, not the reference type.

import java.util.List;

// =====================================================================
// 1) METHOD OVERLOADING : one search() for many kinds of input
// =====================================================================
class ProductSearchService {

    // by keyword
    void search(String keyword) {
        System.out.println("Searching products for '" + keyword + "'");
    }

    // by keyword + category  (different number of params)
    void search(String keyword, String category) {
        System.out.println("Searching '" + keyword + "' in category " + category);
    }

    // by price range         (different param types)
    void search(double minPrice, double maxPrice) {
        System.out.println("Searching products between Rs." + minPrice + " and Rs." + maxPrice);
    }

    // by product id          (different param type)
    void search(long productId) {
        System.out.println("Fetching product with id " + productId);
    }

    // by list of brands
    void search(List<String> brands) {
        System.out.println("Searching products from brands " + brands);
    }

    // int search(String keyword) { }   // compile error: return type alone is NOT overloading
}

// =====================================================================
// 2) METHOD OVERRIDING : different discount rule per customer type
// =====================================================================
class DiscountPolicy {
    double discount(double cartAmount) {
        return 0;                                   // regular customer: no discount
    }

    String name() { return "Regular"; }
}

class PremiumDiscount extends DiscountPolicy {
    @Override
    double discount(double cartAmount) {
        return cartAmount * 0.10;                   // 10% off
    }

    @Override
    String name() { return "Premium"; }
}

class FestiveSaleDiscount extends DiscountPolicy {
    @Override
    double discount(double cartAmount) {
        return cartAmount > 5000 ? 1000 : cartAmount * 0.05; // flat 1000 above 5k
    }

    @Override
    String name() { return "Festive Sale"; }
}

class BillingService {
    // Written ONCE against the parent type; works for every policy
    void generateBill(double cartAmount, DiscountPolicy policy) {
        double off = policy.discount(cartAmount);   // which discount()? decided at runtime
        System.out.printf("%-12s cart=%.1f  discount=%.1f  payable=%.1f%n",
                policy.name(), cartAmount, off, cartAmount - off);
    }
}

public class Polymorphism {
    public static void main(String[] args) {
        System.out.println("--- Overloading (compile time) ---");
        ProductSearchService searchService = new ProductSearchService();
        searchService.search("iphone");
        searchService.search("shoes", "Sports");
        searchService.search(500.0, 2000.0);
        searchService.search(98765L);
        searchService.search(List.of("Nike", "Puma"));

        System.out.println("\n--- Overriding (run time) ---");
        BillingService billing = new BillingService();
        DiscountPolicy[] policies = {
            new DiscountPolicy(),
            new PremiumDiscount(),
            new FestiveSaleDiscount()
        };
        for (DiscountPolicy p : policies) {
            billing.generateBill(8000, p);
        }

        // Parent reference, child object -> child's method runs (dynamic method dispatch)
        DiscountPolicy policy = new PremiumDiscount();
        System.out.println("\nRef type DiscountPolicy, object PremiumDiscount -> " + policy.name());
    }
}

/*
Advantages of Polymorphism
 - One interface, many implementations -> BillingService never changes when a new
   discount (e.g. StudentDiscount) is added.
 - Cleaner APIs: callers remember one name (search) instead of searchByKeyword,
   searchByPrice, searchById...
 - Removes long if-else / switch on "type".

Overloading rules
 - Must change parameter list (number / type / order).
 - Return type, access modifier, exceptions may change, but alone they don't overload.
 - Can overload static, final and private methods; main() can be overloaded too.

Overriding rules
 - Same name + same parameters; return type same or covariant (subtype).
 - Access cannot be reduced (protected -> public OK, public -> protected NOT OK).
 - Cannot throw new/broader CHECKED exceptions.
 - static methods are HIDDEN, not overridden; private & final methods can't be overridden.
 - Use @Override so the compiler catches mistakes.
 - Fields are not polymorphic: field access uses the reference type.
*/
