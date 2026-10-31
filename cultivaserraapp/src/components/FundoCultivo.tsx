import fotoLavoura from "../images/lavoura-cafe.jpg";

// Foto: cafezal na serra, por Projeto Café Gato-Mourisco (Unsplash, licença Unsplash).
// https://unsplash.com/photos/N_1lnzUYuAs

export function FundoCultivo({ className = "" }: { className?: string }) {
  return (
    <div className={`pointer-events-none absolute inset-0 overflow-hidden ${className}`} aria-hidden="true">
      <img src={fotoLavoura} alt="" className="h-full w-full object-cover object-bottom opacity-[0.22] saturate-[0.85]" />
      <div className="absolute inset-0 bg-gradient-to-b from-neblina/90 via-neblina/60 to-neblina/20" />
    </div>
  );
}
