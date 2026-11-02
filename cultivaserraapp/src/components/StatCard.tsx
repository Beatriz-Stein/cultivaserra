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
    <div className="rounded-2xl border border-mata/10 bg-white p-5 shadow-sm">
      <p className="text-sm uppercase tracking-[0.2em] text-terra">{titulo}</p>
      <p className="mt-4 font-display text-4xl text-mata">{valor}</p>
      <p className="mt-2 text-sm text-mata/70">{descricao}</p>
    </div>
  );
}
