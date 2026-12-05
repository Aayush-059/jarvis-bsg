package com.jarvis.app;

/** Keep offering the exact-origin port until the signed-in page actually uses it. */
public final class BridgeState {
  private boolean active;
  public boolean shouldOffer(boolean ownPage) { return ownPage && !active; }
  public void received() { active = true; }
  public void reset() { active = false; }
}