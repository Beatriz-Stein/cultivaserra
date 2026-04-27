import { Link } from "react-router-dom";
import logoCultivaSerra from "../../images/logo_cultivaserra.png";
import { navItems } from "./LandingData";

export function LandingHeader() {
  return (
    <header className="sticky top-0 z-30 border-b border-mata/10 bg-neblina/95 backdrop-blur">
      <div className="mx-auto flex max-w-7xl items-center justify-between gap-4 px-4 py-4 lg:px-6">
        <Link className="flex items-center" to="/" aria-label="Ir para a pagina inicial">
          <img
            src={logoCultivaSerra}
            alt="CultivaSerra"
            className="h-[75px] w-auto rounded-2xl object-contain md:h-[83px] lg:h-[91px]"
          />
        </Link>
        <nav className="hidden items-center gap-5 text-sm font-semibold text-mata/75 lg:flex">
          {navItems.map((item) => (
            <a key={item.href} className="transition hover:text-mata" href={item.href}>
              {item.label}
            </a>
          ))}
        </nav>
        <Link className="rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe" to="/login">
          Acessar sistema
        </Link>
      </div>
    </header>
  );
}
