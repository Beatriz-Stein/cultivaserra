export function StatCard({
  titulo,
  valor,
  descricao,
}: {
  titulo: string;
  valor: string;
  descricao: string;
}) {
  return (
    <div className="rounded-3xl border border-mata/10 bg-white/90 p-5 shadow-card">
      <p className="text-sm uppercase tracking-[0.2em] text-terra">{titulo}</p>
      <p className="mt-4 font-display text-4xl text-mata">{valor}</p>
      <p className="mt-2 text-sm text-mata/70">{descricao}</p>
    </div>
  );
}
