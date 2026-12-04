import { DESTINATIONS } from "./destinations";

// Package aliases identify installed apps; they never grant screen-control access.
const PACKAGES: Record<string, string[]> = {
  youtube: ["com.google.android.youtube"], chatgpt: ["com.openai.chatgpt"],
  claude: ["com.anthropic.claude"], gemini: ["com.google.android.apps.bard"],
  gmail: ["com.google.android.gm"], calendar: ["com.google.android.calendar"],
  drive: ["com.google.android.apps.docs"], maps: ["com.google.android.apps.maps"],
  facebook: ["com.facebook.katana", "com.facebook.lite"], instagram: ["com.instagram.android"],
  whatsapp: ["com.whatsapp", "com.whatsapp.w4b"], messenger: ["com.facebook.orca"],
  telegram: ["org.telegram.messenger"], discord: ["com.discord"], x: ["com.twitter.android"],
  spotify: ["com.spotify.music"], netflix: ["com.netflix.mediaclient"],
  pubgmobile: ["com.tencent.ig"], freefire: ["com.dts.freefireth", "com.dts.freefiremax"],
  codmobile: ["com.activision.callofduty.shooter"], genshin: ["com.miHoYo.GenshinImpact"],
  roblox: ["com.roblox.client"], minecraft: ["com.mojang.minecraftpe"],
  clashofclans: ["com.supercell.clashofclans"], brawlstars: ["com.supercell.brawlstars"],
};
const ALIASES: Record<string, string[]> = { x: ["twitter"], pubgmobile: ["pubg"], codmobile: ["cod mobile"], genshin: ["genshin"], calendar: ["calendar"], drive: ["drive"], metaai: ["meta ai"] };
export const APP_DESTINATIONS = DESTINATIONS.map(d => ({ ...d, packages: PACKAGES[d.id] ?? [], aliases: ALIASES[d.id] ?? [] }));
export function normalizeAppName(value: string) { return value.toLowerCase().replace(/[^\p{L}\p{N}]/gu, ""); }
export function officialAppDestination(name: string) {
  const normalized = normalizeAppName(name);
  return APP_DESTINATIONS.find(d => [d.id, d.label, ...d.aliases].some(a => normalizeAppName(a) === normalized));
}
// Only a standalone opening command is handled locally; never swallow a multi-step task.
export function parseAppOpenCommand(text: string): string | undefined {
  const match = /^(?:hey jarvis[,\s]+)?(?:please\s+)?(?:open|launch)\s+(.+?)(?:\s+please)?[.!]?$/i.exec(text.trim());
  const target = match?.[1]?.replace(/\s+(?:app|application)$/i, "").trim();
  if (!target || target.length > 200 || /\b(?:and|then|comment|type|send|post|search|play)\b|["'\n\r]/i.test(target) || /https?:|[\/]/i.test(target)) return undefined;
  return target;
}