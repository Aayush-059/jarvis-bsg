import { APP_DESTINATIONS } from "../src/lib/jarvis/app-opening";
await Bun.write(new URL("./out/assets/app-destinations.json", import.meta.url), JSON.stringify(APP_DESTINATIONS));