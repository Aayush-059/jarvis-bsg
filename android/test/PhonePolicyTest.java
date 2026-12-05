package com.jarvis.app;
public final class PhonePolicyTest {
  static void check(boolean value) { if (!value) throw new AssertionError(); }
  public static void main(String[] args) {
    BridgeState bridge = new BridgeState();
    check(bridge.shouldOffer(true));
    check(!bridge.shouldOffer(false));
    // A missed offer before login must not prevent later signed-in connection.
    check(bridge.shouldOffer(true));
    bridge.received();
    check(!bridge.shouldOffer(true));
    bridge.reset();
    check(bridge.shouldOffer(true));
    check(!bridge.shouldOffer(false));
    check(AppOpeningPolicy.matches("YouTube", "YouTube"));
    check(AppOpeningPolicy.matches("my app", "My-App"));
    check(!AppOpeningPolicy.matches("YouTube", "YouTube Fake"));
    check(!AppOpeningPolicy.matches("", ""));
    check(PhonePolicy.screenAllowed("com.google.android.youtube"));
    check(!PhonePolicy.screenAllowed("com.android.settings"));
    check(!PhonePolicy.screenAllowed("com.game.example"));
    check(PhonePolicy.fresh(29999, 0));
    check(!PhonePolicy.fresh(30000, 0));
    check(!PhonePolicy.fresh(0, 1));
    check(PhonePolicy.MAX_STEPS == 6);
    check(PhonePolicy.safeText("hello"));
    check(!PhonePolicy.safeText("hi\n"));
    check(!PhonePolicy.safeText(new String(new char[501]).replace('\0', 'a')));
    ScreenGrant grant = new ScreenGrant();
    grant.issue("one", "screen-a", 0);
    check(!grant.consume("one", "screen-b", 1));
    check(!grant.consume("one", "screen-a", 2));
    grant.issue("two", "screen-a", 0);
    check(grant.consume("two", "screen-a", 1));
    check(!grant.consume("two", "screen-a", 2));
    grant.issue("three", "screen-a", 0);
    check(!grant.consume("three", "screen-a", 30000));
    grant.issue("four", "screen-a", 0);
    int generation = grant.generation();
    check(grant.consume("four", "screen-a", 1));
    check(grant.approvalValid(generation, "screen-a", 2));
    check(!grant.approvalValid(generation, "screen-b", 2));
    grant.stop();
    check(!grant.approvalValid(generation, "screen-a", 3));
    System.out.println("Native policy checks passed");
  }
}