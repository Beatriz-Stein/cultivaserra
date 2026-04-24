export function PageHeader({ title, subtitle }: { title: string; subtitle: string }) {
  return (
    <div className="mb-6">
      <h1 className="font-display text-3xl text-mata">{title}</h1>
      <p className="mt-2 text-sm text-mata/75">{subtitle}</p>
    </div>
  );
}
