import { afterEach, describe, expect, it, vi } from "vitest";
import { callAndroid, connectAndroid, androidAvailable } from "@/lib/jarvis/android-client";

describe("Android bridge isolation", () => {
  let disconnect: (() => void) | undefined;
  afterEach(() => { disconnect?.(); vi.useRealTimers(); });
  function offer(origin: string) {
    const port = { close: vi.fn(), start: vi.fn(), postMessage: vi.fn(), onmessage: null as null | ((event: { data: string }) => void) };
    window.dispatchEvent(new MessageEvent("message", { origin, data: "jarvis-native-v1", ports: [port as unknown as MessagePort] }));
    return port;
  }
  it("rejects ports offered by other origins", async () => {
    disconnect = connectAndroid(); offer("https://evil.example");
    expect(androidAvailable()).toBe(false);
    expect((await callAndroid("android_click")).ok).toBe(false);
  });
  it("does not treat an unverified native action as success", async () => {
    disconnect = connectAndroid(); const port = offer(window.location.origin);
    const result = callAndroid("android_click", { node_id: 2 });
    const sent = JSON.parse(port.postMessage.mock.calls[0]?.[0] ?? "{}");
    port.onmessage?.({ data: JSON.stringify({ id: sent.id, result: { ok: false, requested: true, reason: "Unverified" } }) });
    expect(await result).toEqual({ ok: false, requested: true, reason: "Unverified" });
  });
  it("closing the connection rejects outstanding actions", async () => {
    disconnect = connectAndroid(); offer(window.location.origin);
    const result = callAndroid("android_type"); disconnect();
    expect((await result).ok).toBe(false);
    expect(androidAvailable()).toBe(false);
  });
  it("times out without retrying a possible public submission", async () => {
    vi.useFakeTimers(); disconnect = connectAndroid(); const port = offer(window.location.origin);
    const result = callAndroid("android_click");
    await vi.advanceTimersByTimeAsync(60000);
    expect((await result).ok).toBe(false);
    expect(port.postMessage).toHaveBeenCalledTimes(1);
  });
});