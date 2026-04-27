export type IconName = "leaf" | "chart" | "map" | "calendar" | "soil" | "farm" | "sprout" | "users";

const paths: Record<IconName, string> = {
  leaf: "M5 21c8 0 14-6 14-14V4h-3C8 4 3 9 3 16c0 2 1 4 2 5Zm0 0c2-5 6-8 12-10",
  chart: "M4 19V5m0 14h16M8 16v-5m4 5V8m4 8v-8",
  map: "M9 18 3 20V6l6-2 6 2 6-2v14l-6 2-6-2Zm0 0V4m6 16V6",
  calendar: "M7 3v4m10-4v4M4 9h16M5 5h14a1 1 0 0 1 1 1v14H4V6a1 1 0 0 1 1-1Z",
  soil: "M4 17c5-3 11-3 16 0M5 13c4-2 10-2 14 0M8 9c3-1 5-1 8 0M12 4v5",
  farm: "M3 20h18M5 20v-7l7-5 7 5v7M9 20v-5h6v5M7 10V6h4",
  sprout: "M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z",
  users: "M8 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8Zm8 2a3 3 0 1 0 0-6 3 3 0 0 0 0 6ZM2 21a6 6 0 0 1 12 0m1-1a5 5 0 0 1 7 1",
};

export function LandingIcon({ name }: { name: IconName }) {
  return (
    <svg className="h-6 w-6" viewBox="0 0 24 24" aria-hidden="true" fill="none">
      <path d={paths[name]} stroke="currentColor" strokeWidth="1.8" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}
