// Day 01 - Abstraction
// WHAT : Show only WHAT an object does, hide HOW it does it.
// HOW  : 1) interface      -> 100% abstraction (contract only)
//        2) abstract class -> 0-100% abstraction (contract + shared code)
// Real world: a checkout page only knows "pay". It does not care whether
// the money moves through UPI, Card or NetBanking.

import java.util.List;

// ---------- 1) Interface = pure contract ----------
interface OnlinePayment {
    void pay(String from, String to, double amount);
}

class UpiPayment implements OnlinePayment {
    @Override
    public void pay(String from, String to, double amount) {
        // hidden details: VPA validation, NPCI call, UPI PIN...
        System.out.println("UPI   : Rs." + amount + " from " + from + "@okaxis to " + to + "@ybl");
    }
}

class CardPayment implements OnlinePayment {
    @Override
    public void pay(String from, String to, double amount) {
        // hidden details: tokenization, 3D-Secure OTP, card network...
        System.out.println("CARD  : Rs." + amount + " charged on card of " + from + ", settled to " + to);
    }
}

class NetBankingPayment implements OnlinePayment {
    @Override
    public void pay(String from, String to, double amount) {
        System.out.println("NETBNK: Rs." + amount + " via bank redirect, " + from + " -> " + to);
    }
}
