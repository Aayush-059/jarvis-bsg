import { describe, expect, it } from "vitest";
import { APP_DESTINATIONS, normalizeAppName, officialAppDestination, parseAppOpenCommand } from "@/lib/jarvis/app-opening";
import { validateWebsite } from "@/lib/jarvis/policy";

describe("Phone app opening", () => {
  it("routes the same standalone spoken or typed open request", () => {
    expect(parseAppOpenCommand("open YouTube")).toBe("YouTube");
    expect(parseAppOpenCommand("Hey Jarvis, please open YouTube app.")).toBe("YouTube");
  });
  it("keeps in-app multi-step commands with the assistant", () => {
    expect(parseAppOpenCommand("open youtube and comment 'hello' in mr beast latest video")).toBeUndefined();
  });
  it("maps missing YouTube to its official website", () => {
    expect(officialAppDestination("YouTube")?.url).toBe("https://www.youtube.com");
    expect(officialAppDestination("YouTube")?.packages).toContain("com.google.android.youtube");
  });
  it("maps popular mobile game names to official pages, not gameplay", () => {
    expect(officialAppDestination("PUBG")?.url).toBe("https://www.pubgmobile.com");
  });
  it("never invents an official website for an unknown installed app name", () => {
    expect(officialAppDestination("my unknown app")).toBeUndefined();
    expect(officialAppDestination("YouTube account login evil")).toBeUndefined();
    expect(normalizeAppName("My App")).toBe(normalizeAppName("my-app"));
  });
  it("only bundles websites accepted by shared policy", () => {
    for (const destination of APP_DESTINATIONS) expect(validateWebsite(destination.url).ok).toBe(true);
  });
  it("does not turn URL input into a native app command", () => {
    expect(parseAppOpenCommand("open https://evil.example")).toBeUndefined();
  });
});