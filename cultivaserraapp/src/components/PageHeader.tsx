export function PageHeader({ title, subtitle }: { title: string; subtitle: string }) {
  return (
    <div className="mb-6">
      <h1 className="text-xl font-semibold text-mata md:text-2xl">{title}</h1>
      <p className="mt-1 text-sm text-mata/60">{subtitle}</p>
    </div>
  );
}
