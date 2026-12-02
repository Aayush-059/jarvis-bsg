package com.jarvis.app;

/** One-use approval bound to a live screen and session generation. */
public final class ScreenGrant {
  private String token, screen;
  private long issued;
  private int generation;
  public int generation() { return generation; }
  public void stop() { generation++; token = null; screen = null; }
  public void issue(String value, String snapshot, long now) { token = value; screen = snapshot; issued = now; }
  public boolean consume(String value, String snapshot, long now) {
    boolean allowed = token != null && token.equals(value) && screen.equals(snapshot) && PhonePolicy.fresh(now, issued);
    token = null;
    return allowed;
  }
  public boolean approvalValid(int stamp, String snapshot, long now) {
    return generation == stamp && screen != null && screen.equals(snapshot) && PhonePolicy.fresh(now, issued);
  }
}