type SectionHeaderProps = {
  eyebrow?: string;
  title: string;
  children?: React.ReactNode;
  tone?: "light" | "dark";
};

export function SectionHeader({ eyebrow, title, children, tone = "light" }: SectionHeaderProps) {
  const isDark = tone === "dark";

  return (
    <div className="mx-auto max-w-3xl text-center">
      {eyebrow && (
        <p className={`text-sm font-semibold uppercase tracking-[0.22em] ${isDark ? "text-neblina/70" : "text-terra"}`}>
          {eyebrow}
        </p>
      )}
      <h2 className={`mt-3 font-display text-3xl md:text-4xl ${isDark ? "text-white" : "text-mata"}`}>{title}</h2>
      {children && <p className={`mt-4 text-base leading-8 ${isDark ? "text-neblina/80" : "text-mata/75"}`}>{children}</p>}
    </div>
  );
}
